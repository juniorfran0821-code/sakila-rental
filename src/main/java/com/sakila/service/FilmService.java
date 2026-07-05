package com.sakila.service;

import com.sakila.dto.*;
import com.sakila.entity.*;
import com.sakila.exception.*;
import com.sakila.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class FilmService {

    private final FilmRepository filmRepository;
    private final CategoryRepository categoryRepository;
    private final InventoryRepository inventoryRepository;
    private final LanguageRepository languageRepository;

    @Transactional
    public FilmResponse create(FilmRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Category not found with id: " + request.getCategoryId()));

        Language language = languageRepository.findById(1)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Default language not found"));

        Film film = new Film();
        film.setTitle(request.getTitle());
        film.setDescription(request.getDescription());
        film.setReleaseYear(request.getReleaseYear());
        film.setLanguage(language);
        film.setRentalDuration(request.getRentalDuration());
        film.setRentalRate(request.getRentalRate());
        film.setReplacementCost(new BigDecimal("19.99"));
        film.setCategory(category);
        Film saved = filmRepository.save(film);

        for (int i = 0; i < request.getInitialStock(); i++) {
            Inventory inv = new Inventory();
            inv.setFilm(saved);
            inventoryRepository.save(inv);
        }

        return toResponse(saved);
    }

    public List<FilmResponse> findAll(String title, Integer categoryId) {
        List<Film> films;
        if (title != null && !title.isBlank()) {
            films = filmRepository.findByTitleContainingIgnoreCase(title);
        } else if (categoryId != null) {
            films = filmRepository.findByCategoryId(categoryId);
        } else {
            films = filmRepository.findAll();
        }
        return films.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public FilmResponse findById(Integer id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional
    public FilmResponse update(Integer id, FilmUpdateRequest request) {
        Film film = getOrThrow(id);
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Category not found with id: " + request.getCategoryId()));

        film.setTitle(request.getTitle());
        film.setDescription(request.getDescription());
        film.setReleaseYear(request.getReleaseYear());
        film.setRentalDuration(request.getRentalDuration());
        film.setRentalRate(request.getRentalRate());
        film.setCategory(category);
        return toResponse(filmRepository.save(film));
    }

    public void delete(Integer id) {
        Film film = getOrThrow(id);
        try {
            filmRepository.delete(film);
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateResourceException(
                "Cannot delete film '" + film.getTitle() +
                "': it has associated inventory or rental records.");
        }
    }

    public FilmResponse getAvailability(Integer id) {
        return toResponse(getOrThrow(id));
    }

    private Film getOrThrow(Integer id) {
        return filmRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Film not found with id: " + id));
    }

    FilmResponse toResponse(Film f) {
        long total     = inventoryRepository.countTotalByFilmId(f.getFilmId());
        long rented    = inventoryRepository.countRentedByFilmId(f.getFilmId());
        long available = inventoryRepository.countAvailableByFilmId(f.getFilmId());

        FilmResponse r = new FilmResponse();
        r.setFilmId(f.getFilmId());
        r.setTitle(f.getTitle());
        r.setDescription(f.getDescription());
        r.setReleaseYear(f.getReleaseYear());
        r.setRentalDuration(f.getRentalDuration());
        r.setRentalRate(f.getRentalRate());
        r.setCategory(f.getCategory() != null ? f.getCategory().getName() : null);
        r.setCategoryId(f.getCategory() != null ? f.getCategory().getCategoryId() : null);
        r.setTotalStock(total);
        r.setRentedStock(rented);
        r.setAvailableStock(available);
        return r;
    }
}