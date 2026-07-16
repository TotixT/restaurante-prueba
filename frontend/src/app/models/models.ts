export interface Producto {
    id?: number;
    nombre: string;
    precio: number;
    stock: number;
    activo: boolean;
    createdAt?: string;
    updatedAt?: string;
}

export interface DetallePedido {
    productoId: number;
    productoNombre?: string;
    cantidad: number;
    precioUnitario?: number;
    subtotal?: number;
}

export interface Pedido {
    id?: number;
    clienteId: number;
    clienteNombre?: string;
    estado?: 'CREADO' | 'EN_PREPARACION' | 'ENTREGADO' | 'CANCELADO';
    total?: number;
    detalles: DetallePedido[];
    createdAt?: string;
    updatedAt?: string;
}
