package com.isil.edu.pe.spedidos.client.revision;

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
public class PedidoRevisionRestClient implements PedidoRevisionClient {

  private final RestClient restClient;
  private final String gatewayBaseUrl;

  public PedidoRevisionRestClient(
      @Qualifier("pedidoRevisionHttpClient") RestClient restClient,
      @Value("${services.gateway.base-url}") String gatewayBaseUrl) {
    this.restClient = restClient;
    this.gatewayBaseUrl = gatewayBaseUrl;
  }

  @Override
  public List<PedidoRevisionResponse> listar(String estado) {
    try {
      String url = gatewayBaseUrl + "/api/v1/reportes/revisiones";
      var request = restClient.get();
      if (estado == null || estado.isBlank()) {
        request.uri(url);
      } else {
        request.uri(url + "?estado={estado}", estado.trim());
      }
      List<PedidoRevisionResponse> response = request
          .accept(MediaType.APPLICATION_JSON)
          .retrieve()
          .body(new ParameterizedTypeReference<>() { });
      if (response == null) {
        throw noDisponible(null);
      }
      return response;
    } catch (RestClientResponseException | ResourceAccessException e) {
      throw noDisponible(e);
    }
  }

  @Override
  public EstadisticasRevisionesResponse obtenerEstadisticas() {
    try {
      EstadisticasRevisionesResponse response = restClient.get()
          .uri(gatewayBaseUrl + "/api/v1/reportes/estadisticas/revisiones")
          .accept(MediaType.APPLICATION_JSON)
          .retrieve()
          .body(EstadisticasRevisionesResponse.class);
      if (response == null) {
        throw noDisponible(null);
      }
      return response;
    } catch (RestClientResponseException | ResourceAccessException e) {
      throw noDisponible(e);
    }
  }

  @Override
  public void revisar(long pedidoId, String observacion) {
    try {
      restClient.post()
          .uri(gatewayBaseUrl + "/api/v1/pedidos/{id}/revisiones", pedidoId)
          .contentType(MediaType.APPLICATION_JSON)
          .body(new CrearRevisionRequest(observacion))
          .retrieve()
          .toBodilessEntity();
    } catch (RestClientResponseException e) {
      int status = e.getStatusCode().value();
      String message = switch (status) {
        case 400 -> "La observación es obligatoria y debe tener como máximo 500 caracteres.";
        case 404 -> "No se encontró el pedido indicado.";
        case 409 -> "Este pedido ya fue revisado.";
        default -> "No fue posible completar la revisión. Compruebe el estado del servicio antes de reintentar.";
      };
      throw new PedidoRevisionClientException(status, message, e);
    } catch (ResourceAccessException e) {
      throw noDisponible(e);
    }
  }

  private PedidoRevisionClientException noDisponible(Throwable cause) {
    return new PedidoRevisionClientException(
        503,
        "No se pudo consultar el servicio de revisión. Intente nuevamente más tarde.",
        cause
    );
  }

  private record CrearRevisionRequest(String observacion) {
  }
}
