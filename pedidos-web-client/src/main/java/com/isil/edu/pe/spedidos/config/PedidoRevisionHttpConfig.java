package com.isil.edu.pe.spedidos.config;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class PedidoRevisionHttpConfig {

  @Bean("pedidoRevisionHttpClient")
  public RestClient pedidoRevisionHttpClient(
      @Value("${pedido-revision.api.connect-timeout-ms:2000}") long connectTimeout,
      @Value("${pedido-revision.api.read-timeout-ms:5000}") long readTimeout) {
    SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
    factory.setConnectTimeout(Duration.ofMillis(connectTimeout));
    factory.setReadTimeout(Duration.ofMillis(readTimeout));
    return RestClient.builder().requestFactory(factory).build();
  }
}
