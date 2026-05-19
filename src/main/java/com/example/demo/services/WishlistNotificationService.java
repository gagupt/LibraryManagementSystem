package com.example.demo.services;

import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Runs wishlist notifications off the HTTP thread. Kept in a separate bean so
 * @Async proxying works — Spring cannot proxy self-invocations.
 */
@Service
public class WishlistNotificationService {

	private static final Logger log = LoggerFactory.getLogger(WishlistNotificationService.class);

	@Async
	public void notifyBookAvailable(String bookTitle, Set<Integer> userIds) {
		for (Integer userId : userIds) {
			log.info("Notification prepared for user_id: {}: Book [{}] is now available.", userId, bookTitle);
		}
	}
}
