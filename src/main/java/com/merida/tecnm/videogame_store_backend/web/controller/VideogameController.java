package com.merida.tecnm.videogame_store_backend.web.controller;

import com.merida.tecnm.videogame_store_backend.domain.Videogame;
import com.merida.tecnm.videogame_store_backend.domain.service.VideogameService;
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
@Tag(name = "Videogames")
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/videogames")
public class VideogameController {

    @Autowired
    private VideogameService videogameService;

    @GetMapping("")
    @Operation(summary = "List videogames", description = "Returns every videogame.")
    @ApiResponse(responseCode = "200", description = "List returned")
    @ApiResponse(responseCode = "401", description = "A valid Bearer JWT is required", content = @Content)
    public ResponseEntity<List<Videogame>> getAll() {
        return ResponseEntity.ok(videogameService.getAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Find a videogame by ID")
    @ApiResponse(responseCode = "200", description = "Record found")
    @ApiResponse(responseCode = "400", description = "Invalid request data or identifier", content = @Content)
    @ApiResponse(responseCode = "401", description = "A valid Bearer JWT is required", content = @Content)
    @ApiResponse(responseCode = "404", description = "Record not found", content = @Content)
    public ResponseEntity<Videogame> getVideogame(
            @Parameter(description = "Existing videogame ID", example = "2")
            @PathVariable("id") int videogameId) {
        return videogameService.getVideogame(videogameId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("")
    @Operation(summary = "Create a videogame",
            description = "Registers a videogame. Replace consoleId with an existing console ID.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Videogame.class),
                            examples = @ExampleObject(name = "Example videogame", value = """
                            {
                              "name": "Spider-Man 2 Demo",
                              "consoleId": 2,
                              "price": 799.9,
                              "stock": 20,
                              "active": true
                            }
                            """))))
    @ApiResponse(responseCode = "201", description = "Record created")
    @ApiResponse(responseCode = "400", description = "Invalid request data or identifier", content = @Content)
    @ApiResponse(responseCode = "401", description = "A valid Bearer JWT is required", content = @Content)
    @ApiResponse(responseCode = "409", description = "Data conflicts with a database constraint", content = @Content)
    public ResponseEntity<Videogame> save(@RequestBody Videogame videogame) {
        return new ResponseEntity<>(videogameService.save(videogame), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a videogame",
            description = "Replaces editable fields. Replace consoleId with an existing console ID.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Videogame.class),
                            examples = @ExampleObject(name = "Example videogame", value = """
                            {
                              "name": "Spider-Man 2 Demo",
                              "consoleId": 2,
                              "price": 749.9,
                              "stock": 12,
                              "active": true
                            }
                            """))))
    @ApiResponse(responseCode = "200", description = "Record updated")
    @ApiResponse(responseCode = "400", description = "Invalid request data or identifier", content = @Content)
    @ApiResponse(responseCode = "401", description = "A valid Bearer JWT is required", content = @Content)
    @ApiResponse(responseCode = "404", description = "Record not found", content = @Content)
    @ApiResponse(responseCode = "409", description = "Data conflicts with a database constraint", content = @Content)
    public ResponseEntity<Videogame> update(
            @Parameter(description = "Existing videogame ID", example = "2")
            @PathVariable("id") int videogameId,
            @RequestBody Videogame videogame) {
        return videogameService.update(videogameId, videogame)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a videogame", description = "Deletes the record when it has no references.")
    @ApiResponse(responseCode = "204", description = "Record deleted", content = @Content)
    @ApiResponse(responseCode = "400", description = "Invalid request data or identifier", content = @Content)
    @ApiResponse(responseCode = "401", description = "A valid Bearer JWT is required", content = @Content)
    @ApiResponse(responseCode = "404", description = "Record not found", content = @Content)
    @ApiResponse(responseCode = "409", description = "Record is referenced by other data", content = @Content)
    public ResponseEntity<Void> delete(
            @Parameter(description = "Existing videogame ID", example = "2")
            @PathVariable("id") int videogameId) {
        if (videogameService.delete(videogameId)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
