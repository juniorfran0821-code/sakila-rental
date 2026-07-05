package com.sakila.repository;

import com.sakila.entity.Film;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface FilmRepository extends JpaRepository<Film, Integer> {

    @Query("SELECT f FROM Film f WHERE LOWER(f.title) LIKE LOWER(CONCAT('%', :title, '%'))")
    List<Film> findByTitleContainingIgnoreCase(@Param("title") String title);

    @Query("SELECT f FROM Film f WHERE f.category.categoryId = :categoryId")
    List<Film> findByCategoryId(@Param("categoryId") Integer categoryId);
}