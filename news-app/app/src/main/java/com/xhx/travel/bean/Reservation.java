package com.xhx.travel.bean;

import java.io.Serializable;
import java.util.Date;

/**
 * 预约实体类
 */
public class Reservation implements Serializable {
    private Long id;
    private int userId;
    private int travelItemId;
    private String date; // 预约日期
    private String reservationDate; // 兼容旧字段
    private String status; // 预约状态字符串
    private String createTime;
    private TravelItem travelItem; // 关联的旅游项目

    // 新增字段
    private Integer visitorCount;
    private String visitorName;
    private String visitorPhone;

    public Reservation() {
    }

    public Reservation(int userId, int travelItemId, String reservationDate) {
        this.userId = userId;
        this.travelItemId = travelItemId;
        this.reservationDate = reservationDate;
        this.date = reservationDate; // 同时设置新字段
        this.status = "PENDING"; // 默认待确认
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getTravelItemId() {
        return travelItemId;
    }

    public void setTravelItemId(int travelItemId) {
        this.travelItemId = travelItemId;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
        this.reservationDate = date; // 保持兼容性
    }

    public String getReservationDate() {
        return reservationDate != null ? reservationDate : date;
    }

    public void setReservationDate(String reservationDate) {
        this.reservationDate = reservationDate;
        this.date = reservationDate; // 保持兼容性
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public TravelItem getTravelItem() {
        return travelItem;
    }

    public void setTravelItem(TravelItem travelItem) {
        this.travelItem = travelItem;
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

    @Override
    public String toString() {
        return "Reservation{" +
                "id=" + id +
                ", userId=" + userId +
                ", travelItemId=" + travelItemId +
                ", date='" + date + '\'' +
                ", status='" + status + '\'' +
                ", visitorName='" + visitorName + '\'' +
                ", visitorCount=" + visitorCount +
                ", createTime='" + createTime + '\'' +
                '}';
    }
}
