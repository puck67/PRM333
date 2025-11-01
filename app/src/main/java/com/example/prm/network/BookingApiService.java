package com.example.prm.network;

import com.example.prm.models.ApiResponse;
import com.example.prm.models.AvailabilityResponse;
import com.example.prm.models.BookingHistoryListResponse;
import com.example.prm.models.BookingResponse;
import com.example.prm.models.CreateBookingRequest;
import com.example.prm.models.UpdateBookingStatusRequest;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface BookingApiService {

    @GET("booking/availability")
    Call<AvailabilityResponse> getAvailability(
        @Header("Authorization") String authorization,
        @Query("centerId") int centerId,
        @Query("date") String date,
        @Query("serviceIds") String serviceIds
    );

    @POST("booking")
    Call<BookingResponse> createBooking(
        @Header("Authorization") String authorization,
        @Body CreateBookingRequest request
    );

    @GET("booking/Customer/{customerId}/booking-history")
    Call<BookingHistoryListResponse> getBookingHistory(
        @Header("Authorization") String authorization,
        @Path("customerId") int customerId,
        @Query("page") int page,
        @Query("pageSize") int pageSize,
        @Query("status") String status,
        @Query("sortBy") String sortBy,
        @Query("sortOrder") String sortOrder
    );
    
    @PUT("Booking/{id}/status")
    Call<ApiResponse<BookingResponse>> updateBookingStatus(
        @Header("Authorization") String token,
        @Path("id") int bookingId,
        @Body UpdateBookingStatusRequest request
    );
}
