package com.travel.controller;

import com.travel.entity.Recommendation;
import com.travel.service.RecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/recommendations")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class RecommendationController {
    
    @Autowired
    private RecommendationService recommendationService;
    
    // 推荐景点
    @PostMapping
    public ResponseEntity<?> recommendTravel(@RequestBody RecommendationRequest request) {
        try {
            System.out.println("=== 推荐景点请求 ===");
            System.out.println("请求数据: " + request.toString());
            
            Recommendation recommendation = recommendationService.recommendTravel(
                    request.getUserId(), 
                    request.getTravelId(), 
                    request.getReason()
            );
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new RecommendationResponse(true, "推荐成功", recommendation));
                    
        } catch (RuntimeException e) {
            System.err.println("推荐失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new RecommendationResponse(false, e.getMessage(), null));
        } catch (Exception e) {
            System.err.println("推荐失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new RecommendationResponse(false, "推荐失败", null));
        }
    }
    
    // 取消推荐
    @DeleteMapping
    public ResponseEntity<?> cancelRecommendation(@RequestParam Long userId, @RequestParam Long travelId) {
        try {
            System.out.println("取消推荐 - 用户ID: " + userId + ", 景点ID: " + travelId);
            
            boolean success = recommendationService.cancelRecommendation(userId, travelId);
            if (success) {
                return ResponseEntity.ok(new RecommendationResponse(true, "取消推荐成功", null));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new RecommendationResponse(false, "未找到推荐记录", null));
            }
        } catch (Exception e) {
            System.err.println("取消推荐失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new RecommendationResponse(false, "取消推荐失败", null));
        }
    }
    
    // 检查用户是否已推荐某个景点
    @GetMapping("/check")
    public ResponseEntity<Boolean> checkRecommendation(@RequestParam Long userId, @RequestParam Long travelId) {
        try {
            boolean hasRecommended = recommendationService.hasUserRecommended(userId, travelId);
            return ResponseEntity.ok(hasRecommended);
        } catch (Exception e) {
            System.err.println("检查推荐状态失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
        }
    }
    
    // 获取景点的推荐列表
    @GetMapping("/travel/{travelId}")
    public ResponseEntity<List<RecommendationService.RecommendationDetail>> getTravelRecommendations(@PathVariable Long travelId) {
        try {
            List<RecommendationService.RecommendationDetail> recommendations = 
                    recommendationService.getTravelRecommendations(travelId);
            return ResponseEntity.ok(recommendations);
        } catch (Exception e) {
            System.err.println("获取景点推荐列表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // 获取用户的推荐记录
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<RecommendationService.RecommendationDetail>> getUserRecommendations(@PathVariable Long userId) {
        try {
            List<RecommendationService.RecommendationDetail> recommendations = 
                    recommendationService.getUserRecommendations(userId);
            return ResponseEntity.ok(recommendations);
        } catch (Exception e) {
            System.err.println("获取用户推荐记录失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // 获取景点推荐数量
    @GetMapping("/travel/{travelId}/count")
    public ResponseEntity<Long> getTravelRecommendationCount(@PathVariable Long travelId) {
        try {
            long count = recommendationService.getTravelRecommendationCount(travelId);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            System.err.println("获取景点推荐数量失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(0L);
        }
    }
    
    // 获取按推荐数量排序的景点ID列表
    @GetMapping("/travels/sorted")
    public ResponseEntity<List<Long>> getTravelIdsByRecommendationCount() {
        try {
            List<Long> travelIds = recommendationService.getTravelIdsByRecommendationCount();
            return ResponseEntity.ok(travelIds);
        } catch (Exception e) {
            System.err.println("获取推荐排序失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // 获取所有推荐记录（管理后台用）
    @GetMapping("/all")
    public ResponseEntity<List<RecommendationService.RecommendationDetail>> getAllRecommendations() {
        try {
            List<RecommendationService.RecommendationDetail> recommendations = 
                    recommendationService.getAllRecommendations();
            return ResponseEntity.ok(recommendations);
        } catch (Exception e) {
            System.err.println("获取所有推荐记录失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // 推荐请求类
    public static class RecommendationRequest {
        private Long userId;
        private Long travelId;
        private String reason;
        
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
        
        public String getReason() {
            return reason;
        }
        
        public void setReason(String reason) {
            this.reason = reason;
        }
        
        @Override
        public String toString() {
            return "RecommendationRequest{" +
                    "userId=" + userId +
                    ", travelId=" + travelId +
                    ", reason='" + reason + '\'' +
                    '}';
        }
    }
    
    // 推荐响应类
    public static class RecommendationResponse {
        private boolean success;
        private String message;
        private Recommendation data;
        
        public RecommendationResponse(boolean success, String message, Recommendation data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }
        
        // Getters and Setters
        public boolean isSuccess() {
            return success;
        }
        
        public String getMessage() {
            return message;
        }
        
        public Recommendation getData() {
            return data;
        }
    }
}
