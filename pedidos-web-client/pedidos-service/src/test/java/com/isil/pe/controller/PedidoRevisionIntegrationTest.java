package com.isil.pe.controller;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.isil.pe.inventario.InventarioClient;
import com.isil.pe.service.PedidoRevisionService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PedidoRevisionIntegrationTest {

  @Autowired
  private JdbcTemplate jdbcTemplate;

  @Autowired
  private PedidoRevisionService revisionService;

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private InventarioClient inventarioClient;

  private long pedidoId;

  @BeforeEach
  void prepararDatos() {
    jdbcTemplate.execute("DROP TABLE IF EXISTS pedido_revision");
    jdbcTemplate.execute("""
        CREATE TABLE pedido_revision (
          id BIGINT AUTO_INCREMENT PRIMARY KEY,
          pedido_id BIGINT NOT NULL UNIQUE,
          observacion VARCHAR(500) NOT NULL
            CHECK (observacion <> 'FORZAR_FALLO'),
          fecha_revision TIMESTAMP NOT NULL,
          CONSTRAINT fk_test_pedido_revision
            FOREIGN KEY (pedido_id) REFERENCES pedido (id)
        )
        """);
    jdbcTemplate.update("DELETE FROM pedido");
    jdbcTemplate.update("""
        INSERT INTO pedido
          (cliente, producto_codigo, producto_nombre, precio_unitario, cantidad, total, fecha, revisado)
        VALUES (?, ?, ?, ?, ?, ?, ?, FALSE)
        """, "Ana Torres", "LAP-001", "Laptop", new BigDecimal("2500.00"), 1,
        new BigDecimal("2500.00"), LocalDateTime.now());
    pedidoId = jdbcTemplate.queryForObject("SELECT MAX(id) FROM pedido", Long.class);
  }

  @Test
  void revisionValidaConfirmaActualizacionEInsercion() {
    var resultado = revisionService.revisar(pedidoId, "Conforme");

    org.junit.jupiter.api.Assertions.assertTrue(resultado.revisado());
    org.junit.jupiter.api.Assertions.assertEquals(1,
        jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM pedido_revision WHERE pedido_id = ?", Integer.class, pedidoId));
    org.junit.jupiter.api.Assertions.assertEquals(Boolean.TRUE,
        jdbcTemplate.queryForObject("SELECT revisado FROM pedido WHERE id = ?", Boolean.class, pedidoId));
  }

  @Test
  void falloAlInsertarRevierteElUpdate() {
    org.junit.jupiter.api.Assertions.assertThrows(
        org.springframework.dao.DataAccessException.class,
        () -> revisionService.revisar(pedidoId, "FORZAR_FALLO"));

    org.junit.jupiter.api.Assertions.assertEquals(Boolean.FALSE,
        jdbcTemplate.queryForObject("SELECT revisado FROM pedido WHERE id = ?", Boolean.class, pedidoId));
    org.junit.jupiter.api.Assertions.assertEquals(0,
        jdbcTemplate.queryForObject("SELECT COUNT(*) FROM pedido_revision", Integer.class));
  }

  @Test
  void contratoHttpDevuelve409ParaRevisionDuplicada() throws Exception {
    jdbcTemplate.update("UPDATE pedido SET revisado = TRUE WHERE id = ?", pedidoId);
    jdbcTemplate.update(
        "INSERT INTO pedido_revision (pedido_id, observacion, fecha_revision) VALUES (?, 'Primera', CURRENT_TIMESTAMP)",
        pedidoId);

    mockMvc.perform(post("/api/v1/pedidos/{id}/revisiones", pedidoId)
            .contentType("application/json")
            .content("{\"observacion\":\"Segunda\"}"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.detail", is("El pedido " + pedidoId + " ya fue revisado.")));
    org.junit.jupiter.api.Assertions.assertEquals(1,
        jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM pedido_revision WHERE pedido_id = ?", Integer.class, pedidoId));
    org.junit.jupiter.api.Assertions.assertEquals("Primera",
        jdbcTemplate.queryForObject(
            "SELECT observacion FROM pedido_revision WHERE pedido_id = ?", String.class, pedidoId));
  }
}
