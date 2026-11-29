package com.merida.tecnm.videogame_store_backend.web.controller;

import com.merida.tecnm.videogame_store_backend.domain.service.AuthService;
import com.merida.tecnm.videogame_store_backend.web.dto.LoginRequest;
import com.merida.tecnm.videogame_store_backend.web.dto.LoginResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Sign in and get an access token",
            description = "Checks a local PostgreSQL account using BCrypt and returns a signed bearer token.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = LoginRequest.class),
                            examples = @ExampleObject(
                            name = "Local account", value = """
                            {"username":"REPLACE_WITH_LOCAL_USERNAME","password":"REPLACE_WITH_LOCAL_PASSWORD"}
                            """))))
    @ApiResponse(responseCode = "200", description = "Access token issued")
    @ApiResponse(responseCode = "400", description = "Missing or invalid credentials in the request", content = @Content)
    @ApiResponse(responseCode = "401", description = "Username or password not accepted", content = @Content)
    @ApiResponse(responseCode = "500", description = "Unexpected internal failure", content = @Content)
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        String username = request.username();
        String password = request.password();
        if (username == null || username.isBlank() || username.codePointCount(0, username.length()) > 100
                || username.indexOf('\0') >= 0 || password == null || password.isBlank()
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            return ResponseEntity.badRequest().build();
        }

        return authService.login(username, password)
                .map(token -> ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(new LoginResponse(token)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }
}
