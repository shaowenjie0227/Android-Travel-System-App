package com.travel.service;

import com.travel.entity.Reservation;
import com.travel.entity.Travel;
import com.travel.repository.ReservationRepository;
import com.travel.repository.TravelRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ReservationService {
    
    @Autowired
    private ReservationRepository reservationRepository;
    
    @Autowired
    private TravelRepository travelRepository;
    
    // 创建预约
    @Transactional
    public Reservation createReservation(Reservation reservation) {
        System.out.println("ReservationService.createReservation - 开始创建预约");
        System.out.println("预约信息: " + reservation.toString());
        
        // 验证景点是否存在
        Optional<Travel> travel = travelRepository.findById(reservation.getTravelId());
        if (travel.isEmpty()) {
            throw new RuntimeException("景点不存在");
        }
        
        // 检查是否已经预约过同一景点的同一日期（排除已取消的预约）
        boolean alreadyReserved = reservationRepository.existsByUserIdAndTravelIdAndReservationDateAndStatusNot(
            reservation.getUserId(), 
            reservation.getTravelId(), 
            reservation.getReservationDate(), 
            Reservation.ReservationStatus.CANCELLED
        );
        
        if (alreadyReserved) {
            throw new RuntimeException("您已经预约过该景点的该日期");
        }
        
        // 检查预约日期是否为未来日期
        if (reservation.getReservationDate().isBefore(LocalDate.now())) {
            throw new RuntimeException("预约日期不能是过去的日期");
        }
        
        Reservation savedReservation = reservationRepository.save(reservation);
        System.out.println("预约创建成功，ID: " + savedReservation.getId());
        
        return savedReservation;
    }
    
    // 获取用户的所有预约
    public List<Reservation> getUserReservations(Long userId) {
        return reservationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
    
    // 获取用户指定状态的预约
    public List<Reservation> getUserReservationsByStatus(Long userId, Reservation.ReservationStatus status) {
        return reservationRepository.findByUserIdAndStatusOrderByCreatedAtDesc(userId, status);
    }
    
    // 根据ID获取预约
    public Optional<Reservation> getReservationById(Long id) {
        return reservationRepository.findById(id);
    }
    
    // 更新预约状态
    @Transactional
    public boolean updateReservationStatus(Long reservationId, Reservation.ReservationStatus status) {
        Optional<Reservation> optionalReservation = reservationRepository.findById(reservationId);
        if (optionalReservation.isPresent()) {
            Reservation reservation = optionalReservation.get();
            reservation.setStatus(status);
            reservationRepository.save(reservation);
            
            System.out.println("预约状态更新成功 - ID: " + reservationId + ", 新状态: " + status);
            return true;
        }
        return false;
    }
    
    // 取消预约
    @Transactional
    public boolean cancelReservation(Long reservationId, Long userId) {
        System.out.println("=== 开始取消预约 ===");
        System.out.println("预约ID: " + reservationId + ", 用户ID: " + userId);

        Optional<Reservation> optionalReservation = reservationRepository.findById(reservationId);
        if (optionalReservation.isPresent()) {
            Reservation reservation = optionalReservation.get();

            System.out.println("找到预约记录: " + reservation.toString());
            System.out.println("预约状态: " + reservation.getStatus());
            System.out.println("预约用户ID: " + reservation.getUserId());

            // 验证预约是否属于该用户
            if (!reservation.getUserId().equals(userId)) {
                System.out.println("用户ID不匹配，无权取消此预约");
                throw new RuntimeException("无权取消此预约");
            }

            // 检查预约状态是否可以取消
            System.out.println("检查预约状态是否可以取消...");
            System.out.println("当前状态: " + reservation.getStatus());
            System.out.println("CANCELLED状态: " + Reservation.ReservationStatus.CANCELLED);
            System.out.println("COMPLETED状态: " + Reservation.ReservationStatus.COMPLETED);

            // 只有已取消和已完成的预约不能取消，其他状态都可以取消
            if (reservation.getStatus() == Reservation.ReservationStatus.CANCELLED) {
                System.out.println("预约已经被取消，无法重复取消");
                throw new RuntimeException("预约已经被取消");
            } else if (reservation.getStatus() == Reservation.ReservationStatus.COMPLETED) {
                System.out.println("预约已完成，无法取消");
                throw new RuntimeException("预约已完成，无法取消");
            } else {
                System.out.println("状态检查通过，开始取消预约");
                reservation.setStatus(Reservation.ReservationStatus.CANCELLED);
                reservationRepository.save(reservation);

                System.out.println("预约取消成功 - ID: " + reservationId);
                return true;
            }
        } else {
            System.out.println("未找到预约记录 - ID: " + reservationId);
        }
        return false;
    }
    
    // 获取景点的预约记录
    public List<Reservation> getTravelReservations(Long travelId) {
        return reservationRepository.findByTravelIdOrderByCreatedAtDesc(travelId);
    }
    
    // 获取所有预约记录
    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }
    
    // 统计用户预约数量
    public long getUserReservationCount(Long userId) {
        return reservationRepository.countByUserId(userId);
    }
    
    // 统计景点预约数量
    public long getTravelReservationCount(Long travelId) {
        return reservationRepository.countByTravelId(travelId);
    }
    
    // 获取即将到来的预约
    public List<Reservation> getUpcomingReservations(int days) {
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(days);
        return reservationRepository.findUpcomingReservations(startDate, endDate, Reservation.ReservationStatus.CONFIRMED);
    }
    
    // 预约详情DTO类
    public static class ReservationDetail {
        private Reservation reservation;
        private Travel travel;
        
        public ReservationDetail(Reservation reservation, Travel travel) {
            this.reservation = reservation;
            this.travel = travel;
        }
        
        public Reservation getReservation() {
            return reservation;
        }
        
        public void setReservation(Reservation reservation) {
            this.reservation = reservation;
        }
        
        public Travel getTravel() {
            return travel;
        }
        
        public void setTravel(Travel travel) {
            this.travel = travel;
        }
    }
    
    // 获取用户预约详情（包含景点信息）
    public List<ReservationDetail> getUserReservationDetails(Long userId) {
        List<Reservation> reservations = getUserReservations(userId);
        return reservations.stream()
                .map(reservation -> {
                    Optional<Travel> travel = travelRepository.findById(reservation.getTravelId());
                    return new ReservationDetail(reservation, travel.orElse(null));
                })
                .toList();
    }
}
