package com.xhx.travel.utils;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.xhx.travel.bean.TravelItem;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class JsonUtils {
    
    public static List<TravelItem> loadTravelItems(Context context) {
        try {
            String jsonString = loadJSONFromAsset(context, "travel_data.json");
            Type type = new TypeToken<Map<String, List<TravelItem>>>(){}.getType();
            Map<String, List<TravelItem>> data = new Gson().fromJson(jsonString, type);
            return data.get("data");
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private static String loadJSONFromAsset(Context context, String fileName) {
        String json;
        try {
            InputStream is = context.getAssets().open(fileName);
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
        return json;
    }
} 