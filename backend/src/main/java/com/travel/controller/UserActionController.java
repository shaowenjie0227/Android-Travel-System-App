package com.travel.controller;

import com.travel.entity.Travel;
import com.travel.service.UserActionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user-actions")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class UserActionController {

    @Autowired
    private UserActionService userActionService;

    // 添加点赞
    @PostMapping("/like")
    public ResponseEntity<?> addLike(@RequestBody ActionRequest request) {
        try {
            boolean success = userActionService.addLike(request.getUserId(), request.getTravelId());
            if (success) {
                return ResponseEntity.ok(new ActionResponse(true, "点赞成功"));
            } else {
                return ResponseEntity.ok(new ActionResponse(false, "已经点赞过了"));
            }
        } catch (Exception e) {
            System.err.println("点赞失败: " + e.getMessage());
            return ResponseEntity.status(500).body(new ActionResponse(false, "点赞失败"));
        }
    }

    // 取消点赞
    @DeleteMapping("/like")
    public ResponseEntity<?> removeLike(@RequestParam Long userId, @RequestParam Long travelId) {
        try {
            System.out.println("UserActionController.removeLike - 用户ID: " + userId + ", 景点ID: " + travelId);
            boolean success = userActionService.removeLike(userId, travelId);
            if (success) {
                return ResponseEntity.ok(new ActionResponse(true, "取消点赞成功"));
            } else {
                return ResponseEntity.ok(new ActionResponse(false, "未找到点赞记录"));
            }
        } catch (Exception e) {
            System.err.println("取消点赞失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(new ActionResponse(false, "取消点赞失败"));
        }
    }

    // 添加收藏
    @PostMapping("/favorite")
    public ResponseEntity<?> addFavorite(@RequestBody ActionRequest request) {
        try {
            boolean success = userActionService.addFavorite(request.getUserId(), request.getTravelId());
            if (success) {
                return ResponseEntity.ok(new ActionResponse(true, "收藏成功"));
            } else {
                return ResponseEntity.ok(new ActionResponse(false, "已经收藏过了"));
            }
        } catch (Exception e) {
            System.err.println("收藏失败: " + e.getMessage());
            return ResponseEntity.status(500).body(new ActionResponse(false, "收藏失败"));
        }
    }

    // 取消收藏
    @DeleteMapping("/favorite")
    public ResponseEntity<?> removeFavorite(@RequestParam Long userId, @RequestParam Long travelId) {
        try {
            System.out.println("UserActionController.removeFavorite - 用户ID: " + userId + ", 景点ID: " + travelId);
            boolean success = userActionService.removeFavorite(userId, travelId);
            if (success) {
                return ResponseEntity.ok(new ActionResponse(true, "取消收藏成功"));
            } else {
                return ResponseEntity.ok(new ActionResponse(false, "未找到收藏记录"));
            }
        } catch (Exception e) {
            System.err.println("取消收藏失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(new ActionResponse(false, "取消收藏失败"));
        }
    }

    // 获取用户操作状态
    @GetMapping("/status")
    public ResponseEntity<?> getUserActionStatus(@RequestParam Long userId, @RequestParam Long travelId) {
        try {
            System.out.println("=== UserActionController.getUserActionStatus ===");
            System.out.println("接收到请求 - 用户ID: " + userId + ", 景点ID: " + travelId);

            UserActionService.UserActionStatus status = userActionService.getUserActionStatus(userId, travelId);

            System.out.println("返回状态 - 已点赞: " + status.isLiked() + ", 已收藏: " + status.isFavorited() +
                             ", 点赞数: " + status.getLikeCount() + ", 收藏数: " + status.getFavoriteCount());
            System.out.println("===============================================");

            return ResponseEntity.ok(status);
        } catch (Exception e) {
            System.err.println("获取用户操作状态失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(new ActionResponse(false, "获取状态失败"));
        }
    }

    // 获取用户收藏的景点
    @GetMapping("/favorites/{userId}")
    public ResponseEntity<List<Travel>> getUserFavorites(@PathVariable Long userId) {
        try {
            List<Travel> favorites = userActionService.getUserFavorites(userId);
            return ResponseEntity.ok(favorites);
        } catch (Exception e) {
            System.err.println("获取用户收藏失败: " + e.getMessage());
            return ResponseEntity.status(500).build();
        }
    }

    // 获取用户点赞的景点
    @GetMapping("/likes/{userId}")
    public ResponseEntity<List<Travel>> getUserLikes(@PathVariable Long userId) {
        try {
            List<Travel> likes = userActionService.getUserLikes(userId);
            return ResponseEntity.ok(likes);
        } catch (Exception e) {
            System.err.println("获取用户点赞失败: " + e.getMessage());
            return ResponseEntity.status(500).build();
        }
    }

    // 调试接口：获取用户的所有操作记录
    @GetMapping("/debug/user/{userId}")
    public ResponseEntity<?> getUserAllActions(@PathVariable Long userId) {
        try {
            System.out.println("=== 调试：获取用户所有操作记录 ===");
            System.out.println("用户ID: " + userId);

            userActionService.debugUserActions(userId);

            return ResponseEntity.ok("调试信息已输出到控制台，请查看后端日志");
        } catch (Exception e) {
            System.err.println("获取用户操作记录失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }

    // 请求类
    public static class ActionRequest {
        private Long userId;
        private Long travelId;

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
    }

    // 响应类
    public static class ActionResponse {
        private boolean success;
        private String message;

        public ActionResponse(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }
    }
}
