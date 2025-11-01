# Hướng dẫn hoàn thành Booking Flow

## ✅ Đã hoàn thành:

1. **Models** (100%)
   - ✅ TimeSlot.java
   - ✅ CreateBookingRequest.java
   - ✅ BookingResponse.java
   - ✅ Updated AvailabilityResponse.java

2. **API Services** (100%)
   - ✅ BookingApiService.java (getAvailability + createBooking)
   - ✅ ApiClient.java updated

3. **Main Activity** (100%)
   - ✅ BookingStepperActivity.java
   - ✅ activity_booking_stepper.xml
   - ✅ Progress stepper với 5 bước
   - ✅ ViewPager2 + Navigation logic

4. **Drawables** (100%)
   - ✅ bg_step_active.xml
   - ✅ bg_step_inactive.xml
   - ✅ ic_back.xml

## 📋 Cần hoàn thành:

### **5 Fragments + Layouts:**

#### **Fragment 1: SelectCenterFragment**
```java
// File: SelectCenterFragment.java
package com.example.prm.ui.booking;

import android.os.Bundle;
import android.view.*;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.*;
import com.example.prm.databinding.FragmentSelectCenterBinding;
import com.example.prm.models.*;
import com.example.prm.network.*;
import com.example.prm.ui.adapter.CenterAdapter;
import retrofit2.*;
import java.util.*;

public class SelectCenterFragment extends Fragment {
    private FragmentSelectCenterBinding binding;
    private CenterAdapter adapter;
    private CenterApiService apiService;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentSelectCenterBinding.inflate(inflater, container, false);
        
        setupRecyclerView();
        loadCenters();
        
        return binding.getRoot();
    }

    private void setupRecyclerView() {
        adapter = new CenterAdapter();
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerView.setAdapter(adapter);
        
        adapter.setOnCenterClickListener(center -> {
            ((BookingStepperActivity) getActivity()).setSelectedCenter(center);
            ((BookingStepperActivity) getActivity()).moveToNextStep();
        });
    }

    private void loadCenters() {
        apiService = ApiClient.getCenterApiService();
        apiService.getActiveCenters(1, 50, null, null).enqueue(new Callback<CenterListResponse>() {
            @Override
            public void onResponse(Call<CenterListResponse> call, Response<CenterListResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter.updateCenters(response.body().getData().getItems());
                }
            }

            @Override
            public void onFailure(Call<CenterListResponse> call, Throwable t) {
                // Show error
            }
        });
    }
}
```

**Layout: fragment_select_center.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <TextView
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Chọn trung tâm sửa chữa"
        android:textSize="20sp"
        android:textStyle="bold"
        android:textColor="#FFFFFF"
        android:layout_marginBottom="16dp" />

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/recyclerView"
        android:layout_width="match_parent"
        android:layout_height="match_parent" />

</LinearLayout>
```

---

#### **Fragment 2: SelectServiceFragment**
Tương tự Fragment 1, nhưng:
- Load services từ `/api/service/active`
- Adapter: ServiceAdapter
- Layout: fragment_select_service.xml

---

#### **Fragment 3: SelectTimeSlotFragment**
```java
// Đặc biệt: Có DatePicker + RecyclerView cho time slots
// Load availability từ /api/booking/availability
// Parameters: centerId, date, serviceIds
```

---

#### **Fragment 4: SelectVehicleFragment**
- Load vehicles từ `/api/vehicle`
- Hiển thị danh sách xe của customer
- Layout: fragment_select_vehicle.xml

---

#### **Fragment 5: BookingPreviewFragment**
```java
// Hiển thị tất cả thông tin đã chọn
// Method: submitBooking() - Gọi POST /api/booking
// Show loading + Navigate to success screen
```

---

### **Adapters cần tạo:**

1. **CenterAdapter** - Hiển thị center card
2. **ServiceAdapter** - Hiển thị service card với giá
3. **TimeSlotAdapter** - Hiển thị time slot button
4. **VehicleAdapter** - Đã có, reuse

---

### **Item Layouts cần tạo:**

1. **item_center.xml**
```xml
<!-- CardView với:
     - Center name
     - Address
     - Operating hours
     - Distance (optional)
-->
```

2. **item_service.xml**
```xml
<!-- CardView với:
     - Service name
     - Description
     - Base price
     - Estimated duration
-->
```

3. **item_time_slot.xml**
```xml
<!-- Button-like CardView:
     - Time display (08:00 - 09:00)
     - Available/Not available indicator
     - Click to select
-->
```

---

### **Update HomeFragment để navigate:**

```java
// In HomeFragment.java - setOnBookServiceClickListener
vehicleAdapter.setOnBookServiceClickListener(vehicle -> {
    Intent intent = new Intent(getActivity(), BookingStepperActivity.class);
    startActivity(intent);
});
```

---

### **Cách test flow:**

1. **Login** với customer account
2. Trong **HomeFragment**, click **"Đặt lịch sửa chữa"**
3. Navigate qua 5 bước:
   - Step 1: Chọn trung tâm
   - Step 2: Chọn dịch vụ
   - Step 3: Chọn ngày + giờ
   - Step 4: Chọn xe
   - Step 5: Review và xác nhận
4. Submit booking → Nhận bookingId
5. Navigate to success screen hoặc booking detail

---

### **Next steps to complete:**

1. Tạo 5 fragments (copy template ở trên, điều chỉnh logic)
2. Tạo 5 fragment layouts
3. Tạo 3 adapters (Center, Service, TimeSlot)
4. Tạo 3 item layouts
5. Build + Test từng bước
6. Fix bugs nếu có

Tất cả models, services, activity chính đã sẵn sàng!
