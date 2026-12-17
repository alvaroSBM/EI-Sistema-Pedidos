package com.isil.edu.pe.pedidos.reportes.client;

import com.isil.edu.pe.pedidos.reportes.controller.dto.PedidoRevisionDto;
import com.isil.edu.pe.pedidos.reportes.exception.PedidosNoDisponibleException;
import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
public class PedidoRevisionRestClient {

  private static final String REVISIONES_PATH = "/api/v1/pedidos/revisiones";

  private final RestClient restClient;
  private final String baseUrl;

  public PedidoRevisionRestClient(
      @Qualifier("pedidoRevisionHttpClient") RestClient restClient,
      @Value("${pedidos.api.base-url}") String baseUrl) {
    this.restClient = restClient;
    this.baseUrl = baseUrl;
  }

  public List<PedidoRevisionDto> listar(String estado) {
    try {
      String url = baseUrl + REVISIONES_PATH;
      var request = restClient.get();
      if (estado != null) {
        request.uri(url + "?estado={estado}", estado);
      } else {
        request.uri(url);
      }
      List<PedidoRevisionDto> response = request
          .accept(MediaType.APPLICATION_JSON)
          .retrieve()
          .body(new ParameterizedTypeReference<>() { });
      if (response == null) {
        throw new PedidosNoDisponibleException(null);
      }
      return response;
    } catch (RestClientResponseException | ResourceAccessException e) {
      throw new PedidosNoDisponibleException(e);
    }
  }
}
