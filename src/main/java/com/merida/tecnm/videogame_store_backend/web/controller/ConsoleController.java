package com.merida.tecnm.videogame_store_backend.web.controller;

import com.merida.tecnm.videogame_store_backend.domain.Console;
import com.merida.tecnm.videogame_store_backend.domain.service.ConsoleService;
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
@Tag(name = "Consoles")
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/consoles")
public class ConsoleController {

    @Autowired
    private ConsoleService consoleService;

    @GetMapping("")
    @Operation(summary = "List consoles", description = "Returns every console.")
    @ApiResponse(responseCode = "200", description = "List returned")
    @ApiResponse(responseCode = "401", description = "A valid Bearer JWT is required", content = @Content)
    public ResponseEntity<List<Console>> getAll() {
        return ResponseEntity.ok(consoleService.getAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Find a console by ID")
    @ApiResponse(responseCode = "200", description = "Record found")
    @ApiResponse(responseCode = "400", description = "Invalid request data or identifier", content = @Content)
    @ApiResponse(responseCode = "401", description = "A valid Bearer JWT is required", content = @Content)
    @ApiResponse(responseCode = "404", description = "Record not found", content = @Content)
    public ResponseEntity<Console> getConsole(
            @Parameter(description = "Existing console ID", example = "2")
            @PathVariable("id") int consoleId) {
        return consoleService.getConsole(consoleId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("")
    @Operation(summary = "Create a console",
            description = "Registers a new console. The name must be unique.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Console.class),
                            examples = @ExampleObject(name = "Example console", value = """
                            {
                              "name": "PlayStation 5 Demo",
                              "active": true
                            }
                            """))))
    @ApiResponse(responseCode = "201", description = "Record created")
    @ApiResponse(responseCode = "400", description = "Invalid request data or identifier", content = @Content)
    @ApiResponse(responseCode = "401", description = "A valid Bearer JWT is required", content = @Content)
    @ApiResponse(responseCode = "409", description = "Data conflicts with a database constraint", content = @Content)
    public ResponseEntity<Console> save(@RequestBody Console console) {
        return new ResponseEntity<>(consoleService.save(console), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a console",
            description = "Replaces the name and active status of an existing console.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Console.class),
                            examples = @ExampleObject(name = "Example console", value = """
                            {
                              "name": "PlayStation 5 Demo Updated",
                              "active": false
                            }
                            """))))
    @ApiResponse(responseCode = "200", description = "Record updated")
    @ApiResponse(responseCode = "400", description = "Invalid request data or identifier", content = @Content)
    @ApiResponse(responseCode = "401", description = "A valid Bearer JWT is required", content = @Content)
    @ApiResponse(responseCode = "404", description = "Record not found", content = @Content)
    @ApiResponse(responseCode = "409", description = "Data conflicts with a database constraint", content = @Content)
    public ResponseEntity<Console> update(
            @Parameter(description = "Existing console ID", example = "2")
            @PathVariable("id") int consoleId,
            @RequestBody Console console) {
        return consoleService.update(consoleId, console)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a console", description = "Deletes the record when it has no references.")
    @ApiResponse(responseCode = "204", description = "Record deleted", content = @Content)
    @ApiResponse(responseCode = "400", description = "Invalid request data or identifier", content = @Content)
    @ApiResponse(responseCode = "401", description = "A valid Bearer JWT is required", content = @Content)
    @ApiResponse(responseCode = "404", description = "Record not found", content = @Content)
    @ApiResponse(responseCode = "409", description = "Record is referenced by other data", content = @Content)
    public ResponseEntity<Void> delete(
            @Parameter(description = "Existing console ID", example = "2")
            @PathVariable("id") int consoleId) {
        if (consoleService.delete(consoleId)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
