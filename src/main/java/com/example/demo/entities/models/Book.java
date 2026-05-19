package com.example.demo.entities.models;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class Book {

	private Long id;
	private String title;
	private String author;
	private String isbn;
	private int publishedYear;
	private AvailabilityStatus availabilityStatus;
	private Instant createdAt;
	private Instant updatedAt;
	private Instant deletedAt;

	@JsonIgnore
	private boolean deleted;

	public static Book copyOf(Book b) {
		if (b == null) return null;
		Book c = new Book();
		c.id = b.id;
		c.title = b.title;
		c.author = b.author;
		c.isbn = b.isbn;
		c.publishedYear = b.publishedYear;
		c.availabilityStatus = b.availabilityStatus;
		c.createdAt = b.createdAt;
		c.updatedAt = b.updatedAt;
		c.deleted = b.deleted;
		c.deletedAt = b.deletedAt;
		return c;
	}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }

	public String getTitle() { return title; }
	public void setTitle(String title) { this.title = title; }

	public String getAuthor() { return author; }
	public void setAuthor(String author) { this.author = author; }

	public String getIsbn() { return isbn; }
	public void setIsbn(String isbn) { this.isbn = isbn; }

	public int getPublishedYear() { return publishedYear; }
	public void setPublishedYear(int publishedYear) { this.publishedYear = publishedYear; }

	public AvailabilityStatus getAvailabilityStatus() { return availabilityStatus; }
	public void setAvailabilityStatus(AvailabilityStatus s) { this.availabilityStatus = s; }

	public Instant getCreatedAt() { return createdAt; }
	public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

	public Instant getUpdatedAt() { return updatedAt; }
	public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

	public Instant getDeletedAt() { return deletedAt; }
	public void setDeletedAt(Instant deletedAt) { this.deletedAt = deletedAt; }

	public boolean isDeleted() { return deleted; }
	public void setDeleted(boolean deleted) { this.deleted = deleted; }
}
