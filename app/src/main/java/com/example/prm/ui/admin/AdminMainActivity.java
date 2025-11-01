package com.example.prm.ui.admin;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.example.prm.R;
import com.example.prm.ui.admin.dashboard.DashboardFragment;
import com.example.prm.ui.auth.LoginActivity;
import com.google.android.material.navigation.NavigationView;

public class AdminMainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        android.util.Log.d("AdminMainActivity", "onCreate() - STARTED");
        setContentView(R.layout.activity_admin_main);

        sharedPreferences = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        android.util.Log.d("AdminMainActivity", "onCreate() - Layout set, initializing views...");

        // Setup toolbar
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Setup drawer
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Setup header
        setupNavigationHeader();

        // Load dashboard fragment by default
        if (savedInstanceState == null) {
            loadFragment(new DashboardFragment());
            navigationView.setCheckedItem(R.id.nav_dashboard);
            setTitle("Dashboard");
        }
    }

    private void setupNavigationHeader() {
        if (navigationView.getHeaderCount() > 0) {
            TextView tvName = navigationView.getHeaderView(0).findViewById(R.id.nav_header_name);
            TextView tvEmail = navigationView.getHeaderView(0).findViewById(R.id.nav_header_email);

            String fullName = sharedPreferences.getString("full_name", "Admin");
            String email = sharedPreferences.getString("email", "admin@evservice.vn");

            if (tvName != null) tvName.setText(fullName);
            if (tvEmail != null) tvEmail.setText(email);
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.nav_dashboard) {
            loadFragment(new DashboardFragment());
            setTitle("Dashboard");
        } else if (itemId == R.id.nav_users) {
            loadFragment(new com.example.prm.ui.admin.users.UsersFragment());
            setTitle("Users Management");
        } else if (itemId == R.id.nav_staff) {
            loadFragment(new com.example.prm.ui.admin.staff.StaffFragment());
            setTitle("Staff Management");
        } else if (itemId == R.id.nav_technicians) {
            loadFragment(new com.example.prm.ui.admin.technicians.TechniciansFragment());
            setTitle("Technicians Management");
        } else if (itemId == R.id.nav_centers) {
            loadFragment(new com.example.prm.ui.admin.centers.CentersFragment());
            setTitle("Centers Management");
        } else if (itemId == R.id.nav_services) {
            loadFragment(new com.example.prm.ui.admin.services.ServicesFragment());
            setTitle("Services Management");
        } else if (itemId == R.id.nav_parts) {
            Toast.makeText(this, "Parts & Inventory - Coming soon", Toast.LENGTH_SHORT).show();
            setTitle("Parts & Inventory");
        } else if (itemId == R.id.nav_bookings) {
            Toast.makeText(this, "Bookings - Coming soon", Toast.LENGTH_SHORT).show();
            setTitle("Bookings Management");
        } else if (itemId == R.id.nav_orders) {
            Toast.makeText(this, "Orders - Coming soon", Toast.LENGTH_SHORT).show();
            setTitle("Orders Management");
        } else if (itemId == R.id.nav_promotions) {
            Toast.makeText(this, "Promotions - Coming soon", Toast.LENGTH_SHORT).show();
            setTitle("Promotions Management");
        } else if (itemId == R.id.nav_reports) {
            loadFragment(new com.example.prm.ui.admin.reports.ReportsFragment());
            setTitle("Reports & Analytics");
        } else if (itemId == R.id.nav_feedbacks) {
            Toast.makeText(this, "Feedbacks - Coming soon", Toast.LENGTH_SHORT).show();
            setTitle("Feedbacks");
        } else if (itemId == R.id.nav_logout) {
            logout();
            return true;
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    private void logout() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
