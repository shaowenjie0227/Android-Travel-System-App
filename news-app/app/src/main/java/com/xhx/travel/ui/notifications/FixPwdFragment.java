package com.xhx.travel.ui.notifications;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.blankj.utilcode.util.CacheDiskUtils;
import com.google.android.material.textfield.TextInputEditText;
import com.xhx.travel.R;
import com.xhx.travel.api.ApiClient;
import com.xhx.travel.api.ApiService;
import com.xhx.travel.databinding.FragmentFixPwdBinding;
import com.xhx.travel.utils.UserManager;

import java.util.regex.Pattern;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FixPwdFragment extends Fragment {

    private FragmentFixPwdBinding binding;
    private static final String PASSWORD_PATTERN = 
        "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=\\S+$).{8,}$";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                            ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentFixPwdBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        setupConfirmButton();

        return root;
    }

    private void setupConfirmButton() {
        binding.btnConfirm.setOnClickListener(v -> {
            if (validateInputs()) {
                changePasswordWithApi();
            }
        });
    }

    private boolean validateInputs() {
        String currentPassword = getEditTextString(binding.etCurrentPassword);
        String newPassword = getEditTextString(binding.etNewPassword);
        String confirmPassword = getEditTextString(binding.etConfirmPassword);

        // 检查是否为空
        if (TextUtils.isEmpty(currentPassword)) {
            showError("请输入当前密码");
            return false;
        }

        if (TextUtils.isEmpty(newPassword)) {
            showError("请输入新密码");
            return false;
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            showError("请确认新密码");
            return false;
        }

        // 检查两次输入的密码是否一致
        if (!newPassword.equals(confirmPassword)) {
            showError("两次输入的密码不一致");
            return false;
        }

        // 检查新密码是否与当前密码相同
        if (newPassword.equals(currentPassword)) {
            showError("新密码不能与当前密码相同");
            return false;
        }

        // 检查新密码长度
        if (newPassword.length() < 6) {
            showError("新密码长度不能少于6位");
            return false;
        }

        return true;
    }

    private void changePasswordWithApi() {
        // 检查用户是否已登录
        if (!UserManager.isLoggedIn()) {
            showError("请先登录");
            return;
        }

        Long userId = UserManager.getUserId();
        if (userId == null) {
            showError("无法获取用户信息");
            return;
        }

        String currentPassword = getEditTextString(binding.etCurrentPassword);
        String newPassword = getEditTextString(binding.etNewPassword);

        // 显示加载状态
        binding.btnConfirm.setEnabled(false);
        binding.btnConfirm.setText("修改中...");

        System.out.println("FixPwdFragment: 开始修改密码 - 用户ID: " + userId);

        ApiService apiService = ApiClient.getApiService();
        ApiService.ChangePasswordRequest request = new ApiService.ChangePasswordRequest(currentPassword, newPassword);

        Call<ApiService.ChangePasswordResponse> call = apiService.changePassword(userId, request);
        call.enqueue(new Callback<ApiService.ChangePasswordResponse>() {
            @Override
            public void onResponse(Call<ApiService.ChangePasswordResponse> call, Response<ApiService.ChangePasswordResponse> response) {
                // 恢复按钮状态
                binding.btnConfirm.setEnabled(true);
                binding.btnConfirm.setText("确认修改");

                if (response.isSuccessful() && response.body() != null) {
                    ApiService.ChangePasswordResponse changeResponse = response.body();
                    if (changeResponse.isSuccess()) {
                        System.out.println("FixPwdFragment: 密码修改成功");
                        Toast.makeText(getContext(), changeResponse.getMessage(), Toast.LENGTH_SHORT).show();

                        // 清空输入框
                        binding.etCurrentPassword.setText("");
                        binding.etNewPassword.setText("");
                        binding.etConfirmPassword.setText("");

                        // 返回上一页
                        Navigation.findNavController(binding.getRoot()).navigateUp();
                    } else {
                        System.out.println("FixPwdFragment: 密码修改失败 - " + changeResponse.getMessage());
                        showError(changeResponse.getMessage());
                    }
                } else {
                    System.out.println("FixPwdFragment: 密码修改请求失败 - HTTP状态码: " + response.code());
                    showError("修改密码失败，请重试");
                }
            }

            @Override
            public void onFailure(Call<ApiService.ChangePasswordResponse> call, Throwable t) {
                // 恢复按钮状态
                binding.btnConfirm.setEnabled(true);
                binding.btnConfirm.setText("确认修改");

                System.out.println("FixPwdFragment: 网络错误 - " + t.getMessage());
                showError("网络错误: " + t.getMessage());
            }
        });
    }

    private String getEditTextString(TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }

    private void showError(String message) {
        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}