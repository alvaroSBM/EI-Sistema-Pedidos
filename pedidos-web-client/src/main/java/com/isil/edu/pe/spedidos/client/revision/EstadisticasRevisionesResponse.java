package com.isil.edu.pe.spedidos.client.revision;

import java.math.BigDecimal;

public class EstadisticasRevisionesResponse {

  private long totalPedidos;
  private long totalRevisados;
  private long totalPendientes;
  private BigDecimal porcentajeRevisado;

  public EstadisticasRevisionesResponse() {
  }

  public long getTotalPedidos() {
    return totalPedidos;
  }

  public void setTotalPedidos(long totalPedidos) {
    this.totalPedidos = totalPedidos;
  }

  public long getTotalRevisados() {
    return totalRevisados;
  }

  public void setTotalRevisados(long totalRevisados) {
    this.totalRevisados = totalRevisados;
  }

  public long getTotalPendientes() {
    return totalPendientes;
  }

  public void setTotalPendientes(long totalPendientes) {
    this.totalPendientes = totalPendientes;
  }

  public BigDecimal getPorcentajeRevisado() {
    return porcentajeRevisado;
  }

  public void setPorcentajeRevisado(BigDecimal porcentajeRevisado) {
    this.porcentajeRevisado = porcentajeRevisado;
  }
}
