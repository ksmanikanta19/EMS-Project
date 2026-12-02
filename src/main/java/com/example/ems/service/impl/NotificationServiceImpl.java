package com.example.ems.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ems.entity.Notification;
import com.example.ems.entity.User;
import com.example.ems.repository.NotificationRepository;
import com.example.ems.repository.UserRepository;
import com.example.ems.service.NotificationService;

import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional(readOnly = true)
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationServiceImpl(
            NotificationRepository notificationRepository,
            UserRepository userRepository) {

        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    // GET LOGGED-IN USER
    private User getLoggedInUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || "anonymousUser".equals(authentication.getName())) {

            throw new AccessDeniedException("User is not authenticated");
        }

        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + username));
    }

    // GET ALL MY NOTIFICATIONS
    @Override
    public List<Notification> getMyNotifications() {
        User user = getLoggedInUser();
        return notificationRepository.findByUserOrderByCreatedAtDesc(user);
    }

    // GET MY UNREAD NOTIFICATIONS
    @Override
    public List<Notification> getMyUnreadNotifications() {
        User user = getLoggedInUser();
        return notificationRepository.findByUserAndIsReadFalseOrderByCreatedAtDesc(user);
    }

    // MARK NOTIFICATION AS READ
    @Override
    @Transactional
    public Notification markAsRead(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Notification ID is required");
        }

        User user = getLoggedInUser();

        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Notification not found with ID: " + id));

        if (notification.getUser() == null || !notification.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("You cannot modify this notification");
        }

        notification.setRead(true);
        return notificationRepository.save(notification);
    }

    // DELETE NOTIFICATION
    @Override
    @Transactional
    public void deleteNotification(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Notification ID is required");
        }

        User user = getLoggedInUser();

        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Notification not found with ID: " + id));

        if (notification.getUser() == null || !notification.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("You cannot delete this notification");
        }

        notificationRepository.delete(notification);
    }

    // CREATE NOTIFICATION
    @Override
    @Transactional
    public void createNotification(User user, String message) {
        if (user == null) {
            throw new IllegalArgumentException("Notification user is required");
        }

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Notification message is required");
        }

        Notification notification = new Notification();
        notification.setMessage(message);
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setUser(user);

        notificationRepository.save(notification);
    }
}
