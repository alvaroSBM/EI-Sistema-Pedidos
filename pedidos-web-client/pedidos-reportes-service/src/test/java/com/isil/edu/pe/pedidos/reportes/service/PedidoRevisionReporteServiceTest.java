package com.isil.edu.pe.pedidos.reportes.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.isil.edu.pe.pedidos.reportes.client.PedidoRevisionRestClient;
import com.isil.edu.pe.pedidos.reportes.controller.dto.PedidoRevisionDto;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PedidoRevisionReporteServiceTest {

  @Mock
  private PedidoRevisionRestClient pedidosClient;

  @InjectMocks
  private PedidoRevisionReporteService service;

  @Test
  void estadisticasSeCalculanDesdeLaListaDelServicioDePedidos() {
    when(pedidosClient.listar(null)).thenReturn(List.of(
        pedido(1L, true),
        pedido(2L, false),
        pedido(3L, true)
    ));

    var resultado = service.obtenerEstadisticas();

    assertEquals(3, resultado.totalPedidos());
    assertEquals(2, resultado.totalRevisados());
    assertEquals(1, resultado.totalPendientes());
    assertEquals(new BigDecimal("66.67"), resultado.porcentajeRevisado());
    verify(pedidosClient).listar(null);
  }

  @Test
  void estadisticasVaciasUsanCeroYEstadoInvalidoSeRechazaLocalmente() {
    when(pedidosClient.listar(null)).thenReturn(List.of());
    assertEquals(BigDecimal.ZERO, service.obtenerEstadisticas().porcentajeRevisado());
    assertThrows(IllegalArgumentException.class, () -> service.listar("OTRO"));
  }

  private PedidoRevisionDto pedido(long id, boolean revisado) {
    return new PedidoRevisionDto(
        id,
        "Cliente",
        "SKU",
        BigDecimal.TEN,
        revisado,
        revisado ? "Conforme" : null,
        null
    );
  }
}
