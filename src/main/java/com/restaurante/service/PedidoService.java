package com.restaurante.service;

import com.restaurante.dto.DetallePedidoRequestDTO;
import com.restaurante.dto.PedidoDTO;
import com.restaurante.dto.PedidoRequestDTO;
import com.restaurante.exception.BusinessException;
import com.restaurante.model.Cliente;
import com.restaurante.model.DetallePedido;
import com.restaurante.model.Pedido;
import com.restaurante.model.Producto;
import com.restaurante.repository.ClienteRepository;
import com.restaurante.repository.PedidoRepository;
import com.restaurante.repository.ProductoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final ClienteRepository clienteRepository;

    public PedidoService(PedidoRepository pedidoRepository,
                         ProductoRepository productoRepository,
                         ClienteRepository clienteRepository) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.clienteRepository = clienteRepository;
    }

    @Transactional(readOnly = true)
    public List<PedidoDTO> listarTodos() {
        return pedidoRepository.findAllWithDetalles()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PedidoDTO buscarPorId(Long id) {
        Pedido pedido = pedidoRepository.findByIdWithDetalles(id)
                .orElseThrow(() -> new EntityNotFoundException("Pedido no encontrado con ID: " + id));
        return toDTO(pedido);
    }

    public PedidoDTO crear(PedidoRequestDTO dto) {
        // Validar que el pedido tenga productos
        if (dto.getDetalles() == null || dto.getDetalles().isEmpty()) {
            throw new BusinessException("El pedido debe contener al menos un producto");
        }

        // Validar cliente
        Cliente cliente = clienteRepository.findById(dto.getClienteId())
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con ID: " + dto.getClienteId()));

        // Validar que no haya productos duplicados en el mismo pedido
        Set<Long> productosIds = new HashSet<>();
        for (DetallePedidoRequestDTO detalle : dto.getDetalles()) {
            if (!productosIds.add(detalle.getProductoId())) {
                throw new BusinessException("El producto con ID " + detalle.getProductoId()
                        + " está duplicado en el pedido");
            }
        }

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setEstado(Pedido.Estado.CREADO);

        List<DetallePedido> detalles = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (DetallePedidoRequestDTO detalleDto : dto.getDetalles()) {
            // Validar cantidad
            if (detalleDto.getCantidad() <= 0) {
                throw new BusinessException("La cantidad debe ser mayor a cero");
            }

            // Buscar producto
            Producto producto = productoRepository.findById(detalleDto.getProductoId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Producto no encontrado con ID: " + detalleDto.getProductoId()));

            // Validar que el producto esté activo
            if (!producto.getActivo()) {
                throw new BusinessException("El producto '" + producto.getNombre() + "' está inactivo y no puede agregarse al pedido");
            }

            // Validar stock suficiente
            if (producto.getStock() < detalleDto.getCantidad()) {
                throw new BusinessException("Stock insuficiente para el producto '" + producto.getNombre()
                        + "'. Stock disponible: " + producto.getStock()
                        + ", cantidad solicitada: " + detalleDto.getCantidad());
            }

            // Snapshot del precio actual
            BigDecimal precioUnitario = producto.getPrecio();
            BigDecimal subtotal = precioUnitario.multiply(BigDecimal.valueOf(detalleDto.getCantidad()));

            DetallePedido detalle = new DetallePedido();
            detalle.setPedido(pedido);
            detalle.setProducto(producto);
            detalle.setCantidad(detalleDto.getCantidad());
            detalle.setPrecioUnitario(precioUnitario);
            detalle.setSubtotal(subtotal);

            detalles.add(detalle);
            total = total.add(subtotal);

            // Descontar stock SOLO si todas las validaciones pasan
            producto.setStock(producto.getStock() - detalleDto.getCantidad());
            productoRepository.save(producto);
        }

        pedido.setDetalles(detalles);
        pedido.setTotal(total);

        return toDTO(pedidoRepository.save(pedido));
    }

    public PedidoDTO actualizarEstado(Long id, String nuevoEstado) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Pedido no encontrado con ID: " + id));

        // No permitir modificar pedidos entregados
        if (pedido.getEstado() == Pedido.Estado.ENTREGADO) {
            throw new BusinessException("No se puede modificar el estado de un pedido ya entregado");
        }

        // No permitir cancelar pedidos entregados (ya cubierto arriba, pero explícito)
        if (nuevoEstado.equals("CANCELADO") && pedido.getEstado() == Pedido.Estado.ENTREGADO) {
            throw new BusinessException("No se puede cancelar un pedido que ya fue entregado");
        }

        try {
            Pedido.Estado estado = Pedido.Estado.valueOf(nuevoEstado);
            pedido.setEstado(estado);
        } catch (IllegalArgumentException e) {
            throw new BusinessException("Estado inválido: " + nuevoEstado
                    + ". Estados válidos: CREADO, EN_PREPARACION, ENTREGADO, CANCELADO");
        }

        return toDTOSimple(pedidoRepository.save(pedido));
    }

    // Mapeo completo con detalles
    private PedidoDTO toDTO(Pedido pedido) {
        PedidoDTO dto = new PedidoDTO();
        dto.setId(pedido.getId());
        dto.setClienteId(pedido.getCliente().getId());
        dto.setClienteNombre(pedido.getCliente().getNombre() + " " + pedido.getCliente().getApellido());
        dto.setEstado(pedido.getEstado().name());
        dto.setTotal(pedido.getTotal());
        dto.setCreatedAt(pedido.getCreatedAt());
        dto.setUpdatedAt(pedido.getUpdatedAt());

        List<PedidoDTO.DetallePedidoDTO> detallesDTO = pedido.getDetalles().stream().map(d -> {
            PedidoDTO.DetallePedidoDTO dd = new PedidoDTO.DetallePedidoDTO();
            dd.setId(d.getId());
            dd.setProductoId(d.getProducto().getId());
            dd.setProductoNombre(d.getProducto().getNombre());
            dd.setCantidad(d.getCantidad());
            dd.setPrecioUnitario(d.getPrecioUnitario());
            dd.setSubtotal(d.getSubtotal());
            return dd;
        }).collect(Collectors.toList());

        dto.setDetalles(detallesDTO);
        return dto;
    }

    // Mapeo simple sin detalles (para listados)
    private PedidoDTO toDTOSimple(Pedido pedido) {
        PedidoDTO dto = new PedidoDTO();
        dto.setId(pedido.getId());
        if (pedido.getCliente() != null) {
            dto.setClienteId(pedido.getCliente().getId());
            dto.setClienteNombre(pedido.getCliente().getNombre() + " " + pedido.getCliente().getApellido());
        }
        dto.setEstado(pedido.getEstado().name());
        dto.setTotal(pedido.getTotal());
        dto.setCreatedAt(pedido.getCreatedAt());
        dto.setUpdatedAt(pedido.getUpdatedAt());
        return dto;
    }
}
