package com.sakila.controller;

import com.sakila.dto.*;
import com.sakila.entity.AppUser;
import com.sakila.service.RentalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "5. Rentals", description = "Rental operations")
public class RentalController {

    private final RentalService rentalService;

    @PostMapping("/api/rentals")
    @Operation(summary = "Rent one or more films",
               security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<RentalResponse>> rent(
            @Valid @RequestBody RentalRequest request,
            @AuthenticationPrincipal AppUser currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(rentalService.rent(request, currentUser));
    }

    @PutMapping("/api/rentals/{rentalId}/return")
    @Operation(summary = "Return a rented film",
               security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<RentalResponse> returnRental(
            @PathVariable Integer rentalId,
            @AuthenticationPrincipal AppUser currentUser) {
        return ResponseEntity.ok(rentalService.returnRental(rentalId, currentUser));
    }

    @GetMapping("/api/rentals/my-active-rentals")
    @Operation(summary = "Get my active rentals (return_date IS NULL)",
               security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<RentalResponse>> getActiveRentals(
            @AuthenticationPrincipal AppUser currentUser) {
        return ResponseEntity.ok(rentalService.getActiveRentals(currentUser));
    }

    @GetMapping("/api/rentals/my-history")
    @Operation(summary = "Get my complete rental history",
               security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<RentalResponse>> getHistory(
            @AuthenticationPrincipal AppUser currentUser) {
        return ResponseEntity.ok(rentalService.getRentalHistory(currentUser));
    }

    @GetMapping("/api/admin/rentals")
    @Operation(summary = "Get all rentals — ADMIN only",
               security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<AdminRentalResponse>> getAllRentals() {
        return ResponseEntity.ok(rentalService.getAllRentals());
    }

    @GetMapping("/api/admin/rentals/active")
    @Operation(summary = "Get all active rentals — ADMIN only",
               security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<AdminRentalResponse>> getAllActive() {
        return ResponseEntity.ok(rentalService.getAllActive());
    }

    @GetMapping("/api/admin/rentals/returned")
    @Operation(summary = "Get all returned rentals — ADMIN only",
               security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<AdminRentalResponse>> getAllReturned() {
        return ResponseEntity.ok(rentalService.getAllReturned());
    }

    @GetMapping("/api/admin/rentals/user/{userId}")
    @Operation(summary = "Get rentals by user — ADMIN only",
               security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<AdminRentalResponse>> getByUser(@PathVariable Integer userId) {
        return ResponseEntity.ok(rentalService.getRentalsByUser(userId));
    }
}