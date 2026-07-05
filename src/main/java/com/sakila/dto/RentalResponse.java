package com.sakila.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class RentalResponse {
    private Integer rentalId;
    private Integer filmId;
    private String title;
    private Integer inventoryId;
    private LocalDateTime rentalDate;
    private LocalDateTime returnDate;
    private String status;
}