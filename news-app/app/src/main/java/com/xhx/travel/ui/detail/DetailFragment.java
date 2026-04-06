package com.xhx.travel.ui.detail;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.baidu.navisdk.adapter.BNRoutePlanNode;
import com.baidu.navisdk.adapter.BaiduNaviManagerFactory;
import com.baidu.navisdk.adapter.IBNRoutePlanManager;
import com.baidu.navisdk.adapter.IBaiduNaviManager;

import java.util.ArrayList;

import com.baidu.platform.comapi.location.CoordinateType;
import com.blankj.utilcode.util.CacheDiskUtils;
import com.bumptech.glide.Glide;
import com.google.android.material.chip.Chip;
import com.xhx.travel.DemoGuideActivity;
import com.xhx.travel.R;
import com.xhx.travel.api.ApiClient;
import com.xhx.travel.api.ApiService;
import com.xhx.travel.bean.TravelItem;
import com.xhx.travel.databinding.FragmentDetailBinding;
import com.xhx.travel.utils.LocationClientManager;
import com.xhx.travel.utils.UserManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import java.text.NumberFormat;

public class DetailFragment extends Fragment {

    private FragmentDetailBinding binding;
    private TravelItem travelItem;
    private boolean isFavorite = false;
    private boolean isLiked = false;
    private boolean isRecommended = false;
    private long likeCount = 0;
    private long favoriteCount = 0;
    private long recommendationCount = 0;
    private boolean isProcessingFavorite = false;
    private boolean isProcessingLike = false;
    private boolean isProcessingRecommendation = false;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                           ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentDetailBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        // 不再需要初始化本地数据库

        // Get travel item from arguments
        if (getArguments() != null) {
            travelItem = (TravelItem) getArguments().getSerializable("travel_item");
            setupUI();
            // 加载用户操作状态
            loadUserActionStatus();
        }

        return root;
    }

    private void setupUI() {
        if (travelItem == null) return;

        // Set up toolbar without setting it as support action bar
        binding.toolbar.setNavigationOnClickListener(v -> requireActivity().onBackPressed());
        binding.collapsingToolbar.setTitle(travelItem.getTitle());

        // Load image
        Glide.with(this)
                .load(travelItem.getImageUrl())
                .centerCrop()
                .into(binding.detailImage);

        // Set basic info
        binding.detailTitle.setText(travelItem.getTitle());
        binding.detailLocation.setText(travelItem.getLocation());
        binding.detailDescription.setText(travelItem.getDescription());

        // Format and set view count
        Long viewCount = travelItem.getViewCount() != null ? travelItem.getViewCount() : 0L;
        String formattedCount = NumberFormat.getNumberInstance(Locale.US).format(viewCount);
        binding.detailViewCount.setText(formattedCount);

        // Format and set price
        if (travelItem.getPrice() != null && travelItem.getPrice() > 0) {
            String formattedPrice = "¥" + NumberFormat.getNumberInstance(Locale.CHINA).format(travelItem.getPrice());
            binding.detailPrice.setText(formattedPrice);
        } else {
            binding.detailPrice.setText("免费");
        }

        // Add tags
        binding.detailTags.removeAllViews();
        if (travelItem.getTags() != null) {
            for (String tag : travelItem.getTags()) {
                Chip chip = new Chip(requireContext());
                chip.setText(tag);
                chip.setClickable(false);
                chip.setCheckable(false);
                binding.detailTags.addView(chip);
            }
        }

        // Setup share button
        binding.fabShare.setOnClickListener(v -> {
            String shareText = String.format("推荐一个好去处：%s\n%s\n位于：%s",
                    travelItem.getTitle(),
                    travelItem.getDescription(),
                    travelItem.getLocation());
            shareContent(shareText);
        });

        // 初始化收藏和点赞状态（将通过API加载）
        // updateFavoriteStatus();
        // updateLikeStatus();

        // 设置收藏按钮点击事件
        binding.fabFavorite.setOnClickListener(v -> toggleFavorite());

        // 设置点赞按钮点击事件
        binding.fabLike.setOnClickListener(v -> toggleLike());

        // 设置长按提示（动态显示当前状态）
        binding.fabLike.setOnLongClickListener(v -> {
            String message = isLiked ? "您已点赞此景点，点击取消点赞" : "点击为此景点点赞";
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            return true;
        });

        binding.fabFavorite.setOnLongClickListener(v -> {
            String message = isFavorite ? "您已收藏此景点，点击取消收藏" : "点击收藏此景点";
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            return true;
        });

        // 设置预约按钮点击事件
        binding.btnReserve.setOnClickListener(v -> {
            if (!UserManager.isLoggedIn()) {
                showLoginPrompt("预约");
                return;
            }
            showReservationDialog();
        });

        // 设置导航按钮点击事件
        binding.btnNavigate.setOnClickListener(v -> startNavigation());

        // 设置推荐按钮点击事件
        binding.btnRecommend.setOnClickListener(v -> handleRecommendClick());

        // 设置推荐按钮长按提示
        binding.btnRecommend.setOnLongClickListener(v -> {
            String message = isRecommended ? "您已推荐此景点，点击取消推荐" : "点击推荐此景点给其他用户";
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            return true;
        });
    }

    /**
     * 启动百度地图导航
     */
    private void startNavigation() {
        if (travelItem == null) return;

        double latitude = travelItem.getLatitude();
        double longitude = travelItem.getLongitude();
        String locationName = travelItem.getTitle();

        try {
            BNRoutePlanNode sNode = new BNRoutePlanNode.Builder()
                    .latitude(LocationClientManager.latitude)
                    .longitude(LocationClientManager.longitude)
                    .name("百度大厦")
                    .description("百度大厦")
                    .build();
            BNRoutePlanNode eNode = new BNRoutePlanNode.Builder()
                    .latitude(latitude)
                    .longitude(longitude)
                    .name(locationName)
                    .description(locationName)
                    .build();
            List<BNRoutePlanNode> list = new ArrayList<>();
            list.add(sNode);
            list.add(eNode);
            BaiduNaviManagerFactory.getRoutePlanManager().routePlan(list,
                    IBNRoutePlanManager.RoutePlanPreference.ROUTE_PLAN_PREFERENCE_DEFAULT,
                    null, new Handler(Looper.getMainLooper()) {
                        @Override
                        public void handleMessage(Message msg) {
                            switch (msg.what) {
                                case IBNRoutePlanManager.MSG_NAVI_ROUTE_PLAN_START:
                                    Toast.makeText(requireContext(),
                                            "算路开始", Toast.LENGTH_SHORT).show();
                                    break;
                                case IBNRoutePlanManager.MSG_NAVI_ROUTE_PLAN_SUCCESS:
                                    Toast.makeText(requireContext(),
                                            "算路成功", Toast.LENGTH_SHORT).show();
                                    break;
                                case IBNRoutePlanManager.MSG_NAVI_ROUTE_PLAN_FAILED:
                                    Toast.makeText(requireContext(),
                                            "算路失败", Toast.LENGTH_SHORT).show();
                                    break;
                                case IBNRoutePlanManager.MSG_NAVI_ROUTE_PLAN_TO_NAVI:
                                    Toast.makeText(requireContext(),
                                            "算路成功准备进入导航", Toast.LENGTH_SHORT).show();
                                    Intent intent = new Intent(requireContext(),
                                            DemoGuideActivity.class);
                                    startActivity(intent);
                                    break;
                                default:
                                    // nothing
                                    break;
                            }
                        }
                    });

        } catch (Exception e) {
            Toast.makeText(requireContext(), "启动导航失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }


    /**
     * 显示预约对话框
     */
    private void showReservationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_reservation, null);

        // 获取对话框中的控件
        EditText etVisitorName = dialogView.findViewById(R.id.et_visitor_name);
        EditText etVisitorPhone = dialogView.findViewById(R.id.et_visitor_phone);
        EditText etVisitorIdCard = dialogView.findViewById(R.id.et_visitor_id_card);
        EditText etVisitorCount = dialogView.findViewById(R.id.et_visitor_count);
        EditText etSpecialRequirements = dialogView.findViewById(R.id.et_special_requirements);
        TextView tvSelectedDate = dialogView.findViewById(R.id.tv_selected_date);
        Button btnSelectDate = dialogView.findViewById(R.id.btn_select_date);

        // 预填用户信息
        String userName = UserManager.getUserFullName();
        if (userName != null && !userName.isEmpty()) {
            etVisitorName.setText(userName);
        }

        // 默认访客数量为1
        etVisitorCount.setText("1");

        final String[] selectedDate = {null};

        // 设置日期选择按钮
        btnSelectDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    requireContext(),
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        Calendar selected = Calendar.getInstance();
                        selected.set(selectedYear, selectedMonth, selectedDay);

                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                        selectedDate[0] = sdf.format(selected.getTime());
                        tvSelectedDate.setText("选择的日期：" + selectedDate[0]);
                    },
                    year, month, day);

            // 设置最小日期为今天
            datePickerDialog.getDatePicker().setMinDate(calendar.getTimeInMillis());
            datePickerDialog.show();
        });

        builder.setView(dialogView)
                .setTitle("预约参观")
                .setPositiveButton("确认预约", (dialog, which) -> {
                    // 验证输入
                    String visitorName = etVisitorName.getText().toString().trim();
                    String visitorPhone = etVisitorPhone.getText().toString().trim();
                    String visitorCountStr = etVisitorCount.getText().toString().trim();

                    if (visitorName.isEmpty()) {
                        Toast.makeText(requireContext(), "请输入访客姓名", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (visitorPhone.isEmpty()) {
                        Toast.makeText(requireContext(), "请输入联系电话", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (selectedDate[0] == null) {
                        Toast.makeText(requireContext(), "请选择预约日期", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int visitorCount;
                    try {
                        visitorCount = Integer.parseInt(visitorCountStr);
                        if (visitorCount <= 0) {
                            Toast.makeText(requireContext(), "访客数量必须大于0", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(requireContext(), "请输入有效的访客数量", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // 创建预约
                    createReservationWithApi(selectedDate[0], visitorCount, visitorName, visitorPhone,
                            etVisitorIdCard.getText().toString().trim(),
                            etSpecialRequirements.getText().toString().trim());
                })
                .setNegativeButton("取消", null)
                .show();
    }

    /**
     * 通过API创建预约
     */
    private void createReservationWithApi(String date, int visitorCount, String visitorName,
                                         String visitorPhone, String visitorIdCard, String specialRequirements) {
        Long userId = UserManager.getUserId();
        if (userId == null || travelItem == null) {
            Toast.makeText(requireContext(), "获取用户信息失败", Toast.LENGTH_SHORT).show();
            return;
        }

        System.out.println("DetailFragment: 开始创建预约 - 用户ID: " + userId + ", 景点ID: " + travelItem.getId() + ", 日期: " + date);

        ApiService apiService = ApiClient.getApiService();
        ApiService.ReservationRequest request = new ApiService.ReservationRequest(
                userId, travelItem.getId(), date, visitorCount, visitorName, visitorPhone);

        if (visitorIdCard != null && !visitorIdCard.isEmpty()) {
            request.setVisitorIdCard(visitorIdCard);
        }
        if (specialRequirements != null && !specialRequirements.isEmpty()) {
            request.setSpecialRequirements(specialRequirements);
        }

        Call<ApiService.ReservationResponse> call = apiService.createReservation(request);
        call.enqueue(new Callback<ApiService.ReservationResponse>() {
            @Override
            public void onResponse(Call<ApiService.ReservationResponse> call, Response<ApiService.ReservationResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiService.ReservationResponse reservationResponse = response.body();
                    if (reservationResponse.isSuccess()) {
                        System.out.println("DetailFragment: 预约创建成功");
                        Toast.makeText(requireContext(), "预约成功！", Toast.LENGTH_SHORT).show();
                    } else {
                        System.out.println("DetailFragment: 预约创建失败 - " + reservationResponse.getMessage());
                        Toast.makeText(requireContext(), reservationResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    System.out.println("DetailFragment: 预约请求失败 - HTTP状态码: " + response.code());
                    Toast.makeText(requireContext(), "预约失败，请重试", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiService.ReservationResponse> call, Throwable t) {
                System.out.println("DetailFragment: 预约网络错误 - " + t.getMessage());
                Toast.makeText(requireContext(), "网络错误: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * 从服务器加载用户操作状态
     */
    private void loadUserActionStatus() {
        if (!UserManager.isLoggedIn() || travelItem == null) {
            System.out.println("DetailFragment: 用户未登录或景点信息为空，跳过状态加载");
            return;
        }

        Long userId = UserManager.getUserId();
        if (userId == null) {
            System.out.println("DetailFragment: 无法获取用户ID");
            // 调试：打印UserManager的详细信息
            UserManager.debugPrintUserInfo();
            return;
        }

        System.out.println("DetailFragment: 开始加载用户操作状态 - 用户ID: " + userId + ", 景点ID: " + travelItem.getId());
        System.out.println("DetailFragment: 景点标题: " + travelItem.getTitle());

        ApiService apiService = ApiClient.getApiService();
        Call<ApiService.UserActionStatus> call = apiService.getUserActionStatus(userId, travelItem.getId());

        call.enqueue(new Callback<ApiService.UserActionStatus>() {
            @Override
            public void onResponse(Call<ApiService.UserActionStatus> call, Response<ApiService.UserActionStatus> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiService.UserActionStatus status = response.body();

                    System.out.println("DetailFragment: 收到API响应对象");
                    System.out.println("DetailFragment: status.isLiked() = " + status.isLiked());
                    System.out.println("DetailFragment: status.isFavorited() = " + status.isFavorited());
                    System.out.println("DetailFragment: status.getLikeCount() = " + status.getLikeCount());
                    System.out.println("DetailFragment: status.getFavoriteCount() = " + status.getFavoriteCount());
                    System.out.println("DetailFragment: toString() = " + status.toString());

                    isFavorite = status.isFavorited();
                    isLiked = status.isLiked();
                    likeCount = status.getLikeCount();
                    favoriteCount = status.getFavoriteCount();

                    System.out.println("DetailFragment: 赋值后的本地变量 - 已点赞: " + isLiked + ", 已收藏: " + isFavorite +
                                     ", 点赞数: " + likeCount + ", 收藏数: " + favoriteCount);

                    // 更新UI
                    updateFavoriteStatus();
                    updateLikeStatus();
                    updateStatistics();

                    // 加载推荐状态和推荐列表
                    loadRecommendationStatus();
                    loadRecommendationList();
                } else {
                    System.out.println("DetailFragment: 获取用户操作状态失败 - HTTP状态码: " + response.code());
                    if (response.errorBody() != null) {
                        try {
                            String errorBody = response.errorBody().string();
                            System.out.println("DetailFragment: 错误响应体: " + errorBody);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    // 如果获取状态失败，至少显示统计数据
                    updateStatistics();
                }
            }

            @Override
            public void onFailure(Call<ApiService.UserActionStatus> call, Throwable t) {
                // 静默失败，使用默认状态，但仍显示统计数据
                updateStatistics();
            }
        });
    }

    private void updateFavoriteStatus() {
        // 根据收藏状态设置不同的图标
        if (isFavorite) {
            binding.fabFavorite.setImageResource(R.drawable.ic_favorite_filled);
            binding.fabFavorite.setContentDescription("取消收藏");
        } else {
            binding.fabFavorite.setImageResource(R.drawable.ic_favorite_border);
            binding.fabFavorite.setContentDescription("收藏");
        }

        System.out.println("DetailFragment: 更新收藏状态 - 已收藏: " + isFavorite);
    }

    private void updateLikeStatus() {
        // 根据点赞状态设置不同的图标
        if (isLiked) {
            binding.fabLike.setImageResource(R.drawable.ic_thumb_up_filled);
            binding.fabLike.setContentDescription("取消点赞");
        } else {
            binding.fabLike.setImageResource(R.drawable.ic_thumb_up_border);
            binding.fabLike.setContentDescription("点赞");
        }

        System.out.println("DetailFragment: 更新点赞状态 - 已点赞: " + isLiked);
    }

    private void updateStatistics() {
        // 更新点赞数量显示
        String formattedLikeCount = NumberFormat.getNumberInstance(Locale.US).format(likeCount);
        binding.detailLikeCount.setText(formattedLikeCount);

        // 更新收藏数量显示
        String formattedFavoriteCount = NumberFormat.getNumberInstance(Locale.US).format(favoriteCount);
        binding.detailFavoriteCount.setText(formattedFavoriteCount);
    }

    private void toggleFavorite() {
        if (!UserManager.isLoggedIn()) {
            showLoginPrompt("收藏");
            return;
        }

        if (isProcessingFavorite) {
            Toast.makeText(requireContext(), "操作进行中，请稍候...", Toast.LENGTH_SHORT).show();
            return;
        }

        Long userId = UserManager.getUserId();
        if (userId == null || travelItem == null) {
            return;
        }

        isProcessingFavorite = true;

        ApiService apiService = ApiClient.getApiService();

        Call<ApiService.ActionResponse> call;
        String actionType;
        if (isFavorite) {
            // 当前已收藏，点击后取消收藏
            call = apiService.removeFavorite(userId, travelItem.getId());
            actionType = "取消收藏";
            System.out.println("DetailFragment: 调用取消收藏API");
        } else {
            // 当前未收藏，点击后添加收藏
            ApiService.ActionRequest request = new ApiService.ActionRequest(userId, travelItem.getId());
            call = apiService.addFavorite(request);
            actionType = "添加收藏";
            System.out.println("DetailFragment: 调用添加收藏API");
        }

        call.enqueue(new Callback<ApiService.ActionResponse>() {
            @Override
            public void onResponse(Call<ApiService.ActionResponse> call, Response<ApiService.ActionResponse> response) {
                isProcessingFavorite = false;

                if (response.isSuccessful() && response.body() != null) {
                    ApiService.ActionResponse actionResponse = response.body();
                    if (actionResponse.isSuccess()) {
                        boolean wasLiked = isFavorite;
                        isFavorite = !isFavorite;

                        // 更新收藏数量
                        if (isFavorite) {
                            favoriteCount++;
                        } else {
                            favoriteCount = Math.max(0, favoriteCount - 1);
                        }

                        updateFavoriteStatus();
                        updateStatistics();

                        // 显示操作结果
                        String resultMessage = isFavorite ? "收藏成功 ❤️" : "已取消收藏";
                        Toast.makeText(requireContext(), resultMessage, Toast.LENGTH_SHORT).show();

                        System.out.println("DetailFragment: 收藏操作成功 - 新状态: " + isFavorite + ", 收藏数: " + favoriteCount);
                    } else {
                        Toast.makeText(requireContext(), actionResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        System.out.println("DetailFragment: 收藏操作失败 - " + actionResponse.getMessage());
                    }
                } else {
                    Toast.makeText(requireContext(), "操作失败，请重试", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiService.ActionResponse> call, Throwable t) {
                isProcessingFavorite = false;
                Toast.makeText(requireContext(), "网络错误: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void toggleLike() {
        if (!UserManager.isLoggedIn()) {
            showLoginPrompt("点赞");
            return;
        }

        if (isProcessingLike) {
            Toast.makeText(requireContext(), "操作进行中，请稍候...", Toast.LENGTH_SHORT).show();
            return;
        }

        Long userId = UserManager.getUserId();
        if (userId == null || travelItem == null) {
            return;
        }

        isProcessingLike = true;

        ApiService apiService = ApiClient.getApiService();

        Call<ApiService.ActionResponse> call;
        String actionType;
        if (isLiked) {
            // 当前已点赞，点击后取消点赞
            call = apiService.removeLike(userId, travelItem.getId());
            actionType = "取消点赞";
            System.out.println("DetailFragment: 调用取消点赞API");
        } else {
            // 当前未点赞，点击后添加点赞
            ApiService.ActionRequest request = new ApiService.ActionRequest(userId, travelItem.getId());
            call = apiService.addLike(request);
            actionType = "添加点赞";
            System.out.println("DetailFragment: 调用添加点赞API");
        }

        call.enqueue(new Callback<ApiService.ActionResponse>() {
            @Override
            public void onResponse(Call<ApiService.ActionResponse> call, Response<ApiService.ActionResponse> response) {
                isProcessingLike = false;

                if (response.isSuccessful() && response.body() != null) {
                    ApiService.ActionResponse actionResponse = response.body();
                    if (actionResponse.isSuccess()) {
                        boolean wasLiked = isLiked;
                        isLiked = !isLiked;

                        // 更新点赞数量
                        if (isLiked) {
                            likeCount++;
                        } else {
                            likeCount = Math.max(0, likeCount - 1);
                        }

                        updateLikeStatus();
                        updateStatistics();

                        // 显示操作结果
                        String resultMessage = isLiked ? "点赞成功 👍" : "已取消点赞";
                        Toast.makeText(requireContext(), resultMessage, Toast.LENGTH_SHORT).show();

                        System.out.println("DetailFragment: 点赞操作成功 - 新状态: " + isLiked + ", 点赞数: " + likeCount);
                    } else {
                        Toast.makeText(requireContext(), actionResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        System.out.println("DetailFragment: 点赞操作失败 - " + actionResponse.getMessage());
                    }
                } else {
                    Toast.makeText(requireContext(), "操作失败，请重试", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiService.ActionResponse> call, Throwable t) {
                isProcessingLike = false;
                Toast.makeText(requireContext(), "网络错误: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void shareContent(String content) {
        android.content.Intent sendIntent = new android.content.Intent();
        sendIntent.setAction(android.content.Intent.ACTION_SEND);
        sendIntent.putExtra(android.content.Intent.EXTRA_TEXT, content);
        sendIntent.setType("text/plain");

        android.content.Intent shareIntent = android.content.Intent.createChooser(sendIntent, null);
        startActivity(shareIntent);
    }

    private void showLoginPrompt(String action) {
        Toast.makeText(requireContext(), "请先登录后再" + action, Toast.LENGTH_LONG).show();
        // 可以在这里添加跳转到登录页面的逻辑
        // findNavController(DetailFragment.this).navigate(R.id.navigation_login);
    }

    // ========== 推荐相关方法 ==========

    /**
     * 处理推荐按钮点击
     */
    private void handleRecommendClick() {
        if (!UserManager.isLoggedIn()) {
            showLoginPrompt("推荐");
            return;
        }

        if (isProcessingRecommendation) {
            Toast.makeText(requireContext(), "操作进行中，请稍候...", Toast.LENGTH_SHORT).show();
            return;
        }

        if (isRecommended) {
            // 已推荐，点击取消推荐
            cancelRecommendation();
        } else {
            // 未推荐，显示推荐对话框
            showRecommendationDialog();
        }
    }

    /**
     * 显示推荐对话框
     */
    private void showRecommendationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext()).inflate(android.R.layout.select_dialog_item, null);

        // 创建简单的推荐理由输入框
        EditText etReason = new EditText(requireContext());
        etReason.setHint("请输入推荐理由（可选）");
        etReason.setMaxLines(3);
        etReason.setPadding(50, 30, 50, 30);

        builder.setTitle("推荐景点")
                .setMessage("您确定要推荐这个景点吗？")
                .setView(etReason)
                .setPositiveButton("确认推荐", (dialog, which) -> {
                    String reason = etReason.getText().toString().trim();
                    createRecommendation(reason);
                })
                .setNegativeButton("取消", null)
                .show();
    }

    /**
     * 创建推荐
     */
    private void createRecommendation(String reason) {
        Long userId = UserManager.getUserId();
        if (userId == null || travelItem == null) {
            Toast.makeText(requireContext(), "获取用户信息失败", Toast.LENGTH_SHORT).show();
            return;
        }

        isProcessingRecommendation = true;

        ApiService apiService = ApiClient.getApiService();
        ApiService.RecommendationRequest request = new ApiService.RecommendationRequest(
                userId, travelItem.getId(), reason);

        Call<ApiService.RecommendationResponse> call = apiService.recommendTravel(request);
        call.enqueue(new Callback<ApiService.RecommendationResponse>() {
            @Override
            public void onResponse(Call<ApiService.RecommendationResponse> call, Response<ApiService.RecommendationResponse> response) {
                isProcessingRecommendation = false;

                if (response.isSuccessful() && response.body() != null) {
                    ApiService.RecommendationResponse recommendationResponse = response.body();
                    if (recommendationResponse.isSuccess()) {
                        isRecommended = true;
                        recommendationCount++;
                        updateRecommendationStatus();
                        updateRecommendationStatistics();
                        Toast.makeText(requireContext(), "推荐成功！", Toast.LENGTH_SHORT).show();

                        // 重新加载推荐列表
                        loadRecommendationList();
                    } else {
                        Toast.makeText(requireContext(), recommendationResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(requireContext(), "推荐失败，请重试", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiService.RecommendationResponse> call, Throwable t) {
                isProcessingRecommendation = false;
                Toast.makeText(requireContext(), "网络错误: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * 取消推荐
     */
    private void cancelRecommendation() {
        Long userId = UserManager.getUserId();
        if (userId == null || travelItem == null) {
            return;
        }

        isProcessingRecommendation = true;

        ApiService apiService = ApiClient.getApiService();
        Call<ApiService.RecommendationResponse> call = apiService.cancelRecommendation(userId, travelItem.getId());

        call.enqueue(new Callback<ApiService.RecommendationResponse>() {
            @Override
            public void onResponse(Call<ApiService.RecommendationResponse> call, Response<ApiService.RecommendationResponse> response) {
                isProcessingRecommendation = false;

                if (response.isSuccessful() && response.body() != null) {
                    ApiService.RecommendationResponse recommendationResponse = response.body();
                    if (recommendationResponse.isSuccess()) {
                        isRecommended = false;
                        recommendationCount = Math.max(0, recommendationCount - 1);
                        updateRecommendationStatus();
                        updateRecommendationStatistics();
                        Toast.makeText(requireContext(), "已取消推荐", Toast.LENGTH_SHORT).show();

                        // 重新加载推荐列表
                        loadRecommendationList();
                    } else {
                        Toast.makeText(requireContext(), recommendationResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(requireContext(), "取消推荐失败，请重试", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiService.RecommendationResponse> call, Throwable t) {
                isProcessingRecommendation = false;
                Toast.makeText(requireContext(), "网络错误: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * 加载推荐状态
     */
    private void loadRecommendationStatus() {
        if (!UserManager.isLoggedIn() || travelItem == null) {
            return;
        }

        Long userId = UserManager.getUserId();
        if (userId == null) {
            return;
        }

        ApiService apiService = ApiClient.getApiService();
        Call<Boolean> call = apiService.checkRecommendation(userId, travelItem.getId());

        call.enqueue(new Callback<Boolean>() {
            @Override
            public void onResponse(Call<Boolean> call, Response<Boolean> response) {
                if (response.isSuccessful() && response.body() != null) {
                    isRecommended = response.body();
                    updateRecommendationStatus();
                }
            }

            @Override
            public void onFailure(Call<Boolean> call, Throwable t) {
                // 静默失败
            }
        });
    }

    /**
     * 加载推荐列表和数量
     */
    private void loadRecommendationList() {
        if (travelItem == null) {
            return;
        }

        ApiService apiService = ApiClient.getApiService();

        // 加载推荐数量
        Call<Long> countCall = apiService.getTravelRecommendationCount(travelItem.getId());
        countCall.enqueue(new Callback<Long>() {
            @Override
            public void onResponse(Call<Long> call, Response<Long> response) {
                if (response.isSuccessful() && response.body() != null) {
                    recommendationCount = response.body();
                    updateRecommendationStatistics();
                }
            }

            @Override
            public void onFailure(Call<Long> call, Throwable t) {
                // 静默失败
            }
        });

        // 加载推荐列表
        Call<List<ApiService.RecommendationDetail>> listCall = apiService.getTravelRecommendations(travelItem.getId());
        listCall.enqueue(new Callback<List<ApiService.RecommendationDetail>>() {
            @Override
            public void onResponse(Call<List<ApiService.RecommendationDetail>> call, Response<List<ApiService.RecommendationDetail>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<ApiService.RecommendationDetail> recommendations = response.body();
                    updateRecommendationList(recommendations);
                }
            }

            @Override
            public void onFailure(Call<List<ApiService.RecommendationDetail>> call, Throwable t) {
                // 静默失败
            }
        });
    }

    /**
     * 更新推荐按钮状态
     */
    private void updateRecommendationStatus() {
        if (binding.btnRecommend != null) {
            if (isRecommended) {
                binding.btnRecommend.setText("已推荐 ⭐");
                binding.btnRecommend.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                        requireContext().getColor(android.R.color.holo_orange_light)));
            } else {
                binding.btnRecommend.setText("推荐 ☆");
                binding.btnRecommend.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                        requireContext().getColor(android.R.color.holo_blue_light)));
            }
        }
    }

    /**
     * 更新推荐统计显示
     */
    private void updateRecommendationStatistics() {
        if (binding.detailRecommendationCount != null) {
            String formattedCount = NumberFormat.getNumberInstance(Locale.US).format(recommendationCount);
            binding.detailRecommendationCount.setText(formattedCount);
        }
    }

    /**
     * 更新推荐列表显示
     */
    private void updateRecommendationList(List<ApiService.RecommendationDetail> recommendations) {
        if (binding.recommendationList != null) {
            binding.recommendationList.removeAllViews();

            if (recommendations.isEmpty()) {
                TextView emptyView = new TextView(requireContext());
                emptyView.setText("暂无推荐");
                emptyView.setTextColor(requireContext().getColor(android.R.color.darker_gray));
                emptyView.setPadding(20, 10, 20, 10);
                binding.recommendationList.addView(emptyView);
            } else {
                for (ApiService.RecommendationDetail detail : recommendations) {
                    if (detail.getUser() != null) {
                        TextView userView = new TextView(requireContext());
                        String userName = detail.getUser().getFullName();
                        if (userName == null || userName.isEmpty()) {
                            userName = detail.getUser().getUsername();
                        }
                        userView.setText("👤 " + userName + " 推荐了这个景点");
                        userView.setTextSize(14);
                        userView.setPadding(20, 8, 20, 8);
                        userView.setTextColor(requireContext().getColor(android.R.color.black));
                        binding.recommendationList.addView(userView);

                        // 如果有推荐理由，显示推荐理由
                        if (detail.getRecommendation() != null &&
                            detail.getRecommendation().getReason() != null &&
                            !detail.getRecommendation().getReason().isEmpty()) {
                            TextView reasonView = new TextView(requireContext());
                            reasonView.setText("💬 " + detail.getRecommendation().getReason());
                            reasonView.setTextSize(12);
                            reasonView.setPadding(40, 4, 20, 8);
                            reasonView.setTextColor(requireContext().getColor(android.R.color.darker_gray));
                            binding.recommendationList.addView(reasonView);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
