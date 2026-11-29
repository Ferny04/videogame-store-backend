package com.merida.tecnm.videogame_store_backend.web.controller;

import com.merida.tecnm.videogame_store_backend.domain.Sale;
import com.merida.tecnm.videogame_store_backend.domain.SaleRequest;
import com.merida.tecnm.videogame_store_backend.domain.service.SaleService;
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
@Tag(name = "Sales")
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/sales")
public class SaleController {

    @Autowired
    private SaleService saleService;

    @GetMapping("")
    @Operation(summary = "List sales", description = "Returns every sale.")
    @ApiResponse(responseCode = "200", description = "List returned")
    @ApiResponse(responseCode = "401", description = "A valid Bearer JWT is required", content = @Content)
    public ResponseEntity<List<Sale>> getAll() {
        return ResponseEntity.ok(saleService.getAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Find a sale by ID")
    @ApiResponse(responseCode = "200", description = "Record found")
    @ApiResponse(responseCode = "400", description = "Invalid request data or identifier", content = @Content)
    @ApiResponse(responseCode = "401", description = "A valid Bearer JWT is required", content = @Content)
    @ApiResponse(responseCode = "404", description = "Record not found", content = @Content)
    public ResponseEntity<Sale> getSale(
            @Parameter(description = "Existing sale ID", example = "2")
            @PathVariable("id") int saleId) {
        return saleService.getSale(saleId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("")
    @Operation(summary = "Create a sale",
            description = "Saves a sale and its line items in one transaction. Use existing client and videogame IDs.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = SaleRequest.class),
                            examples = @ExampleObject(name = "Example sale", value = """
                            {
                              "clientId": "CLI-F3-001",
                              "paymentMethod": "E",
                              "comment": "Example sale",
                              "items": [
                                {
                                  "videogameId": 2,
                                  "quantity": 2
                                },
                                {
                                  "videogameId": 3,
                                  "quantity": 1
                                }
                              ]
                            }
                            """))))
    @ApiResponse(responseCode = "201", description = "Record created")
    @ApiResponse(responseCode = "400", description = "Invalid request data or identifier", content = @Content)
    @ApiResponse(responseCode = "401", description = "A valid Bearer JWT is required", content = @Content)
    @ApiResponse(responseCode = "404", description = "Referenced client or videogame not found", content = @Content)
    @ApiResponse(responseCode = "409", description = "Data conflicts with a database constraint", content = @Content)
    public ResponseEntity<Sale> save(@RequestBody SaleRequest request) {
        return new ResponseEntity<>(saleService.save(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a sale",
            description = "Replaces editable fields and the complete line-item list. Omitted line items are removed. Use existing IDs.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = SaleRequest.class),
                            examples = @ExampleObject(name = "Example sale", value = """
                            {
                              "clientId": "CLI-F3-001",
                              "paymentMethod": "T",
                              "comment": "Updated sale",
                              "items": [
                                {
                                  "videogameId": 2,
                                  "quantity": 3
                                },
                                {
                                  "videogameId": 4,
                                  "quantity": 1
                                }
                              ]
                            }
                            """))))
    @ApiResponse(responseCode = "200", description = "Record updated")
    @ApiResponse(responseCode = "400", description = "Invalid request data or identifier", content = @Content)
    @ApiResponse(responseCode = "401", description = "A valid Bearer JWT is required", content = @Content)
    @ApiResponse(responseCode = "404", description = "Sale, client or videogame not found", content = @Content)
    @ApiResponse(responseCode = "409", description = "Data conflicts with a database constraint", content = @Content)
    public ResponseEntity<Sale> update(
            @Parameter(description = "Existing sale ID", example = "2")
            @PathVariable("id") int saleId,
            @RequestBody SaleRequest request) {
        return saleService.update(saleId, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a sale", description = "Deletes the record and its line items.")
    @ApiResponse(responseCode = "204", description = "Record deleted", content = @Content)
    @ApiResponse(responseCode = "400", description = "Invalid request data or identifier", content = @Content)
    @ApiResponse(responseCode = "401", description = "A valid Bearer JWT is required", content = @Content)
    @ApiResponse(responseCode = "404", description = "Record not found", content = @Content)
    public ResponseEntity<Void> delete(
            @Parameter(description = "Existing sale ID", example = "2")
            @PathVariable("id") int saleId) {
        if (saleService.delete(saleId)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
