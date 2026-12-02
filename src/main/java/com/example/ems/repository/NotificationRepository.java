package com.example.ems.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.ems.entity.Notification;
import com.example.ems.entity.User;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    List<Notification> findByUserOrderByCreatedAtDesc(User user);

    List<Notification> findByUserAndIsReadFalseOrderByCreatedAtDesc(User user);
}