package com.travel.repository;

import com.travel.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    // 根据用户ID查找预约记录，按创建时间倒序
    List<Reservation> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    // 根据景点ID查找预约记录
    List<Reservation> findByTravelIdOrderByCreatedAtDesc(Long travelId);
    
    // 根据用户ID和景点ID查找预约记录
    List<Reservation> findByUserIdAndTravelIdOrderByCreatedAtDesc(Long userId, Long travelId);
    
    // 根据预约状态查找预约记录
    List<Reservation> findByStatusOrderByCreatedAtDesc(Reservation.ReservationStatus status);
    
    // 根据用户ID和状态查找预约记录
    List<Reservation> findByUserIdAndStatusOrderByCreatedAtDesc(Long userId, Reservation.ReservationStatus status);
    
    // 根据预约日期查找预约记录
    List<Reservation> findByReservationDateOrderByCreatedAtDesc(LocalDate reservationDate);
    
    // 根据景点ID和预约日期查找预约记录
    List<Reservation> findByTravelIdAndReservationDateOrderByCreatedAtDesc(Long travelId, LocalDate reservationDate);
    
    // 检查用户是否已经预约了某个景点的某个日期
    boolean existsByUserIdAndTravelIdAndReservationDateAndStatusNot(
        Long userId, Long travelId, LocalDate reservationDate, Reservation.ReservationStatus status);
    
    // 统计某个景点的预约数量
    long countByTravelId(Long travelId);
    
    // 统计某个景点某个日期的预约数量
    long countByTravelIdAndReservationDate(Long travelId, LocalDate reservationDate);
    
    // 统计用户的预约数量
    long countByUserId(Long userId);
    
    // 统计各状态的预约数量
    @Query("SELECT r.status, COUNT(r) FROM Reservation r GROUP BY r.status")
    List<Object[]> countReservationsByStatus();
    
    // 获取最近的预约记录
    @Query("SELECT r FROM Reservation r ORDER BY r.createdAt DESC")
    List<Reservation> findRecentReservations();
    
    // 根据访客姓名模糊查询
    List<Reservation> findByVisitorNameContainingIgnoreCaseOrderByCreatedAtDesc(String visitorName);
    
    // 根据访客电话查询
    List<Reservation> findByVisitorPhoneContainingOrderByCreatedAtDesc(String visitorPhone);
    
    // 查找即将到期的预约（预约日期在指定天数内）
    @Query("SELECT r FROM Reservation r WHERE r.reservationDate BETWEEN :startDate AND :endDate AND r.status = :status ORDER BY r.reservationDate ASC")
    List<Reservation> findUpcomingReservations(
        @Param("startDate") LocalDate startDate, 
        @Param("endDate") LocalDate endDate, 
        @Param("status") Reservation.ReservationStatus status);
}
