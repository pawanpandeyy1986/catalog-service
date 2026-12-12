package com.example.catalog_service.catalog_service.dto;

import com.example.catalog_service.catalog_service.entity.Book;

public record BookResponse(Long id, String title, String author, int totalCopies, int availableCopies) {

	public static BookResponse from(Book book) {
		return new BookResponse(book.getId(), book.getTitle(), book.getAuthor(), book.getTotalCopies(),
				book.getAvailableCopies());
	}
}
