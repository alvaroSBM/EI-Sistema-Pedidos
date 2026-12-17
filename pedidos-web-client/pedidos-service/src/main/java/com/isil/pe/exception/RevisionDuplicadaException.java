package com.isil.pe.exception;

public class RevisionDuplicadaException extends RuntimeException {

  public RevisionDuplicadaException(long pedidoId) {
    super("El pedido " + pedidoId + " ya fue revisado.");
  }
}
