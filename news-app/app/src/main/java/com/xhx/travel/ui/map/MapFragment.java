package com.xhx.travel.ui.map;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.baidu.location.BDAbstractLocationListener;
import com.baidu.location.BDLocation;
import com.baidu.location.LocationClient;
import com.baidu.location.LocationClientOption;
import com.baidu.mapapi.map.BaiduMap;
import com.baidu.mapapi.map.BitmapDescriptor;
import com.baidu.mapapi.map.BitmapDescriptorFactory;
import com.baidu.mapapi.map.MapStatus;
import com.baidu.mapapi.map.MapStatusUpdateFactory;
import com.baidu.mapapi.map.MapView;
import com.baidu.mapapi.map.Marker;
import com.baidu.mapapi.map.MarkerOptions;
import com.baidu.mapapi.map.MyLocationData;
import com.baidu.mapapi.model.LatLng;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.xhx.travel.R;
import com.xhx.travel.api.ApiClient;
import com.xhx.travel.api.ApiService;
import com.xhx.travel.bean.TravelItem;
import com.xhx.travel.databinding.FragmentMapBinding;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MapFragment extends Fragment {

    private FragmentMapBinding binding;
    private MapView mapView;
    private BaiduMap baiduMap;
    private LocationClient locationClient;
    private List<TravelItem> travelItems;
    private LatLng myLocation;
    private boolean isFirstLocate = true;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentMapBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        // 初始化地图
        mapView = binding.bmapView;
        baiduMap = mapView.getMap();
        baiduMap.setMapType(BaiduMap.MAP_TYPE_NORMAL);
        baiduMap.setMyLocationEnabled(true);

        // 加载景点数据
        loadTravelItems();

        // 初始化定位
        initLocation();

        // 设置我的位置按钮点击事件
        FloatingActionButton fabMyLocation = root.findViewById(R.id.fab_my_location);
        fabMyLocation.setOnClickListener(v -> {
            if (myLocation != null) {
                MapStatus.Builder builder = new MapStatus.Builder();
                builder.target(myLocation).zoom(15.0f);
                baiduMap.animateMapStatus(MapStatusUpdateFactory.newMapStatus(builder.build()));
            } else {
                Toast.makeText(requireContext(), "正在获取位置信息...", Toast.LENGTH_SHORT).show();
            }
        });

        // 添加长按刷新功能
        fabMyLocation.setOnLongClickListener(v -> {
            Toast.makeText(requireContext(), "正在刷新景点数据...", Toast.LENGTH_SHORT).show();
            loadTravelItems();
            return true;
        });

        // 设置地图标记点击事件
        baiduMap.setOnMarkerClickListener(marker -> {
            TravelItem item = (TravelItem) marker.getExtraInfo().get("travel_item");
            if (item != null) {
                // 增加浏览次数
                incrementViewCount(item.getId());

                Bundle bundle = new Bundle();
                bundle.putSerializable("travel_item", item);
                Navigation.findNavController(root).navigate(R.id.detailFragment, bundle);
            }
            return true;
        });

        return root;
    }

    private void loadTravelItems() {
        // 使用与首页相同的API获取景点数据
        ApiService apiService = ApiClient.getApiService();
        Call<List<TravelItem>> call = apiService.getTravelsByRecommendationCount();

        call.enqueue(new Callback<List<TravelItem>>() {
            @Override
            public void onResponse(Call<List<TravelItem>> call, Response<List<TravelItem>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    travelItems = response.body();
                    addMarkersToMap();
                } else {
                    // 如果推荐排序API失败，回退到普通API
                    loadTravelItemsFallback();
                }
            }

            @Override
            public void onFailure(Call<List<TravelItem>> call, Throwable t) {
                // 如果推荐排序API失败，回退到普通API
                loadTravelItemsFallback();
            }
        });
    }

    /**
     * 回退方法：使用普通的获取所有景点API
     */
    private void loadTravelItemsFallback() {
        ApiService apiService = ApiClient.getApiService();
        Call<List<TravelItem>> call = apiService.getAllTravels();

        call.enqueue(new Callback<List<TravelItem>>() {
            @Override
            public void onResponse(Call<List<TravelItem>> call, Response<List<TravelItem>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    travelItems = response.body();
                    addMarkersToMap();
                } else {
                    Toast.makeText(requireContext(), "加载景点数据失败", Toast.LENGTH_SHORT).show();
                    travelItems = new ArrayList<>();
                }
            }

            @Override
            public void onFailure(Call<List<TravelItem>> call, Throwable t) {
                Toast.makeText(requireContext(), "网络连接失败: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                travelItems = new ArrayList<>();
            }
        });
    }

    private void addMarkersToMap() {
        if (travelItems == null || travelItems.isEmpty()) {
            Toast.makeText(requireContext(), "暂无景点数据", Toast.LENGTH_SHORT).show();
            return;
        }

        // 清除之前的标记
        baiduMap.clear();

        BitmapDescriptor bitmap = BitmapDescriptorFactory.fromResource(R.mipmap.location);
        int validMarkersCount = 0;

        for (TravelItem item : travelItems) {
            // 验证经纬度数据是否有效
            if (item.getLatitude() == null || item.getLongitude() == null ||
                item.getLatitude() == 0.0 || item.getLongitude() == 0.0) {
                System.out.println("跳过无效坐标的景点: " + item.getTitle() +
                    " (lat: " + item.getLatitude() + ", lng: " + item.getLongitude() + ")");
                continue;
            }

            try {
                LatLng point = new LatLng(item.getLatitude(), item.getLongitude());
                MarkerOptions options = new MarkerOptions()
                        .position(point)
                        .icon(bitmap)
                        .title(item.getTitle());

                Bundle bundle = new Bundle();
                bundle.putSerializable("travel_item", item);
                options.extraInfo(bundle);

                baiduMap.addOverlay(options);
                validMarkersCount++;

                System.out.println("添加地图标记: " + item.getTitle() +
                    " (lat: " + item.getLatitude() + ", lng: " + item.getLongitude() + ")");

            } catch (Exception e) {
                System.err.println("添加地图标记失败: " + item.getTitle() + " - " + e.getMessage());
            }
        }

        System.out.println("地图加载完成，共添加 " + validMarkersCount + " 个有效标记");

        if (validMarkersCount == 0) {
            Toast.makeText(requireContext(), "没有找到有效的景点位置信息", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(requireContext(), "已加载 " + validMarkersCount + " 个景点", Toast.LENGTH_SHORT).show();
        }
    }

    private void initLocation() {
        try {
            locationClient = new LocationClient(requireActivity().getApplicationContext());
            LocationClientOption option = new LocationClientOption();
            option.setOpenGps(true);
            option.setCoorType("bd09ll");
            option.setScanSpan(1000);
            locationClient.setLocOption(option);
            locationClient.registerLocationListener(new BDAbstractLocationListener() {
                @Override
                public void onReceiveLocation(BDLocation location) {
                    if (location == null || mapView == null) {
                        return;
                    }

                    MyLocationData locData = new MyLocationData.Builder()
                            .accuracy(location.getRadius())
                            .direction(location.getDirection())
                            .latitude(location.getLatitude())
                            .longitude(location.getLongitude())
                            .build();
                    baiduMap.setMyLocationData(locData);

                    myLocation = new LatLng(location.getLatitude(), location.getLongitude());

                    if (isFirstLocate) {
                        isFirstLocate = false;
                        MapStatus.Builder builder = new MapStatus.Builder();
                        builder.target(myLocation).zoom(15.0f);
                        baiduMap.animateMapStatus(MapStatusUpdateFactory.newMapStatus(builder.build()));
                    }
                }
            });
            locationClient.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 增加景点浏览量
     */
    private void incrementViewCount(Long travelId) {
        if (travelId == null) return;

        ApiService apiService = ApiClient.getApiService();
        Call<TravelItem> call = apiService.incrementViewCount(travelId);

        call.enqueue(new Callback<TravelItem>() {
            @Override
            public void onResponse(Call<TravelItem> call, Response<TravelItem> response) {
                // 浏览次数更新成功，更新本地数据
                if (response.isSuccessful() && response.body() != null) {
                    TravelItem updatedItem = response.body();
                    updateLocalViewCount(travelId, updatedItem.getViewCount());
                }
            }

            @Override
            public void onFailure(Call<TravelItem> call, Throwable t) {
                // 静默失败，不影响用户体验
            }
        });
    }

    /**
     * 更新本地数据中的浏览量
     */
    private void updateLocalViewCount(Long travelId, Long newViewCount) {
        if (travelItems != null) {
            for (TravelItem item : travelItems) {
                if (item.getId().equals(travelId)) {
                    item.setViewCount(newViewCount);
                    break;
                }
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        mapView.onPause();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mapView.onDestroy();
        if (locationClient != null) {
            locationClient.stop();
        }
        binding = null;
    }
}
