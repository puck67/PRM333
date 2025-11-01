package com.example.prm.ui.technician;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import android.app.Dialog;
import android.view.Window;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.prm.R;
import com.example.prm.databinding.ActivityTechnicianBookingDetailBinding;
import com.example.prm.models.ApiResponse;
import com.example.prm.models.BookingDetailResponse;
import com.example.prm.models.BookingResponse;
import com.example.prm.models.ChargesResponse;
import com.example.prm.models.ChecklistInitResponse;
import com.example.prm.models.ChecklistResponse;
import com.example.prm.models.ChecklistResultItem;
import com.example.prm.models.InvoiceResponse;
import com.example.prm.models.PaymentLinkResponse;
import com.example.prm.models.Service;
import com.example.prm.models.ServiceTemplate;
import com.example.prm.models.ServiceTemplateItem;
import com.example.prm.models.ServiceTemplateItemsResponse;
import com.example.prm.models.ServiceTemplateResponse;
import com.example.prm.models.TechnicianBooking;
import com.example.prm.models.UpdateBookingStatusRequest;
import com.example.prm.models.ChecklistItemWithStatus;
import com.example.prm.models.PartPhoto;
import com.example.prm.network.ApiClient;
import com.example.prm.network.BookingApiService;
import com.example.prm.network.ServiceApiService;
import com.example.prm.network.TechnicianApiService;
import com.example.prm.utils.PhotoStorageManager;

import java.io.File;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class TechnicianBookingDetailActivity extends AppCompatActivity {
    
    private ActivityTechnicianBookingDetailBinding binding;
    private TechnicianApiService technicianApiService;
    private ServiceApiService serviceApiService;
    private BookingApiService bookingApiService;
    private String token;
    private int bookingId;
    private int serviceId;
    private BookingDetailResponse currentBooking;
    private PhotoStorageManager photoStorageManager;
    
    // Camera
    private Uri currentPhotoUri;
    private int currentPartId;
    private int currentPosition;
    private boolean isBeforePhoto;
    private ServiceChecklistAdapter currentAdapter;
    
    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
        new ActivityResultContracts.StartActivityForResult(),
        result -> {
            if (result.getResultCode() == RESULT_OK && currentPhotoUri != null) {
                handleCameraResult();
            }
        }
    );
    
    private final ActivityResultLauncher<String> permissionLauncher = registerForActivityResult(
        new ActivityResultContracts.RequestPermission(),
        isGranted -> {
            if (isGranted) {
                openCamera();
            } else {
                Toast.makeText(this, "Cần cấp quyền camera để chụp ảnh", Toast.LENGTH_SHORT).show();
            }
        }
    );
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTechnicianBookingDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        setupApiService();
        loadUserData();
        getIntentData();
        setupViews();
        loadBookingDetail();
        
        // Initialize photo storage
        photoStorageManager = new PhotoStorageManager(this);
    }
    
    private void setupApiService() {
        Retrofit retrofit = ApiClient.getClient();
        technicianApiService = retrofit.create(TechnicianApiService.class);
        serviceApiService = retrofit.create(ServiceApiService.class);
        bookingApiService = retrofit.create(BookingApiService.class);
    }
    
    private void loadUserData() {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        token = "Bearer " + prefs.getString("token", "");
    }
    
    private void getIntentData() {
        Intent intent = getIntent();
        bookingId = intent.getIntExtra("booking_id", 0);
        serviceId = intent.getIntExtra("service_id", 0);
    }
    
    private void setupViews() {
        // Back button
        binding.btnBack.setOnClickListener(v -> finish());
        
        // Call customer button
        binding.btnCallCustomer.setOnClickListener(v -> callCustomer());
        
        // Start/Complete work button
        binding.btnStartWork.setOnClickListener(v -> startWork());
        binding.btnCompleteWork.setOnClickListener(v -> completeWork());
        
        // Service card click listener
        binding.cardService.setOnClickListener(v -> showServiceChecklist());
        
        // Invoice buttons
        binding.btnViewInvoice.setOnClickListener(v -> viewInvoiceDetail());
        binding.btnCreatePaymentLink.setOnClickListener(v -> createPaymentLink());
    }
    
    private void loadBookingDetail() {
        if (bookingId == 0) {
            showError("Không tìm thấy thông tin booking");
            return;
        }
        
        showLoading(true);
        
        // Load booking detail
        technicianApiService.getBookingDetail(token, bookingId)
                .enqueue(new Callback<ApiResponse<BookingDetailResponse>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<BookingDetailResponse>> call,
                                         Response<ApiResponse<BookingDetailResponse>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            ApiResponse<BookingDetailResponse> apiResponse = response.body();
                            if (apiResponse.isSuccess()) {
                                currentBooking = apiResponse.getData();
                                updateBookingInfo();
                                
                                // Defer non-critical API call để UI render nhanh hơn
                                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                                    loadServiceDetail();
                                }, 300);
                            } else {
                                showError(apiResponse.getMessage());
                                showLoading(false);
                            }
                        } else {
                            showError("Lỗi khi tải chi tiết booking");
                            showLoading(false);
                        }
                    }
                    
                    @Override
                    public void onFailure(Call<ApiResponse<BookingDetailResponse>> call, Throwable t) {
                        showError("Lỗi kết nối: " + t.getMessage());
                        showLoading(false);
                    }
                });
    }
    
    private void updateBookingInfo() {
        if (currentBooking != null) {
            // Booking info
            String bookingCode = String.format("BK%04d", currentBooking.getBookingId());
            binding.tvBookingCode.setText("Mã booking: " + bookingCode);
            binding.tvBookingStatus.setText("Trạng thái: " + getVietnameseStatus(currentBooking.getStatus()));
            
            // Customer info
            binding.tvCustomerName.setText(currentBooking.getCustomerName());
            binding.tvCustomerPhone.setText(currentBooking.getCustomerPhone());
            binding.tvCustomerEmail.setText(currentBooking.getCustomerEmail());
            
            // Vehicle info
            binding.tvVehicleInfo.setText(currentBooking.getVehicleModel());
            binding.tvVehiclePlate.setText("Biển số: " + currentBooking.getVehicleLicensePlate());
            
            // Service info
            binding.tvServiceName.setText(currentBooking.getServiceName());
            binding.tvServicePrice.setText("Giá: " + formatPrice(currentBooking.getServicePrice()) + " VNĐ");
            
            // Make service card clickable to show checklist
            binding.cardService.setOnClickListener(v -> showServiceChecklist());
            
            // Time info
            binding.tvBookingDate.setText("Ngày: " + currentBooking.getBookingDate());
            binding.tvSlotTime.setText("Giờ: " + currentBooking.getSlotTime());
            
            // Note
            String note = currentBooking.getNote();
            if (note != null && !note.isEmpty()) {
                binding.tvNote.setText(note);
                binding.cardNote.setVisibility(View.VISIBLE);
            } else {
                binding.cardNote.setVisibility(View.GONE);
            }
            
            // Update button states based on status
            updateButtonStates(currentBooking.getStatus());
            
            // Auto-load invoice/charges cho COMPLETED hoặc PAID bookings
            if ("COMPLETED".equals(currentBooking.getStatus()) || "PAID".equals(currentBooking.getStatus())) {
                binding.cardInvoice.setVisibility(View.VISIBLE);
                loadInvoiceInfo(); // Tự động load ngay
            }
        }
    }
    
    private void loadServiceDetail() {
        if (serviceId == 0) return;
        
        serviceApiService.getServiceById(token, serviceId)
                .enqueue(new Callback<ApiResponse<Service>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<Service>> call,
                                         Response<ApiResponse<Service>> response) {
                        showLoading(false);
                        
                        if (response.isSuccessful() && response.body() != null) {
                            ApiResponse<Service> apiResponse = response.body();
                            if (apiResponse.isSuccess()) {
                                Service service = apiResponse.getData();
                                updateServiceDetail(service);
                            }
                        }
                    }
                    
                    @Override
                    public void onFailure(Call<ApiResponse<Service>> call, Throwable t) {
                        showLoading(false);
                    }
                });
    }
    
    private void updateServiceDetail(Service service) {
        if (service != null) {
            binding.tvServiceDescription.setText(service.getDescription());
            binding.tvServiceDuration.setText("Thời gian: " + service.getDuration() + " phút");
            
            // Hiển thị checklist nếu có
            String tasks = service.getServiceTasks();
            if (tasks != null && !tasks.isEmpty()) {
                binding.tvServiceTasks.setText(tasks);
                binding.cardServiceTasks.setVisibility(View.VISIBLE);
            } else {
                binding.cardServiceTasks.setVisibility(View.GONE);
            }
            
            // Calculate and display replacement cost
            calculateAndDisplayReplacementCost();
        }
    }
    
    private void updateButtonStates(String status) {
        if (status == null) return;
        
        switch (status.toUpperCase()) {
            case "PENDING":
                // Chưa bắt đầu - hiện nút "Bắt đầu"
                binding.btnStartWork.setVisibility(View.VISIBLE);
                binding.btnCompleteWork.setVisibility(View.GONE);
                binding.btnCallCustomer.setVisibility(View.VISIBLE);
                break;
            case "CONFIRMED":
                // Đã bắt đầu (confirmed by technician) - hiện nút "Hoàn thành"
                binding.btnStartWork.setVisibility(View.GONE);
                binding.btnCompleteWork.setVisibility(View.VISIBLE);
                binding.btnCallCustomer.setVisibility(View.VISIBLE);
                break;
            case "COMPLETED":
            case "CANCELLED":
                // Đã xong hoặc hủy - ẩn tất cả action buttons
                binding.btnStartWork.setVisibility(View.GONE);
                binding.btnCompleteWork.setVisibility(View.GONE);
                binding.btnCallCustomer.setVisibility(View.GONE);
                break;
            default:
                binding.btnStartWork.setVisibility(View.GONE);
                binding.btnCompleteWork.setVisibility(View.GONE);
                binding.btnCallCustomer.setVisibility(View.VISIBLE);
        }
    }
    
    private void callCustomer() {
        if (currentBooking != null && currentBooking.getCustomerPhone() != null) {
            String phone = currentBooking.getCustomerPhone();
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:" + phone));
            startActivity(intent);
        }
    }
    
    private void startWork() {
        // Update booking to CONFIRMED and init checklist
        updateBookingStatus("CONFIRMED");
    }
    
    private void completeWork() {
        updateBookingStatus("COMPLETED");
    }
    
    private void updateBookingStatus(String newStatus) {
        // Show loading
        showLoading(true);
        
        // Create request
        UpdateBookingStatusRequest request = new UpdateBookingStatusRequest(newStatus);
        
        // Call API
        bookingApiService.updateBookingStatus(token, bookingId, request)
            .enqueue(new Callback<ApiResponse<BookingResponse>>() {
                @Override
                public void onResponse(Call<ApiResponse<BookingResponse>> call, 
                                       Response<ApiResponse<BookingResponse>> response) {
                    showLoading(false);
                    
                    if (response.isSuccessful() && response.body() != null) {
                        // Success
                        Toast.makeText(TechnicianBookingDetailActivity.this, 
                            "Đã cập nhật trạng thái thành " + getVietnameseStatus(newStatus), 
                            Toast.LENGTH_SHORT).show();
                        
                        // Reload booking detail để hiển thị invoice khi COMPLETED
                        if ("COMPLETED".equals(newStatus)) {
                            loadBookingDetail();
                        } else {
                            // Update UI for other statuses
                            currentBooking.setStatus(newStatus);
                            binding.tvBookingStatus.setText("Trạng thái: " + getVietnameseStatus(newStatus));
                            updateButtonStates(newStatus);
                            
                            // Init checklist if changing to CONFIRMED (technician started work)
                            if ("CONFIRMED".equals(newStatus)) {
                                initChecklistIfNeeded();
                            }
                        }
                    } else {
                        // API error
                        String errorMessage = "Không thể cập nhật trạng thái";
                        try {
                            if (response.errorBody() != null) {
                                String errorBody = response.errorBody().string();
                                // Parse error message if needed
                                errorMessage += ": " + response.code();
                            }
                        } catch (Exception e) {
                            errorMessage += ": " + response.code();
                        }
                        
                        Toast.makeText(TechnicianBookingDetailActivity.this, 
                            errorMessage, Toast.LENGTH_LONG).show();
                    }
                }
                
                @Override
                public void onFailure(Call<ApiResponse<BookingResponse>> call, Throwable t) {
                    showLoading(false);
                    Toast.makeText(TechnicianBookingDetailActivity.this, 
                        "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
    }
    
    private String getVietnameseStatus(String status) {
        if (status == null) return "Không xác định";
        
        switch (status.toUpperCase()) {
            case "PENDING":
                return "Chờ xử lý";
            case "CONFIRMED":
                return "Đang thực hiện"; // Technician đã bắt đầu
            case "COMPLETED":
                return "Hoàn thành";
            case "CANCELLED":
                return "Đã hủy";
            default:
                return status;
        }
    }
    
    private String formatPrice(double price) {
        return String.format("%,.0f", price);
    }
    
    private void showLoading(boolean isLoading) {
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.scrollView.setVisibility(isLoading ? View.GONE : View.VISIBLE);
    }
    
    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
    
    private void showServiceChecklist() {
        if (serviceId == 0) {
            showError("Không tìm thấy thông tin dịch vụ");
            return;
        }
        
        // Tạo dialog
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_service_checklist);
        dialog.getWindow().setLayout(
            (int) (getResources().getDisplayMetrics().widthPixels * 0.9),
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        );
        
        // Setup views
        android.widget.TextView tvDialogTitle = dialog.findViewById(R.id.tvDialogTitle);
        android.widget.TextView tvDialogSubtitle = dialog.findViewById(R.id.tvDialogSubtitle);
        android.widget.ImageView btnCloseDialog = dialog.findViewById(R.id.btnCloseDialog);
        android.widget.ProgressBar progressBar = dialog.findViewById(R.id.progressBarChecklist);
        androidx.recyclerview.widget.RecyclerView recyclerView = dialog.findViewById(R.id.recyclerViewChecklist);
        android.widget.TextView tvEmpty = dialog.findViewById(R.id.tvEmptyChecklist);
        android.widget.Button btnCompleteChecklist = dialog.findViewById(R.id.btnCompleteChecklist);
        
        // Setup RecyclerView với listener
        ServiceChecklistAdapter[] adapterHolder = new ServiceChecklistAdapter[1];
        adapterHolder[0] = new ServiceChecklistAdapter(
            (partId, result) -> {
                // Gọi API đánh giá part
                evaluatePart(partId, result, dialog);
                // Reload checklist after evaluation
                if (adapterHolder[0] != null) {
                    loadChecklistData(dialog, adapterHolder[0]);
                }
            },
            new ServiceChecklistAdapter.OnPhotoClickListener() {
                @Override
                public void onTakePhotoBefore(int partId, int position) {
                    currentPartId = partId;
                    currentPosition = position;
                    isBeforePhoto = true;
                    currentAdapter = adapterHolder[0];
                    checkCameraPermissionAndOpen();
                }
                
                @Override
                public void onTakePhotoAfter(int partId, int position) {
                    currentPartId = partId;
                    currentPosition = position;
                    isBeforePhoto = false;
                    currentAdapter = adapterHolder[0];
                    checkCameraPermissionAndOpen();
                }
            }
        );
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapterHolder[0]);
        
        ServiceChecklistAdapter adapter = adapterHolder[0];
        adapter.setPhotoStorageManager(photoStorageManager);
        adapter.setBookingId(bookingId);
        
        // Close button
        btnCloseDialog.setOnClickListener(v -> dialog.dismiss());
        
        // Complete checklist button
        btnCompleteChecklist.setOnClickListener(v -> {
            completeChecklist(dialog);
        });
        
        // Load checklist data
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        tvEmpty.setVisibility(View.GONE);
        
        // Load checklist data first
        loadChecklistData(dialog, adapter);
        
        dialog.show();
    }
    
    private void showServiceChecklistOld() {
        if (serviceId == 0) {
            showError("Không tìm thấy thông tin dịch vụ");
            return;
        }
        
        // Tạo dialog
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_service_checklist);
        dialog.getWindow().setLayout(
            (int) (getResources().getDisplayMetrics().widthPixels * 0.9),
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        );
        
        // Setup views
        android.widget.TextView tvDialogTitle = dialog.findViewById(R.id.tvDialogTitle);
        android.widget.TextView tvDialogSubtitle = dialog.findViewById(R.id.tvDialogSubtitle);
        android.widget.ImageView btnCloseDialog = dialog.findViewById(R.id.btnCloseDialog);
        android.widget.ProgressBar progressBar = dialog.findViewById(R.id.progressBarChecklist);
        androidx.recyclerview.widget.RecyclerView recyclerView = dialog.findViewById(R.id.recyclerViewChecklist);
        android.widget.TextView tvEmpty = dialog.findViewById(R.id.tvEmptyChecklist);
        
        // Use array holder for lambda reference
        ServiceChecklistAdapter[] adapterHolder2 = new ServiceChecklistAdapter[1];
        adapterHolder2[0] = new ServiceChecklistAdapter(
            (partId, result) -> {
                evaluatePart(partId, result, dialog);
            },
            new ServiceChecklistAdapter.OnPhotoClickListener() {
                @Override
                public void onTakePhotoBefore(int partId, int position) {
                    currentPartId = partId;
                    currentPosition = position;
                    isBeforePhoto = true;
                    currentAdapter = adapterHolder2[0];
                    checkCameraPermissionAndOpen();
                }
                
                @Override
                public void onTakePhotoAfter(int partId, int position) {
                    currentPartId = partId;
                    currentPosition = position;
                    isBeforePhoto = false;
                    currentAdapter = adapterHolder2[0];
                    checkCameraPermissionAndOpen();
                }
            }
        );
        
        ServiceChecklistAdapter adapter = adapterHolder2[0];
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
        adapter.setPhotoStorageManager(photoStorageManager);
        adapter.setBookingId(bookingId);
        
        btnCloseDialog.setOnClickListener(v -> dialog.dismiss());
        
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        tvEmpty.setVisibility(View.GONE);
        
        // Step 1: Get template by serviceId
        technicianApiService.getServiceTemplates(token, serviceId)
            .enqueue(new Callback<ServiceTemplateResponse>() {
                @Override
                public void onResponse(Call<ServiceTemplateResponse> call, Response<ServiceTemplateResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        ServiceTemplateResponse templateResponse = response.body();
                        android.util.Log.d("ChecklistDebug", "Total templates: " + (templateResponse.getItems() != null ? templateResponse.getItems().size() : 0));
                        
                        if (templateResponse.getItems() != null && !templateResponse.getItems().isEmpty()) {
                            ServiceTemplate template = templateResponse.getItems().get(0);
                            android.util.Log.d("ChecklistDebug", "Template ID: " + template.getTemplateId() + ", Name: " + template.getTemplateName());
                            
                            if (template.getTemplateId() > 0) {
                                tvDialogSubtitle.setText(template.getTemplateName());
                                // Step 2: Get checklist items
                                loadChecklistItems(template.getTemplateId(), adapter, progressBar, recyclerView, tvEmpty);
                            } else {
                                progressBar.setVisibility(View.GONE);
                                tvEmpty.setVisibility(View.VISIBLE);
                                tvEmpty.setText("Template không hợp lệ (ID = 0)");
                            }
                        } else {
                            progressBar.setVisibility(View.GONE);
                            tvEmpty.setVisibility(View.VISIBLE);
                            tvEmpty.setText("Dịch vụ này chưa có checklist");
                        }
                    } else {
                        progressBar.setVisibility(View.GONE);
                        tvEmpty.setVisibility(View.VISIBLE);
                        tvEmpty.setText("Không thể tải checklist: " + response.code());
                    }
                }
                
                @Override
                public void onFailure(Call<ServiceTemplateResponse> call, Throwable t) {
                    progressBar.setVisibility(View.GONE);
                    tvEmpty.setVisibility(View.VISIBLE);
                    tvEmpty.setText("Lỗi kết nối: " + t.getMessage());
                }
            });
        
        dialog.show();
    }
    
    private void loadChecklistItems(int templateId, ServiceChecklistAdapter adapter, 
                                   android.widget.ProgressBar progressBar,
                                   androidx.recyclerview.widget.RecyclerView recyclerView,
                                   android.widget.TextView tvEmpty) {
        technicianApiService.getTemplateItems(token, templateId)
            .enqueue(new Callback<ServiceTemplateItemsResponse>() {
                @Override
                public void onResponse(Call<ServiceTemplateItemsResponse> call, Response<ServiceTemplateItemsResponse> response) {
                    progressBar.setVisibility(View.GONE);
                    
                    if (response.isSuccessful() && response.body() != null) {
                        ServiceTemplateItemsResponse itemsResponse = response.body();
                        if (itemsResponse.getItems() != null && !itemsResponse.getItems().isEmpty()) {
                            adapter.setItems(itemsResponse.getItems());
                            recyclerView.setVisibility(View.VISIBLE);
                        } else {
                            tvEmpty.setVisibility(View.VISIBLE);
                            tvEmpty.setText("Checklist chưa có phụ tùng nào");
                        }
                    } else {
                        tvEmpty.setVisibility(View.VISIBLE);
                        tvEmpty.setText("Không thể tải danh sách phụ tùng");
                    }
                }
                
                @Override
                public void onFailure(Call<ServiceTemplateItemsResponse> call, Throwable t) {
                    progressBar.setVisibility(View.GONE);
                    tvEmpty.setVisibility(View.VISIBLE);
                    tvEmpty.setText("Lỗi kết nối: " + t.getMessage());
                }
            });
    }
    
    private void loadChecklistData(Dialog dialog, ServiceChecklistAdapter adapter) {
        android.widget.ProgressBar progressBar = dialog.findViewById(R.id.progressBarChecklist);
        androidx.recyclerview.widget.RecyclerView recyclerView = dialog.findViewById(R.id.recyclerViewChecklist);
        android.widget.TextView tvEmpty = dialog.findViewById(R.id.tvEmptyChecklist);
        android.widget.Button btnCompleteChecklist = dialog.findViewById(R.id.btnCompleteChecklist);
        
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        tvEmpty.setVisibility(View.GONE);
        
        // First, get the checklist status
        technicianApiService.getChecklist(token, bookingId)
            .enqueue(new Callback<ChecklistResponse>() {
                @Override
                public void onResponse(Call<ChecklistResponse> call, Response<ChecklistResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        ChecklistResponse checklist = response.body();
                        
                        // Update adapter with checklist completed status
                        adapter.setChecklistCompleted(checklist.isCompleted());
                        
                        // Debug log
                        Log.d("ChecklistButton", "canComplete: " + checklist.canComplete() + 
                              ", isCompleted: " + checklist.isCompleted() + 
                              ", total: " + checklist.getTotalItems() + 
                              ", checked: " + checklist.getCheckedItemsCount());
                        
                        // Show/hide complete button và update state
                        if (checklist.isCompleted()) {
                            // Đã hoàn thành - hiển thị nút nhưng disabled
                            btnCompleteChecklist.setVisibility(View.VISIBLE);
                            btnCompleteChecklist.setText("ĐÃ KIỂM TRA XONG");
                            btnCompleteChecklist.setEnabled(false);
                            btnCompleteChecklist.setAlpha(0.5f);
                            Log.d("ChecklistButton", "Button DISABLED - Already completed");
                        } else if (checklist.canComplete()) {
                            // Có thể hoàn thành - hiển thị nút enabled
                            btnCompleteChecklist.setVisibility(View.VISIBLE);
                            btnCompleteChecklist.setText("HOÀN THÀNH KIỂM TRA");
                            btnCompleteChecklist.setEnabled(true);
                            btnCompleteChecklist.setAlpha(1.0f);
                            Log.d("ChecklistButton", "Button VISIBLE and ENABLED");
                        } else {
                            // Chưa check hết - ẩn nút
                            btnCompleteChecklist.setVisibility(View.GONE);
                            Log.d("ChecklistButton", "Button GONE - canComplete: " + 
                                  checklist.canComplete() + ", isCompleted: " + checklist.isCompleted());
                        }
                        
                        // Now load template and merge with results
                        loadTemplateAndMerge(dialog, adapter, checklist);
                    } else {
                        // Checklist might not exist yet, just load template
                        loadTemplateOnly(dialog, adapter);
                    }
                }
                
                @Override
                public void onFailure(Call<ChecklistResponse> call, Throwable t) {
                    // On failure, try to load template only
                    loadTemplateOnly(dialog, adapter);
                }
            });
    }
    
    private void loadTemplateOnly(Dialog dialog, ServiceChecklistAdapter adapter) {
        android.widget.ProgressBar progressBar = dialog.findViewById(R.id.progressBarChecklist);
        androidx.recyclerview.widget.RecyclerView recyclerView = dialog.findViewById(R.id.recyclerViewChecklist);
        android.widget.TextView tvEmpty = dialog.findViewById(R.id.tvEmptyChecklist);
        
        technicianApiService.getServiceTemplates(token, serviceId)
            .enqueue(new Callback<ServiceTemplateResponse>() {
                @Override
                public void onResponse(Call<ServiceTemplateResponse> call, Response<ServiceTemplateResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        ServiceTemplateResponse templateResponse = response.body();
                        if (templateResponse.getItems() != null && !templateResponse.getItems().isEmpty()) {
                            ServiceTemplate firstTemplate = templateResponse.getItems().get(0);
                            loadTemplateItems(dialog, adapter, firstTemplate.getTemplateId());
                        } else {
                            progressBar.setVisibility(View.GONE);
                            tvEmpty.setVisibility(View.VISIBLE);
                            tvEmpty.setText("Không có template checklist");
                        }
                    } else {
                        progressBar.setVisibility(View.GONE);
                        tvEmpty.setVisibility(View.VISIBLE);
                        tvEmpty.setText("Không thể tải template");
                    }
                }
                
                @Override
                public void onFailure(Call<ServiceTemplateResponse> call, Throwable t) {
                    progressBar.setVisibility(View.GONE);
                    tvEmpty.setVisibility(View.VISIBLE);
                    tvEmpty.setText("Lỗi kết nối: " + t.getMessage());
                }
            });
    }
    
    private void loadTemplateAndMerge(Dialog dialog, ServiceChecklistAdapter adapter, ChecklistResponse checklist) {
        technicianApiService.getServiceTemplates(token, serviceId)
            .enqueue(new Callback<ServiceTemplateResponse>() {
                @Override
                public void onResponse(Call<ServiceTemplateResponse> call, Response<ServiceTemplateResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        ServiceTemplateResponse templateResponse = response.body();
                        if (templateResponse.getItems() != null && !templateResponse.getItems().isEmpty()) {
                            ServiceTemplate firstTemplate = templateResponse.getItems().get(0);
                            loadTemplateItemsAndMerge(dialog, adapter, firstTemplate.getTemplateId(), checklist);
                        }
                    }
                }
                
                @Override
                public void onFailure(Call<ServiceTemplateResponse> call, Throwable t) {
                    // Use checklist items even if template fails
                    displayChecklistItems(dialog, adapter, checklist);
                }
            });
    }
    
    private void loadTemplateItems(Dialog dialog, ServiceChecklistAdapter adapter, int templateId) {
        android.widget.ProgressBar progressBar = dialog.findViewById(R.id.progressBarChecklist);
        androidx.recyclerview.widget.RecyclerView recyclerView = dialog.findViewById(R.id.recyclerViewChecklist);
        android.widget.TextView tvEmpty = dialog.findViewById(R.id.tvEmptyChecklist);
        
        technicianApiService.getTemplateItems(token, templateId)
            .enqueue(new Callback<ServiceTemplateItemsResponse>() {
                @Override
                public void onResponse(Call<ServiceTemplateItemsResponse> call, Response<ServiceTemplateItemsResponse> response) {
                    progressBar.setVisibility(View.GONE);
                    
                    if (response.isSuccessful() && response.body() != null) {
                        ServiceTemplateItemsResponse itemsResponse = response.body();
                        if (itemsResponse.getItems() != null && !itemsResponse.getItems().isEmpty()) {
                            recyclerView.setVisibility(View.VISIBLE);
                            adapter.setItems(itemsResponse.getItems());
                        } else {
                            tvEmpty.setVisibility(View.VISIBLE);
                            tvEmpty.setText("Checklist chưa có phụ tùng nào");
                        }
                    }
                }
                
                @Override
                public void onFailure(Call<ServiceTemplateItemsResponse> call, Throwable t) {
                    progressBar.setVisibility(View.GONE);
                    tvEmpty.setVisibility(View.VISIBLE);
                    tvEmpty.setText("Lỗi: " + t.getMessage());
                }
            });
    }
    
    private void loadTemplateItemsAndMerge(Dialog dialog, ServiceChecklistAdapter adapter, int templateId, ChecklistResponse checklist) {
        android.widget.ProgressBar progressBar = dialog.findViewById(R.id.progressBarChecklist);
        androidx.recyclerview.widget.RecyclerView recyclerView = dialog.findViewById(R.id.recyclerViewChecklist);
        
        technicianApiService.getTemplateItems(token, templateId)
            .enqueue(new Callback<ServiceTemplateItemsResponse>() {
                @Override
                public void onResponse(Call<ServiceTemplateItemsResponse> call, Response<ServiceTemplateItemsResponse> response) {
                    progressBar.setVisibility(View.GONE);
                    
                    if (response.isSuccessful() && response.body() != null) {
                        ServiceTemplateItemsResponse itemsResponse = response.body();
                        if (itemsResponse.getItems() != null && !itemsResponse.getItems().isEmpty()) {
                            // Merge template items with checklist results
                            List<ChecklistItemWithStatus> mergedItems = new ArrayList<>();
                            
                            for (ServiceTemplateItem templateItem : itemsResponse.getItems()) {
                                ChecklistResultItem resultItem = null;
                                
                                // Find matching result by partId
                                if (checklist.getItems() != null) {
                                    for (ChecklistResultItem result : checklist.getItems()) {
                                        if (result.getPartId() == templateItem.getPartId()) {
                                            resultItem = result;
                                            break;
                                        }
                                    }
                                }
                                
                                mergedItems.add(new ChecklistItemWithStatus(templateItem, resultItem));
                            }
                            
                            recyclerView.setVisibility(View.VISIBLE);
                            adapter.setItemsWithStatus(mergedItems);
                            
                            // Update button visibility after merge
                            android.widget.Button btnCompleteChecklist = dialog.findViewById(R.id.btnCompleteChecklist);
                            Log.d("ChecklistButton", "[MERGE] canComplete: " + checklist.canComplete() + 
                                  ", isCompleted: " + checklist.isCompleted());
                            if (checklist.canComplete()) {
                                btnCompleteChecklist.setVisibility(View.VISIBLE);
                                Log.d("ChecklistButton", "[MERGE] Button VISIBLE");
                            } else {
                                btnCompleteChecklist.setVisibility(View.GONE);
                                Log.d("ChecklistButton", "[MERGE] Button GONE");
                            }
                        }
                    }
                }
                
                @Override
                public void onFailure(Call<ServiceTemplateItemsResponse> call, Throwable t) {
                    progressBar.setVisibility(View.GONE);
                    // Fall back to checklist items only
                    displayChecklistItems(dialog, adapter, checklist);
                }
            });
    }
    
    private void displayChecklistItems(Dialog dialog, ServiceChecklistAdapter adapter, ChecklistResponse checklist) {
        android.widget.ProgressBar progressBar = dialog.findViewById(R.id.progressBarChecklist);
        androidx.recyclerview.widget.RecyclerView recyclerView = dialog.findViewById(R.id.recyclerViewChecklist);
        
        progressBar.setVisibility(View.GONE);
        
        if (checklist.getItems() != null && !checklist.getItems().isEmpty()) {
            List<ChecklistItemWithStatus> items = new ArrayList<>();
            for (ChecklistResultItem result : checklist.getItems()) {
                // Create minimal template item from result
                ServiceTemplateItem templateItem = new ServiceTemplateItem();
                templateItem.setPartId(result.getPartId());
                templateItem.setPartName(result.getPartName());
                templateItem.setPartNumber(result.getPartNumber());
                templateItem.setBrand(result.getBrand());
                
                items.add(new ChecklistItemWithStatus(templateItem, result));
            }
            recyclerView.setVisibility(View.VISIBLE);
            adapter.setItemsWithStatus(items);
            
            // Update button visibility
            android.widget.Button btnCompleteChecklist = dialog.findViewById(R.id.btnCompleteChecklist);
            Log.d("ChecklistButton", "[DISPLAY] canComplete: " + checklist.canComplete() + 
                  ", isCompleted: " + checklist.isCompleted());
            if (checklist.canComplete()) {
                btnCompleteChecklist.setVisibility(View.VISIBLE);
                Log.d("ChecklistButton", "[DISPLAY] Button VISIBLE");
            } else {
                btnCompleteChecklist.setVisibility(View.GONE);
                Log.d("ChecklistButton", "[DISPLAY] Button GONE");
            }
        }
    }
    
    private void completeChecklist(Dialog dialog) {
        android.widget.Button btnCompleteChecklist = dialog.findViewById(R.id.btnCompleteChecklist);
        
        TechnicianApiService.ChecklistStatusRequest request = 
            new TechnicianApiService.ChecklistStatusRequest("COMPLETED");
        
        technicianApiService.updateChecklistStatus(token, bookingId, request)
            .enqueue(new Callback<ApiResponse<Void>>() {
                @Override
                public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(TechnicianBookingDetailActivity.this, 
                            "Đã hoàn thành kiểm tra", Toast.LENGTH_SHORT).show();
                        
                        // Update button state
                        btnCompleteChecklist.setText("ĐÃ KIỂM TRA XONG");
                        btnCompleteChecklist.setEnabled(false);
                        btnCompleteChecklist.setAlpha(0.5f);
                    } else {
                        Toast.makeText(TechnicianBookingDetailActivity.this, 
                            "Không thể hoàn thành checklist: " + response.code(), 
                            Toast.LENGTH_LONG).show();
                    }
                }
                
                @Override
                public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                    Toast.makeText(TechnicianBookingDetailActivity.this, 
                        "Lỗi: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
    }
    
    private void evaluatePart(int partId, String result, Dialog dialog) {
        TechnicianApiService.EvaluatePartRequest request = 
            new TechnicianApiService.EvaluatePartRequest(result, "");
        
        technicianApiService.evaluatePart(token, bookingId, partId, request)
            .enqueue(new Callback<ApiResponse<Void>>() {
                @Override
                public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        String message = result.equals("PASS") ? "Đánh giá: Đạt" : "Đánh giá: Không đạt";
                        Toast.makeText(TechnicianBookingDetailActivity.this, message, Toast.LENGTH_SHORT).show();
                        
                        // Update replacement cost after evaluation
                        calculateAndDisplayReplacementCost();
                    } else {
                        Toast.makeText(TechnicianBookingDetailActivity.this, 
                            "Không thể đánh giá: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }
                
                @Override
                public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                    Toast.makeText(TechnicianBookingDetailActivity.this, 
                        "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
    }
    
    private void calculateAndDisplayReplacementCost() {
        // Get checklist and template to calculate failed parts cost
        technicianApiService.getChecklist(token, bookingId)
            .enqueue(new Callback<ChecklistResponse>() {
                @Override
                public void onResponse(Call<ChecklistResponse> call, Response<ChecklistResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        ChecklistResponse checklist = response.body();
                        
                        // Get template to get prices
                        technicianApiService.getServiceTemplates(token, serviceId)
                            .enqueue(new Callback<ServiceTemplateResponse>() {
                                @Override
                                public void onResponse(Call<ServiceTemplateResponse> call, Response<ServiceTemplateResponse> response) {
                                    if (response.isSuccessful() && response.body() != null) {
                                        ServiceTemplateResponse templateResponse = response.body();
                                        if (templateResponse.getItems() != null && !templateResponse.getItems().isEmpty()) {
                                            ServiceTemplate firstTemplate = templateResponse.getItems().get(0);
                                            
                                            // Get template items
                                            technicianApiService.getTemplateItems(token, firstTemplate.getTemplateId())
                                                .enqueue(new Callback<ServiceTemplateItemsResponse>() {
                                                    @Override
                                                    public void onResponse(Call<ServiceTemplateItemsResponse> call, Response<ServiceTemplateItemsResponse> response) {
                                                        if (response.isSuccessful() && response.body() != null) {
                                                            calculateCostAndUpdate(checklist, response.body());
                                                        }
                                                    }
                                                    
                                                    @Override
                                                    public void onFailure(Call<ServiceTemplateItemsResponse> call, Throwable t) {
                                                        // Ignore
                                                    }
                                                });
                                        }
                                    }
                                }
                                
                                @Override
                                public void onFailure(Call<ServiceTemplateResponse> call, Throwable t) {
                                    // Ignore
                                }
                            });
                    }
                }
                
                @Override
                public void onFailure(Call<ChecklistResponse> call, Throwable t) {
                    // Ignore
                }
            });
    }
    
    private void calculateCostAndUpdate(ChecklistResponse checklist, ServiceTemplateItemsResponse templateItems) {
        double totalCost = 0;
        int failedCount = 0;
        
        // Calculate total cost of failed parts
        if (checklist.getItems() != null && templateItems.getItems() != null) {
            for (ChecklistResultItem result : checklist.getItems()) {
                if ("FAIL".equalsIgnoreCase(result.getResult())) {
                    // Find matching template item to get price
                    for (ServiceTemplateItem templateItem : templateItems.getItems()) {
                        if (templateItem.getPartId() == result.getPartId()) {
                            totalCost += templateItem.getPrice();
                            failedCount++;
                            break;
                        }
                    }
                }
            }
        }
        
        // Update UI
        if (failedCount > 0) {
            binding.tvPartsReplacementCost.setVisibility(View.VISIBLE);
            binding.tvPartsReplacementCost.setText(String.format(
                "Phụ tùng cần thay (%d): %,.0f VNĐ", failedCount, totalCost));
        } else {
            binding.tvPartsReplacementCost.setVisibility(View.GONE);
        }
    }
    
    private void initChecklistIfNeeded() {
        // Call API to init checklist
        technicianApiService.initChecklist(token, bookingId)
            .enqueue(new Callback<ChecklistInitResponse>() {
                @Override
                public void onResponse(Call<ChecklistInitResponse> call, 
                                       Response<ChecklistInitResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        ChecklistInitResponse result = response.body();
                        if (result.isSuccess()) {
                            Toast.makeText(TechnicianBookingDetailActivity.this, 
                                "Đã khởi tạo checklist #" + result.getChecklistId(), 
                                Toast.LENGTH_SHORT).show();
                            
                            // Store checklist ID for later use
                            SharedPreferences prefs = getSharedPreferences("TechnicianPrefs", MODE_PRIVATE);
                            prefs.edit()
                                .putInt("checklist_" + bookingId, result.getChecklistId())
                                .apply();
                        } else {
                            Toast.makeText(TechnicianBookingDetailActivity.this, 
                                "Không thể khởi tạo checklist", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        // Maybe checklist already exists, not an error
                        android.util.Log.d("Checklist", "Checklist might already exist for booking " + bookingId);
                    }
                }
                
                @Override
                public void onFailure(Call<ChecklistInitResponse> call, Throwable t) {
                    Toast.makeText(TechnicianBookingDetailActivity.this, 
                        "Lỗi khởi tạo checklist: " + t.getMessage(), 
                        Toast.LENGTH_LONG).show();
                }
            });
    }
    
    private void loadInvoiceInfo() {
        // Try to load invoice first
        technicianApiService.getInvoice(token, bookingId)
            .enqueue(new Callback<ApiResponse<InvoiceResponse>>() {
                @Override
                public void onResponse(Call<ApiResponse<InvoiceResponse>> call, 
                                       Response<ApiResponse<InvoiceResponse>> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                        InvoiceResponse invoice = response.body().getData();
                        
                        // Show invoice card
                        binding.cardInvoice.setVisibility(View.VISIBLE);
                        
                        // Display invoice info
                        binding.tvInvoiceId.setText("#INV" + invoice.getInvoiceId());
                        
                        java.text.NumberFormat formatter = java.text.NumberFormat.getInstance(new java.util.Locale("vi", "VN"));
                        binding.tvInvoiceTotal.setText(formatter.format(invoice.getTotalAmount()) + " VNĐ");
                        
                        // Status
                        String statusText = invoice.isPaid() ? "Đã thanh toán" : "Chưa thanh toán";
                        binding.tvInvoiceStatus.setText(statusText);
                        
                        // Show/hide buttons based on payment status
                        if (invoice.isPaid()) {
                            binding.btnCreatePaymentLink.setVisibility(View.GONE);
                        } else {
                            binding.btnCreatePaymentLink.setVisibility(View.VISIBLE);
                        }
                    } else {
                        // No invoice yet - load charges instead
                        loadChargesInfo();
                    }
                }
                
                @Override
                public void onFailure(Call<ApiResponse<InvoiceResponse>> call, Throwable t) {
                    // No invoice yet - load charges instead
                    loadChargesInfo();
                }
            });
    }
    
    private void loadChargesInfo() {
        technicianApiService.getCharges(token, bookingId)
            .enqueue(new Callback<ChargesResponse>() {
                @Override
                public void onResponse(Call<ChargesResponse> call, Response<ChargesResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        ChargesResponse charges = response.body();
                        
                        // Debug log
                        android.util.Log.d("Charges", "serviceFee: " + charges.getServiceFee());
                        android.util.Log.d("Charges", "subtotalParts: " + charges.getSubtotalParts());
                        android.util.Log.d("Charges", "discount: " + charges.getDiscount());
                        android.util.Log.d("Charges", "total: " + charges.getTotal());
                        android.util.Log.d("Charges", "items count: " + charges.getTotalItemsCount());
                        
                        // Show invoice card with charges data
                        binding.cardInvoice.setVisibility(View.VISIBLE);
                        
                        // Display charges as invoice preview
                        binding.tvInvoiceId.setText("#INV001");
                        
                        java.text.NumberFormat formatter = java.text.NumberFormat.getInstance(new java.util.Locale("vi", "VN"));
                        binding.tvInvoiceTotal.setText(formatter.format(charges.getTotal()) + " VNĐ");
                        
                        // Status
                        binding.tvInvoiceStatus.setText("Chưa thanh toán");
                        
                        // Show payment link button
                        binding.btnCreatePaymentLink.setVisibility(View.VISIBLE);
                        binding.btnViewInvoice.setVisibility(View.VISIBLE);
                    } else {
                        binding.cardInvoice.setVisibility(View.GONE);
                    }
                }
                
                @Override
                public void onFailure(Call<ChargesResponse> call, Throwable t) {
                    binding.cardInvoice.setVisibility(View.GONE);
                    android.util.Log.d("Charges", "Failed to load charges: " + t.getMessage());
                }
            });
    }
    
    private void createPaymentLink() {
        android.app.ProgressDialog progressDialog = new android.app.ProgressDialog(this);
        progressDialog.setMessage("Đang tạo link thanh toán...");
        progressDialog.show();
        
        technicianApiService.createPaymentLink(token, bookingId)
            .enqueue(new Callback<PaymentLinkResponse>() {
                @Override
                public void onResponse(Call<PaymentLinkResponse> call, 
                                       Response<PaymentLinkResponse> response) {
                    progressDialog.dismiss();
                    
                    android.util.Log.d("PaymentLink", "Response code: " + response.code());
                    android.util.Log.d("PaymentLink", "Response success: " + response.isSuccessful());
                    android.util.Log.d("PaymentLink", "Body null: " + (response.body() == null));
                    
                    if (response.isSuccessful() && response.body() != null) {
                        PaymentLinkResponse paymentLink = response.body();
                        
                        // Debug log
                        android.util.Log.d("PaymentLink", "Success field: " + paymentLink.isSuccess());
                        android.util.Log.d("PaymentLink", "CheckoutUrl: " + paymentLink.getPaymentLink());
                        android.util.Log.d("PaymentLink", "QR Code length: " + (paymentLink.getQrCode() != null ? paymentLink.getQrCode().length() : 0));
                        
                        // Show dialog nếu có checkoutUrl
                        if (paymentLink.getPaymentLink() != null && !paymentLink.getPaymentLink().isEmpty()) {
                            android.util.Log.d("PaymentLink", "Showing dialog...");
                            showPaymentLinkDialog(paymentLink);
                        } else {
                            android.util.Log.d("PaymentLink", "No checkout URL");
                            Toast.makeText(TechnicianBookingDetailActivity.this, 
                                "Không có link thanh toán trong response", 
                                Toast.LENGTH_LONG).show();
                        }
                    } else {
                        android.util.Log.d("PaymentLink", "Response failed or null body");
                        Toast.makeText(TechnicianBookingDetailActivity.this, 
                            "Không thể tạo link thanh toán: " + response.code(), 
                            Toast.LENGTH_LONG).show();
                    }
                }
                
                @Override
                public void onFailure(Call<PaymentLinkResponse> call, Throwable t) {
                    progressDialog.dismiss();
                    Toast.makeText(TechnicianBookingDetailActivity.this, 
                        "Lỗi: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
    }
    
    private android.os.Handler paymentCheckHandler;
    private Runnable paymentCheckRunnable;
    
    private void showPaymentLinkDialog(PaymentLinkResponse paymentLink) {
        // Debug log đầy đủ
        android.util.Log.d("PaymentDialog", "amount: " + paymentLink.getAmount());
        android.util.Log.d("PaymentDialog", "paymentLink: " + paymentLink.getPaymentLink());
        android.util.Log.d("PaymentDialog", "qrCode length: " + (paymentLink.getQrCode() != null ? paymentLink.getQrCode().length() : 0));
        
        // Inflate custom layout
        android.view.View dialogView = getLayoutInflater().inflate(R.layout.dialog_payment_qr, null);
        
        android.widget.TextView tvAmount = dialogView.findViewById(R.id.tvQrAmount);
        android.widget.TextView tvLink = dialogView.findViewById(R.id.tvQrLink);
        android.widget.TextView tvPaymentStatus = dialogView.findViewById(R.id.tvPaymentStatus);
        android.widget.ImageView ivQrCode = dialogView.findViewById(R.id.ivQrCode);
        com.google.android.material.button.MaterialButton btnOpenLink = dialogView.findViewById(R.id.btnOpenLink);
        com.google.android.material.button.MaterialButton btnCopyLink = dialogView.findViewById(R.id.btnCopyLink);
        com.google.android.material.button.MaterialButton btnClose = dialogView.findViewById(R.id.btnCloseQr);
        
        // Set amount
        java.text.NumberFormat formatter = java.text.NumberFormat.getInstance(new java.util.Locale("vi", "VN"));
        tvAmount.setText("Số tiền: " + formatter.format(paymentLink.getAmount()) + " VNĐ");
        
        // Set link
        tvLink.setText("Link: " + paymentLink.getPaymentLink());
        
        // Generate QR code
        if (paymentLink.getQrCode() != null && !paymentLink.getQrCode().isEmpty()) {
            try {
                android.graphics.Bitmap qrBitmap = generateQRCode(paymentLink.getQrCode(), 800, 800);
                ivQrCode.setImageBitmap(qrBitmap);
                android.util.Log.d("PaymentDialog", "QR code generated successfully");
            } catch (Exception e) {
                android.util.Log.e("PaymentDialog", "Failed to generate QR code", e);
                ivQrCode.setVisibility(android.view.View.GONE);
                Toast.makeText(this, "Không thể tạo mã QR", Toast.LENGTH_SHORT).show();
            }
        } else {
            ivQrCode.setVisibility(android.view.View.GONE);
        }
        
        // Create dialog
        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create();
        
        // Button listeners
        btnOpenLink.setOnClickListener(v -> {
            android.content.Intent browserIntent = new android.content.Intent(
                android.content.Intent.ACTION_VIEW, 
                android.net.Uri.parse(paymentLink.getPaymentLink())
            );
            startActivity(browserIntent);
        });
        
        btnCopyLink.setOnClickListener(v -> {
            android.content.ClipboardManager clipboard = (android.content.ClipboardManager) 
                getSystemService(android.content.Context.CLIPBOARD_SERVICE);
            android.content.ClipData clip = android.content.ClipData.newPlainText("Payment Link", 
                paymentLink.getPaymentLink());
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Đã copy link thanh toán", Toast.LENGTH_SHORT).show();
        });
        
        btnClose.setOnClickListener(v -> {
            stopPaymentStatusCheck();
            dialog.dismiss();
        });
        
        dialog.setOnDismissListener(d -> stopPaymentStatusCheck());
        
        dialog.show();
        
        // Auto-confirm payment after 10 seconds (time for user to scan & pay)
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
            confirmPaymentAndStartPolling(paymentLink.getOrderCode(), dialog, tvPaymentStatus);
        }, 10000); // 10 seconds
    }
    
    private void startPaymentStatusCheck(android.app.AlertDialog dialog, android.widget.TextView tvStatus) {
        paymentCheckHandler = new android.os.Handler(android.os.Looper.getMainLooper());
        
        paymentCheckRunnable = new Runnable() {
            @Override
            public void run() {
                checkPaymentStatus(dialog, tvStatus);
                // Check again after 3 seconds
                paymentCheckHandler.postDelayed(this, 3000);
            }
        };
        
        // Start checking
        tvStatus.setText("Đang kiểm tra thanh toán...");
        tvStatus.setTextColor(getResources().getColor(android.R.color.holo_orange_dark));
        paymentCheckHandler.post(paymentCheckRunnable);
    }
    
    private void stopPaymentStatusCheck() {
        if (paymentCheckHandler != null && paymentCheckRunnable != null) {
            paymentCheckHandler.removeCallbacks(paymentCheckRunnable);
        }
    }
    
    private void confirmPaymentAndStartPolling(long orderCode, android.app.AlertDialog dialog, android.widget.TextView tvStatus) {
        android.util.Log.d("PaymentConfirm", "========================================");
        android.util.Log.d("PaymentConfirm", "CONFIRM PAYMENT ATTEMPT");
        android.util.Log.d("PaymentConfirm", "BookingId: " + bookingId);
        android.util.Log.d("PaymentConfirm", "OrderCode: " + orderCode);
        android.util.Log.d("PaymentConfirm", "========================================");
        tvStatus.setText("Đang xác nhận thanh toán...");
        tvStatus.setTextColor(getResources().getColor(android.R.color.holo_blue_dark));
        
        technicianApiService.confirmPayment(token, bookingId, orderCode)
            .enqueue(new Callback<ApiResponse<Object>>() {
                @Override
                public void onResponse(Call<ApiResponse<Object>> call, Response<ApiResponse<Object>> response) {
                    android.util.Log.d("PaymentConfirm", "Response code: " + response.code());
                    android.util.Log.d("PaymentConfirm", "Response successful: " + response.isSuccessful());
                    android.util.Log.d("PaymentConfirm", "Body null: " + (response.body() == null));
                    
                    if (response.body() != null) {
                        android.util.Log.d("PaymentConfirm", "Body.isSuccess: " + response.body().isSuccess());
                        android.util.Log.d("PaymentConfirm", "Body.message: " + response.body().getMessage());
                    }
                    
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        android.util.Log.d("PaymentConfirm", "✓✓✓ PAYMENT CONFIRMED! INVOICE CREATED! ✓✓✓");
                        android.util.Log.d("PaymentConfirm", "Starting polling to check payment status...");
                        // Invoice đã được tạo → Bắt đầu polling
                        startPaymentStatusCheck(dialog, tvStatus);
                    } else {
                        String errorMsg = response.body() != null ? response.body().getMessage() : "Unknown error";
                        android.util.Log.e("PaymentConfirm", "✗ Confirm failed: " + response.code() + " - " + errorMsg);
                        android.util.Log.e("PaymentConfirm", "This means: User hasn't paid yet OR PayOS transaction not found");
                        tvStatus.setText("Chưa thanh toán, đang chờ...");
                        tvStatus.setTextColor(getResources().getColor(android.R.color.holo_orange_dark));
                        // Retry confirm sau 5s
                        android.util.Log.d("PaymentConfirm", "Will retry in 5 seconds...");
                        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                            confirmPaymentAndStartPolling(orderCode, dialog, tvStatus);
                        }, 5000);
                    }
                }
                
                @Override
                public void onFailure(Call<ApiResponse<Object>> call, Throwable t) {
                    android.util.Log.e("PaymentConfirm", "✗✗✗ NETWORK ERROR ✗✗✗", t);
                    android.util.Log.e("PaymentConfirm", "Error message: " + t.getMessage());
                    tvStatus.setText("Chưa thanh toán, đang chờ...");
                    tvStatus.setTextColor(getResources().getColor(android.R.color.holo_orange_dark));
                    // Retry confirm sau 5s
                    android.util.Log.d("PaymentConfirm", "Will retry in 5 seconds...");
                    new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                        confirmPaymentAndStartPolling(orderCode, dialog, tvStatus);
                    }, 5000);
                }
            });
    }
    
    private void checkPaymentStatus(android.app.AlertDialog dialog, android.widget.TextView tvStatus) {
        technicianApiService.checkPaymentStatus(bookingId)
            .enqueue(new Callback<com.example.prm.models.PaymentStatusResponse>() {
                @Override
                public void onResponse(Call<com.example.prm.models.PaymentStatusResponse> call, 
                                       Response<com.example.prm.models.PaymentStatusResponse> response) {
                    android.util.Log.d("PaymentCheck", "Response code: " + response.code());
                    android.util.Log.d("PaymentCheck", "Response success: " + response.isSuccessful());
                    android.util.Log.d("PaymentCheck", "Body null: " + (response.body() == null));
                    
                    if (response.isSuccessful() && response.body() != null) {
                        com.example.prm.models.PaymentStatusResponse paymentStatus = response.body();
                        
                        android.util.Log.d("PaymentCheck", "----------------------------------------");
                        android.util.Log.d("PaymentCheck", "PAYMENT STATUS RESPONSE:");
                        android.util.Log.d("PaymentCheck", "Success: " + paymentStatus.isSuccess());
                        android.util.Log.d("PaymentCheck", "IsPaid: " + paymentStatus.isPaid());
                        android.util.Log.d("PaymentCheck", "Status: " + paymentStatus.getStatus());
                        android.util.Log.d("PaymentCheck", "Message: " + paymentStatus.getMessage());
                        android.util.Log.d("PaymentCheck", "TotalPaid: " + paymentStatus.getTotalPaid());
                        android.util.Log.d("PaymentCheck", "InvoiceId: " + paymentStatus.getInvoiceId());
                        android.util.Log.d("PaymentCheck", "----------------------------------------");
                        
                        if (paymentStatus.isPaid()) {
                            // Payment successful!
                            android.util.Log.d("PaymentCheck", "🎉🎉🎉🎉🎉🎉🎉🎉🎉🎉🎉🎉🎉🎉🎉🎉🎉🎉");
                            android.util.Log.d("PaymentCheck", "🎉 PAYMENT DETECTED AS PAID! 🎉");
                            android.util.Log.d("PaymentCheck", "🎉 SHOWING CONFETTI ANIMATION! 🎉");
                            android.util.Log.d("PaymentCheck", "🎉🎉🎉🎉🎉🎉🎉🎉🎉🎉🎉🎉🎉🎉🎉🎉🎉🎉");
                            tvStatus.setText("✓ Thanh toán thành công!");
                            tvStatus.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                            
                            stopPaymentStatusCheck();
                            
                            // Show confetti animation
                            android.util.Log.d("PaymentCheck", "Triggering confetti...");
                            showConfetti(dialog);
                            
                            // Close dialog after 3 seconds (để xem confetti)
                            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                                android.util.Log.d("PaymentCheck", "Closing payment dialog and reloading booking...");
                                dialog.dismiss();
                                // Reload booking detail to update UI
                                loadBookingDetail();
                                Toast.makeText(TechnicianBookingDetailActivity.this, 
                                    "Thanh toán thành công!", Toast.LENGTH_LONG).show();
                            }, 3000);
                        } else {
                            android.util.Log.d("PaymentCheck", "⏳ Payment NOT paid yet (isPaid=false)");
                            android.util.Log.d("PaymentCheck", "⏳ Status: " + paymentStatus.getStatus());
                            android.util.Log.d("PaymentCheck", "⏳ Continuing to poll every 3 seconds...");
                            tvStatus.setText("Chờ thanh toán...");
                            tvStatus.setTextColor(getResources().getColor(android.R.color.holo_orange_dark));
                        }
                    } else {
                        android.util.Log.e("PaymentCheck", "Response not successful or body is null");
                    }
                }
                
                @Override
                public void onFailure(Call<com.example.prm.models.PaymentStatusResponse> call, Throwable t) {
                    // Keep checking silently
                    android.util.Log.e("PaymentCheck", "Failed to check payment status", t);
                }
            });
    }
    
    private void showConfetti(android.app.AlertDialog dialog) {
        try {
            // Get dialog's root view
            android.view.ViewGroup rootView = (android.view.ViewGroup) dialog.getWindow().getDecorView();
            
            // Create KonfettiView programmatically
            nl.dionsegijn.konfetti.xml.KonfettiView konfettiView = new nl.dionsegijn.konfetti.xml.KonfettiView(this);
            android.widget.FrameLayout.LayoutParams params = new android.widget.FrameLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.MATCH_PARENT
            );
            konfettiView.setLayoutParams(params);
            rootView.addView(konfettiView);
            
            // Configure confetti
            nl.dionsegijn.konfetti.core.Party party = new nl.dionsegijn.konfetti.core.PartyFactory(
                new nl.dionsegijn.konfetti.core.emitter.Emitter(
                    100L, 
                    java.util.concurrent.TimeUnit.MILLISECONDS
                ).max(100)
            )
            .angle(270)
            .spread(90)
            .setSpeedBetween(1f, 5f)
            .timeToLive(2000L)
            .position(0.0, 0.0, 1.0, 0.0)
            .colors(java.util.Arrays.asList(0xFFE91E63, 0xFF9C27B0, 0xFF673AB7, 0xFF3F51B5, 0xFF2196F3))
            .build();
            
            konfettiView.start(party);
            
            // Remove confetti view after animation
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                rootView.removeView(konfettiView);
            }, 3000);
            
        } catch (Exception e) {
            android.util.Log.e("Confetti", "Failed to show confetti", e);
        }
    }
    
    private android.graphics.Bitmap generateQRCode(String content, int width, int height) throws Exception {
        com.google.zxing.qrcode.QRCodeWriter writer = new com.google.zxing.qrcode.QRCodeWriter();
        com.google.zxing.common.BitMatrix bitMatrix = writer.encode(
            content, 
            com.google.zxing.BarcodeFormat.QR_CODE, 
            width, 
            height
        );
        
        android.graphics.Bitmap bitmap = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.RGB_565);
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                bitmap.setPixel(x, y, bitMatrix.get(x, y) ? android.graphics.Color.BLACK : android.graphics.Color.WHITE);
            }
        }
        return bitmap;
    }
    
    private void viewInvoiceDetail() {
        technicianApiService.getCharges(token, bookingId)
            .enqueue(new Callback<ChargesResponse>() {
                @Override
                public void onResponse(Call<ChargesResponse> call, Response<ChargesResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        ChargesResponse charges = response.body();
                        showChargesDialog(charges);
                    } else {
                        Toast.makeText(TechnicianBookingDetailActivity.this, 
                            "Không thể tải chi tiết hóa đơn", Toast.LENGTH_SHORT).show();
                    }
                }
                
                @Override
                public void onFailure(Call<ChargesResponse> call, Throwable t) {
                    Toast.makeText(TechnicianBookingDetailActivity.this, 
                        "Lỗi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
    }
    
    private void showChargesDialog(ChargesResponse charges) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Chi tiết hóa đơn");
        
        StringBuilder message = new StringBuilder();
        
        // Service fee
        message.append("Phí dịch vụ: ").append(String.format("%,.0f VNĐ", charges.getServiceFee())).append("\n");
        
        // Parts
        if (charges.getItems() != null && !charges.getItems().isEmpty()) {
            message.append("\nPhụ tùng:\n");
            for (ChargesResponse.ChargeItem item : charges.getItems()) {
                message.append("• ").append(item.getPartName())
                       .append(" (x").append(item.getQuantity()).append("): ")
                       .append(String.format("%,.0f VNĐ", item.getSubtotal())).append("\n");
            }
            message.append("\nTổng phụ tùng: ").append(String.format("%,.0f VNĐ", charges.getSubtotalParts())).append("\n");
        }
        
        // Discount
        if (charges.hasDiscount()) {
            message.append("Giảm giá: -").append(String.format("%,.0f VNĐ", charges.getDiscount())).append("\n");
        }
        
        // Tax
        if (charges.hasTax()) {
            message.append("Thuế: ").append(String.format("%,.0f VNĐ", charges.getTax())).append("\n");
        }
        
        message.append("\n=============================\n");
        message.append("TỔNG CỘNG: ").append(String.format("%,.0f VNĐ", charges.getTotal()));
        
        builder.setMessage(message.toString());
        builder.setPositiveButton("Đóng", null);
        builder.show();
    }
    
    // ============================================================================
    // CAMERA METHODS
    // ============================================================================
    
    private void checkCameraPermissionAndOpen() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) 
            == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }
    
    private void openCamera() {
        try {
            // Create file to save photo
            File photoDir = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "ChecklistPhotos");
            if (!photoDir.exists()) {
                photoDir.mkdirs();
            }
            
            String fileName = "part_" + currentPartId + "_" + (isBeforePhoto ? "before" : "after") + "_" + System.currentTimeMillis() + ".jpg";
            File photoFile = new File(photoDir, fileName);
            
            // Get URI using FileProvider
            currentPhotoUri = FileProvider.getUriForFile(
                this,
                getPackageName() + ".fileprovider",
                photoFile
            );
            
            // Launch camera intent
            Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, currentPhotoUri);
            cameraLauncher.launch(cameraIntent);
            
        } catch (Exception e) {
            Log.e("Camera", "Error opening camera", e);
            Toast.makeText(this, "Lỗi mở camera: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    private void handleCameraResult() {
        try {
            // Get file path from URI
            String photoPath = currentPhotoUri.getPath();
            
            // Save to JSON with base64
            photoStorageManager.savePhoto(bookingId, currentPartId, photoPath, isBeforePhoto);
            
            // Reload adapter to show photo
            if (currentAdapter != null) {
                currentAdapter.notifyItemChanged(currentPosition);
            }
            
            String message = isBeforePhoto ? "Đã lưu ảnh trước sửa" : "Đã lưu ảnh sau sửa";
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            
            Log.d("Camera", "Photo saved: " + photoPath);
        } catch (Exception e) {
            Log.e("Camera", "Error handling camera result", e);
            Toast.makeText(this, "Lỗi lưu ảnh: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
