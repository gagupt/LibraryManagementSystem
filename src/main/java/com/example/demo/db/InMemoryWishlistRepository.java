package com.example.demo.db;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

@Repository
public class InMemoryWishlistRepository implements WishlistRepository {

	private final Map<Long, Set<Integer>> bookIdToUserIds = new ConcurrentHashMap<>();

	@Override
	public void addUserForBook(long bookId, int userId) {
		bookIdToUserIds.computeIfAbsent(bookId, k -> ConcurrentHashMap.newKeySet()).add(userId);
	}

	@Override
	public Set<Integer> findUserIdsByBookId(long bookId) {
		Set<Integer> ids = bookIdToUserIds.get(bookId);
		if (ids == null || ids.isEmpty()) {
			return Collections.emptySet();
		}
		return new HashSet<>(ids);
	}
}
