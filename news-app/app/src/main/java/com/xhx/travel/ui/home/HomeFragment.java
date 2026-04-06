package com.xhx.travel.ui.home;

import static androidx.navigation.fragment.FragmentKt.findNavController;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.navigation.NavOptions;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.xhx.travel.R;
import com.xhx.travel.adapters.NewsAdapter;
import com.xhx.travel.api.ApiClient;
import com.xhx.travel.api.ApiService;
import com.xhx.travel.bean.TravelItem;
import com.xhx.travel.databinding.FragmentHomeBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private NewsAdapter adapter;
    private List<TravelItem> allTravelItems = new ArrayList<>();

    public View onCreateView(@NonNull LayoutInflater inflater,
                           ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        setupRecyclerView();
        setupSearchView();
        loadTravelData();

        return root;
    }

    private void setupRecyclerView() {
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new NewsAdapter(new ArrayList<>());
        binding.recyclerView.setAdapter(adapter);

        // Set click listener
        adapter.setOnItemClickListener(item -> {
            // 增加浏览次数
            incrementViewCount(item.getId());

            Bundle bundle = new Bundle();
            bundle.putSerializable("travel_item", item);
            findNavController(HomeFragment.this).navigate(R.id.detailFragment, bundle);
        });

        // Setup refresh
        binding.swipeLayout.setOnRefreshListener(refreshLayout -> {
            loadTravelData();
        });

        // Setup load more
        binding.swipeLayout.setOnLoadMoreListener(refreshLayout -> {
            // 由于是本地数据，这里直接结束加载更多
            binding.swipeLayout.finishLoadMore();
        });
    }

    private void setupSearchView() {
        binding.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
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
            // 如果搜索框为空，显示所有数据
            adapter.updateData(allTravelItems);
            return;
        }

        // 使用API搜索
        searchWithApi(query);
    }

    private void searchWithApi(String keyword) {
        ApiService apiService = ApiClient.getApiService();

        // 同时搜索标题和位置
        Call<List<TravelItem>> titleCall = apiService.searchTravelsByTitle(keyword);
        Call<List<TravelItem>> locationCall = apiService.searchTravelsByLocation(keyword);

        // 先搜索标题
        titleCall.enqueue(new Callback<List<TravelItem>>() {
            @Override
            public void onResponse(Call<List<TravelItem>> call, Response<List<TravelItem>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<TravelItem> titleResults = response.body();

                    // 再搜索位置
                    locationCall.enqueue(new Callback<List<TravelItem>>() {
                        @Override
                        public void onResponse(Call<List<TravelItem>> call, Response<List<TravelItem>> response) {
                            List<TravelItem> locationResults = response.isSuccessful() && response.body() != null
                                    ? response.body() : new ArrayList<>();

                            // 合并结果并去重
                            List<TravelItem> combinedResults = new ArrayList<>(titleResults);
                            for (TravelItem item : locationResults) {
                                if (!combinedResults.stream().anyMatch(existing -> existing.getId().equals(item.getId()))) {
                                    combinedResults.add(item);
                                }
                            }

                            adapter.updateData(combinedResults);
                        }

                        @Override
                        public void onFailure(Call<List<TravelItem>> call, Throwable t) {
                            // 位置搜索失败，只显示标题搜索结果
                            adapter.updateData(titleResults);
                        }
                    });
                } else {
                    // 标题搜索失败，尝试位置搜索
                    locationCall.enqueue(new Callback<List<TravelItem>>() {
                        @Override
                        public void onResponse(Call<List<TravelItem>> call, Response<List<TravelItem>> response) {
                            if (response.isSuccessful() && response.body() != null) {
                                adapter.updateData(response.body());
                            } else {
                                adapter.updateData(new ArrayList<>());
                                Toast.makeText(getContext(), "未找到相关景点", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<List<TravelItem>> call, Throwable t) {
                            adapter.updateData(new ArrayList<>());
                            Toast.makeText(getContext(), "搜索失败", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<List<TravelItem>> call, Throwable t) {
                Toast.makeText(getContext(), "搜索失败: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadTravelData() {
        ApiService apiService = ApiClient.getApiService();
        // 使用按推荐数量排序的API
        Call<List<TravelItem>> call = apiService.getTravelsByRecommendationCount();

        call.enqueue(new Callback<List<TravelItem>>() {
            @Override
            public void onResponse(Call<List<TravelItem>> call, Response<List<TravelItem>> response) {
                // 结束刷新动画
                binding.swipeLayout.finishRefresh();

                if (response.isSuccessful() && response.body() != null) {
                    allTravelItems = response.body();
                    adapter.updateData(allTravelItems);

                    if (allTravelItems.isEmpty()) {
                        Toast.makeText(getContext(), "暂无景点数据", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // 如果推荐排序API失败，回退到普通API
                    loadTravelDataFallback();
                }
            }

            @Override
            public void onFailure(Call<List<TravelItem>> call, Throwable t) {
                // 如果推荐排序API失败，回退到普通API
                loadTravelDataFallback();
            }
        });
    }

    /**
     * 回退方法：使用普通的获取所有景点API
     */
    private void loadTravelDataFallback() {
        ApiService apiService = ApiClient.getApiService();
        Call<List<TravelItem>> call = apiService.getAllTravels();

        call.enqueue(new Callback<List<TravelItem>>() {
            @Override
            public void onResponse(Call<List<TravelItem>> call, Response<List<TravelItem>> response) {
                // 结束刷新动画
                binding.swipeLayout.finishRefresh();

                if (response.isSuccessful() && response.body() != null) {
                    allTravelItems = response.body();
                    adapter.updateData(allTravelItems);

                    if (allTravelItems.isEmpty()) {
                        Toast.makeText(getContext(), "暂无景点数据", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(getContext(), "加载景点数据失败", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<TravelItem>> call, Throwable t) {
                // 结束刷新动画
                binding.swipeLayout.finishRefresh();

                Toast.makeText(getContext(), "网络连接失败: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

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

    private void updateLocalViewCount(Long travelId, Long newViewCount) {
        for (TravelItem item : allTravelItems) {
            if (item.getId().equals(travelId)) {
                item.setViewCount(newViewCount);
                break;
            }
        }
        // 通知适配器数据已更改
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}