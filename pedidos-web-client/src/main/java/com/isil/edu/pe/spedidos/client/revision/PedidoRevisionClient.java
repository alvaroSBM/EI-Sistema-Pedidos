package com.isil.edu.pe.spedidos.client.revision;

import java.util.List;

public interface PedidoRevisionClient {

  List<PedidoRevisionResponse> listar(String estado);

  EstadisticasRevisionesResponse obtenerEstadisticas();

  void revisar(long pedidoId, String observacion);
}
