package com.example.catalog_service.catalog_service.dto;

import java.time.Instant;

import com.example.catalog_service.catalog_service.entity.BookReservation;
import com.example.catalog_service.catalog_service.entity.BookReservation.Status;

public record ReservationResponse(Long reservationId, String requestId, Long bookId, Status status,
		Instant createdAt) {

	public static ReservationResponse from(BookReservation reservation) {
		return new ReservationResponse(reservation.getId(), reservation.getRequestId(),
				reservation.getBook().getId(), reservation.getStatus(), reservation.getCreatedAt());
	}
}
