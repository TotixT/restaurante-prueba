import { Routes } from '@angular/router';
import { Productos } from './components/productos/productos';
import { NuevoPedido } from './components/nuevo-pedido/nuevo-pedido';
import { Pedidos } from './components/pedidos/pedidos';

export const routes: Routes = [
    { path: 'productos', component: Productos },
    { path: 'nuevo-pedido', component: NuevoPedido },
    { path: 'pedidos', component: Pedidos },
    { path: '', redirectTo: '/productos', pathMatch: 'full' }
];
