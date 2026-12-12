package com.example.catalog_service.catalog_service.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "book_reservations", uniqueConstraints = {
		@UniqueConstraint(name = "uk_book_reservation_request", columnNames = { "book_id", "request_id" })
})
public class BookReservation {

	public enum Status {
		RESERVED,
		RELEASED
	}

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "book_id", nullable = false)
	private Book book;

	@Column(name = "request_id", nullable = false, length = 100)
	private String requestId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 16)
	private Status status;

	@Column(nullable = false)
	private Instant createdAt;

	protected BookReservation() {
	}

	public BookReservation(Book book, String requestId) {
		this.book = book;
		this.requestId = requestId;
		this.status = Status.RESERVED;
		this.createdAt = Instant.now();
	}

	public Long getId() {
		return id;
	}

	public Book getBook() {
		return book;
	}

	public String getRequestId() {
		return requestId;
	}

	public Status getStatus() {
		return status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void markReleased() {
		this.status = Status.RELEASED;
	}
}
