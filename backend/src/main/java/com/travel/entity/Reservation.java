package com.travel.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
public class Reservation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "travel_id", nullable = false)
    private Long travelId;
    
    @Column(name = "reservation_date", nullable = false)
    private LocalDate reservationDate;
    
    @Column(name = "visitor_count", nullable = false)
    private Integer visitorCount;
    
    @Column(name = "visitor_name", nullable = false, length = 100)
    private String visitorName;
    
    @Column(name = "visitor_phone", nullable = false, length = 20)
    private String visitorPhone;
    
    @Column(name = "visitor_id_card", length = 20)
    private String visitorIdCard;
    
    @Column(name = "special_requirements", length = 500)
    private String specialRequirements;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ReservationStatus status = ReservationStatus.PENDING;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // 预约状态枚举
    public enum ReservationStatus {
        PENDING("待确认"),
        CONFIRMED("已确认"),
        CANCELLED("已取消"),
        COMPLETED("已完成");
        
        private final String description;
        
        ReservationStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 构造函数
    public Reservation() {
        this.createdAt = LocalDateTime.now();
    }
    
    public Reservation(Long userId, Long travelId, LocalDate reservationDate, 
                      Integer visitorCount, String visitorName, String visitorPhone) {
        this();
        this.userId = userId;
        this.travelId = travelId;
        this.reservationDate = reservationDate;
        this.visitorCount = visitorCount;
        this.visitorName = visitorName;
        this.visitorPhone = visitorPhone;
    }
    
    // 更新时间戳
    @PreUpdate
    public void updateTimestamp() {
        this.updatedAt = LocalDateTime.now();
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
    
    public LocalDate getReservationDate() {
        return reservationDate;
    }
    
    public void setReservationDate(LocalDate reservationDate) {
        this.reservationDate = reservationDate;
    }
    
    public Integer getVisitorCount() {
        return visitorCount;
    }
    
    public void setVisitorCount(Integer visitorCount) {
        this.visitorCount = visitorCount;
    }
    
    public String getVisitorName() {
        return visitorName;
    }
    
    public void setVisitorName(String visitorName) {
        this.visitorName = visitorName;
    }
    
    public String getVisitorPhone() {
        return visitorPhone;
    }
    
    public void setVisitorPhone(String visitorPhone) {
        this.visitorPhone = visitorPhone;
    }
    
    public String getVisitorIdCard() {
        return visitorIdCard;
    }
    
    public void setVisitorIdCard(String visitorIdCard) {
        this.visitorIdCard = visitorIdCard;
    }
    
    public String getSpecialRequirements() {
        return specialRequirements;
    }
    
    public void setSpecialRequirements(String specialRequirements) {
        this.specialRequirements = specialRequirements;
    }
    
    public ReservationStatus getStatus() {
        return status;
    }
    
    public void setStatus(ReservationStatus status) {
        this.status = status;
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
    
    @Override
    public String toString() {
        return "Reservation{" +
                "id=" + id +
                ", userId=" + userId +
                ", travelId=" + travelId +
                ", reservationDate=" + reservationDate +
                ", visitorCount=" + visitorCount +
                ", visitorName='" + visitorName + '\'' +
                ", visitorPhone='" + visitorPhone + '\'' +
                ", status=" + status +
                ", createdAt=" + createdAt +
                '}';
    }
}
