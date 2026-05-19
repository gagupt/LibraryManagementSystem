package com.example.demo.api;

import java.util.Collections;
import java.util.List;

import com.example.demo.entities.models.Book;

public class PagedBooksResponse {

	private final List<Book> content;
	private final long totalElements;
	private final int page;
	private final int size;
	private final int totalPages;

	public PagedBooksResponse(List<Book> content, long totalElements, int page, int size, int totalPages) {
		this.content = content == null ? Collections.emptyList() : content;
		this.totalElements = totalElements;
		this.page = page;
		this.size = size;
		this.totalPages = totalPages;
	}

	public List<Book> getContent() {
		return content;
	}

	public long getTotalElements() {
		return totalElements;
	}

	public int getPage() {
		return page;
	}

	public int getSize() {
		return size;
	}

	public int getTotalPages() {
		return totalPages;
	}
}
