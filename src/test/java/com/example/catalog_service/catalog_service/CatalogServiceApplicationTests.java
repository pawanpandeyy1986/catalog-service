package com.example.catalog_service.catalog_service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.springframework.beans.factory.annotation.Autowired;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.catalog_service.catalog_service.entity.Book;
import com.example.catalog_service.catalog_service.repository.BookRepository;
import com.example.catalog_service.catalog_service.service.BookService;

@SpringBootTest(properties = "eureka.client.enabled=false")
class CatalogServiceApplicationTests {

	@Autowired
	private BookRepository bookRepository;

	@Autowired
	private BookService bookService;

	@Test
	void contextLoads() {
	}

	@Test
	@Transactional
	void reservationDecrementsStockAndReleaseRestoresItOnlyOnce() {
		Book book = bookRepository.saveAndFlush(new Book("Example title", "Example author", 1));

		var reservation = bookService.reserveCopy(book.getId(), "loan-request-1");

		assertEquals(0, bookRepository.findById(book.getId()).orElseThrow().getAvailableCopies());
		assertEquals(reservation.reservationId(),
				bookService.reserveCopy(book.getId(), "loan-request-1").reservationId());
		assertThrows(ResponseStatusException.class,
				() -> bookService.reserveCopy(book.getId(), "loan-request-2"));

		bookService.releaseReservation(book.getId(), "loan-request-1");
		bookService.releaseReservation(book.getId(), "loan-request-1");

		assertEquals(1, bookRepository.findById(book.getId()).orElseThrow().getAvailableCopies());
	}
}
