package com.xhx.travel.ui.reservations;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.xhx.travel.R;
import com.xhx.travel.adapters.ReservationAdapter;
import com.xhx.travel.api.ApiClient;
import com.xhx.travel.api.ApiService;
import com.xhx.travel.bean.Reservation;
import com.xhx.travel.databinding.FragmentMyReservationsBinding;
import com.xhx.travel.utils.UserManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * 我的预约页面
 */
public class MyReservationsFragment extends Fragment {

    private FragmentMyReservationsBinding binding;
    private ReservationAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentMyReservationsBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        // 初始化
        setupRecyclerView();
        setupRefreshLayout();
        loadData();

        return root;
    }

    private void setupRecyclerView() {
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ReservationAdapter(new ArrayList<>());
        binding.recyclerView.setAdapter(adapter);

        // 设置取消预约点击事件
        adapter.setOnCancelClickListener((reservation, position) -> {
            cancelReservationWithApi(reservation);
        });

        // 设置项目点击事件
        adapter.setOnItemClickListener(reservation -> {
            if (reservation.getTravelItem() != null) {
                Bundle bundle = new Bundle();
                bundle.putSerializable("travel_item", reservation.getTravelItem());
                NavHostFragment.findNavController(this).navigate(R.id.detailFragment, bundle);
            }
        });
    }

    private void setupRefreshLayout() {
        binding.swipeRefreshLayout.setOnRefreshListener(refreshLayout -> loadData());
    }

    private void loadData() {
        if (!UserManager.isLoggedIn()) {
            Toast.makeText(requireContext(), "请先登录", Toast.LENGTH_SHORT).show();
            binding.swipeRefreshLayout.finishRefresh();
            showEmptyView(true);
            return;
        }

        Long userId = UserManager.getUserId();
        if (userId == null) {
            Toast.makeText(requireContext(), "获取用户信息失败", Toast.LENGTH_SHORT).show();
            binding.swipeRefreshLayout.finishRefresh();
            showEmptyView(true);
            return;
        }

        System.out.println("MyReservationsFragment: 开始加载预约列表 - 用户ID: " + userId);

        ApiService apiService = ApiClient.getApiService();
        Call<List<ApiService.ReservationDetail>> call = apiService.getUserReservations(userId);

        call.enqueue(new Callback<List<ApiService.ReservationDetail>>() {
            @Override
            public void onResponse(Call<List<ApiService.ReservationDetail>> call, Response<List<ApiService.ReservationDetail>> response) {
                binding.swipeRefreshLayout.finishRefresh();

                if (response.isSuccessful() && response.body() != null) {
                    List<ApiService.ReservationDetail> reservationDetails = response.body();
                    System.out.println("MyReservationsFragment: 获取到预约数量: " + reservationDetails.size());

                    // 转换为本地Reservation对象
                    List<Reservation> reservations = convertToLocalReservations(reservationDetails);

                    // 更新适配器
                    adapter.updateData(reservations);

                    // 显示空状态
                    showEmptyView(reservations.isEmpty());
                } else {
                    System.out.println("MyReservationsFragment: 获取预约列表失败 - HTTP状态码: " + response.code());
                    Toast.makeText(requireContext(), "加载预约列表失败", Toast.LENGTH_SHORT).show();
                    showEmptyView(true);
                }
            }

            @Override
            public void onFailure(Call<List<ApiService.ReservationDetail>> call, Throwable t) {
                binding.swipeRefreshLayout.finishRefresh();
                System.out.println("MyReservationsFragment: 网络错误 - " + t.getMessage());
                Toast.makeText(requireContext(), "网络错误: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                showEmptyView(true);
            }
        });
    }

    private List<Reservation> convertToLocalReservations(List<ApiService.ReservationDetail> reservationDetails) {
        List<Reservation> reservations = new ArrayList<>();
        for (ApiService.ReservationDetail detail : reservationDetails) {
            ApiService.Reservation apiReservation = detail.getReservation();
            if (apiReservation != null) {
                Reservation reservation = new Reservation();
                reservation.setId(apiReservation.getId());
                reservation.setUserId(apiReservation.getUserId().intValue());
                reservation.setTravelItemId(apiReservation.getTravelId().intValue());
                reservation.setDate(apiReservation.getReservationDate());
                reservation.setVisitorCount(apiReservation.getVisitorCount());
                reservation.setVisitorName(apiReservation.getVisitorName());
                reservation.setVisitorPhone(apiReservation.getVisitorPhone());
                reservation.setStatus(apiReservation.getStatus());

                // 设置景点信息
                if (detail.getTravel() != null) {
                    reservation.setTravelItem(detail.getTravel());
                }

                reservations.add(reservation);
            }
        }
        return reservations;
    }

    private void cancelReservationWithApi(Reservation reservation) {
        if (!UserManager.isLoggedIn()) {
            Toast.makeText(requireContext(), "请先登录", Toast.LENGTH_SHORT).show();
            return;
        }

        Long userId = UserManager.getUserId();
        if (userId == null || reservation.getId() == null) {
            Toast.makeText(requireContext(), "获取预约信息失败", Toast.LENGTH_SHORT).show();
            return;
        }

        System.out.println("MyReservationsFragment: 开始取消预约 - 预约ID: " + reservation.getId());
        System.out.println("MyReservationsFragment: 预约状态: " + reservation.getStatus());
        System.out.println("MyReservationsFragment: 用户ID: " + userId);

        ApiService apiService = ApiClient.getApiService();
        Call<ApiService.ReservationResponse> call = apiService.cancelReservation(reservation.getId(), userId);

        call.enqueue(new Callback<ApiService.ReservationResponse>() {
            @Override
            public void onResponse(Call<ApiService.ReservationResponse> call, Response<ApiService.ReservationResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiService.ReservationResponse reservationResponse = response.body();
                    if (reservationResponse.isSuccess()) {
                        System.out.println("MyReservationsFragment: 取消预约成功");
                        Toast.makeText(requireContext(), "取消预约成功", Toast.LENGTH_SHORT).show();
                        loadData(); // 重新加载数据
                    } else {
                        System.out.println("MyReservationsFragment: 取消预约失败 - " + reservationResponse.getMessage());
                        Toast.makeText(requireContext(), reservationResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    System.out.println("MyReservationsFragment: 取消预约请求失败 - HTTP状态码: " + response.code());

                    // 尝试解析错误响应
                    if (response.errorBody() != null) {
                        try {
                            String errorBody = response.errorBody().string();
                            System.out.println("MyReservationsFragment: 错误响应体: " + errorBody);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    Toast.makeText(requireContext(), "取消预约失败，请重试", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiService.ReservationResponse> call, Throwable t) {
                System.out.println("MyReservationsFragment: 取消预约网络错误 - " + t.getMessage());
                Toast.makeText(requireContext(), "网络错误: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showEmptyView(boolean show) {
        binding.emptyView.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.recyclerView.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
