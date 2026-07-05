package com.sakila.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CategoryResponse {
    private Integer categoryId;
    private String name;
}