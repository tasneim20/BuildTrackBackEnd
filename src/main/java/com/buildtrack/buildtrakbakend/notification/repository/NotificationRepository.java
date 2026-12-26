package com.buildtrack.buildtrakbakend.notification.repository;

import com.buildtrack.buildtrakbakend.notification.entity.Notification;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // Fetch joins keep the list to one query: both associations are LAZY and
    // every row is mapped into a DTO that reads them.
    @Query("select n from Notification n "
            + "left join fetch n.project "
            + "left join fetch n.invitation "
            + "where n.recipient.id = :recipientId "
            + "order by n.createdAt desc")
    List<Notification> findForRecipient(@Param("recipientId") Long recipientId);

    Optional<Notification> findByIdAndRecipientId(Long id, Long recipientId);

    long countByRecipientIdAndIsReadFalse(Long recipientId);

    void deleteByProjectId(Long projectId);

    @Modifying
    @Query("update Notification n set n.isRead = true "
            + "where n.recipient.id = :recipientId and n.isRead = false")
    int markAllAsRead(@Param("recipientId") Long recipientId);
}
