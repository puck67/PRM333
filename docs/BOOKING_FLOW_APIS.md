# Booking Flow - Các API cần sử dụng

## Bước 1: Chọn Trung tâm sửa chữa
**API:** `GET /api/center/active`
- **Method:** GET
- **Auth:** AllowAnonymous
- **Query Params:**
  - `pageNumber` (int, default: 1)
  - `pageSize` (int, default: 10)
  - `searchTerm` (string, optional)
  - `city` (string, optional)
- **Response:**
```json
{
  "success": true,
  "message": "Lấy danh sách trung tâm đang hoạt động thành công",
  "data": {
    "items": [
      {
        "centerId": 1,
        "centerName": "string",
        "address": "string",
        "city": "string",
        "phone": "string",
        "email": "string",
        "operatingHours": "string",
        "isActive": true
      }
    ],
    "totalCount": 10,
    "pageNumber": 1,
    "pageSize": 10
  }
}
```

## Bước 2: Chọn Dịch vụ
**API:** `GET /api/service/active`
- **Method:** GET
- **Auth:** AllowAnonymous
- **Query Params:**
  - `pageNumber` (int, default: 1)
  - `pageSize` (int, default: 10)
  - `searchTerm` (string, optional)
  - `categoryId` (int, optional)
- **Response:**
```json
{
  "success": true,
  "message": "Lấy danh sách dịch vụ đang hoạt động thành công",
  "data": {
    "items": [
      {
        "serviceId": 1,
        "serviceName": "string",
        "description": "string",
        "basePrice": 0,
        "estimatedDuration": 60,
        "categoryId": 1,
        "categoryName": "string",
        "isActive": true
      }
    ],
    "totalCount": 10,
    "pageNumber": 1,
    "pageSize": 10
  }
}
```

## Bước 3: Chọn Ngày và Giờ (Time Slots)
**API:** `GET /api/booking/availability`
- **Method:** GET
- **Auth:** AuthenticatedUser
- **Query Params:**
  - `centerId` (int, required) - ID trung tâm đã chọn
  - `date` (string, required) - Ngày theo format YYYY-MM-DD (VD: "2025-10-24")
  - `serviceIds` (string, optional) - Danh sách ID dịch vụ cách nhau bởi dấu phẩy (VD: "1,2,3")
- **Response:**
```json
{
  "success": true,
  "message": "Lấy thông tin khả dụng thành công",
  "data": {
    "slots": [
      {
        "slotId": 1,
        "slotTime": "08:00",
        "slotEndTime": "09:00",
        "isAvailable": true,
        "availableTechnicians": 3
      }
    ]
  }
}
```

## Bước 4: Chọn Xe
**API:** `GET /api/vehicle`
- **Method:** GET
- **Auth:** AuthenticatedUser
- **Query Params:**
  - `pageNumber` (int, default: 1)
  - `pageSize` (int, default: 10)
  - `searchTerm` (string, optional)
- **Response:**
```json
{
  "success": true,
  "message": "Lấy danh sách xe thành công",
  "data": {
    "vehicles": [
      {
        "vehicleId": 1,
        "vin": "string",
        "licensePlate": "string",
        "color": "string",
        "currentMileage": 15000,
        "customerId": 1
      }
    ],
    "totalCount": 5,
    "pageNumber": 1,
    "pageSize": 10
  }
}
```

## Bước 5: Tạo Booking
**API:** `POST /api/booking`
- **Method:** POST
- **Auth:** AuthenticatedUser (Customer role)
- **Request Body:**
```json
{
  "customerId": 1,
  "vehicleId": 1,
  "centerId": 1,
  "bookingDate": "2025-10-24",
  "technicianSlotId": 123,
  "serviceId": 1,
  "specialRequests": "string (optional)",
  "packageCode": null
}
```
**IMPORTANT:** 
- `serviceId`: Chỉ chọn 1 service (không phải array)
- `technicianSlotId`: Lấy từ availability response
- `customerId`: Lấy từ SharedPreferences (user đã login)
- `bookingDate`: Format YYYY-MM-DD (DateOnly)
- `packageCode`: Optional, XOR với serviceId
- **Response:**
```json
{
  "success": true,
  "message": "Tạo đặt lịch thành công",
  "data": {
    "bookingId": 123,
    "centerId": 1,
    "centerName": "string",
    "vehicleId": 1,
    "licensePlate": "string",
    "serviceIds": [1, 2, 3],
    "serviceNames": ["Service 1", "Service 2"],
    "bookingDate": "2025-10-24",
    "slotTime": "08:00",
    "slotEndTime": "09:00",
    "status": "PENDING",
    "totalPrice": 500000,
    "notes": "string",
    "createdAt": "2025-10-24T00:00:00"
  }
}
```

---

## Luồng hoàn chỉnh:
1. User chọn trung tâm → Gọi `/api/center/active`
2. User chọn dịch vụ → Gọi `/api/service/active`
3. User chọn ngày → Gọi `/api/booking/availability?centerId={id}&date={date}&serviceIds={ids}`
4. User chọn time slot từ response
5. User chọn xe → Gọi `/api/vehicle` (auto-filter theo customer đã login)
6. User xem preview (hiển thị tất cả thông tin đã chọn)
7. User confirm → Gọi `POST /api/booking` với body đầy đủ
8. Nhận bookingId → Navigate to success screen hoặc payment screen
