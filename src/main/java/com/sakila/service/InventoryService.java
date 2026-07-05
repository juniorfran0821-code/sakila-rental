package com.sakila.service;

import com.sakila.dto.InventoryRequest;
import com.sakila.entity.*;
import com.sakila.exception.ResourceNotFoundException;
import com.sakila.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final FilmRepository filmRepository;

    @Transactional
    public String addStock(InventoryRequest request) {
        Film film = filmRepository.findById(request.getFilmId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Film not found with id: " + request.getFilmId()));

        for (int i = 0; i < request.getQuantity(); i++) {
            Inventory inv = new Inventory();
            inv.setFilm(film);
            inventoryRepository.save(inv);
        }

        return request.getQuantity() + " inventory item(s) added successfully for film: "
               + film.getTitle();
    }
}