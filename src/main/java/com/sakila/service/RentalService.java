package com.sakila.service;

import com.sakila.dto.*;
import com.sakila.entity.*;
import com.sakila.exception.*;
import com.sakila.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class RentalService {

    private final RentalRepository rentalRepository;
    private final FilmRepository filmRepository;
    private final InventoryRepository inventoryRepository;
    private final AppUserRepository userRepository;

    @Transactional
    public List<RentalResponse> rent(RentalRequest request, AppUser currentUser) {

        Map<Integer, List<Inventory>> selectedItems = new LinkedHashMap<>();

        for (RentalItemRequest item : request.getItems()) {
            Film film = filmRepository.findById(item.getFilmId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                        "Film not found with id: " + item.getFilmId()));

            List<Inventory> available =
                    inventoryRepository.findAvailableByFilmId(item.getFilmId());

            if (available.size() < item.getQuantity()) {
                throw new InsufficientStockException(
                    "Film " + item.getFilmId() + " has only " +
                    available.size() + " available inventory item(s)");
            }

            selectedItems.put(item.getFilmId(),
                    available.subList(0, item.getQuantity()));
        }

        List<RentalResponse> responses = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (List<Inventory> items : selectedItems.values()) {
            for (Inventory inv : items) {
                Rental rental = new Rental();
                rental.setRentalDate(now);
                rental.setInventory(inv);
                rental.setCustomer(currentUser);
                rental.setReturnDate(null); // activa hasta que se devuelva
                Rental saved = rentalRepository.save(rental);
                responses.add(toResponse(saved));
            }
        }

        return responses;
    }

    @Transactional
    public RentalResponse returnRental(Integer rentalId, AppUser currentUser) {
        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Rental not found with id: " + rentalId));

        if (!rental.getCustomer().getUserId().equals(currentUser.getUserId())) {
            throw new RentalException(
                "Rental " + rentalId + " does not belong to the current user");
        }

        if (rental.getReturnDate() != null) {
            throw new RentalException(
                "Rental " + rentalId + " has already been returned");
        }

        rental.setReturnDate(LocalDateTime.now());
        return toResponse(rentalRepository.save(rental));
    }

    public List<RentalResponse> getActiveRentals(AppUser currentUser) {
        return rentalRepository.findActiveByUserId(currentUser.getUserId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<RentalResponse> getRentalHistory(AppUser currentUser) {
        return rentalRepository.findAllByUserId(currentUser.getUserId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<AdminRentalResponse> getAllRentals() {
        return rentalRepository.findAll().stream()
                .map(this::toAdminResponse).collect(Collectors.toList());
    }

    public List<AdminRentalResponse> getAllActive() {
        return rentalRepository.findAllActive().stream()
                .map(this::toAdminResponse).collect(Collectors.toList());
    }

    public List<AdminRentalResponse> getAllReturned() {
        return rentalRepository.findAllReturned().stream()
                .map(this::toAdminResponse).collect(Collectors.toList());
    }

    public List<AdminRentalResponse> getRentalsByUser(Integer userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "User not found with id: " + userId));
        return rentalRepository.findByCustomerUserId(userId).stream()
                .map(this::toAdminResponse).collect(Collectors.toList());
    }

    private RentalResponse toResponse(Rental r) {
        RentalResponse res = new RentalResponse();
        res.setRentalId(r.getRentalId());
        res.setInventoryId(r.getInventory().getInventoryId());
        res.setFilmId(r.getInventory().getFilm().getFilmId());
        res.setTitle(r.getInventory().getFilm().getTitle());
        res.setRentalDate(r.getRentalDate());
        res.setReturnDate(r.getReturnDate());
        res.setStatus(r.getReturnDate() == null ? "RENTED" : "RETURNED");
        return res;
    }

    private AdminRentalResponse toAdminResponse(Rental r) {
        AdminRentalResponse res = new AdminRentalResponse();
        res.setRentalId(r.getRentalId());
        res.setUserId(r.getCustomer().getUserId());
        res.setUsername(r.getCustomer().getUsername());
        res.setFilmId(r.getInventory().getFilm().getFilmId());
        res.setTitle(r.getInventory().getFilm().getTitle());
        res.setInventoryId(r.getInventory().getInventoryId());
        res.setRentalDate(r.getRentalDate());
        res.setReturnDate(r.getReturnDate());
        res.setStatus(r.getReturnDate() == null ? "RENTED" : "RETURNED");
        return res;
    }
}