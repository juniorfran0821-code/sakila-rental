package com.sakila.controller;

import com.sakila.dto.*;
import com.sakila.service.FilmService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "3. Films", description = "Film management and availability")
public class FilmController {

    private final FilmService filmService;

    @PostMapping("/api/admin/films")
    @Operation(summary = "Create film with initial stock — ADMIN only",
               security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<FilmResponse> create(@Valid @RequestBody FilmRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(filmService.create(request));
    }

    @GetMapping("/api/films")
    @Operation(summary = "Get all films (optional: ?title=X or ?categoryId=Y)",
               security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<FilmResponse>> findAll(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer categoryId) {
        return ResponseEntity.ok(filmService.findAll(title, categoryId));
    }

    @GetMapping("/api/films/{id}")
    @Operation(summary = "Get film by ID",
               security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<FilmResponse> findById(@PathVariable Integer id) {
        return ResponseEntity.ok(filmService.findById(id));
    }

    @GetMapping("/api/films/{id}/availability")
    @Operation(summary = "Get film availability (stock)",
               security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<FilmResponse> getAvailability(@PathVariable Integer id) {
        return ResponseEntity.ok(filmService.getAvailability(id));
    }

    @PutMapping("/api/admin/films/{id}")
    @Operation(summary = "Update film — ADMIN only",
               security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<FilmResponse> update(@PathVariable Integer id,
                                               @Valid @RequestBody FilmUpdateRequest request) {
        return ResponseEntity.ok(filmService.update(id, request));
    }

    @DeleteMapping("/api/admin/films/{id}")
    @Operation(summary = "Delete film — ADMIN only",
               security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        filmService.delete(id);
        return ResponseEntity.noContent().build();
    }
}