package com.example.catalog_service.catalog_service.service;

import java.util.List;

import com.example.catalog_service.catalog_service.dto.BookResponse;
import com.example.catalog_service.catalog_service.dto.ReservationResponse;

public interface BookService {

	List<BookResponse> getBooks();

	ReservationResponse reserveCopy(Long bookId, String requestId);

	void releaseReservation(Long bookId, String requestId);
}
