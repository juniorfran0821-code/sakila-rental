package com.sakila.repository;

import com.sakila.entity.Rental;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface RentalRepository extends JpaRepository<Rental, Integer> {

    @Query("SELECT r FROM Rental r WHERE r.customer.userId = :userId AND r.returnDate IS NULL ORDER BY r.rentalDate DESC")
    List<Rental> findActiveByUserId(@Param("userId") Integer userId);

    @Query("SELECT r FROM Rental r WHERE r.customer.userId = :userId ORDER BY r.rentalDate DESC")
    List<Rental> findAllByUserId(@Param("userId") Integer userId);

    @Query("SELECT r FROM Rental r WHERE r.returnDate IS NULL ORDER BY r.rentalDate DESC")
    List<Rental> findAllActive();

    @Query("SELECT r FROM Rental r WHERE r.returnDate IS NOT NULL ORDER BY r.returnDate DESC")
    List<Rental> findAllReturned();

    @Query("SELECT r FROM Rental r WHERE r.customer.userId = :userId ORDER BY r.rentalDate DESC")
    List<Rental> findByCustomerUserId(@Param("userId") Integer userId);
}