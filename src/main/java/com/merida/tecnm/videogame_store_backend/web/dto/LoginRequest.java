package com.merida.tecnm.videogame_store_backend.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record LoginRequest(String username,
                           @Schema(format = "password", accessMode = Schema.AccessMode.WRITE_ONLY) String password) {
}
