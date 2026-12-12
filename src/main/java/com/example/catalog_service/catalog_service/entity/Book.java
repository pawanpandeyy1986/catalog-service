package com.example.catalog_service.catalog_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "books")
public class Book {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String title;

	@Column(nullable = false)
	private String author;

	@Column(nullable = false)
	private int totalCopies;

	@Column(nullable = false)
	private int availableCopies;

	protected Book() {
	}

	public Book(String title, String author, int totalCopies) {
		if (title == null || title.isBlank()) {
			throw new IllegalArgumentException("Title must not be blank");
		}
		if (author == null || author.isBlank()) {
			throw new IllegalArgumentException("Author must not be blank");
		}
		if (totalCopies < 0) {
			throw new IllegalArgumentException("Total copies must not be negative");
		}
		this.title = title;
		this.author = author;
		this.totalCopies = totalCopies;
		this.availableCopies = totalCopies;
	}

	public Long getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public String getAuthor() {
		return author;
	}

	public int getTotalCopies() {
		return totalCopies;
	}

	public int getAvailableCopies() {
		return availableCopies;
	}

	public void setAvailableCopies(int availableCopies) {
		this.availableCopies = availableCopies;
	}
}
