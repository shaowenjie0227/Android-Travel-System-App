package com.travel.repository;

import com.travel.entity.Recommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {
    
    // 根据用户ID和景点ID查找推荐记录
    Optional<Recommendation> findByUserIdAndTravelIdAndStatus(Long userId, Long travelId, Recommendation.RecommendationStatus status);
    
    // 根据景点ID获取所有有效推荐
    List<Recommendation> findByTravelIdAndStatusOrderByCreatedAtDesc(Long travelId, Recommendation.RecommendationStatus status);
    
    // 根据用户ID获取所有推荐记录
    List<Recommendation> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    // 根据用户ID获取有效推荐记录
    List<Recommendation> findByUserIdAndStatusOrderByCreatedAtDesc(Long userId, Recommendation.RecommendationStatus status);
    
    // 统计景点的推荐数量
    long countByTravelIdAndStatus(Long travelId, Recommendation.RecommendationStatus status);
    
    // 统计用户的推荐数量
    long countByUserIdAndStatus(Long userId, Recommendation.RecommendationStatus status);
    
    // 获取推荐数量最多的景点（用于首页排序）
    @Query("SELECT r.travelId, COUNT(r) as recommendCount " +
           "FROM Recommendation r " +
           "WHERE r.status = :status " +
           "GROUP BY r.travelId " +
           "ORDER BY recommendCount DESC")
    List<Object[]> findTravelIdsByRecommendationCountDesc(@Param("status") Recommendation.RecommendationStatus status);
    
    // 获取最近的推荐记录
    @Query("SELECT r FROM Recommendation r " +
           "WHERE r.status = :status " +
           "ORDER BY r.createdAt DESC")
    List<Recommendation> findRecentRecommendations(@Param("status") Recommendation.RecommendationStatus status);
    
    // 检查用户是否已推荐某个景点
    boolean existsByUserIdAndTravelIdAndStatus(Long userId, Long travelId, Recommendation.RecommendationStatus status);
    
    // 获取所有推荐记录（用于管理后台）
    List<Recommendation> findAllByOrderByCreatedAtDesc();
    
    // 根据状态获取推荐记录
    List<Recommendation> findByStatusOrderByCreatedAtDesc(Recommendation.RecommendationStatus status);
}
