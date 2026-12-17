package com.isil.edu.pe.pedidos.reportes.exception;

public class PedidosNoDisponibleException extends RuntimeException {

  public PedidosNoDisponibleException(Throwable cause) {
    super("El servicio de Pedidos no está disponible.", cause);
  }
}
