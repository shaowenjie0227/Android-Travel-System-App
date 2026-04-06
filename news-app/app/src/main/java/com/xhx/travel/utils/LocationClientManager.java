package com.xhx.travel.utils;

import android.util.Log;

import com.baidu.location.BDAbstractLocationListener;
import com.baidu.location.BDLocation;
import com.baidu.location.LocationClient;
import com.baidu.location.LocationClientOption;
import com.xhx.travel.App;

public class LocationClientManager {
    public static double latitude = 22.546819;
    public static double longitude = 114.122661;

    public static void init() {
        //定位初始化
        LocationClient mLocationClient = null;
        try {
            mLocationClient = new LocationClient(App.ctx);
            LocationClientOption option = new LocationClientOption();
            option.setOpenGnss(true); // 打开gps
            option.setCoorType("bd09ll"); // 设置坐标类型
            option.setScanSpan(1000);
            option.setLocationMode(LocationClientOption.LocationMode.Hight_Accuracy);
            option.setOpenAutoNotifyMode();
//设置打开自动回调位置模式，该开关打开后，期间只要定位SDK检测到位置变化就会主动回调给开发者
            option.setOpenAutoNotifyMode(3000, 1, LocationClientOption.LOC_SENSITIVITY_HIGHT);
            mLocationClient.setLocOption(option);
            BDAbstractLocationListener myLocationListener = new BDAbstractLocationListener() {
                @Override
                public void onReceiveLocation(BDLocation bdLocation) {
                    latitude = bdLocation.getLatitude();
                    longitude = bdLocation.getLongitude();
                    Log.e("current", "latitude:" + latitude + "==longitude:" + longitude);

                }
            };
            mLocationClient.registerLocationListener(myLocationListener);
            mLocationClient.start();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
