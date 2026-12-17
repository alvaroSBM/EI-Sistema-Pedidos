package com.isil.edu.pe.spedidos.controller;

import com.isil.edu.pe.spedidos.client.revision.PedidoRevisionClient;
import com.isil.edu.pe.spedidos.client.revision.PedidoRevisionClientException;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/supervision/pedidos")
public class PedidoRevisionWebController {

  private final PedidoRevisionClient revisionClient;

  public PedidoRevisionWebController(PedidoRevisionClient revisionClient) {
    this.revisionClient = revisionClient;
  }

  @GetMapping
  public String listar(Model model, HttpServletResponse response) {
    try {
      cargarVista(model);
      return "supervision-pedidos";
    } catch (PedidoRevisionClientException e) {
      response.setStatus(e.getStatus());
      model.addAttribute("error", e.getMessage());
      return "supervision-pedidos";
    }
  }

  @PostMapping("/{id}/revisar")
  public String revisar(
      @PathVariable long id,
      @RequestParam String observacion,
      Model model,
      HttpServletResponse response,
      RedirectAttributes redirectAttributes) {
    try {
      revisionClient.revisar(id, observacion);
      redirectAttributes.addAttribute("revisado", id);
      return "redirect:/supervision/pedidos";
    } catch (PedidoRevisionClientException e) {
      response.setStatus(e.getStatus());
      model.addAttribute("error", e.getMessage());
      cargarVistaSiDisponible(model);
      return "supervision-pedidos";
    }
  }

  private void cargarVista(Model model) {
    model.addAttribute("pedidos", revisionClient.listar(null));
    model.addAttribute("estadisticas", revisionClient.obtenerEstadisticas());
  }

  private void cargarVistaSiDisponible(Model model) {
    try {
      cargarVista(model);
    } catch (PedidoRevisionClientException e) {
      model.addAttribute("error",
          "No se pudo actualizar la lista de pedidos. Compruebe el servicio antes de reintentar.");
      if (e.getStatus() == HttpStatus.SERVICE_UNAVAILABLE.value()) {
        model.addAttribute("pedidos", java.util.List.of());
      }
    }
  }
}
