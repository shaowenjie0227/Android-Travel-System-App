package com.travel.controller;

import com.travel.entity.Reservation;
import com.travel.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/reservations")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class ReservationController {
    
    @Autowired
    private ReservationService reservationService;

    // 测试接口
    @GetMapping("/test")
    public ResponseEntity<String> test() {
        System.out.println("=== 预约API测试接口 ===");
        return ResponseEntity.ok("预约API正常工作");
    }

    // 创建预约
    @PostMapping
    public ResponseEntity<?> createReservation(@RequestBody ReservationRequest request) {
        try {
            System.out.println("=== 创建预约请求 ===");
            System.out.println("请求数据: " + request.toString());
            
            Reservation reservation = new Reservation();
            reservation.setUserId(request.getUserId());
            reservation.setTravelId(request.getTravelId());

            // 将String日期转换为LocalDate
            LocalDate reservationDate = LocalDate.parse(request.getReservationDate());
            reservation.setReservationDate(reservationDate);

            reservation.setVisitorCount(request.getVisitorCount());
            reservation.setVisitorName(request.getVisitorName());
            reservation.setVisitorPhone(request.getVisitorPhone());
            reservation.setVisitorIdCard(request.getVisitorIdCard());
            reservation.setSpecialRequirements(request.getSpecialRequirements());
            
            Reservation createdReservation = reservationService.createReservation(reservation);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ReservationResponse(true, "预约成功", createdReservation));
                    
        } catch (java.time.format.DateTimeParseException e) {
            System.err.println("日期格式错误: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ReservationResponse(false, "日期格式错误，请使用yyyy-MM-dd格式", null));
        } catch (RuntimeException e) {
            System.err.println("创建预约失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ReservationResponse(false, e.getMessage(), null));
        } catch (Exception e) {
            System.err.println("创建预约失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ReservationResponse(false, "创建预约失败", null));
        }
    }
    
    // 获取用户的预约列表
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ReservationService.ReservationDetail>> getUserReservations(@PathVariable Long userId) {
        try {
            System.out.println("获取用户预约列表 - 用户ID: " + userId);
            List<ReservationService.ReservationDetail> reservations = reservationService.getUserReservationDetails(userId);
            return ResponseEntity.ok(reservations);
        } catch (Exception e) {
            System.err.println("获取用户预约列表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // 根据ID获取预约详情
    @GetMapping("/{id}")
    public ResponseEntity<Reservation> getReservationById(@PathVariable Long id) {
        try {
            Optional<Reservation> reservation = reservationService.getReservationById(id);
            return reservation.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            System.err.println("获取预约详情失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // 取消预约
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<?> cancelReservation(@PathVariable Long id, @RequestParam Long userId) {
        try {
            System.out.println("取消预约 - 预约ID: " + id + ", 用户ID: " + userId);
            boolean success = reservationService.cancelReservation(id, userId);
            if (success) {
                return ResponseEntity.ok(new ReservationResponse(true, "预约取消成功", null));
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (RuntimeException e) {
            System.err.println("取消预约失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ReservationResponse(false, e.getMessage(), null));
        } catch (Exception e) {
            System.err.println("取消预约失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ReservationResponse(false, "取消预约失败", null));
        }
    }
    
    // 更新预约状态（管理员功能）
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateReservationStatus(@PathVariable Long id, @RequestBody StatusUpdateRequest request) {
        try {
            System.out.println("更新预约状态 - 预约ID: " + id + ", 新状态: " + request.getStatus());
            boolean success = reservationService.updateReservationStatus(id, request.getStatus());
            if (success) {
                return ResponseEntity.ok(new ReservationResponse(true, "状态更新成功", null));
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            System.err.println("更新预约状态失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ReservationResponse(false, "状态更新失败", null));
        }
    }
    
    // 获取景点的预约列表（管理员功能）
    @GetMapping("/travel/{travelId}")
    public ResponseEntity<List<Reservation>> getTravelReservations(@PathVariable Long travelId) {
        try {
            List<Reservation> reservations = reservationService.getTravelReservations(travelId);
            return ResponseEntity.ok(reservations);
        } catch (Exception e) {
            System.err.println("获取景点预约列表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // 预约请求类
    public static class ReservationRequest {
        private Long userId;
        private Long travelId;
        private String reservationDate; // 改为String类型接收
        private Integer visitorCount;
        private String visitorName;
        private String visitorPhone;
        private String visitorIdCard;
        private String specialRequirements;
        
        // Getters and Setters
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
        
        public String getReservationDate() {
            return reservationDate;
        }

        public void setReservationDate(String reservationDate) {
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
        
        @Override
        public String toString() {
            return "ReservationRequest{" +
                    "userId=" + userId +
                    ", travelId=" + travelId +
                    ", reservationDate=" + reservationDate +
                    ", visitorCount=" + visitorCount +
                    ", visitorName='" + visitorName + '\'' +
                    ", visitorPhone='" + visitorPhone + '\'' +
                    '}';
        }
    }
    
    // 预约响应类
    public static class ReservationResponse {
        private boolean success;
        private String message;
        private Reservation data;
        
        public ReservationResponse(boolean success, String message, Reservation data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }
        
        public boolean isSuccess() {
            return success;
        }
        
        public String getMessage() {
            return message;
        }
        
        public Reservation getData() {
            return data;
        }
    }
    
    // 状态更新请求类
    public static class StatusUpdateRequest {
        private Reservation.ReservationStatus status;
        
        public Reservation.ReservationStatus getStatus() {
            return status;
        }
        
        public void setStatus(Reservation.ReservationStatus status) {
            this.status = status;
        }
    }
}
