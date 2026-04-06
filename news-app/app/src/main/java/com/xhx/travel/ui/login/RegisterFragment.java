package com.xhx.travel.ui.login;

import static androidx.navigation.fragment.FragmentKt.findNavController;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.blankj.utilcode.util.ToastUtils;
import com.xhx.travel.R;
import com.xhx.travel.api.ApiClient;
import com.xhx.travel.api.ApiService;
import com.xhx.travel.bean.BaseResp;
import com.xhx.travel.databinding.FragmentRegisterBinding;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterFragment extends Fragment {

    private FragmentRegisterBinding binding;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        binding = FragmentRegisterBinding.inflate(inflater, container, false);
        View root = binding.getRoot();
        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String userName = binding.edInputName.getText().toString().trim();
                String pwd = binding.edInputPwd.getText().toString().trim();
                String againPwd = binding.edInputAgainPwd.getText().toString().trim();

                // 基本验证
                if (userName.isEmpty() || pwd.isEmpty() || againPwd.isEmpty()) {
                    ToastUtils.showLong("请完善信息");
                    return;
                }

                if (!pwd.equals(againPwd)) {
                    ToastUtils.showLong("两次密码不一致");
                    return;
                }

                if (pwd.length() < 6) {
                    ToastUtils.showLong("密码长度至少6位");
                    return;
                }

                // 显示加载状态
                binding.btnRegister.setEnabled(false);
                binding.btnRegister.setText("注册中...");

                // 调用后端API注册
                registerWithApi(userName, pwd);
            }
        });
    }

    private void registerWithApi(String username, String password) {
        ApiService apiService = ApiClient.getApiService();

        // 创建注册请求，使用用户名作为邮箱和全名的默认值
        String email = username + "@example.com"; // 临时邮箱
        String fullName = username; // 使用用户名作为全名
        String phone = ""; // 空电话号码

        ApiService.RegisterRequest registerRequest = new ApiService.RegisterRequest(username, password, email, fullName, phone);

        Call<ApiService.User> call = apiService.register(registerRequest);
        call.enqueue(new Callback<ApiService.User>() {
            @Override
            public void onResponse(Call<ApiService.User> call, Response<ApiService.User> response) {
                // 恢复按钮状态
                binding.btnRegister.setEnabled(true);
                binding.btnRegister.setText("注册");

                if (response.isSuccessful() && response.body() != null) {
                    ApiService.User user = response.body();
                    Toast.makeText(requireActivity(), "注册成功，欢迎 " + user.getUsername(), Toast.LENGTH_SHORT).show();
                    findNavController(RegisterFragment.this).popBackStack();
                } else {
                    // 处理错误响应
                    String errorMessage = "注册失败";
                    if (response.code() == 400) {
                        errorMessage = "用户名已存在或信息不完整";
                    } else if (response.code() == 500) {
                        errorMessage = "服务器错误，请稍后重试";
                    }

                    if (response.errorBody() != null) {
                        try {
                            String errorBody = response.errorBody().string();
                            if (errorBody.contains("用户名已存在")) {
                                errorMessage = "用户名已存在，请换一个用户名";
                            } else if (errorBody.contains("邮箱已存在")) {
                                errorMessage = "邮箱已存在，请换一个邮箱";
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    Toast.makeText(requireActivity(), errorMessage, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ApiService.User> call, Throwable t) {
                // 恢复按钮状态
                binding.btnRegister.setEnabled(true);
                binding.btnRegister.setText("注册");

                Toast.makeText(requireActivity(), "网络连接失败: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
