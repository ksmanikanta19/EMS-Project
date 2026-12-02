package com.example.ems.service;

import java.util.List;

import com.example.ems.entity.Notification;
import com.example.ems.entity.User;

public interface NotificationService {

    List<Notification> getMyNotifications();

    List<Notification> getMyUnreadNotifications();

    Notification markAsRead(Long id);

    void deleteNotification(Long id);
    
    void createNotification(User user, String message);
}