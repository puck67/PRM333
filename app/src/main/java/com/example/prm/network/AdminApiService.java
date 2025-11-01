package com.example.prm.network;

import com.example.prm.models.admin.*;

import retrofit2.Call;
import retrofit2.http.*;

public interface AdminApiService {
    
    // ==================== USER MANAGEMENT ====================
    
    @GET("User")
    Call<UserListResponse> getUsers(
            @Query("pageNumber") int pageNumber,
            @Query("pageSize") int pageSize,
            @Query("searchTerm") String searchTerm,
            @Query("role") String role
    );
    
    @GET("User/{id}")
    Call<ApiResponse<UserDetail>> getUserById(@Path("id") int id);
    
    @POST("User")
    Call<ApiResponse<UserDetail>> createUser(@Body CreateUserRequest request);
    
    @PATCH("User/{id}/activate")
    Call<ApiResponse<Object>> activateUser(@Path("id") int id);
    
    @PATCH("User/{id}/deactivate")
    Call<ApiResponse<Object>> deactivateUser(@Path("id") int id);
    
    @GET("User/find-by-email-or-phone")
    Call<ApiResponse<UserDetail>> findUserByEmailOrPhone(
            @Query("email") String email,
            @Query("phone") String phone
    );
    
    // ==================== STAFF MANAGEMENT ====================
    
    @GET("StaffManagement/staff")
    Call<StaffListResponse> getStaff(
            @Query("centerId") Integer centerId,
            @Query("pageNumber") int pageNumber,
            @Query("pageSize") int pageSize,
            @Query("searchTerm") String searchTerm,
            @Query("position") String position,
            @Query("isActive") Boolean isActive
    );
    
    @GET("StaffManagement/staff/{id}")
    Call<ApiResponse<StaffDetail>> getStaffById(@Path("id") int id);
    
    @POST("StaffManagement/staff")
    Call<ApiResponse<StaffDetail>> createStaff(@Body CreateStaffRequest request);
    
    @PUT("StaffManagement/staff/{id}")
    Call<ApiResponse<StaffDetail>> updateStaff(@Path("id") int id, @Body UpdateStaffRequest request);
    
    @DELETE("StaffManagement/staff/{id}")
    Call<ApiResponse<Object>> deleteStaff(@Path("id") int id);
    
    // ==================== TECHNICIAN MANAGEMENT ====================
    
    @GET("StaffManagement/technician")
    Call<TechnicianListResponse> getTechnicians(
            @Query("centerId") int centerId,
            @Query("pageNumber") int pageNumber,
            @Query("pageSize") int pageSize,
            @Query("searchTerm") String searchTerm,
            @Query("specialization") String specialization,
            @Query("isActive") Boolean isActive
    );
    
    @GET("StaffManagement/technician/{id}")
    Call<ApiResponse<TechnicianDetail>> getTechnicianById(@Path("id") int id);
    
    @POST("StaffManagement/technician")
    Call<ApiResponse<TechnicianDetail>> createTechnician(@Body CreateTechnicianRequest request);
    
    @PUT("StaffManagement/technician/{id}")
    Call<ApiResponse<TechnicianDetail>> updateTechnician(@Path("id") int id, @Body UpdateTechnicianRequest request);
    
    @DELETE("StaffManagement/technician/{id}")
    Call<ApiResponse<Object>> deleteTechnician(@Path("id") int id);
    
    // ==================== CENTER MANAGEMENT ====================
    
    @GET("Center")
    Call<CenterListResponse> getCenters(
            @Query("pageNumber") int pageNumber,
            @Query("pageSize") int pageSize,
            @Query("searchTerm") String searchTerm,
            @Query("city") String city
    );
    
    @GET("Center/{id}")
    Call<ApiResponse<CenterDetail>> getCenterById(@Path("id") int id);
    
    @POST("Center")
    Call<ApiResponse<CenterDetail>> createCenter(@Body CreateCenterRequest request);
    
    @PUT("Center/{id}")
    Call<ApiResponse<CenterDetail>> updateCenter(@Path("id") int id, @Body UpdateCenterRequest request);
    
    @PATCH("Center/{id}/activate")
    Call<ApiResponse<Object>> activateCenter(@Path("id") int id);
    
    @PATCH("Center/{id}/deactivate")
    Call<ApiResponse<Object>> deactivateCenter(@Path("id") int id);
    
    // ==================== SERVICE MANAGEMENT ====================
    
    @GET("Service")
    Call<ServiceListResponse> getServices(
            @Query("pageNumber") int pageNumber,
            @Query("pageSize") int pageSize,
            @Query("searchTerm") String searchTerm,
            @Query("categoryId") Integer categoryId
    );
    
    @GET("Service/{id}")
    Call<ApiResponse<ServiceDetail>> getServiceById(@Path("id") int id);
    
    @POST("Service")
    Call<ApiResponse<ServiceDetail>> createService(@Body CreateServiceRequest request);
    
    @PUT("Service/{id}")
    Call<ApiResponse<ServiceDetail>> updateService(@Path("id") int id, @Body UpdateServiceRequest request);
    
    // ==================== REPORTS ====================
    
    @GET("reports/revenue/aggregate")
    Call<ApiResponse<RevenueAggregateResponse>> getRevenueAggregate(
            @Query("fromDate") String fromDate,
            @Query("toDate") String toDate,
            @Query("source") String source,
            @Query("groupBy") String groupBy,
            @Query("method") String method
    );
    
    @GET("reports/revenue")
    Call<ApiResponse<RevenueResponse>> getRevenue(
            @Query("from") String from,
            @Query("to") String to,
            @Query("method") String method
    );
    
    @GET("reports/orders/top-parts")
    Call<TopPartsResponse> getTopParts(
            @Query("from") String from,
            @Query("to") String to,
            @Query("top") int top
    );
}
