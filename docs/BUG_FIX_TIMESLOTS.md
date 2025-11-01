# Bug Fix: Time Slots không hiển thị

## Vấn đề
API `/api/booking/availability` trả về 200 OK nhưng không có time slots hiển thị trên màn hình.

## Nguyên nhân
**Mismatch JSON field name giữa Backend và Frontend:**

### Backend Response (Đúng):
```json
{
  "success": true,
  "message": "Lấy thông tin khả dụng thành công",
  "data": {
    "centerId": 1,
    "centerName": "Honda Trung tâm 1",
    "date": "2025-10-28",
    "timeSlots": [
      {
        "slotId": 1,
        "slotTime": "08:00",
        "slotLabel": "Slot 1",
        "isAvailable": true,
        "availableTechnicians": [...]
      }
    ]
  }
}
```

### Frontend Model (SAI):
```java
@SerializedName("slots")  // ← SAI! Backend dùng "timeSlots"
private List<TimeSlot> slots;
```

## Giải pháp

### File: AvailabilityResponse.java

**TRƯỚC (SAI):**
```java
public static class AvailabilityData {
    @SerializedName("date")
    private String date;

    @SerializedName("centerId")
    private int centerId;

    @SerializedName("slots")  // ← SAI
    private List<TimeSlot> slots;

    @SerializedName("totalSlots")  // ← Không tồn tại trong BE
    private int totalSlots;
}
```

**SAU (ĐÚNG):**
```java
public static class AvailabilityData {
    @SerializedName("date")
    private String date;

    @SerializedName("centerId")
    private int centerId;

    @SerializedName("centerName")  // ← Thêm field mới
    private String centerName;

    @SerializedName("timeSlots")  // ← ĐÚNG! Match với BE
    private List<TimeSlot> slots;
    
    // Getters and Setters
    public String getCenterName() { return centerName; }
    public void setCenterName(String centerName) { this.centerName = centerName; }
}
```

## Changes Summary

### 1. Fixed JSON mapping
- Changed: `@SerializedName("slots")` → `@SerializedName("timeSlots")`
- Added: `centerName` field to match backend response
- Removed: `totalSlots` field (không có trong backend)

### 2. Added debug logging
File: `SelectTimeSlotFragment.java`
```java
Log.d(TAG, "Response code: " + response.code());
Log.d(TAG, "Response successful: " + response.isSuccessful());
Log.d(TAG, "Response body null: " + (response.body() == null));
Log.d(TAG, "Data null: " + (data == null));
Log.d(TAG, "Slots null: " + (data.getSlots() == null));
Log.d(TAG, "Slots size: " + data.getSlots().size());
```

## Test Steps

1. **Rebuild app:**
   ```bash
   ./gradlew clean assembleDebug
   ```

2. **Install & Run:**
   - Install APK trên emulator/device
   - Login → Navigate to booking flow
   - Step 1: Select center
   - Step 2: Select service
   - Step 3: Select date → **SHOULD NOW SHOW TIME SLOTS!**

3. **Check Logcat:**
   ```
   SelectTimeSlotFragment: Response code: 200
   SelectTimeSlotFragment: Response successful: true
   SelectTimeSlotFragment: Response body null: false
   SelectTimeSlotFragment: Data null: false
   SelectTimeSlotFragment: Slots null: false
   SelectTimeSlotFragment: Slots size: 8  ← Success!
   SelectTimeSlotFragment: Loaded 8 time slots
   ```

## Verified
- ✅ Build successful
- ✅ JSON mapping corrected
- ✅ Debug logs added
- ✅ Ready to test

## Related Files
- `app/src/main/java/com/example/prm/models/AvailabilityResponse.java`
- `app/src/main/java/com/example/prm/ui/booking/SelectTimeSlotFragment.java`
- Backend: `EVServiceCenter.Application/Models/Responses/AvailabilityResponse.cs`
