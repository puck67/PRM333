package com.example.prm.ui.admin.users;

import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.prm.R;
import com.example.prm.models.admin.*;
import com.example.prm.network.AdminApiService;
import com.example.prm.network.RetrofitClient;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UsersFragment extends Fragment implements UserAdapter.OnUserClickListener {

    private RecyclerView rvUsers;
    private UserAdapter adapter;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private EditText etSearch;
    private ChipGroup chipGroupRoles;
    private FloatingActionButton fabAddUser;
    
    private AdminApiService adminApiService;
    private String currentRole = null;
    private String searchQuery = "";
    private int currentPage = 1;
    private static final int PAGE_SIZE = 20;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_users, container, false);

        // Initialize views
        rvUsers = view.findViewById(R.id.rv_users);
        swipeRefresh = view.findViewById(R.id.swipe_refresh);
        progressBar = view.findViewById(R.id.progress_bar);
        tvEmpty = view.findViewById(R.id.tv_empty);
        etSearch = view.findViewById(R.id.et_search);
        chipGroupRoles = view.findViewById(R.id.chip_group_roles);
        fabAddUser = view.findViewById(R.id.fab_add_user);

        // Setup RecyclerView
        rvUsers.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new UserAdapter(new ArrayList<>(), this);
        rvUsers.setAdapter(adapter);

        // Setup API
        SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", requireContext().MODE_PRIVATE);
        String token = prefs.getString("token", "");
        android.util.Log.d("UsersFragment", "Token: " + (token.isEmpty() ? "EMPTY" : "EXISTS (" + token.length() + " chars)"));
        adminApiService = RetrofitClient.getClient(token).create(AdminApiService.class);

        // Setup listeners
        setupSearchListener();
        setupRoleChips();
        swipeRefresh.setOnRefreshListener(this::loadUsers);
        fabAddUser.setOnClickListener(v -> showCreateUserDialog());

        // Load initial data
        loadUsers();

        return view;
    }

    private void setupSearchListener() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s.toString();
                currentPage = 1;
                loadUsers();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupRoleChips() {
        chipGroupRoles.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                currentRole = null;
            } else {
                int chipId = checkedIds.get(0);
                Chip chip = chipGroupRoles.findViewById(chipId);
                if (chip != null) {
                    String text = chip.getText().toString();
                    if ("All".equals(text)) {
                        currentRole = null;
                    } else {
                        currentRole = text.toUpperCase();
                    }
                }
            }
            currentPage = 1;
            loadUsers();
        });
    }

    private void loadUsers() {
        android.util.Log.d("UsersFragment", "loadUsers() called - page: " + currentPage + ", role: " + currentRole);
        showLoading(true);
        
        Call<UserListResponse> call = adminApiService.getUsers(
                currentPage,
                PAGE_SIZE,
                searchQuery.isEmpty() ? null : searchQuery,
                currentRole
        );
        
        call.enqueue(new Callback<UserListResponse>() {
            @Override
            public void onResponse(@NonNull Call<UserListResponse> call, @NonNull Response<UserListResponse> response) {
                android.util.Log.d("UsersFragment", "API Response - Code: " + response.code() + ", Success: " + response.isSuccessful());
                showLoading(false);
                swipeRefresh.setRefreshing(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    UserListResponse userResponse = response.body();
                    if (userResponse.isSuccess() && userResponse.getData() != null) {
                        List<UserDetail> users = userResponse.getData().getUsers();
                        adapter.updateUsers(users);
                        
                        if (users.isEmpty()) {
                            tvEmpty.setVisibility(View.VISIBLE);
                            rvUsers.setVisibility(View.GONE);
                        } else {
                            tvEmpty.setVisibility(View.GONE);
                            rvUsers.setVisibility(View.VISIBLE);
                        }
                    }
                } else {
                    Toast.makeText(getContext(), "Lỗi tải dữ liệu: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<UserListResponse> call, @NonNull Throwable t) {
                android.util.Log.e("UsersFragment", "API FAILED: " + t.getMessage(), t);
                showLoading(false);
                swipeRefresh.setRefreshing(false);
                Toast.makeText(getContext(), "Lỗi kết nối API: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        rvUsers.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onUserClick(UserDetail user) {
        // Navigate to UserDetailActivity
        Intent intent = new Intent(getContext(), UserDetailActivity.class);
        intent.putExtra("user", user);
        startActivity(intent);
    }

    @Override
    public void onActivateUser(UserDetail user) {
        Call<ApiResponse<Object>> call = adminApiService.activateUser(user.getUserId());
        call.enqueue(new Callback<ApiResponse<Object>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Object>> call, @NonNull Response<ApiResponse<Object>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Đã kích hoạt user", Toast.LENGTH_SHORT).show();
                    loadUsers();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<Object>> call, @NonNull Throwable t) {
                Toast.makeText(getContext(), "Lỗi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDeactivateUser(UserDetail user) {
        Call<ApiResponse<Object>> call = adminApiService.deactivateUser(user.getUserId());
        call.enqueue(new Callback<ApiResponse<Object>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Object>> call, @NonNull Response<ApiResponse<Object>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Đã vô hiệu hóa user", Toast.LENGTH_SHORT).show();
                    loadUsers();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<Object>> call, @NonNull Throwable t) {
                Toast.makeText(getContext(), "Lỗi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showCreateUserDialog() {
        Dialog dialog = new Dialog(requireContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_create_user);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        EditText etFullName = dialog.findViewById(R.id.et_full_name);
        EditText etEmail = dialog.findViewById(R.id.et_email);
        EditText etPhone = dialog.findViewById(R.id.et_phone);
        EditText etPassword = dialog.findViewById(R.id.et_password);
        EditText etAddress = dialog.findViewById(R.id.et_address);
        Button btnCancel = dialog.findViewById(R.id.btn_cancel);
        Button btnCreate = dialog.findViewById(R.id.btn_create);

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        
        btnCreate.setOnClickListener(v -> {
            String fullName = etFullName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String address = etAddress.getText().toString().trim();

            if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
                Toast.makeText(getContext(), "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }

            CreateUserRequest request = new CreateUserRequest(fullName, email, phone, password, address);
            
            Call<ApiResponse<UserDetail>> call = adminApiService.createUser(request);
            call.enqueue(new Callback<ApiResponse<UserDetail>>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse<UserDetail>> call, @NonNull Response<ApiResponse<UserDetail>> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        Toast.makeText(getContext(), "Tạo user thành công", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        loadUsers();
                    } else {
                        Toast.makeText(getContext(), "Lỗi: " + response.message(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse<UserDetail>> call, @NonNull Throwable t) {
                    Toast.makeText(getContext(), "Lỗi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }
}
