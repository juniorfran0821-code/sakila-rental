package com.sakila.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class FilmUpdateRequest {

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotNull(message = "Release year is required")
    @Min(value = 1901) @Max(value = 2155)
    private Integer releaseYear;

    @NotNull(message = "Rental duration is required")
    @Min(value = 1)
    private Integer rentalDuration;

    @NotNull(message = "Rental rate is required")
    @DecimalMin(value = "0.01")
    private BigDecimal rentalRate;

    @NotNull(message = "Category ID is required")
    private Integer categoryId;
}