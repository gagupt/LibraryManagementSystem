package com.example.demo.api;

/** Wishlist registration: {@code userId} is an opaque positive integer (no user domain model or API). */
public class WishlistRequest {

	private int userId;

	public int getUserId() {
		return userId;
	}

	public void setUserId(int userId) {
		this.userId = userId;
	}
}
