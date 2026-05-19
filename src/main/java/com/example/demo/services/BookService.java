package com.example.demo.services;

import java.util.Optional;
import com.example.demo.api.PagedBooksResponse;
import com.example.demo.entities.models.Book;

public interface BookService {

	Book createBook(Book book);

	PagedBooksResponse findBooks(int page, int size, String title, String author, Integer publishedYear);

	boolean isDuplicateIsbn(String isbn, Long excludeBookId);

	WishlistAddResult addBookWishlist(long bookId, int userId);

	Optional<Book> updateBook(long id, Book book);

	boolean deleteBook(long id);

	Optional<Book> getBook(long id);
}
