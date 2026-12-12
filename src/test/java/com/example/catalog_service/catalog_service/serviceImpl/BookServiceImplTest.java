package com.example.catalog_service.catalog_service.serviceImpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.catalog_service.catalog_service.entity.Book;
import com.example.catalog_service.catalog_service.entity.BookReservation;
import com.example.catalog_service.catalog_service.repository.BookRepository;
import com.example.catalog_service.catalog_service.repository.BookReservationRepository;
import com.example.catalog_service.catalog_service.dto.BookResponse;

import static org.mockito.Mockito.mock;

class BookServiceImplTest {

	private BookRepository bookRepository;
	private BookReservationRepository reservationRepository;
	private BookServiceImpl bookService;

	@BeforeEach
	void setUp() {
		bookRepository = mock(BookRepository.class);
		reservationRepository = mock(BookReservationRepository.class);
		bookService = new BookServiceImpl(bookRepository, reservationRepository);
	}

	@Test
	void getBooksReturnsBookDetailsAndAvailability() {
		Book book = new Book("Dune", "Frank Herbert", 3);
		when(bookRepository.findAllByOrderByIdAsc()).thenReturn(List.of(book));

		List<BookResponse> result = bookService.getBooks();

		assertEquals(1, result.size());
		assertEquals("Dune", result.get(0).title());
		assertEquals("Frank Herbert", result.get(0).author());
		assertEquals(3, result.get(0).availableCopies());
	}

	@Test
	void reserveCopyDecrementsAvailableStockAndCreatesReservation() {
		Book book = new Book("Dune", "Frank Herbert", 2);
		when(bookRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(book));
		when(reservationRepository.findByBookIdAndRequestId(1L, "request-1")).thenReturn(Optional.empty());
		when(reservationRepository.save(org.mockito.ArgumentMatchers.any(BookReservation.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		var result = bookService.reserveCopy(1L, "request-1");

		assertEquals(1, book.getAvailableCopies());
		assertEquals("request-1", result.requestId());
		assertEquals(BookReservation.Status.RESERVED, result.status());
		verify(reservationRepository).save(org.mockito.ArgumentMatchers.any(BookReservation.class));
	}

	@Test
	void reserveCopyReturnsExistingActiveReservationWithoutDecrementingAgain() {
		Book book = new Book("Dune", "Frank Herbert", 2);
		book.setAvailableCopies(1);
		BookReservation existing = new BookReservation(book, "request-1");
		when(bookRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(book));
		when(reservationRepository.findByBookIdAndRequestId(1L, "request-1"))
				.thenReturn(Optional.of(existing));

		var result = bookService.reserveCopy(1L, "request-1");

		assertEquals(1, book.getAvailableCopies());
		assertEquals("request-1", result.requestId());
		verify(reservationRepository, never()).save(org.mockito.ArgumentMatchers.any(BookReservation.class));
	}

	@Test
	void reserveCopyConflictsWhenNoCopiesAreAvailable() {
		Book book = new Book("Dune", "Frank Herbert", 0);
		when(bookRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(book));
		when(reservationRepository.findByBookIdAndRequestId(1L, "request-1")).thenReturn(Optional.empty());

		ResponseStatusException exception = assertThrows(ResponseStatusException.class,
				() -> bookService.reserveCopy(1L, "request-1"));

		assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
		verify(reservationRepository, never()).save(org.mockito.ArgumentMatchers.any(BookReservation.class));
	}

	@Test
	void reserveCopyReturnsNotFoundForUnknownBook() {
		when(bookRepository.findByIdForUpdate(9L)).thenReturn(Optional.empty());

		ResponseStatusException exception = assertThrows(ResponseStatusException.class,
				() -> bookService.reserveCopy(9L, "request-1"));

		assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
	}

	@Test
	void reserveCopyConflictsWhenExistingReservationWasReleased() {
		Book book = new Book("Dune", "Frank Herbert", 2);
		BookReservation existing = new BookReservation(book, "request-1");
		existing.markReleased();
		when(bookRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(book));
		when(reservationRepository.findByBookIdAndRequestId(1L, "request-1"))
				.thenReturn(Optional.of(existing));

		ResponseStatusException exception = assertThrows(ResponseStatusException.class,
				() -> bookService.reserveCopy(1L, "request-1"));

		assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
		assertEquals(2, book.getAvailableCopies());
	}

	@Test
	void releaseReservationRestoresStockAndIsIdempotent() {
		Book book = new Book("Dune", "Frank Herbert", 2);
		book.setAvailableCopies(1);
		BookReservation reservation = new BookReservation(book, "request-1");
		when(bookRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(book));
		when(reservationRepository.findByBookIdAndRequestId(1L, "request-1"))
				.thenReturn(Optional.of(reservation));

		bookService.releaseReservation(1L, "request-1");
		bookService.releaseReservation(1L, "request-1");

		assertEquals(2, book.getAvailableCopies());
		assertEquals(BookReservation.Status.RELEASED, reservation.getStatus());
	}

	@Test
	void releaseReservationReturnsNotFoundForUnknownReservation() {
		Book book = new Book("Dune", "Frank Herbert", 2);
		when(bookRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(book));
		when(reservationRepository.findByBookIdAndRequestId(1L, "missing")).thenReturn(Optional.empty());

		ResponseStatusException exception = assertThrows(ResponseStatusException.class,
				() -> bookService.releaseReservation(1L, "missing"));

		assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
	}
}
