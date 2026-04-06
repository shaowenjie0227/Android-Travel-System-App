package com.xhx.travel.ui.notifications;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.blankj.utilcode.util.CacheDiskUtils;
import com.xhx.travel.R;
import com.xhx.travel.databinding.FragmentNotificationsBinding;

public class NotificationsFragment extends Fragment {

    private FragmentNotificationsBinding binding;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentNotificationsBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        setupUserInfo();
        setupClickListeners();

        return root;
    }

    private void setupUserInfo() {
        String string = CacheDiskUtils.getInstance().getString("userName", "未登录");
        binding.tvUsername.setText(string);
    }

    private void setupClickListeners() {
        // 收藏
        binding.llFavorites.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.navigation_favorites)
        );

        // 历史记录
        binding.llHistory.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.navigation_history)
        );

        // 点赞
        binding.llLikes.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.navigation_likes)
        );

        // 我的预约
        binding.llReservations.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.navigation_my_reservations)
        );

        // 修改密码
        binding.llChangePassword.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.navigation_fix_pwd)
        );

        // 退出登录
        binding.llLogout.setOnClickListener(v -> {
            // 清除用户登录状态
            CacheDiskUtils.getInstance().remove("userName");
            CacheDiskUtils.getInstance().remove("pwd");
            Toast.makeText(getContext(), "退出登录", Toast.LENGTH_SHORT).show();
            Navigation.findNavController(v).navigate(R.id.navigation_login);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}