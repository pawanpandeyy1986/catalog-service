package com.example.catalog_service.catalog_service.serviceImpl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.catalog_service.catalog_service.dto.BookResponse;
import com.example.catalog_service.catalog_service.dto.ReservationResponse;
import com.example.catalog_service.catalog_service.entity.Book;
import com.example.catalog_service.catalog_service.entity.BookReservation;
import com.example.catalog_service.catalog_service.repository.BookRepository;
import com.example.catalog_service.catalog_service.repository.BookReservationRepository;
import com.example.catalog_service.catalog_service.service.BookService;

@Service
public class BookServiceImpl implements BookService {

	private final BookRepository bookRepository;
	private final BookReservationRepository reservationRepository;

	public BookServiceImpl(BookRepository bookRepository, BookReservationRepository reservationRepository) {
		this.bookRepository = bookRepository;
		this.reservationRepository = reservationRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public List<BookResponse> getBooks() {
		return bookRepository.findAllByOrderByIdAsc().stream()
				.map(BookResponse::from)
				.toList();
	}

	@Override
	@Transactional
	public ReservationResponse reserveCopy(Long bookId, String requestId) {
		Book book = bookRepository.findByIdForUpdate(bookId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));

		var existingReservation = reservationRepository.findByBookIdAndRequestId(bookId, requestId);
		if (existingReservation.isPresent()) {
			BookReservation reservation = existingReservation.get();
			if (reservation.getStatus() == BookReservation.Status.RESERVED) {
				return ReservationResponse.from(reservation);
			}
			throw new ResponseStatusException(HttpStatus.CONFLICT, "This reservation was already released");
		}

		if (book.getAvailableCopies() == 0) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "No copies available");
		}

		book.setAvailableCopies(book.getAvailableCopies() - 1);
		BookReservation reservation = reservationRepository.save(new BookReservation(book, requestId));
		return ReservationResponse.from(reservation);
	}

	@Override
	@Transactional
	public void releaseReservation(Long bookId, String requestId) {
		Book book = bookRepository.findByIdForUpdate(bookId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));
		BookReservation reservation = reservationRepository.findByBookIdAndRequestId(bookId, requestId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found"));

		if (reservation.getStatus() == BookReservation.Status.RELEASED) {
			return;
		}

		book.setAvailableCopies(Math.min(book.getTotalCopies(), book.getAvailableCopies() + 1));
		reservation.markReleased();
	}
}
