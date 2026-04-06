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

import com.blankj.utilcode.util.CacheDiskUtils;
import com.xhx.travel.R;
import com.xhx.travel.api.ApiClient;
import com.xhx.travel.api.ApiService;
import com.xhx.travel.bean.BaseResp;
import com.xhx.travel.databinding.FragmentLoginBinding;
import com.xhx.travel.utils.UserManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginFragment extends Fragment {

    private FragmentLoginBinding binding;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {


        binding = FragmentLoginBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = binding.edInputName.getText().toString().trim();
                String password = binding.edInputPwd.getText().toString().trim();

                if (username.isEmpty() || password.isEmpty()) {
                    Toast.makeText(getActivity(), "请输入用户名和密码", Toast.LENGTH_SHORT).show();
                    return;
                }

                // 显示加载状态
                binding.btnLogin.setEnabled(false);
                binding.btnLogin.setText("登录中...");

                // 调用后端API登录
                loginWithApi(username, password);
            }
        });

        binding.tvRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                findNavController(LoginFragment.this).navigate(R.id.navigation_register);
            }
        });
    }

    private void loginWithApi(String username, String password) {
        ApiService apiService = ApiClient.getApiService();
        ApiService.LoginRequest loginRequest = new ApiService.LoginRequest(username, password);

        Call<BaseResp<ApiService.User>> call = apiService.login(loginRequest);
        call.enqueue(new Callback<BaseResp<ApiService.User>>() {
            @Override
            public void onResponse(Call<BaseResp<ApiService.User>> call, Response<BaseResp<ApiService.User>> response) {
                // 恢复按钮状态
                binding.btnLogin.setEnabled(true);
                binding.btnLogin.setText("登录");

                if (response.isSuccessful() && response.body() != null) {
                    BaseResp<ApiService.User> baseResp = response.body();
                    if (baseResp.isSuccess() && baseResp.getData() != null) {
                        ApiService.User user = baseResp.getData();

                        // 使用UserManager保存用户信息
                        UserManager.saveUserInfo(user);

                        Toast.makeText(getActivity(), "登录成功", Toast.LENGTH_SHORT).show();

                        // 跳转到主页
                        findNavController(LoginFragment.this).navigate(R.id.navigation_home);
                    } else {
                        Toast.makeText(getActivity(), baseResp.getMessage() != null ? baseResp.getMessage() : "登录失败", Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(getActivity(), "登录失败，请检查网络连接", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<BaseResp<ApiService.User>> call, Throwable t) {
                // 恢复按钮状态
                binding.btnLogin.setEnabled(true);
                binding.btnLogin.setText("登录");

                Toast.makeText(getActivity(), "网络连接失败: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}