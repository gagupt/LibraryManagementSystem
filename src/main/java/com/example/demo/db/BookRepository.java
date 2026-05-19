package com.example.demo.db;

import java.util.Optional;
import com.example.demo.api.PagedBooksResponse;
import com.example.demo.entities.models.Book;

public interface BookRepository {

	Book create(Book book);

	Optional<Book> findById(long id);

	PagedBooksResponse findBooks(int page, int size, String title, String author, Integer publishedYear);

	boolean existsDuplicateIsbn(String isbn, Long excludeBookId);

	Optional<Book> update(long id, Book book);

	boolean deleteById(long id);
}
