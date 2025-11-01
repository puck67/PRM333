package com.example.prm.ui.home;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.BroadcastReceiver;
import android.content.IntentFilter;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.prm.R;
import com.example.prm.databinding.FragmentHomeRedesignBinding;
import com.example.prm.models.Vehicle;
import com.example.prm.models.VehicleListResponse;
import com.example.prm.models.Destination;
import com.example.prm.models.Center;
import com.example.prm.models.CenterListResponse;
import com.example.prm.network.ApiClient;
import com.example.prm.network.VehicleApiService;
import com.example.prm.network.CenterApiService;
import com.example.prm.ui.adapter.VehicleAdapter;
import com.example.prm.ui.adapter.DestinationAdapter;
import com.example.prm.ui.adapter.CenterCardAdapter;
import com.example.prm.ui.booking.CenterDetailActivity;
import androidx.viewpager2.widget.ViewPager2;
import androidx.viewpager2.widget.CompositePageTransformer;
import androidx.viewpager2.widget.MarginPageTransformer;
import android.widget.TextView;
import com.example.prm.ui.auth.LoginActivity;
import com.example.prm.ui.booking.CenterListActivity;
import com.example.prm.ui.profile.ProfileActivity;
import com.example.prm.ui.profile.ProfileModernActivity;
import com.example.prm.ui.vehicle.AddVehicleActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {
    
    private static final String TAG = "HomeFragment";
    private FragmentHomeRedesignBinding binding;
    private VehicleAdapter vehicleAdapter;
    private DestinationAdapter destinationAdapter;
    private CenterCardAdapter centerAdapter;
    private VehicleApiService vehicleApiService;
    private CenterApiService centerApiService;
    private BroadcastReceiver refreshReceiver;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeRedesignBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Show loading first to prevent black screen
        if (binding != null) {
            binding.getRoot().setVisibility(View.VISIBLE);
        }
        
        setupViews();
        setupRecyclerView();
        
        // Check if need to refresh vehicles from AddVehicleActivity
        if (getActivity() != null && getActivity().getIntent().getBooleanExtra("refresh_vehicles", false)) {
            loadUserVehicles();
            getActivity().getIntent().removeExtra("refresh_vehicles"); // Clear flag
        }

        // Register broadcast to refresh vehicles
        refreshReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if ("com.example.prm.REFRESH_VEHICLES".equals(intent.getAction())) {
                    loadUserVehicles();
                }
            }
        };
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                requireContext().registerReceiver(refreshReceiver, 
                    new IntentFilter("com.example.prm.REFRESH_VEHICLES"), 
                    Context.RECEIVER_NOT_EXPORTED);
            } else {
                requireContext().registerReceiver(refreshReceiver, 
                    new IntentFilter("com.example.prm.REFRESH_VEHICLES"));
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to register broadcast receiver", e);
        }
    }
    
    private void setupViews() {
        // Load user info from SharedPreferences
        loadUserInfo();
        
        // Setup ViewPager2 for destinations carousel
        setupDestinationCarousel();
        
        // Setup search and filter
        setupSearchAndFilter();
        
        // Setup avatar click to navigate to profile
        binding.avatar.setOnClickListener(v -> {
            // Check if user is logged in before going to profile
            SharedPreferences sharedPreferences = getActivity().getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
            String token = sharedPreferences.getString("token", "");
            
            if (token.isEmpty()) {
                // User not logged in, go to login screen
                Toast.makeText(getActivity(), "Vui lòng đăng nhập trước", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(getActivity(), LoginActivity.class);
                startActivity(intent);
            } else {
                // User logged in, go to profile
                Intent intent = new Intent(getActivity(), ProfileModernActivity.class);
                startActivity(intent);
            }
        });
        
        // Setup maintenance button click
        binding.btnMaintenance.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), com.example.prm.ui.booking.BookingStepperActivity.class);
            startActivity(intent);
        });
        
        // Setup centers RecyclerView
        setupCentersRecyclerView();
        
        // Setup bottom navigation
        setupBottomNavigation();
    }

    private void setupRecyclerView() {
        vehicleAdapter = new VehicleAdapter();
        
        vehicleAdapter.setOnVehicleClickListener(vehicle -> {
            // Handle vehicle click if needed
            Toast.makeText(getContext(), "Clicked: " + vehicle.getLicensePlate(), Toast.LENGTH_SHORT).show();
        });
        
        vehicleAdapter.setOnBookServiceClickListener(vehicle -> {
            // Navigate to booking stepper
            Intent intent = new Intent(getActivity(), com.example.prm.ui.booking.BookingStepperActivity.class);
            startActivity(intent);
        });
        
        // Delay API initialization và load vehicles để tránh ANR
        binding.getRoot().post(this::loadUserVehicles);
    }
    
    private void setupDestinationCarousel() {
        destinationAdapter = new DestinationAdapter();
        binding.vpHeroCards.setAdapter(destinationAdapter);
        
        // Setup page transformer for carousel effect
        CompositePageTransformer transformer = new CompositePageTransformer();
        transformer.addTransformer(new MarginPageTransformer(40));
        transformer.addTransformer(new ViewPager2.PageTransformer() {
            @Override
            public void transformPage(@NonNull View page, float position) {
                float scale = 0.85f + (1 - Math.abs(position)) * 0.15f;
                page.setScaleY(scale);
            }
        });
        binding.vpHeroCards.setPageTransformer(transformer);
        binding.vpHeroCards.setOffscreenPageLimit(3);
        
        // Set click listeners
        destinationAdapter.setOnClickListener(new DestinationAdapter.OnDestinationClickListener() {
            @Override
            public void onDestinationClick(Destination destination) {
                // Check if this is a real vehicle or mock data
                if (destination.getVehicleId() != null) {
                    // Navigate to vehicle detail
                    Intent intent = com.example.prm.ui.vehicle.VehicleDetailActivity.newIntent(
                            getActivity(), destination.getVehicleId());
                    startActivity(intent);
                } else {
                    // Mock data - navigate to booking
                    Intent intent = new Intent(getActivity(), com.example.prm.ui.booking.BookingStepperActivity.class);
                    startActivity(intent);
                }
            }
            
            @Override
            public void onSeeMoreClick(Destination destination) {
                // Check if this is a real vehicle or mock data
                if (destination.getVehicleId() != null) {
                    // Navigate to vehicle detail
                    Intent intent = com.example.prm.ui.vehicle.VehicleDetailActivity.newIntent(
                            getActivity(), destination.getVehicleId());
                    startActivity(intent);
                } else {
                    // Mock data - navigate to booking
                    Intent intent = new Intent(getActivity(), com.example.prm.ui.booking.BookingStepperActivity.class);
                    startActivity(intent);
                }
            }
            
            @Override
            public void onFavoriteClick(Destination destination) {
                Toast.makeText(getContext(), "Favorite toggled", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void setupSearchAndFilter() {
        // Setup search functionality
        binding.etSearch.setOnEditorActionListener((v, actionId, event) -> {
            String query = binding.etSearch.getText().toString();
            if (!query.isEmpty()) {
                Toast.makeText(getContext(), "Searching: " + query, Toast.LENGTH_SHORT).show();
            }
            return false;
        });
        
        // Setup filter button
        binding.btnFilter.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Filter clicked", Toast.LENGTH_SHORT).show();
        });
    }
    
    private void setupBottomNavigation() {
        // Setup bottom navigation clicks
        binding.navHome.setOnClickListener(v -> {
            // Already on home, do nothing or refresh
        });
        
        binding.navList.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), com.example.prm.ui.booking.BookingHistoryActivity.class);
            startActivity(intent);
        });
        
        binding.navHeart.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Favorites coming soon", Toast.LENGTH_SHORT).show();
        });
        
        binding.navMore.setOnClickListener(v -> {
            // Check if user is logged in
            SharedPreferences sharedPreferences = getActivity().getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
            String token = sharedPreferences.getString("token", "");
            
            if (token.isEmpty()) {
                Intent intent = new Intent(getActivity(), LoginActivity.class);
                startActivity(intent);
            } else {
                Intent intent = new Intent(getActivity(), ProfileModernActivity.class);
                startActivity(intent);
            }
        });
    }

    private void loadUserVehicles() {
        try {
            if (getActivity() == null) return;
            
            // Lazy init API service để tránh ANR
            if (vehicleApiService == null) {
                vehicleApiService = ApiClient.getVehicleApiService();
            }
            
            SharedPreferences sharedPreferences = getActivity().getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
            String token = sharedPreferences.getString("token", "");
            int userId = sharedPreferences.getInt("user_id", 0);
            int customerId = sharedPreferences.getInt("customer_id", 0);
            
            // Debug log
            Log.d(TAG, "Token exists: " + !token.isEmpty());
            Log.d(TAG, "UserId: " + userId);
            Log.d(TAG, "CustomerId: " + customerId);
            if (!token.isEmpty()) {
                Log.d(TAG, "Token prefix: " + token.substring(0, Math.min(20, token.length())));
            }
            
            if (token.isEmpty() || userId <= 0) {
                // User not logged in, show mock destinations
                if (binding != null && destinationAdapter != null) {
                    destinationAdapter.setVehiclesAsDestinations(null);
                }
                Log.w(TAG, "User not logged in or token missing");
                return;
            }
            
            // Để BE tự suy ra customerId từ JWT → truyền null
            Call<VehicleListResponse> call = vehicleApiService.getCustomerVehicles("Bearer " + token, null, 1, 10, "");
        call.enqueue(new Callback<VehicleListResponse>() {
            @Override
            public void onResponse(Call<VehicleListResponse> call, Response<VehicleListResponse> response) {
                // Check if fragment is still alive
                if (binding == null) {
                    Log.w(TAG, "Fragment binding is null, ignoring response");
                    return;
                }
                
                Log.d(TAG, "API Response Code: " + response.code());
                if (response.isSuccessful() && response.body() != null) {
                    VehicleListResponse vehicleResponse = response.body();
                    Log.d(TAG, "API Success: " + vehicleResponse.isSuccess());
                    Log.d(TAG, "API Message: " + vehicleResponse.getMessage());
                    
                    if (vehicleResponse.getData() != null) {
                        Log.d(TAG, "Data exists, vehicles count: " + 
                            (vehicleResponse.getData().getVehicles() != null ? 
                             vehicleResponse.getData().getVehicles().size() : "null"));
                    } else {
                        Log.d(TAG, "Data is null");
                    }
                    
                    if (vehicleResponse.isSuccess() && vehicleResponse.getData() != null && 
                        vehicleResponse.getData().getVehicles() != null && 
                        !vehicleResponse.getData().getVehicles().isEmpty()) {
                        
                        // Update destination carousel with vehicle data
                        destinationAdapter.setVehiclesAsDestinations(vehicleResponse.getData().getVehicles());
                        
                        Log.d(TAG, "Loaded " + vehicleResponse.getData().getVehicles().size() + " vehicles");
                    } else {
                        // Show mock destinations when no vehicles
                        destinationAdapter.setVehiclesAsDestinations(null);
                        
                        Log.d(TAG, "No vehicles found for user");
                    }
                } else {
                    // Error loading vehicles, show mock destinations
                    destinationAdapter.setVehiclesAsDestinations(null);
                    Log.e(TAG, "Failed to load vehicles: " + response.code());
                    
                    // Debug: Log error response
                    try {
                        if (response.errorBody() != null) {
                            String errorBody = response.errorBody().string();
                            Log.e(TAG, "Error body: " + errorBody);
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error reading error body", e);
                    }
                }
            }
            
            @Override
            public void onFailure(Call<VehicleListResponse> call, Throwable t) {
                if (binding != null && destinationAdapter != null) {
                    destinationAdapter.setVehiclesAsDestinations(null);
                }
                Log.e(TAG, "Network error loading vehicles", t);
            }
        });
        } catch (Exception e) {
            Log.e(TAG, "Error in loadUserVehicles", e);
            if (binding != null && destinationAdapter != null) {
                destinationAdapter.setVehiclesAsDestinations(null);
            }
        }
    }
    
    private void setupCentersRecyclerView() {
        // Init adapter
        centerAdapter = new CenterCardAdapter();
        
        // Setup RecyclerView
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        binding.rvCenters.setLayoutManager(layoutManager);
        binding.rvCenters.setAdapter(centerAdapter);
        
        // Set click listener
        centerAdapter.setOnCenterClickListener(center -> {
            // Navigate to center detail
            Intent intent = new Intent(getActivity(), CenterDetailActivity.class);
            intent.putExtra("center_id", center.getCenterId());
            intent.putExtra("center_name", center.getCenterName());
            startActivity(intent);
        });
        
        // Load centers
        loadCenters();
    }
    
    private void loadCenters() {
        try {
            if (getActivity() == null) return;
            
            // Show loading
            binding.progressCenters.setVisibility(View.VISIBLE);
            binding.rvCenters.setVisibility(View.GONE);
            binding.layoutEmptyCenters.setVisibility(View.GONE);
            
            // Init API service
            if (centerApiService == null) {
                centerApiService = ApiClient.getRetrofitInstance().create(CenterApiService.class);
            }
            
            // Call API - get active centers
            Call<CenterListResponse> call = centerApiService.getActiveCenters(1, 5, null, null);
            
            call.enqueue(new Callback<CenterListResponse>() {
                @Override
                public void onResponse(Call<CenterListResponse> call, Response<CenterListResponse> response) {
                    if (binding == null) return;
                    
                    binding.progressCenters.setVisibility(View.GONE);
                    
                    Log.d(TAG, "Centers API Response Code: " + response.code());
                    
                    if (response.isSuccessful() && response.body() != null) {
                        CenterListResponse centerResponse = response.body();
                        Log.d(TAG, "Centers API Success: " + centerResponse.isSuccess());
                        
                        if (centerResponse.isSuccess() && centerResponse.getData() != null && 
                            centerResponse.getData().getItems() != null && 
                            !centerResponse.getData().getItems().isEmpty()) {
                            
                            // Update adapter with centers
                            centerAdapter.setCenters(centerResponse.getData().getItems());
                            binding.rvCenters.setVisibility(View.VISIBLE);
                            
                            Log.d(TAG, "Loaded " + centerResponse.getData().getItems().size() + " centers");
                        } else {
                            // Show empty state
                            binding.layoutEmptyCenters.setVisibility(View.VISIBLE);
                            Log.d(TAG, "No centers found");
                        }
                    } else {
                        // Error - show empty state
                        binding.layoutEmptyCenters.setVisibility(View.VISIBLE);
                        Log.e(TAG, "Failed to load centers: " + response.code());
                    }
                }
                
                @Override
                public void onFailure(Call<CenterListResponse> call, Throwable t) {
                    if (binding != null) {
                        binding.progressCenters.setVisibility(View.GONE);
                        binding.layoutEmptyCenters.setVisibility(View.VISIBLE);
                    }
                    Log.e(TAG, "Network error loading centers", t);
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Error in loadCenters", e);
            if (binding != null) {
                binding.progressCenters.setVisibility(View.GONE);
                binding.layoutEmptyCenters.setVisibility(View.VISIBLE);
            }
        }
    }
    
    private void loadUserInfo() {
        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        
        // Load user name
        String userName = sharedPreferences.getString("user_name", "");
        
        if (!userName.isEmpty()) {
            binding.tvGreeting.setText("Hello, " + userName);
        } else {
            // Default values if not logged in
            binding.tvGreeting.setText("Hello, Guest");
        }
    }
    
    @Override
    public void onResume() {
        super.onResume();
        // Reload user info and vehicles when fragment becomes visible again
        if (binding != null) {
            loadUserInfo();
            loadUserVehicles();
            loadCenters();
        }
    }
    
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (refreshReceiver != null) {
            try { requireContext().unregisterReceiver(refreshReceiver); } catch (Exception ignored) {}
            refreshReceiver = null;
        }
        binding = null;
    }
}
