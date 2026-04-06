package com.xhx.travel.ui.notifications;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.xhx.travel.adapters.NewsAdapter;
import com.xhx.travel.bean.TravelItem;
import com.xhx.travel.databinding.FragmentHistoryBinding;
import com.xhx.travel.databinding.FragmentNotificationsBinding;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CollectFragment extends Fragment {

    private FragmentHistoryBinding binding;
    private NewsAdapter adapter;

    public View onCreateView(@NonNull LayoutInflater inflater,
                           ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHistoryBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        setupRecyclerView();
        loadCollectedData();

        return root;
    }

    private void setupRecyclerView() {
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new NewsAdapter(new ArrayList<>());
        binding.recyclerView.setAdapter(adapter);

        // Set click listener
        adapter.setOnItemClickListener(item -> {
            Toast.makeText(getContext(), "点击了: " + item.getTitle(), Toast.LENGTH_SHORT).show();
            // TODO: 跳转到详情页面
        });

        // Setup refresh
        binding.swipeLayout.setOnRefreshListener(refreshLayout -> {
            loadCollectedData();
            binding.swipeLayout.finishRefresh();
        });
    }

    private void loadCollectedData() {
        try {
            // 这里暂时加载所有数据，实际应该只加载收藏的数据
            InputStream is = getContext().getAssets().open("travel_data.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            String json = new String(buffer, StandardCharsets.UTF_8);

            // Parse JSON
            Gson gson = new Gson();
            Type type = new TypeToken<Map<String, List<TravelItem>>>(){}.getType();
            Map<String, List<TravelItem>> data = gson.fromJson(json, type);
            List<TravelItem> items = data.get("data");

            // TODO: 这里应该过滤出已收藏的数据
            // 暂时模拟只显示前3个数据作为收藏
            List<TravelItem> collectedItems = items.subList(0, Math.min(3, items.size()));
            
            adapter.updateData(collectedItems);

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "加载数据失败", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}