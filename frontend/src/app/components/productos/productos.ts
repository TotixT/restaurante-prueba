import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ProductoService } from '../../services/producto';
import { Producto } from '../../models/models';

@Component({
  selector: 'app-productos',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './productos.html',
  styleUrls: ['./productos.css']
})
export class Productos implements OnInit {

  productos: Producto[] = [];
  nuevoProducto: Producto = { nombre: '', precio: 0, stock: 0, activo: true };

  constructor(private productoService: ProductoService) { }

  ngOnInit(): void {
    this.cargarProductos();
  }

  cargarProductos(): void {
    this.productoService.listarTodos().subscribe(data => {
      this.productos = data;
    });
  }

  guardarProducto(): void {
    this.productoService.crear(this.nuevoProducto).subscribe({
      next: () => {
        this.cargarProductos();
        this.nuevoProducto = { nombre: '', precio: 0, stock: 0, activo: true };
      },
      error: (err) => {
        alert('Error: ' + err.error.mensaje);
      }
    });
  }

  cambiarEstado(producto: Producto): void {
    this.productoService.cambiarEstado(producto.id!, !producto.activo).subscribe(() => {
      this.cargarProductos();
    });
  }
}
