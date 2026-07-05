package com.sakila.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class FilmResponse {
    private Integer filmId;
    private String title;
    private String description;
    private Integer releaseYear;
    private Integer rentalDuration;
    private BigDecimal rentalRate;
    private String category;
    private Integer categoryId;
    private Long totalStock;
    private Long rentedStock;
    private Long availableStock;
}