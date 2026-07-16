import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ProductoService } from '../../services/producto';
import { PedidoService } from '../../services/pedido';
import { Producto } from '../../models/models';

@Component({
  selector: 'app-nuevo-pedido',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './nuevo-pedido.html',
  styleUrls: ['./nuevo-pedido.css']
})
export class NuevoPedido implements OnInit {

  productosActivos: Producto[] = [];
  
  // Lista simulada de clientes basada en el schema.sql
  clientes = [
    { id: 1, nombre: 'Juan García' },
    { id: 2, nombre: 'María López' },
    { id: 3, nombre: 'Carlos Martínez' }
  ];
  
  // Datos del nuevo pedido
  clienteId: number = 1; // Por defecto el cliente Juan García (id=1)
  carrito: { producto: Producto, cantidad: number }[] = [];
  
  productoSeleccionadoId: number | null = null;
  cantidadSeleccionada: number = 1;

  constructor(
    private productoService: ProductoService,
    private pedidoService: PedidoService,
    private router: Router
  ) { }

  ngOnInit(): void {
    this.productoService.listarActivos().subscribe(data => {
      this.productosActivos = data;
    });
  }

  agregarAlCarrito(): void {
    if (!this.productoSeleccionadoId || this.cantidadSeleccionada <= 0) return;

    const prod = this.productosActivos.find(p => p.id == this.productoSeleccionadoId);
    if (!prod) return;

    // Validar si ya está en el carrito
    const existe = this.carrito.find(item => item.producto.id === prod.id);
    if (existe) {
      alert('Este producto ya está en el pedido. Elimínelo si desea cambiar la cantidad.');
      return;
    }

    if (prod.stock < this.cantidadSeleccionada) {
      alert('No hay stock suficiente. Stock disponible: ' + prod.stock);
      return;
    }

    this.carrito.push({ producto: prod, cantidad: this.cantidadSeleccionada });
    
    // Resetear form
    this.productoSeleccionadoId = null;
    this.cantidadSeleccionada = 1;
  }

  eliminarDelCarrito(index: number): void {
    this.carrito.splice(index, 1);
  }

  getTotalCalculado(): number {
    return this.carrito.reduce((sum, item) => sum + (item.producto.precio * item.cantidad), 0);
  }

  confirmarPedido(): void {
    if (this.carrito.length === 0) {
      alert('El pedido debe tener al menos un producto');
      return;
    }

    const pedidoRequest = {
      clienteId: this.clienteId,
      detalles: this.carrito.map(item => ({
        productoId: item.producto.id,
        cantidad: item.cantidad
      }))
    };

    this.pedidoService.crear(pedidoRequest).subscribe({
      next: () => {
        alert('Pedido registrado con éxito');
        this.router.navigate(['/pedidos']);
      },
      error: (err) => {
        alert('Error al registrar pedido: ' + (err.error.mensaje || err.message));
      }
    });
  }
}
