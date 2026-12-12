package com.example.catalog_service.catalog_service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.catalog_service.catalog_service.entity.Book;

import jakarta.persistence.LockModeType;

public interface BookRepository extends JpaRepository<Book, Long> {

	List<Book> findAllByOrderByIdAsc();

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select book from Book book where book.id = :id")
	Optional<Book> findByIdForUpdate(@Param("id") Long id);
}
