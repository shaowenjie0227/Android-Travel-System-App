package com.xhx.travel.ui.favorites;

import static androidx.navigation.fragment.FragmentKt.findNavController;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.xhx.travel.R;
import com.xhx.travel.adapters.NewsAdapter;
import com.xhx.travel.api.ApiClient;
import com.xhx.travel.api.ApiService;
import com.xhx.travel.bean.TravelItem;
import com.xhx.travel.databinding.FragmentFavoritesBinding;
import com.xhx.travel.db.DatabaseHelper;
import com.xhx.travel.utils.JsonUtils;
import com.xhx.travel.utils.UserManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FavoritesFragment extends Fragment {

    private FragmentFavoritesBinding binding;
    private NewsAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                           ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentFavoritesBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        setupRecyclerView();
        setupRefreshLayout();
        loadData();

        return root;
    }

    private void setupRecyclerView() {
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new NewsAdapter(new ArrayList<>());
        binding.recyclerView.setAdapter(adapter);

        // Set click listener
        adapter.setOnItemClickListener(item -> {
            Bundle bundle = new Bundle();
            bundle.putSerializable("travel_item", item);
            findNavController(FavoritesFragment.this).navigate(R.id.detailFragment, bundle);
        });
    }

    private void setupRefreshLayout() {
        binding.swipeRefreshLayout.setOnRefreshListener(refreshLayout -> loadData());
    }

    private void loadData() {
        if (!UserManager.isLoggedIn()) {
            // 用户未登录，显示空状态
            adapter.updateData(new ArrayList<>());
            binding.swipeRefreshLayout.finishRefresh();
            showEmptyState();
            Toast.makeText(requireContext(), "请先登录", Toast.LENGTH_SHORT).show();
            return;
        }

        Long userId = UserManager.getUserId();
        if (userId == null) {
            adapter.updateData(new ArrayList<>());
            binding.swipeRefreshLayout.finishRefresh();
            showEmptyState();
            return;
        }

        // 从服务器获取用户收藏的景点
        ApiService apiService = ApiClient.getApiService();
        Call<List<TravelItem>> call = apiService.getUserFavorites(userId);

        call.enqueue(new Callback<List<TravelItem>>() {
            @Override
            public void onResponse(Call<List<TravelItem>> call, Response<List<TravelItem>> response) {
                binding.swipeRefreshLayout.finishRefresh();

                if (response.isSuccessful() && response.body() != null) {
                    List<TravelItem> favoriteItems = response.body();
                    adapter.updateData(favoriteItems);

                    if (favoriteItems.isEmpty()) {
                        showEmptyState();
                    } else {
                        showContentState();
                    }
                } else {
                    Toast.makeText(requireContext(), "加载收藏失败", Toast.LENGTH_SHORT).show();
                    showEmptyState();
                }
            }

            @Override
            public void onFailure(Call<List<TravelItem>> call, Throwable t) {
                binding.swipeRefreshLayout.finishRefresh();
                Toast.makeText(requireContext(), "网络错误: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                showEmptyState();
            }
        });
    }

    private void showEmptyState() {
        binding.emptyView.setVisibility(View.VISIBLE);
        binding.recyclerView.setVisibility(View.GONE);
    }

    private void showContentState() {
        binding.emptyView.setVisibility(View.GONE);
        binding.recyclerView.setVisibility(View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
} 