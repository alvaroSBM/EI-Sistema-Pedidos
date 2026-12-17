package com.isil.pe.service;

import com.isil.pe.controller.dto.PedidoRevisionConsultaDto;
import com.isil.pe.controller.dto.PedidoRevisionDto;
import com.isil.pe.exception.PedidoException;
import com.isil.pe.exception.PedidoNoEncontradoException;
import com.isil.pe.exception.RevisionDuplicadaException;
import com.isil.pe.repository.PedidoRevisionJdbcRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PedidoRevisionService {

  private final PedidoRevisionJdbcRepository repository;

  public PedidoRevisionService(PedidoRevisionJdbcRepository repository) {
    this.repository = repository;
  }

  @Transactional
  public PedidoRevisionDto revisar(long pedidoId, String observacion) {
    if (pedidoId <= 0) {
      throw new PedidoException("El ID del pedido debe ser mayor que cero.");
    }
    if (observacion == null || observacion.isBlank() || observacion.trim().length() > 500) {
      throw new PedidoException("La observación es obligatoria y no debe exceder 500 caracteres.");
    }

    if (repository.marcarPendienteComoRevisado(pedidoId) != 1) {
      if (repository.existePedido(pedidoId)) {
        throw new RevisionDuplicadaException(pedidoId);
      }
      throw new PedidoNoEncontradoException(pedidoId);
    }

    LocalDateTime fechaRevision = LocalDateTime.now();
    String observacionNormalizada = observacion.trim();
    repository.insertarRevision(pedidoId, observacionNormalizada, fechaRevision);
    return new PedidoRevisionDto(pedidoId, true, observacionNormalizada, fechaRevision);
  }

  @Transactional(readOnly = true)
  public List<PedidoRevisionConsultaDto> listar(String estado) {
    String normalizado = estado == null || estado.isBlank()
        ? null
        : estado.trim().toUpperCase(Locale.ROOT);
    if (normalizado != null
        && !"PENDIENTE".equals(normalizado)
        && !"REVISADO".equals(normalizado)) {
      throw new PedidoException("El estado debe ser PENDIENTE o REVISADO.");
    }
    return repository.listar(normalizado);
  }
}
