package com.isil.pe.repository;

import com.isil.pe.controller.dto.PedidoRevisionConsultaDto;
import com.isil.pe.exception.RevisionDuplicadaException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PedidoRevisionJdbcRepository {

  private final JdbcTemplate jdbcTemplate;

  public PedidoRevisionJdbcRepository(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  public int marcarPendienteComoRevisado(long pedidoId) {
    return jdbcTemplate.update(
        "UPDATE pedido SET revisado = TRUE WHERE id = ? AND revisado = FALSE",
        pedidoId
    );
  }

  public boolean existePedido(long pedidoId) {
    Long count = jdbcTemplate.queryForObject(
        "SELECT COUNT(*) FROM pedido WHERE id = ?",
        Long.class,
        pedidoId
    );
    return count != null && count > 0;
  }

  public void insertarRevision(long pedidoId, String observacion, LocalDateTime fechaRevision) {
    try {
      jdbcTemplate.update(
          "INSERT INTO pedido_revision (pedido_id, observacion, fecha_revision) VALUES (?, ?, ?)",
          pedidoId,
          observacion,
          Timestamp.valueOf(fechaRevision)
      );
    } catch (DuplicateKeyException e) {
      throw new RevisionDuplicadaException(pedidoId);
    }
  }

  public List<PedidoRevisionConsultaDto> listar(String estado) {
    StringBuilder sql = new StringBuilder("""
        SELECT p.id AS pedido_id, p.cliente, p.producto_codigo, p.total, p.revisado,
               r.observacion, r.fecha_revision
        FROM pedido p
        LEFT JOIN pedido_revision r ON r.pedido_id = p.id
        """);
    if ("PENDIENTE".equals(estado)) {
      sql.append(" WHERE p.revisado = FALSE");
    } else if ("REVISADO".equals(estado)) {
      sql.append(" WHERE p.revisado = TRUE");
    }
    sql.append(" ORDER BY p.id DESC");

    return jdbcTemplate.query(sql.toString(), (rs, rowNum) -> {
      Timestamp fecha = rs.getTimestamp("fecha_revision");
      return new PedidoRevisionConsultaDto(
          rs.getLong("pedido_id"),
          rs.getString("cliente"),
          rs.getString("producto_codigo"),
          rs.getBigDecimal("total"),
          rs.getBoolean("revisado"),
          rs.getString("observacion"),
          fecha == null ? null : fecha.toLocalDateTime()
      );
    });
  }
}
