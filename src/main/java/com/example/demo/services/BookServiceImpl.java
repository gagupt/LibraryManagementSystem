package com.example.demo.services;

import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.api.PagedBooksResponse;
import com.example.demo.db.BookRepository;
import com.example.demo.db.WishlistRepository;
import com.example.demo.entities.models.AvailabilityStatus;
import com.example.demo.entities.models.Book;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

@Service
public class BookServiceImpl implements BookService {

	private static final Logger log = LoggerFactory.getLogger(BookServiceImpl.class);
	private static final long NOTIFY_COOLDOWN_MS = TimeUnit.MINUTES.toMillis(1);

	private final BookRepository bookRepository;
	private final WishlistRepository wishlistRepository;
	private final WishlistNotificationService wishlistNotificationService;

	// presence = cooldown active; entry auto-expires after NOTIFY_COOLDOWN_MS
	private final Cache<Long, Boolean> notifyCooldown = Caffeine.newBuilder()
			.expireAfterWrite(NOTIFY_COOLDOWN_MS, TimeUnit.MILLISECONDS)
			.build();

	@Autowired
	public BookServiceImpl(BookRepository bookRepository, WishlistRepository wishlistRepository,
			WishlistNotificationService wishlistNotificationService) {
		this.bookRepository = bookRepository;
		this.wishlistRepository = wishlistRepository;
		this.wishlistNotificationService = wishlistNotificationService;
	}

	@Override
	public Book createBook(Book book) {
		return bookRepository.create(book);
	}

	@Override
	public PagedBooksResponse findBooks(int page, int size, String title, String author, Integer publishedYear) {
		return bookRepository.findBooks(page, size, title, author, publishedYear);
	}

	@Override
	public boolean isDuplicateIsbn(String isbn, Long excludeBookId) {
		return bookRepository.existsDuplicateIsbn(isbn, excludeBookId);
	}

	@Override
	public WishlistAddResult addBookWishlist(long bookId, int userId) {
		if (!bookRepository.findById(bookId).isPresent()) {
			return WishlistAddResult.BOOK_NOT_FOUND;
		}
		wishlistRepository.addUserForBook(bookId, userId);
		return WishlistAddResult.ADDED;
	}

	@Override
	public Optional<Book> updateBook(long id, Book book) {
		Optional<Book> before = bookRepository.findById(id);
		Optional<Book> after = bookRepository.update(id, book);
		boolean notified = notifyIfBecameAvailable(before, after, id);
		if (notified) {
			log.info("Wishlist notification triggered for book id={}", id);
		}
		return after;
	}

	@Override
	public boolean deleteBook(long id) {
		return bookRepository.deleteById(id);
	}

	@Override
	public Optional<Book> getBook(long id) {
		return bookRepository.findById(id);
	}

	private boolean notifyIfBecameAvailable(Optional<Book> before, Optional<Book> after, long bookId) {
		if (!before.isPresent() || !after.isPresent()) return false;
		boolean becameAvailable = before.get().getAvailabilityStatus() == AvailabilityStatus.BORROWED
				&& after.get().getAvailabilityStatus() == AvailabilityStatus.AVAILABLE;
		if (!becameAvailable) return false;

		// To avoid sending multiple notifications for the same book within a short period of time.
		if (notifyCooldown.asMap().putIfAbsent(bookId, Boolean.TRUE) != null) {
			log.debug("Wishlist notification suppressed for book id={} — cooldown active", bookId);
			return false;
		}

		Set<Integer> userIds = wishlistRepository.findUserIdsByBookId(bookId);
		if (userIds.isEmpty()) {
			log.debug("No wishlist users for book id={}, skipping notification", bookId);
			return false;
		}

		wishlistNotificationService.notifyBookAvailable(after.get().getTitle(), userIds);
		return true;
	}
}
