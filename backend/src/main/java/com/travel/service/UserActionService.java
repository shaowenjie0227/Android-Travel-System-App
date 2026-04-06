package com.travel.service;

import com.travel.entity.Travel;
import com.travel.entity.UserAction;
import com.travel.repository.TravelRepository;
import com.travel.repository.UserActionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UserActionService {

    @Autowired
    private UserActionRepository userActionRepository;

    @Autowired
    private TravelRepository travelRepository;

    // 添加点赞
    @Transactional
    public boolean addLike(Long userId, Long travelId) {
        // 检查是否已经点赞
        if (userActionRepository.existsByUserIdAndTravelIdAndActionType(userId, travelId, "like")) {
            return false; // 已经点赞过了
        }

        UserAction userAction = new UserAction(userId, travelId, "like");
        userActionRepository.save(userAction);
        System.out.println("用户 " + userId + " 点赞了景点 " + travelId);
        return true;
    }

    // 取消点赞
    @Transactional
    public boolean removeLike(Long userId, Long travelId) {
        Optional<UserAction> userAction = userActionRepository.findByUserIdAndTravelIdAndActionType(userId, travelId, "like");
        if (userAction.isPresent()) {
            userActionRepository.delete(userAction.get());
            System.out.println("用户 " + userId + " 取消点赞景点 " + travelId);
            return true;
        }
        return false;
    }

    // 添加收藏
    @Transactional
    public boolean addFavorite(Long userId, Long travelId) {
        // 检查是否已经收藏
        if (userActionRepository.existsByUserIdAndTravelIdAndActionType(userId, travelId, "favorite")) {
            return false; // 已经收藏过了
        }

        UserAction userAction = new UserAction(userId, travelId, "favorite");
        userActionRepository.save(userAction);
        System.out.println("用户 " + userId + " 收藏了景点 " + travelId);
        return true;
    }

    // 取消收藏
    @Transactional
    public boolean removeFavorite(Long userId, Long travelId) {
        Optional<UserAction> userAction = userActionRepository.findByUserIdAndTravelIdAndActionType(userId, travelId, "favorite");
        if (userAction.isPresent()) {
            userActionRepository.delete(userAction.get());
            System.out.println("用户 " + userId + " 取消收藏景点 " + travelId);
            return true;
        }
        return false;
    }

    // 检查是否已点赞
    public boolean isLiked(Long userId, Long travelId) {
        return userActionRepository.existsByUserIdAndTravelIdAndActionType(userId, travelId, "like");
    }

    // 检查是否已收藏
    public boolean isFavorited(Long userId, Long travelId) {
        // 先查询数据库中的实际记录
        Optional<UserAction> userAction = userActionRepository.findByUserIdAndTravelIdAndActionType(userId, travelId, "favorite");
        boolean result = userAction.isPresent();

        System.out.println("UserActionService.isFavorited - 用户ID: " + userId + ", 景点ID: " + travelId);
        System.out.println("数据库查询结果: " + (userAction.isPresent() ? userAction.get().toString() : "未找到记录"));
        System.out.println("返回结果: " + result);

        return result;
    }

    // 获取用户收藏的景点
    public List<Travel> getUserFavorites(Long userId) {
        List<Long> travelIds = userActionRepository.findFavoriteTravelIdsByUserId(userId);
        return travelRepository.findAllById(travelIds);
    }

    // 获取用户点赞的景点
    public List<Travel> getUserLikes(Long userId) {
        List<Long> travelIds = userActionRepository.findLikedTravelIdsByUserId(userId);
        return travelRepository.findAllById(travelIds);
    }

    // 获取景点的点赞数
    public long getLikeCount(Long travelId) {
        return userActionRepository.countByTravelIdAndActionType(travelId, "like");
    }

    // 获取景点的收藏数
    public long getFavoriteCount(Long travelId) {
        return userActionRepository.countByTravelIdAndActionType(travelId, "favorite");
    }

    // 获取用户的操作状态
    public UserActionStatus getUserActionStatus(Long userId, Long travelId) {
        System.out.println("=== UserActionService.getUserActionStatus ===");
        System.out.println("用户ID: " + userId + ", 景点ID: " + travelId);

        boolean isLiked = isLiked(userId, travelId);
        boolean isFavorited = isFavorited(userId, travelId);
        long likeCount = getLikeCount(travelId);
        long favoriteCount = getFavoriteCount(travelId);

        System.out.println("查询结果 - 已点赞: " + isLiked + ", 已收藏: " + isFavorited +
                         ", 点赞数: " + likeCount + ", 收藏数: " + favoriteCount);
        System.out.println("===========================================");

        return new UserActionStatus(isLiked, isFavorited, likeCount, favoriteCount);
    }

    // 调试方法：获取用户的所有操作记录
    public void debugUserActions(Long userId) {
        System.out.println("=== 调试用户操作记录 ===");
        System.out.println("用户ID: " + userId);

        // 获取所有收藏记录
        List<UserAction> favorites = userActionRepository.findByUserIdAndActionTypeOrderByCreatedAtDesc(userId, "favorite");
        System.out.println("收藏记录数量: " + favorites.size());
        for (UserAction action : favorites) {
            System.out.println("收藏记录: " + action.toString());
        }

        // 获取所有点赞记录
        List<UserAction> likes = userActionRepository.findByUserIdAndActionType(userId, "like");
        System.out.println("点赞记录数量: " + likes.size());
        for (UserAction action : likes) {
            System.out.println("点赞记录: " + action.toString());
        }

        System.out.println("========================");
    }

    // 用户操作状态类
    public static class UserActionStatus {
        private boolean isLiked;
        private boolean isFavorited;
        private long likeCount;
        private long favoriteCount;

        public UserActionStatus(boolean isLiked, boolean isFavorited, long likeCount, long favoriteCount) {
            this.isLiked = isLiked;
            this.isFavorited = isFavorited;
            this.likeCount = likeCount;
            this.favoriteCount = favoriteCount;
        }

        // Getters
        public boolean isLiked() {
            return isLiked;
        }

        public boolean isFavorited() {
            return isFavorited;
        }

        public long getLikeCount() {
            return likeCount;
        }

        public long getFavoriteCount() {
            return favoriteCount;
        }
    }
}
