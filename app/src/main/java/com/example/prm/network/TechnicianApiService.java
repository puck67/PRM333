package com.example.prm.network;

import com.example.prm.models.ApiResponse;
import com.example.prm.models.BookingDetailResponse;
import com.example.prm.models.ChargesResponse;
import com.example.prm.models.ChecklistInitResponse;
import com.example.prm.models.ChecklistResponse;
import com.example.prm.models.InvoiceResponse;
import com.example.prm.models.Part;
import com.example.prm.models.PartsResponse;
import com.example.prm.models.PaymentLinkResponse;
import com.example.prm.models.PaymentStatusResponse;
import com.example.prm.models.Service;
import com.example.prm.models.ServiceTemplateItemsResponse;
import com.example.prm.models.ServiceTemplateResponse;
import com.example.prm.models.TechnicianBookingsResponse;
import com.example.prm.models.TechnicianResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface TechnicianApiService {
    
    // Lấy thông tin technician theo ID
    @GET("Technician/{id}")
    Call<ApiResponse<TechnicianResponse>> getTechnicianById(
        @Header("Authorization") String token,
        @Path("id") int technicianId
    );
    
    // Lấy thông tin technician theo User ID (thông qua repository)
    @GET("Technician/by-user/{userId}")
    Call<ApiResponse<TechnicianResponse>> getTechnicianByUserId(
        @Header("Authorization") String token,
        @Path("userId") int userId
    );
    
    // Lấy danh sách bookings của technician theo ngày
    @GET("Technician/{technicianId}/bookings")
    Call<ApiResponse<TechnicianBookingsResponse>> getTechnicianBookings(
        @Header("Authorization") String token,
        @Path("technicianId") int technicianId,
        @Query("date") String date // Format: YYYY-MM-DD
    );
    
    // Lấy chi tiết booking
    @GET("Booking/{id}")
    Call<ApiResponse<BookingDetailResponse>> getBookingDetail(
        @Header("Authorization") String token,
        @Path("id") int bookingId
    );
    
    // Lấy thông tin service
    @GET("Service/{id}")
    Call<ApiResponse<Service>> getServiceDetail(
        @Header("Authorization") String token,
        @Path("id") int serviceId
    );
    
    // Lấy template checklist theo service ID
    @GET("service-templates/active")
    Call<ServiceTemplateResponse> getServiceTemplates(
        @Header("Authorization") String token,
        @Query("serviceId") int serviceId
    );
    
    // Lấy danh sách phụ tùng cần kiểm tra trong template
    @GET("service-templates/{templateId}/items")
    Call<ServiceTemplateItemsResponse> getTemplateItems(
        @Header("Authorization") String token,
        @Path("templateId") int templateId
    );
    
    // Đánh giá part trong checklist
    @PUT("maintenance-checklist/{bookingId}/parts/{partId}")
    Call<ApiResponse<Void>> evaluatePart(
        @Header("Authorization") String token,
        @Path("bookingId") int bookingId,
        @Path("partId") int partId,
        @retrofit2.http.Body EvaluatePartRequest request
    );
    
    // Request body cho evaluate part
    class EvaluatePartRequest {
        private String description;
        private String result; // "PASS" hoặc "FAIL"
        
        public EvaluatePartRequest(String result, String description) {
            this.result = result;
            this.description = description;
        }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getResult() { return result; }
        public void setResult(String result) { this.result = result; }
    }
    
    // Init maintenance checklist for booking
    @POST("maintenance-checklist/{bookingId}/init")
    Call<ChecklistInitResponse> initChecklist(
        @Header("Authorization") String token,
        @Path("bookingId") int bookingId
    );
    
    // Get maintenance checklist with results
    @GET("maintenance-checklist/{bookingId}")
    Call<ChecklistResponse> getChecklist(
        @Header("Authorization") String token,
        @Path("bookingId") int bookingId
    );
    
    // Update checklist status
    @PUT("maintenance-checklist/{bookingId}/status")
    Call<ApiResponse<Void>> updateChecklistStatus(
        @Header("Authorization") String token,
        @Path("bookingId") int bookingId,
        @retrofit2.http.Body ChecklistStatusRequest request
    );
    
    // Request body for checklist status update
    class ChecklistStatusRequest {
        private String status; // "COMPLETED"
        
        public ChecklistStatusRequest(String status) {
            this.status = status;
        }
        
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }
    
    // Get invoice for booking
    @GET("bookings/{bookingId}/invoice")
    Call<ApiResponse<InvoiceResponse>> getInvoice(
        @Header("Authorization") String token,
        @Path("bookingId") int bookingId
    );
    
    // Create payment link for booking
    @POST("bookings/{bookingId}/charges/link")
    Call<PaymentLinkResponse> createPaymentLink(
        @Header("Authorization") String token,
        @Path("bookingId") int bookingId
    );
    
    // Get charges breakdown for booking
    @GET("bookings/{bookingId}/charges")
    Call<ChargesResponse> getCharges(
        @Header("Authorization") String token,
        @Path("bookingId") int bookingId
    );
    
    // ===== Parts API =====
    
    // Get all available parts
    @GET("Part/availability")
    Call<PartsResponse> getAllParts(
        @Header("Authorization") String token
    );
    
    // Get part by ID
    @GET("Part/{partId}")
    Call<ApiResponse<Part>> getPartById(
        @Header("Authorization") String token,
        @Path("partId") int partId
    );
    
    // Check payment status for booking
    @GET("Payment/booking/{bookingId}/payment-status")
    Call<PaymentStatusResponse> checkPaymentStatus(
        @Path("bookingId") int bookingId
    );
    
    // Confirm payment after user pays via PayOS
    @POST("bookings/{bookingId}/charges/confirm")
    Call<ApiResponse<Object>> confirmPayment(
        @Header("Authorization") String token,
        @Path("bookingId") int bookingId,
        @Query("orderCode") long orderCode
    );
}
