package com.merida.tecnm.videogame_store_backend.web.controller;

import com.merida.tecnm.videogame_store_backend.domain.Client;
import com.merida.tecnm.videogame_store_backend.domain.service.ClientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Clients")
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/clients")
public class ClientController {

    @Autowired
    private ClientService clientService;

    @GetMapping("")
    @Operation(summary = "List clients", description = "Returns every client.")
    @ApiResponse(responseCode = "200", description = "List returned")
    @ApiResponse(responseCode = "401", description = "A valid Bearer JWT is required", content = @Content)
    public ResponseEntity<List<Client>> getAll() {
        return ResponseEntity.ok(clientService.getAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Find a client by ID")
    @ApiResponse(responseCode = "200", description = "Record found")
    @ApiResponse(responseCode = "400", description = "Invalid request data or identifier", content = @Content)
    @ApiResponse(responseCode = "401", description = "A valid Bearer JWT is required", content = @Content)
    @ApiResponse(responseCode = "404", description = "Record not found", content = @Content)
    public ResponseEntity<Client> getClient(
            @Parameter(description = "Existing client ID", example = "CLI-F3-001")
            @PathVariable("id") String clientId) {
        return clientService.getClient(clientId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("")
    @Operation(summary = "Create a client",
            description = "Registers a client with a unique clientId.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Client.class),
                            examples = @ExampleObject(name = "Example client", value = """
                            {
                              "clientId": "CLI-EXAMPLE",
                              "name": "Andrea",
                              "lastName": "Perez",
                              "mobile": "+52 999 000 0000",
                              "address": "Merida",
                              "email": "cliente@example.com"
                            }
                            """))))
    @ApiResponse(responseCode = "201", description = "Record created")
    @ApiResponse(responseCode = "400", description = "Invalid request data or identifier", content = @Content)
    @ApiResponse(responseCode = "401", description = "A valid Bearer JWT is required", content = @Content)
    @ApiResponse(responseCode = "409", description = "Data conflicts with a database constraint", content = @Content)
    public ResponseEntity<Client> save(@RequestBody Client client) {
        return new ResponseEntity<>(clientService.save(client), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a client",
            description = "Replaces editable fields. The client ID comes from the path.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Client.class),
                            examples = @ExampleObject(name = "Example client", value = """
                            {
                              "name": "Andrea Maria",
                              "lastName": "Perez",
                              "mobile": "+52 999 000 0000",
                              "address": "Merida",
                              "email": "cliente@example.com"
                            }
                            """))))
    @ApiResponse(responseCode = "200", description = "Record updated")
    @ApiResponse(responseCode = "400", description = "Invalid request data or identifier", content = @Content)
    @ApiResponse(responseCode = "401", description = "A valid Bearer JWT is required", content = @Content)
    @ApiResponse(responseCode = "404", description = "Record not found", content = @Content)
    @ApiResponse(responseCode = "409", description = "Data conflicts with a database constraint", content = @Content)
    public ResponseEntity<Client> update(
            @Parameter(description = "Existing client ID", example = "CLI-F3-001")
            @PathVariable("id") String clientId,
            @RequestBody Client client) {
        return clientService.update(clientId, client)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a client", description = "Deletes the record when it has no references.")
    @ApiResponse(responseCode = "204", description = "Record deleted", content = @Content)
    @ApiResponse(responseCode = "400", description = "Invalid request data or identifier", content = @Content)
    @ApiResponse(responseCode = "401", description = "A valid Bearer JWT is required", content = @Content)
    @ApiResponse(responseCode = "404", description = "Record not found", content = @Content)
    @ApiResponse(responseCode = "409", description = "Record is referenced by other data", content = @Content)
    public ResponseEntity<Void> delete(
            @Parameter(description = "Existing client ID", example = "CLI-F3-001")
            @PathVariable("id") String clientId) {
        if (clientService.delete(clientId)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
