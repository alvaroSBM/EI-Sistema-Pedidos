package com.isil.edu.pe.pedidos.reportes.controller.dto;

import java.math.BigDecimal;

public record EstadisticasRevisionesDto(
    long totalPedidos,
    long totalRevisados,
    long totalPendientes,
    BigDecimal porcentajeRevisado
) {
}
