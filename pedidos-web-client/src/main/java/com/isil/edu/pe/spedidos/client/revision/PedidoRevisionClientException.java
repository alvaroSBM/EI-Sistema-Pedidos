package com.isil.edu.pe.spedidos.client.revision;

public class PedidoRevisionClientException extends RuntimeException {

  private final int status;

  public PedidoRevisionClientException(int status, String message, Throwable cause) {
    super(message, cause);
    this.status = status;
  }

  public int getStatus() {
    return status;
  }
}
