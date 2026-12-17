package com.isil.edu.pe.pedidos.reportes.service;

import com.isil.edu.pe.pedidos.reportes.client.PedidoRevisionRestClient;
import com.isil.edu.pe.pedidos.reportes.controller.dto.EstadisticasRevisionesDto;
import com.isil.edu.pe.pedidos.reportes.controller.dto.PedidoRevisionDto;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class PedidoRevisionReporteService {

  private final PedidoRevisionRestClient pedidosClient;

  public PedidoRevisionReporteService(PedidoRevisionRestClient pedidosClient) {
    this.pedidosClient = pedidosClient;
  }

  public List<PedidoRevisionDto> listar(String estado) {
    String normalizado = estado == null || estado.isBlank()
        ? null
        : estado.trim().toUpperCase(Locale.ROOT);
    if (normalizado != null
        && !"PENDIENTE".equals(normalizado)
        && !"REVISADO".equals(normalizado)) {
      throw new IllegalArgumentException("El estado debe ser PENDIENTE o REVISADO.");
    }
    return pedidosClient.listar(normalizado);
  }

  public EstadisticasRevisionesDto obtenerEstadisticas() {
    List<PedidoRevisionDto> pedidos = pedidosClient.listar(null);
    long totalPedidos = pedidos.size();
    long totalRevisados = pedidos.stream().filter(PedidoRevisionDto::revisado).count();
    long totalPendientes = totalPedidos - totalRevisados;
    BigDecimal porcentaje = totalPedidos == 0
        ? BigDecimal.ZERO
        : BigDecimal.valueOf(totalRevisados)
            .multiply(BigDecimal.valueOf(100))
            .divide(BigDecimal.valueOf(totalPedidos), 2, RoundingMode.HALF_UP);
    return new EstadisticasRevisionesDto(
        totalPedidos,
        totalRevisados,
        totalPendientes,
        porcentaje
    );
  }
}
