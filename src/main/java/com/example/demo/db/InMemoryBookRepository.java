package com.example.demo.db;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Repository;

import com.example.demo.api.PagedBooksResponse;
import com.example.demo.entities.models.Book;

@Repository
public class InMemoryBookRepository implements BookRepository {

	// sorted by ID — no sort needed at query time
	private final ConcurrentSkipListMap<Long, Book> books = new ConcurrentSkipListMap<>();
	private final AtomicLong nextId = new AtomicLong(1);

	// pre-normalized at write time — avoids toLowerCase() on every search
	private final ConcurrentHashMap<Long, String> titleIndex = new ConcurrentHashMap<>();
	private final ConcurrentHashMap<Long, String> authorIndex = new ConcurrentHashMap<>();

	// exact-match index: publishedYear → book IDs
	private final ConcurrentHashMap<Integer, Set<Long>> yearIndex = new ConcurrentHashMap<>();

	@Override
	public Book create(Book book) {
		long id = nextId.getAndIncrement();
		Book stored = Book.copyOf(book);
		stored.setId(id);
		Instant now = Instant.now();
		stored.setCreatedAt(now);
		stored.setUpdatedAt(now);
		books.put(id, stored);
		indexWrite(id, book.getTitle(), book.getAuthor(), book.getPublishedYear());
		return Book.copyOf(stored);
	}

	@Override
	public Optional<Book> findById(long id) {
		Book b = books.get(id);
		if (b == null || b.isDeleted()) return Optional.empty();
		return Optional.of(Book.copyOf(b));
	}

	@Override
	public PagedBooksResponse findBooks(int page, int size, String title, String author, Integer publishedYear) {
		boolean byTitle = title != null && !title.isBlank();
		boolean byAuthor = author != null && !author.isBlank();
		String titleNeedle = byTitle ? title.trim().toLowerCase() : "";
		String authorNeedle = byAuthor ? author.trim().toLowerCase() : "";

		Stream<Book> candidates = publishedYear != null
				? yearIndex.getOrDefault(publishedYear, Collections.emptySet()).stream()
						.sorted()
						.map(books::get)
						.filter(b -> b != null && !b.isDeleted())
				: books.values().stream().filter(b -> !b.isDeleted());

		if (byTitle)  candidates = candidates.filter(b -> titleIndex.getOrDefault(b.getId(), "").contains(titleNeedle));
		if (byAuthor) candidates = candidates.filter(b -> authorIndex.getOrDefault(b.getId(), "").contains(authorNeedle));

		List<Book> filtered = candidates.collect(Collectors.toList());
		long total = filtered.size();
		int totalPages = (int) Math.ceil((double) total / size);
		int from = page * size;
		List<Book> slice = from < filtered.size()
				? filtered.subList(from, Math.min(from + size, filtered.size()))
				: new ArrayList<>();
		return new PagedBooksResponse(slice, total, page, size, totalPages);
	}

	@Override
	public boolean existsDuplicateIsbn(String isbn, Long excludeBookId) {
		String target = normalizeIsbn(isbn);
		if (target.isEmpty()) return false;
		return books.values().stream()
				.filter(b -> !b.isDeleted())
				.filter(b -> excludeBookId == null || !excludeBookId.equals(b.getId()))
				.anyMatch(b -> normalizeIsbn(b.getIsbn()).equals(target));
	}

	static String normalizeIsbn(String raw) {
		if (raw == null) return "";
		return raw.trim().replace("-", "").replace(" ", "").toLowerCase();
	}

	@Override
	public Optional<Book> update(long id, Book book) {
		AtomicReference<Book> result = new AtomicReference<>();
		books.compute(id, (k, existing) -> {
			if (existing == null || existing.isDeleted()) return existing;
			indexRemove(id, existing.getPublishedYear());
			Book merged = Book.copyOf(book);
			merged.setId(id);
			merged.setCreatedAt(existing.getCreatedAt());
			merged.setUpdatedAt(Instant.now());
			result.set(Book.copyOf(merged));
			indexWrite(id, book.getTitle(), book.getAuthor(), book.getPublishedYear());
			return merged;
		});
		return Optional.ofNullable(result.get());
	}

	@Override
	public boolean deleteById(long id) {
		Book b = books.get(id);
		if (b == null || b.isDeleted()) return false;
		indexRemove(id, b.getPublishedYear());
		titleIndex.remove(id);
		authorIndex.remove(id);
		b.setDeleted(true);
		b.setDeletedAt(Instant.now());
		return true;
	}

	private void indexWrite(long id, String title, String author, int year) {
		titleIndex.put(id, title != null ? title.toLowerCase() : "");
		authorIndex.put(id, author != null ? author.toLowerCase() : "");
		yearIndex.computeIfAbsent(year, k -> ConcurrentHashMap.newKeySet()).add(id);
	}

	private void indexRemove(long id, int year) {
		yearIndex.computeIfPresent(year, (k, ids) -> {
			ids.remove(id);
			return ids.isEmpty() ? null : ids;
		});
	}
}
