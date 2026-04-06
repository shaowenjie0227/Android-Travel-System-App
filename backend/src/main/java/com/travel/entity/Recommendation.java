package com.travel.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 推荐实体类
 */
@Entity
@Table(name = "recommendations")
public class Recommendation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "travel_id", nullable = false)
    private Long travelId;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // 推荐理由（可选）
    @Column(name = "reason", length = 500)
    private String reason;
    
    // 推荐状态
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private RecommendationStatus status = RecommendationStatus.ACTIVE;
    
    public enum RecommendationStatus {
        ACTIVE,    // 有效推荐
        CANCELLED  // 已取消推荐
    }
    
    // 构造函数
    public Recommendation() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public Recommendation(Long userId, Long travelId) {
        this();
        this.userId = userId;
        this.travelId = travelId;
    }
    
    public Recommendation(Long userId, Long travelId, String reason) {
        this(userId, travelId);
        this.reason = reason;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public Long getTravelId() {
        return travelId;
    }
    
    public void setTravelId(Long travelId) {
        this.travelId = travelId;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public String getReason() {
        return reason;
    }
    
    public void setReason(String reason) {
        this.reason = reason;
    }
    
    public RecommendationStatus getStatus() {
        return status;
    }
    
    public void setStatus(RecommendationStatus status) {
        this.status = status;
    }
    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    @Override
    public String toString() {
        return "Recommendation{" +
                "id=" + id +
                ", userId=" + userId +
                ", travelId=" + travelId +
                ", status=" + status +
                ", reason='" + reason + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
