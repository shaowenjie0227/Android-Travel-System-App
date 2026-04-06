package com.travel.service;

import com.travel.entity.Recommendation;
import com.travel.entity.Travel;
import com.travel.entity.User;
import com.travel.repository.RecommendationRepository;
import com.travel.repository.TravelRepository;
import com.travel.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RecommendationService {
    
    @Autowired
    private RecommendationRepository recommendationRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private TravelRepository travelRepository;
    
    // 推荐景点
    @Transactional
    public Recommendation recommendTravel(Long userId, Long travelId, String reason) {
        System.out.println("=== 开始推荐景点 ===");
        System.out.println("用户ID: " + userId + ", 景点ID: " + travelId + ", 推荐理由: " + reason);
        
        // 检查用户是否存在
        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("用户不存在");
        }
        
        // 检查景点是否存在
        if (!travelRepository.existsById(travelId)) {
            throw new RuntimeException("景点不存在");
        }
        
        // 检查是否已经推荐过
        Optional<Recommendation> existingRecommendation = recommendationRepository
                .findByUserIdAndTravelIdAndStatus(userId, travelId, Recommendation.RecommendationStatus.ACTIVE);
        
        if (existingRecommendation.isPresent()) {
            throw new RuntimeException("您已经推荐过这个景点了");
        }
        
        // 创建推荐记录
        Recommendation recommendation = new Recommendation(userId, travelId, reason);
        Recommendation savedRecommendation = recommendationRepository.save(recommendation);
        
        System.out.println("推荐创建成功: " + savedRecommendation.toString());
        return savedRecommendation;
    }
    
    // 取消推荐
    @Transactional
    public boolean cancelRecommendation(Long userId, Long travelId) {
        System.out.println("=== 取消推荐 ===");
        System.out.println("用户ID: " + userId + ", 景点ID: " + travelId);
        
        Optional<Recommendation> recommendation = recommendationRepository
                .findByUserIdAndTravelIdAndStatus(userId, travelId, Recommendation.RecommendationStatus.ACTIVE);
        
        if (recommendation.isPresent()) {
            Recommendation rec = recommendation.get();
            rec.setStatus(Recommendation.RecommendationStatus.CANCELLED);
            recommendationRepository.save(rec);
            
            System.out.println("推荐取消成功");
            return true;
        }
        
        System.out.println("未找到有效的推荐记录");
        return false;
    }
    
    // 检查用户是否已推荐某个景点
    public boolean hasUserRecommended(Long userId, Long travelId) {
        return recommendationRepository.existsByUserIdAndTravelIdAndStatus(
                userId, travelId, Recommendation.RecommendationStatus.ACTIVE);
    }
    
    // 获取景点的推荐列表（包含推荐人信息）
    public List<RecommendationDetail> getTravelRecommendations(Long travelId) {
        List<Recommendation> recommendations = recommendationRepository
                .findByTravelIdAndStatusOrderByCreatedAtDesc(travelId, Recommendation.RecommendationStatus.ACTIVE);
        
        return recommendations.stream()
                .map(recommendation -> {
                    Optional<User> user = userRepository.findById(recommendation.getUserId());
                    return new RecommendationDetail(recommendation, user.orElse(null));
                })
                .collect(Collectors.toList());
    }
    
    // 获取用户的推荐记录
    public List<RecommendationDetail> getUserRecommendations(Long userId) {
        List<Recommendation> recommendations = recommendationRepository
                .findByUserIdAndStatusOrderByCreatedAtDesc(userId, Recommendation.RecommendationStatus.ACTIVE);
        
        return recommendations.stream()
                .map(recommendation -> {
                    Optional<Travel> travel = travelRepository.findById(recommendation.getTravelId());
                    return new RecommendationDetail(recommendation, null, travel.orElse(null));
                })
                .collect(Collectors.toList());
    }
    
    // 获取景点推荐数量
    public long getTravelRecommendationCount(Long travelId) {
        return recommendationRepository.countByTravelIdAndStatus(travelId, Recommendation.RecommendationStatus.ACTIVE);
    }
    
    // 获取按推荐数量排序的景点ID列表
    public List<Long> getTravelIdsByRecommendationCount() {
        List<Object[]> results = recommendationRepository
                .findTravelIdsByRecommendationCountDesc(Recommendation.RecommendationStatus.ACTIVE);
        
        return results.stream()
                .map(result -> (Long) result[0])
                .collect(Collectors.toList());
    }
    
    // 获取所有推荐记录（管理后台用）
    public List<RecommendationDetail> getAllRecommendations() {
        List<Recommendation> recommendations = recommendationRepository.findAllByOrderByCreatedAtDesc();
        
        return recommendations.stream()
                .map(recommendation -> {
                    Optional<User> user = userRepository.findById(recommendation.getUserId());
                    Optional<Travel> travel = travelRepository.findById(recommendation.getTravelId());
                    return new RecommendationDetail(recommendation, user.orElse(null), travel.orElse(null));
                })
                .collect(Collectors.toList());
    }
    
    // 推荐详情DTO类
    public static class RecommendationDetail {
        private Recommendation recommendation;
        private User user;
        private Travel travel;
        
        public RecommendationDetail(Recommendation recommendation, User user) {
            this.recommendation = recommendation;
            this.user = user;
        }
        
        public RecommendationDetail(Recommendation recommendation, User user, Travel travel) {
            this.recommendation = recommendation;
            this.user = user;
            this.travel = travel;
        }
        
        // Getters and Setters
        public Recommendation getRecommendation() {
            return recommendation;
        }
        
        public void setRecommendation(Recommendation recommendation) {
            this.recommendation = recommendation;
        }
        
        public User getUser() {
            return user;
        }
        
        public void setUser(User user) {
            this.user = user;
        }
        
        public Travel getTravel() {
            return travel;
        }
        
        public void setTravel(Travel travel) {
            this.travel = travel;
        }
    }
}
