package com.example.catalog_service.catalog_service.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.catalog_service.catalog_service.entity.BookReservation;

public interface BookReservationRepository extends JpaRepository<BookReservation, Long> {

	Optional<BookReservation> findByBookIdAndRequestId(Long bookId, String requestId);
}
