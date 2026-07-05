package com.sakila.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class RentalRequest {

    @NotEmpty(message = "At least one rental item is required")
    private List<@Valid RentalItemRequest> items;
}