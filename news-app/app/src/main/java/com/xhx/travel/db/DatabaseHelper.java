package com.xhx.travel.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.xhx.travel.bean.TravelItem;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "travel_app.db";
    private static final int DATABASE_VERSION = 1;

    // 用户收藏表
    public static final String TABLE_FAVORITES = "favorites";
    // 用户点赞表
    public static final String TABLE_LIKES = "likes";
    // 用户预约表
    public static final String TABLE_RESERVATIONS = "reservation";

    // 表字段
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_USER_ID = "user_id";
    public static final String COLUMN_TRAVEL_ID = "travel_id";
    public static final String COLUMN_TIMESTAMP = "timestamp";

    // 创建收藏表
    private static final String CREATE_FAVORITES_TABLE = "CREATE TABLE " + TABLE_FAVORITES + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_USER_ID + " TEXT NOT NULL,"
            + COLUMN_TRAVEL_ID + " INTEGER NOT NULL,"
            + COLUMN_TIMESTAMP + " DATETIME DEFAULT CURRENT_TIMESTAMP,"
            + "UNIQUE(" + COLUMN_USER_ID + "," + COLUMN_TRAVEL_ID + ")"
            + ")";

    // 创建点赞表
    private static final String CREATE_LIKES_TABLE = "CREATE TABLE " + TABLE_LIKES + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_USER_ID + " TEXT NOT NULL,"
            + COLUMN_TRAVEL_ID + " INTEGER NOT NULL,"
            + COLUMN_TIMESTAMP + " DATETIME DEFAULT CURRENT_TIMESTAMP,"
            + "UNIQUE(" + COLUMN_USER_ID + "," + COLUMN_TRAVEL_ID + ")"
            + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_FAVORITES_TABLE);
        db.execSQL(CREATE_LIKES_TABLE);

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FAVORITES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LIKES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RESERVATIONS);
        onCreate(db);
    }

    // 添加收藏
    public boolean addFavorite(String userId, int travelId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_ID, userId);
        values.put(COLUMN_TRAVEL_ID, travelId);

        try {
            return db.insert(TABLE_FAVORITES, null, values) != -1;
        } catch (Exception e) {
            return false;
        }
    }

    // 移除收藏
    public boolean removeFavorite(String userId, int travelId) {
        SQLiteDatabase db = this.getWritableDatabase();
        String whereClause = COLUMN_USER_ID + "=? AND " + COLUMN_TRAVEL_ID + "=?";
        String[] whereArgs = {userId, String.valueOf(travelId)};
        return db.delete(TABLE_FAVORITES, whereClause, whereArgs) > 0;
    }

    // 检查是否已收藏
    public boolean isFavorite(String userId, int travelId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_FAVORITES +
                      " WHERE " + COLUMN_USER_ID + "=? AND " + COLUMN_TRAVEL_ID + "=?";
        Cursor cursor = db.rawQuery(query, new String[]{userId, String.valueOf(travelId)});
        boolean isFavorite = cursor.getCount() > 0;
        cursor.close();
        return isFavorite;
    }

    // 添加点赞
    public boolean addLike(String userId, int travelId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_ID, userId);
        values.put(COLUMN_TRAVEL_ID, travelId);

        try {
            return db.insert(TABLE_LIKES, null, values) != -1;
        } catch (Exception e) {
            return false;
        }
    }

    // 移除点赞
    public boolean removeLike(String userId, int travelId) {
        SQLiteDatabase db = this.getWritableDatabase();
        String whereClause = COLUMN_USER_ID + "=? AND " + COLUMN_TRAVEL_ID + "=?";
        String[] whereArgs = {userId, String.valueOf(travelId)};
        return db.delete(TABLE_LIKES, whereClause, whereArgs) > 0;
    }

    // 检查是否已点赞
    public boolean isLiked(String userId, int travelId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_LIKES +
                      " WHERE " + COLUMN_USER_ID + "=? AND " + COLUMN_TRAVEL_ID + "=?";
        Cursor cursor = db.rawQuery(query, new String[]{userId, String.valueOf(travelId)});
        boolean isLiked = cursor.getCount() > 0;
        cursor.close();
        return isLiked;
    }

    // 获取用户收藏的所有旅游项目ID
    public List<Integer> getFavoriteIds(String userId) {
        List<Integer> favoriteIds = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COLUMN_TRAVEL_ID + " FROM " + TABLE_FAVORITES +
                      " WHERE " + COLUMN_USER_ID + "=? ORDER BY " + COLUMN_TIMESTAMP + " DESC";

        Cursor cursor = db.rawQuery(query, new String[]{userId});
        if (cursor.moveToFirst()) {
            do {
                favoriteIds.add(cursor.getInt(cursor.getColumnIndex(COLUMN_TRAVEL_ID)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return favoriteIds;
    }

    // 获取用户点赞的所有旅游项目ID
    public List<Integer> getLikedIds(String userId) {
        List<Integer> likedIds = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COLUMN_TRAVEL_ID + " FROM " + TABLE_LIKES +
                      " WHERE " + COLUMN_USER_ID + "=? ORDER BY " + COLUMN_TIMESTAMP + " DESC";

        Cursor cursor = db.rawQuery(query, new String[]{userId});
        if (cursor.moveToFirst()) {
            do {
                likedIds.add(cursor.getInt(cursor.getColumnIndex(COLUMN_TRAVEL_ID)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return likedIds;
    }
}