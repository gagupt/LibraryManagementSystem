package com.example.demo.controllers;

import java.time.Year;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.api.ApiErrorResponse;
import com.example.demo.api.ErrorCode;
import com.example.demo.api.PagedBooksResponse;
import com.example.demo.api.WishlistRequest;
import com.example.demo.entities.models.Book;
import com.example.demo.services.BookService;
import com.example.demo.services.WishlistAddResult;

@RestController
@RequestMapping("/books")
public class BookController {

	private static final int MAX_PAGE_SIZE = 100;

	private final BookService bookService;

	@Autowired
	public BookController(BookService bookService) {
		this.bookService = bookService;
	}

	@PostMapping
	public ResponseEntity<?> createBook(@RequestBody(required = false) Book body) {
		ResponseEntity<?> err = validateBookFields(body);
		if (err != null) return err;
		if (bookService.isDuplicateIsbn(body.getIsbn(), null)) {
			return ResponseEntity.status(HttpStatus.CONFLICT)
					.body(new ApiErrorResponse(ErrorCode.DUPLICATE_ISBN, "A book with this ISBN already exists"));
		}
		Book created = bookService.createBook(body);
		return ResponseEntity.status(HttpStatus.CREATED).body(created);
	}

	@GetMapping
	public ResponseEntity<?> search(@RequestParam(required = false) String title,
			@RequestParam(required = false) String author,
			@RequestParam(required = false) Integer publishedYear,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		if (page < 0) return badRequest("page must be 0 or greater");
		if (size < 1 || size > MAX_PAGE_SIZE) return badRequest("size must be between 1 and " + MAX_PAGE_SIZE);
		return ResponseEntity.ok(bookService.findBooks(page, size, title, author, publishedYear));
	}

	@GetMapping("/{id}")
	public ResponseEntity<?> getBook(@PathVariable long id) {
		return bookService.getBook(id)
				.<ResponseEntity<?>>map(ResponseEntity::ok)
				.orElse(notFound(id));
	}

	@PostMapping("/{bookId}/wishlist")
	public ResponseEntity<?> addWishlist(@PathVariable long bookId,
			@RequestBody(required = false) WishlistRequest body) {
		if (body == null || body.getUserId() < 1) {
			return badRequest("userId must be a positive number");
		}
		if (bookService.addBookWishlist(bookId, body.getUserId()) == WishlistAddResult.BOOK_NOT_FOUND) {
			return notFound(bookId);
		}
		return ResponseEntity.status(HttpStatus.CREATED).build();
	}

	@PutMapping("/{id}")
	public ResponseEntity<?> updateBook(@PathVariable long id, @RequestBody(required = false) Book body) {
		ResponseEntity<?> err = validateBookFields(body);
		if (err != null) return err;
		if (bookService.isDuplicateIsbn(body.getIsbn(), id)) {
			return ResponseEntity.status(HttpStatus.CONFLICT)
					.body(new ApiErrorResponse(ErrorCode.DUPLICATE_ISBN, "Another book already uses this ISBN"));
		}
		return bookService.updateBook(id, body)
				.<ResponseEntity<?>>map(ResponseEntity::ok)
				.orElse(notFound(id));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> deleteBook(@PathVariable long id) {
		return bookService.deleteBook(id) ? ResponseEntity.noContent().build() : notFound(id);
	}

	private static ResponseEntity<?> validateBookFields(Book b) {
		if (b == null) {
			return ResponseEntity.badRequest()
					.body(new ApiErrorResponse(ErrorCode.MALFORMED_JSON, "Request body is required"));
		}
		if (isBlank(b.getTitle())) return badRequest("title must not be blank");
		if (isBlank(b.getAuthor())) return badRequest("author must not be blank");
		if (isBlank(b.getIsbn())) return badRequest("isbn must not be blank");
		int maxYear = Year.now().getValue() + 1;
		if (b.getPublishedYear() < 1000 || b.getPublishedYear() > maxYear) {
			return badRequest("publishedYear must be between 1000 and " + maxYear);
		}
		if (b.getAvailabilityStatus() == null) {
			return badRequest("availabilityStatus is required (AVAILABLE or BORROWED)");
		}
		return null;
	}

	private static ResponseEntity<?> badRequest(String message) {
		return ResponseEntity.badRequest().body(new ApiErrorResponse(ErrorCode.VALIDATION_FAILED, message));
	}

	private static ResponseEntity<?> notFound(long id) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body(new ApiErrorResponse(ErrorCode.BOOK_NOT_FOUND, "No book with id " + id));
	}

	private static boolean isBlank(String s) {
		return s == null || s.isBlank();
	}
}
