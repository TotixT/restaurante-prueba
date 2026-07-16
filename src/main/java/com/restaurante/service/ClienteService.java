package com.restaurante.service;

import com.restaurante.dto.ClienteDTO;
import com.restaurante.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public List<ClienteDTO> listarTodos() {
        return clienteRepository.findAll()
                .stream()
                .map(c -> new ClienteDTO(c.getId(), c.getNombre(), c.getApellido()))
                .collect(Collectors.toList());
    }
}
