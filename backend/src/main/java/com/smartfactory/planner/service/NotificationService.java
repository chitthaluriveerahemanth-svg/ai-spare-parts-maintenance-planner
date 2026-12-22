package com.smartfactory.planner.service;

import com.smartfactory.planner.entity.Enums.NotificationSeverity;
import com.smartfactory.planner.entity.Enums.NotificationType;
import com.smartfactory.planner.entity.Enums.TargetRole;
import com.smartfactory.planner.entity.Notification;
import com.smartfactory.planner.exception.ResourceNotFoundException;
import com.smartfactory.planner.repository.NotificationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public Notification create(String title, String message, NotificationType type,
                               NotificationSeverity severity, TargetRole targetRole,
                               String entityType, Long entityId) {
        Notification n = new Notification();
        n.setTitle(title);
        n.setMessage(message);
        n.setType(type);
        n.setSeverity(severity);
        n.setTargetRole(targetRole);
        n.setRelatedEntityType(entityType);
        n.setRelatedEntityId(entityId);
        n.setIsRead(false);
        return notificationRepository.save(n);
    }

    public List<Notification> getForRole(String role) {
        List<TargetRole> roles = "ADMIN".equalsIgnoreCase(role)
                ? List.of(TargetRole.ALL, TargetRole.ADMIN)
                : List.of(TargetRole.ALL, TargetRole.MAINTENANCE_STAFF);
        return notificationRepository.findByTargetRoleInOrderByCreatedAtDesc(roles);
    }

    public long getUnreadCount(String role) {
        List<TargetRole> roles = "ADMIN".equalsIgnoreCase(role)
                ? List.of(TargetRole.ALL, TargetRole.ADMIN)
                : List.of(TargetRole.ALL, TargetRole.MAINTENANCE_STAFF);
        return notificationRepository.countByTargetRoleInAndIsReadFalse(roles);
    }

    public Notification markAsRead(Long id) {
        Notification n = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found: " + id));
        n.setIsRead(true);
        return notificationRepository.save(n);
    }

    public void markAllAsRead(String role) {
        List<Notification> list = getForRole(role);
        list.forEach(n -> n.setIsRead(true));
        notificationRepository.saveAll(list);
    }
}
