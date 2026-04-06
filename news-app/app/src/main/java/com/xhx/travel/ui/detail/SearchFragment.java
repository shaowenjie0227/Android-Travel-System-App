package com.xhx.travel.ui.detail;

import android.os.Bundle;
import android.text.TextUtils;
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
import com.xhx.travel.databinding.FragmentSearchBinding;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class SearchFragment extends Fragment {

    private FragmentSearchBinding binding;
    private NewsAdapter adapter;
    private List<TravelItem> allItems = new ArrayList<>();

    public View onCreateView(@NonNull LayoutInflater inflater,
                           ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentSearchBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        setupRecyclerView();
        setupSearchView();
        loadLocalData();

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
    }

    private void setupSearchView() {
        binding.searchView.setOnQueryTextListener(new androidx.appcompat.widget.SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                performSearch(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                performSearch(newText);
                return true;
            }
        });
    }

    private void performSearch(String query) {
        if (TextUtils.isEmpty(query)) {
            adapter.updateData(allItems);
            return;
        }

        // 过滤搜索结果
        List<TravelItem> searchResults = allItems.stream()
                .filter(item -> 
                    item.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                    item.getDescription().toLowerCase().contains(query.toLowerCase()) ||
                    item.getLocation().toLowerCase().contains(query.toLowerCase()) ||
                    item.getTags().stream().anyMatch(tag -> 
                        tag.toLowerCase().contains(query.toLowerCase())
                    )
                )
                .collect(Collectors.toList());

        adapter.updateData(searchResults);
    }

    private void loadLocalData() {
        try {
            // Read JSON file from assets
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
            allItems = data.get("data");

            // Update adapter with all data initially
            adapter.updateData(allItems);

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
