package com.xhx.travel.api;

import com.google.gson.annotations.SerializedName;
import com.xhx.travel.bean.BaseResp;
import com.xhx.travel.bean.TravelItem;
import com.xhx.travel.bean.User;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {
    
    // 用户登录
    @POST("api/auth/login")
    Call<BaseResp<User>> login(@Body LoginRequest loginRequest);
    
    // 用户注册
    @POST("api/users")
    Call<User> register(@Body RegisterRequest registerRequest);

    // 获取所有景点
    @GET("api/travels")
    Call<List<TravelItem>> getAllTravels();

    // 根据ID获取景点详情
    @GET("api/travels/{id}")
    Call<TravelItem> getTravelById(@Path("id") Long id);

    // 根据标题搜索景点
    @GET("api/travels/search/title")
    Call<List<TravelItem>> searchTravelsByTitle(@Query("title") String title);

    // 根据位置搜索景点
    @GET("api/travels/search/location")
    Call<List<TravelItem>> searchTravelsByLocation(@Query("location") String location);

    // 增加景点浏览次数
    @GET("api/travels/{id}/view")
    Call<TravelItem> incrementViewCount(@Path("id") Long id);

    // ========== 用户操作相关API ==========

    // 添加点赞
    @POST("api/user-actions/like")
    Call<ActionResponse> addLike(@Body ActionRequest request);

    // 取消点赞
    @DELETE("api/user-actions/like")
    Call<ActionResponse> removeLike(@Query("userId") Long userId, @Query("travelId") Long travelId);

    // 添加收藏
    @POST("api/user-actions/favorite")
    Call<ActionResponse> addFavorite(@Body ActionRequest request);

    // 取消收藏
    @DELETE("api/user-actions/favorite")
    Call<ActionResponse> removeFavorite(@Query("userId") Long userId, @Query("travelId") Long travelId);

    // 获取用户操作状态
    @GET("api/user-actions/status")
    Call<UserActionStatus> getUserActionStatus(@Query("userId") Long userId, @Query("travelId") Long travelId);

    // 获取用户收藏的景点
    @GET("api/user-actions/favorites/{userId}")
    Call<List<TravelItem>> getUserFavorites(@Path("userId") Long userId);

    // 获取用户点赞的景点
    @GET("api/user-actions/likes/{userId}")
    Call<List<TravelItem>> getUserLikes(@Path("userId") Long userId);

    // 修改密码
    @PATCH("api/users/{userId}/password")
    Call<ChangePasswordResponse> changePassword(@Path("userId") Long userId, @Body ChangePasswordRequest request);

    // ========== 预约相关API ==========

    // 创建预约
    @POST("api/reservations")
    Call<ReservationResponse> createReservation(@Body ReservationRequest request);

    // 获取用户的预约列表
    @GET("api/reservations/user/{userId}")
    Call<List<ReservationDetail>> getUserReservations(@Path("userId") Long userId);

    // 取消预约
    @PATCH("api/reservations/{id}/cancel")
    Call<ReservationResponse> cancelReservation(@Path("id") Long reservationId, @Query("userId") Long userId);

    // ========== 推荐相关API ==========

    // 推荐景点
    @POST("api/recommendations")
    Call<RecommendationResponse> recommendTravel(@Body RecommendationRequest request);

    // 取消推荐
    @DELETE("api/recommendations")
    Call<RecommendationResponse> cancelRecommendation(@Query("userId") Long userId, @Query("travelId") Long travelId);

    // 检查用户是否已推荐某个景点
    @GET("api/recommendations/check")
    Call<Boolean> checkRecommendation(@Query("userId") Long userId, @Query("travelId") Long travelId);

    // 获取景点的推荐列表
    @GET("api/recommendations/travel/{travelId}")
    Call<List<RecommendationDetail>> getTravelRecommendations(@Path("travelId") Long travelId);

    // 获取景点推荐数量
    @GET("api/recommendations/travel/{travelId}/count")
    Call<Long> getTravelRecommendationCount(@Path("travelId") Long travelId);

    // 按推荐数量排序获取景点
    @GET("api/travels/recommendations/sorted")
    Call<List<TravelItem>> getTravelsByRecommendationCount();
    
    // 登录请求体
    class LoginRequest {
        private String username;
        private String password;
        
        public LoginRequest(String username, String password) {
            this.username = username;
            this.password = password;
        }
        
        public String getUsername() {
            return username;
        }
        
        public void setUsername(String username) {
            this.username = username;
        }
        
        public String getPassword() {
            return password;
        }
        
        public void setPassword(String password) {
            this.password = password;
        }
    }
    
    // 注册请求体
    class RegisterRequest {
        private String username;
        private String password;
        private String email;
        private String fullName;
        private String phone;
        private String role = "user";
        private String status = "active";
        
        public RegisterRequest(String username, String password, String email, String fullName, String phone) {
            this.username = username;
            this.password = password;
            this.email = email;
            this.fullName = fullName;
            this.phone = phone;
        }
        
        // Getters and Setters
        public String getUsername() {
            return username;
        }
        
        public void setUsername(String username) {
            this.username = username;
        }
        
        public String getPassword() {
            return password;
        }
        
        public void setPassword(String password) {
            this.password = password;
        }
        
        public String getEmail() {
            return email;
        }
        
        public void setEmail(String email) {
            this.email = email;
        }
        
        public String getFullName() {
            return fullName;
        }
        
        public void setFullName(String fullName) {
            this.fullName = fullName;
        }
        
        public String getPhone() {
            return phone;
        }
        
        public void setPhone(String phone) {
            this.phone = phone;
        }
        
        public String getRole() {
            return role;
        }
        
        public void setRole(String role) {
            this.role = role;
        }
        
        public String getStatus() {
            return status;
        }
        
        public void setStatus(String status) {
            this.status = status;
        }
    }

    // ========== 用户操作相关类 ==========

    // 用户操作请求类
    class ActionRequest {
        private Long userId;
        private Long travelId;

        public ActionRequest(Long userId, Long travelId) {
            this.userId = userId;
            this.travelId = travelId;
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
    }

    // 用户操作响应类
    class ActionResponse {
        private boolean success;
        private String message;

        public boolean isSuccess() {
            return success;
        }

        public void setSuccess(boolean success) {
            this.success = success;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }

    // 用户操作状态类
    class UserActionStatus {
        @SerializedName("liked")
        private boolean isLiked;

        @SerializedName("favorited")
        private boolean isFavorited;

        @SerializedName("likeCount")
        private long likeCount;

        @SerializedName("favoriteCount")
        private long favoriteCount;

        public boolean isLiked() {
            return isLiked;
        }

        public void setLiked(boolean liked) {
            isLiked = liked;
        }

        public boolean isFavorited() {
            return isFavorited;
        }

        public void setFavorited(boolean favorited) {
            isFavorited = favorited;
        }

        public long getLikeCount() {
            return likeCount;
        }

        public void setLikeCount(long likeCount) {
            this.likeCount = likeCount;
        }

        public long getFavoriteCount() {
            return favoriteCount;
        }

        public void setFavoriteCount(long favoriteCount) {
            this.favoriteCount = favoriteCount;
        }

        @Override
        public String toString() {
            return "UserActionStatus{" +
                    "isLiked=" + isLiked +
                    ", isFavorited=" + isFavorited +
                    ", likeCount=" + likeCount +
                    ", favoriteCount=" + favoriteCount +
                    '}';
        }
    }

    // 修改密码请求类
    class ChangePasswordRequest {
        private String oldPassword;
        private String newPassword;

        public ChangePasswordRequest(String oldPassword, String newPassword) {
            this.oldPassword = oldPassword;
            this.newPassword = newPassword;
        }

        public String getOldPassword() {
            return oldPassword;
        }

        public void setOldPassword(String oldPassword) {
            this.oldPassword = oldPassword;
        }

        public String getNewPassword() {
            return newPassword;
        }

        public void setNewPassword(String newPassword) {
            this.newPassword = newPassword;
        }
    }

    // 修改密码响应类
    class ChangePasswordResponse {
        private boolean success;
        private String message;

        public boolean isSuccess() {
            return success;
        }

        public void setSuccess(boolean success) {
            this.success = success;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }

    // ========== 预约相关类 ==========

    // 预约请求类
    class ReservationRequest {
        private Long userId;
        private Long travelId;
        private String reservationDate; // 使用String格式 "yyyy-MM-dd"
        private Integer visitorCount;
        private String visitorName;
        private String visitorPhone;
        private String visitorIdCard;
        private String specialRequirements;

        public ReservationRequest(Long userId, Long travelId, String reservationDate,
                                Integer visitorCount, String visitorName, String visitorPhone) {
            this.userId = userId;
            this.travelId = travelId;
            this.reservationDate = reservationDate;
            this.visitorCount = visitorCount;
            this.visitorName = visitorName;
            this.visitorPhone = visitorPhone;
        }

        // Getters and Setters
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }

        public Long getTravelId() { return travelId; }
        public void setTravelId(Long travelId) { this.travelId = travelId; }

        public String getReservationDate() { return reservationDate; }
        public void setReservationDate(String reservationDate) { this.reservationDate = reservationDate; }

        public Integer getVisitorCount() { return visitorCount; }
        public void setVisitorCount(Integer visitorCount) { this.visitorCount = visitorCount; }

        public String getVisitorName() { return visitorName; }
        public void setVisitorName(String visitorName) { this.visitorName = visitorName; }

        public String getVisitorPhone() { return visitorPhone; }
        public void setVisitorPhone(String visitorPhone) { this.visitorPhone = visitorPhone; }

        public String getVisitorIdCard() { return visitorIdCard; }
        public void setVisitorIdCard(String visitorIdCard) { this.visitorIdCard = visitorIdCard; }

        public String getSpecialRequirements() { return specialRequirements; }
        public void setSpecialRequirements(String specialRequirements) { this.specialRequirements = specialRequirements; }
    }

    // 预约响应类
    class ReservationResponse {
        private boolean success;
        private String message;
        private Reservation data;

        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }

        public Reservation getData() { return data; }
        public void setData(Reservation data) { this.data = data; }
    }

    // 预约实体类
    class Reservation {
        private Long id;
        private Long userId;
        private Long travelId;
        private String reservationDate;
        private Integer visitorCount;
        private String visitorName;
        private String visitorPhone;
        private String visitorIdCard;
        private String specialRequirements;
        private String status;
        private String createdAt;

        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }

        public Long getTravelId() { return travelId; }
        public void setTravelId(Long travelId) { this.travelId = travelId; }

        public String getReservationDate() { return reservationDate; }
        public void setReservationDate(String reservationDate) { this.reservationDate = reservationDate; }

        public Integer getVisitorCount() { return visitorCount; }
        public void setVisitorCount(Integer visitorCount) { this.visitorCount = visitorCount; }

        public String getVisitorName() { return visitorName; }
        public void setVisitorName(String visitorName) { this.visitorName = visitorName; }

        public String getVisitorPhone() { return visitorPhone; }
        public void setVisitorPhone(String visitorPhone) { this.visitorPhone = visitorPhone; }

        public String getVisitorIdCard() { return visitorIdCard; }
        public void setVisitorIdCard(String visitorIdCard) { this.visitorIdCard = visitorIdCard; }

        public String getSpecialRequirements() { return specialRequirements; }
        public void setSpecialRequirements(String specialRequirements) { this.specialRequirements = specialRequirements; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public String getCreatedAt() { return createdAt; }
        public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    }

    // 预约详情类（包含景点信息）
    class ReservationDetail {
        private Reservation reservation;
        private TravelItem travel;

        public Reservation getReservation() { return reservation; }
        public void setReservation(Reservation reservation) { this.reservation = reservation; }

        public TravelItem getTravel() { return travel; }
        public void setTravel(TravelItem travel) { this.travel = travel; }
    }

    // ========== 推荐相关类 ==========

    // 推荐请求类
    class RecommendationRequest {
        private Long userId;
        private Long travelId;
        private String reason;

        public RecommendationRequest(Long userId, Long travelId, String reason) {
            this.userId = userId;
            this.travelId = travelId;
            this.reason = reason;
        }

        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }

        public Long getTravelId() { return travelId; }
        public void setTravelId(Long travelId) { this.travelId = travelId; }

        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }

    // 推荐响应类
    class RecommendationResponse {
        private boolean success;
        private String message;
        private RecommendationData data;

        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }

        public RecommendationData getData() { return data; }
        public void setData(RecommendationData data) { this.data = data; }
    }

    // 推荐数据类
    class RecommendationData {
        private Long id;
        private Long userId;
        private Long travelId;
        private String reason;
        private String status;
        private String createdAt;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }

        public Long getTravelId() { return travelId; }
        public void setTravelId(Long travelId) { this.travelId = travelId; }

        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public String getCreatedAt() { return createdAt; }
        public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    }

    // 推荐详情类（包含用户和景点信息）
    class RecommendationDetail {
        private RecommendationData recommendation;
        private User user;
        private TravelItem travel;

        public RecommendationData getRecommendation() { return recommendation; }
        public void setRecommendation(RecommendationData recommendation) { this.recommendation = recommendation; }

        public User getUser() { return user; }
        public void setUser(User user) { this.user = user; }

        public TravelItem getTravel() { return travel; }
        public void setTravel(TravelItem travel) { this.travel = travel; }
    }

    // 用户类（用于推荐详情）
    class User {
        private Long id;
        private String username;
        private String fullName;
        private String email;
        private String phone;
        private String role;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }

        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }

        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
    }
}
