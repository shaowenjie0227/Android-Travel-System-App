package com.xhx.travel.ui.dashboard;

import static androidx.navigation.fragment.FragmentKt.findNavController;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.chad.library.adapter4.BaseQuickAdapter;
import com.google.android.material.tabs.TabLayout;
import com.scwang.smart.refresh.layout.api.RefreshLayout;
import com.scwang.smart.refresh.layout.listener.OnLoadMoreListener;
import com.scwang.smart.refresh.layout.listener.OnRefreshListener;
import com.xhx.travel.R;
import com.xhx.travel.adapters.NewsAdapter;
import com.xhx.travel.bean.News;
import com.xhx.travel.bean.TravelItem;
import com.xhx.travel.databinding.FragmentDashboardBinding;
import com.xhx.travel.ui.home.HomeFragment;
import com.xhx.travel.ui.home.HomeViewModel;

import java.util.ArrayList;
import java.util.List;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private int page = 1;
    private String category = "娱乐";
    private NewsAdapter adapter;

    private String[] list = {"娱乐", "军事", "教育", "文化", "健康", "体育", "汽车", "科技", "社会"};

    public View onCreateView(@NonNull LayoutInflater inflater,
                           ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        setupRecyclerView();
        setupTabLayout();

        return root;
    }

    private void setupRecyclerView() {
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new NewsAdapter(new ArrayList<>());
        binding.recyclerView.setAdapter(adapter);

        // Set click listener
        adapter.setOnItemClickListener(item -> {
            Toast.makeText(getContext(), "点击了: " + item.getTitle(), Toast.LENGTH_SHORT).show();
        });

        // Setup refresh and load more
        binding.swipeLayout.setOnRefreshListener(refreshLayout -> {
            page = 1;
            loadDataByCategory();
            binding.swipeLayout.finishRefresh();
        });

        binding.swipeLayout.setOnLoadMoreListener(refreshLayout -> {
            page++;
            loadDataByCategory();
            binding.swipeLayout.finishLoadMore();
        });
    }

    private void setupTabLayout() {
        // Add tabs
        for (String s : list) {
            binding.tabLayout.addTab(binding.tabLayout.newTab().setText(s));
        }

        // Tab selection listener
        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                category = tab.getText().toString();
                page = 1;
                loadDataByCategory();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void loadDataByCategory() {
        // 这里应该根据分类加载不同的数据
        // 现在暂时使用模拟数据
        List<TravelItem> items = new ArrayList<>();
        // TODO: 根据 category 加载对应分类的数据
        adapter.updateData(items);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // 初始加载数据
        if (adapter.getItemCount() <= 0) {
            binding.swipeLayout.autoRefresh();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}