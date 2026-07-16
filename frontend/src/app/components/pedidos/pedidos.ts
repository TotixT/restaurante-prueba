import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PedidoService } from '../../services/pedido';
import { Pedido } from '../../models/models';

@Component({
  selector: 'app-pedidos',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './pedidos.html',
  styleUrls: ['./pedidos.css']
})
export class Pedidos implements OnInit {

  pedidos: Pedido[] = [];
  pedidosExpandidos: Set<number> = new Set();

  constructor(private pedidoService: PedidoService) { }

  ngOnInit(): void {
    this.cargarPedidos();
  }

  toggleDetalles(id: number): void {
    if (this.pedidosExpandidos.has(id)) {
      this.pedidosExpandidos.delete(id);
    } else {
      this.pedidosExpandidos.add(id);
    }
  }

  cargarPedidos(): void {
    this.pedidoService.listarTodos().subscribe(data => {
      this.pedidos = data;
    });
  }

  cambiarEstado(pedido: Pedido, nuevoEstado: string): void {
    if (pedido.estado === 'ENTREGADO') {
      alert('Un pedido entregado ya no puede cambiar de estado');
      return;
    }
    
    if (nuevoEstado === 'CANCELADO' && !confirm('¿Seguro que desea cancelar este pedido?')) {
      return;
    }

    this.pedidoService.actualizarEstado(pedido.id!, nuevoEstado).subscribe({
      next: () => {
        this.cargarPedidos();
      },
      error: (err) => {
        alert('Error: ' + err.error.mensaje);
      }
    });
  }
}
