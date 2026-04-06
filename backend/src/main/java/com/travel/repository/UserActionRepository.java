package com.travel.repository;

import com.travel.entity.UserAction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserActionRepository extends JpaRepository<UserAction, Long> {

    // 查找用户对特定景点的特定操作
    Optional<UserAction> findByUserIdAndTravelIdAndActionType(Long userId, Long travelId, String actionType);

    // 检查用户是否对景点执行了特定操作
    boolean existsByUserIdAndTravelIdAndActionType(Long userId, Long travelId, String actionType);

    // 获取用户的所有收藏
    List<UserAction> findByUserIdAndActionTypeOrderByCreatedAtDesc(Long userId, String actionType);

    // 获取用户的所有点赞
    List<UserAction> findByUserIdAndActionType(Long userId, String actionType);

    // 获取景点的所有点赞
    List<UserAction> findByTravelIdAndActionType(Long travelId, String actionType);

    // 统计景点的点赞数
    long countByTravelIdAndActionType(Long travelId, String actionType);

    // 统计景点的收藏数
    @Query("SELECT COUNT(ua) FROM UserAction ua WHERE ua.travelId = :travelId AND ua.actionType = :actionType")
    long countActionsByTravelIdAndType(@Param("travelId") Long travelId, @Param("actionType") String actionType);

    // 获取用户收藏的景点ID列表
    @Query("SELECT ua.travelId FROM UserAction ua WHERE ua.userId = :userId AND ua.actionType = 'favorite' ORDER BY ua.createdAt DESC")
    List<Long> findFavoriteTravelIdsByUserId(@Param("userId") Long userId);

    // 获取用户点赞的景点ID列表
    @Query("SELECT ua.travelId FROM UserAction ua WHERE ua.userId = :userId AND ua.actionType = 'like' ORDER BY ua.createdAt DESC")
    List<Long> findLikedTravelIdsByUserId(@Param("userId") Long userId);

    // 删除用户对景点的特定操作
    void deleteByUserIdAndTravelIdAndActionType(Long userId, Long travelId, String actionType);

    // 获取最受欢迎的景点（按点赞数排序）
    @Query("SELECT ua.travelId, COUNT(ua) as likeCount FROM UserAction ua WHERE ua.actionType = 'like' GROUP BY ua.travelId ORDER BY likeCount DESC")
    List<Object[]> findMostLikedTravels();

    // 获取最受收藏的景点（按收藏数排序）
    @Query("SELECT ua.travelId, COUNT(ua) as favoriteCount FROM UserAction ua WHERE ua.actionType = 'favorite' GROUP BY ua.travelId ORDER BY favoriteCount DESC")
    List<Object[]> findMostFavoritedTravels();
}
