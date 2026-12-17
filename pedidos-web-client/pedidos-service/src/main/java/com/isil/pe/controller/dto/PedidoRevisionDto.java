package com.isil.pe.controller.dto;

import java.time.LocalDateTime;

public record PedidoRevisionDto(
    Long pedidoId,
    boolean revisado,
    String observacion,
    LocalDateTime fechaRevision
) {
}
