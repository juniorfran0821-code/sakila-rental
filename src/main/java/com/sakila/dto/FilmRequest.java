package com.sakila.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class FilmRequest {

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotNull(message = "Release year is required")
    @Min(value = 1901, message = "Release year must be 1901 or later")
    @Max(value = 2155, message = "Release year must be 2155 or earlier")
    private Integer releaseYear;

    @NotNull(message = "Rental duration is required")
    @Min(value = 1, message = "Rental duration must be at least 1 day")
    private Integer rentalDuration;

    @NotNull(message = "Rental rate is required")
    @DecimalMin(value = "0.01", message = "Rental rate must be greater than 0")
    private BigDecimal rentalRate;

    @NotNull(message = "Category ID is required")
    private Integer categoryId;

    @NotNull(message = "Initial stock is required")
    @Min(value = 1, message = "Initial stock must be at least 1")
    private Integer initialStock;
}