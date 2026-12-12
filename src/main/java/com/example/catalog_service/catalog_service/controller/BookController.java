package com.example.catalog_service.catalog_service.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

import com.example.catalog_service.catalog_service.dto.BookResponse;
import com.example.catalog_service.catalog_service.dto.ReservationResponse;
import com.example.catalog_service.catalog_service.dto.ReserveBookRequest;
import com.example.catalog_service.catalog_service.service.BookService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api")
@Validated
@CrossOrigin(origins = "http://localhost:4200")
public class BookController {

	private final BookService bookService;

	public BookController(BookService bookService) {
		this.bookService = bookService;
	}

	@GetMapping("/books")
	public List<BookResponse> getBooks() {
		return bookService.getBooks();
	}

	@PostMapping("/books/{bookId}/reservations")
	public ResponseEntity<ReservationResponse> reserveCopy(
			@PathVariable @Positive Long bookId,
			@Valid @RequestBody ReserveBookRequest request) {
		ReservationResponse response = bookService.reserveCopy(bookId, request.requestId());
		URI location = UriComponentsBuilder.fromPath("/api/books/{bookId}/reservations/{requestId}")
				.buildAndExpand(bookId, response.requestId())
				.encode()
				.toUri();
		return ResponseEntity.created(location)
				.body(response);
	}

	@DeleteMapping("/books/{bookId}/reservations/{requestId}")
	public ResponseEntity<Void> releaseReservation(
			@PathVariable @Positive Long bookId,
			@PathVariable String requestId) {
		bookService.releaseReservation(bookId, requestId);
		return ResponseEntity.noContent().build();
	}
}
