package com.isil.pe.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CrearRevisionRequest(
    @NotBlank @Size(max = 500) String observacion
) {
}
