package com.example.demo.db;

import java.util.Set;

public interface WishlistRepository {

	void addUserForBook(long bookId, int userId);

	Set<Integer> findUserIdsByBookId(long bookId);
}
