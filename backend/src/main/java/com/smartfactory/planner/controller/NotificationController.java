package com.smartfactory.planner.controller;

import com.smartfactory.planner.entity.Notification;
import com.smartfactory.planner.entity.User;
import com.smartfactory.planner.repository.UserRepository;
import com.smartfactory.planner.service.NotificationService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserRepository userRepository;

    public NotificationController(NotificationService notificationService, UserRepository userRepository) {
        this.notificationService = notificationService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<Notification> list(Authentication auth) {
        String role = getRole(auth);
        return notificationService.getForRole(role);
    }

    @GetMapping("/unread-count")
    public Map<String, Long> unreadCount(Authentication auth) {
        String role = getRole(auth);
        return Map.of("unreadCount", notificationService.getUnreadCount(role));
    }

    @PatchMapping("/{id}/read")
    public Notification markRead(@PathVariable Long id) {
        return notificationService.markAsRead(id);
    }

    @PatchMapping("/read-all")
    public Map<String, String> markAllRead(Authentication auth) {
        notificationService.markAllAsRead(getRole(auth));
        return Map.of("status", "ok");
    }

    private String getRole(Authentication auth) {
        User user = userRepository.findByUsername(auth.getName()).orElse(null);
        return user != null ? user.getRole().name() : "MAINTENANCE_STAFF";
    }
}
