package com.example.prm.network;

import com.example.prm.models.VehicleModel;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;

public interface VehicleModelApiService {
    
    /**
     * Lấy danh sách các model xe đang active
     */
    @GET("vehiclemodel/active")
    Call<List<VehicleModel>> getActiveModels();
}
