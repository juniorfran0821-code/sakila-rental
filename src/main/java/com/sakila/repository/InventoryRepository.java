package com.sakila.repository;

import com.sakila.entity.Inventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface InventoryRepository extends JpaRepository<Inventory, Integer> {

    @Query("SELECT COUNT(i) FROM Inventory i WHERE i.film.filmId = :filmId")
    long countTotalByFilmId(@Param("filmId") Integer filmId);

    @Query("""
        SELECT i FROM Inventory i
        WHERE i.film.filmId = :filmId
        AND NOT EXISTS (
            SELECT r FROM Rental r
            WHERE r.inventory.inventoryId = i.inventoryId
            AND r.returnDate IS NULL
        )
        """)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Inventory> findAvailableByFilmId(@Param("filmId") Integer filmId);

    @Query("""
        SELECT COUNT(i) FROM Inventory i
        WHERE i.film.filmId = :filmId
        AND NOT EXISTS (
            SELECT r FROM Rental r
            WHERE r.inventory.inventoryId = i.inventoryId
            AND r.returnDate IS NULL
        )
        """)
    long countAvailableByFilmId(@Param("filmId") Integer filmId);

    @Query("""
        SELECT COUNT(r) FROM Rental r
        WHERE r.inventory.film.filmId = :filmId
        AND r.returnDate IS NULL
        """)
    long countRentedByFilmId(@Param("filmId") Integer filmId);
}