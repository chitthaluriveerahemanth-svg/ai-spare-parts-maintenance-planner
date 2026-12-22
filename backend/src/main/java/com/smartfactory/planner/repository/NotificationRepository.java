package com.smartfactory.planner.repository;

import com.smartfactory.planner.entity.Notification;
import com.smartfactory.planner.entity.Enums.TargetRole;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByTargetRoleInOrderByCreatedAtDesc(List<TargetRole> roles);
    long countByTargetRoleInAndIsReadFalse(List<TargetRole> roles);
}
