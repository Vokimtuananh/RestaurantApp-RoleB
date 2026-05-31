package com.example.restaurantapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class StatisticsActivity extends AppCompatActivity {

    private TextView tvTotalOrders, tvTotalRevenue;
    private FirebaseFirestore db;
    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        // Ánh xạ View
        tvTotalOrders = findViewById(R.id.tvTotalOrders);
        tvTotalRevenue = findViewById(R.id.tvTotalRevenue);
        db = FirebaseFirestore.getInstance();

        // Tính toán thống kê
        calculateStatistics();

        // Cấu hình Drawer Layout
        drawerLayout = findViewById(R.id.drawerLayout);
        NavigationView navigationView = findViewById(R.id.navigationView);
        Toolbar toolbar = findViewById(R.id.toolbar);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.app_name, R.string.app_name);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Xử lý sự kiện click Menu
        navigationView.setCheckedItem(R.id.nav_stats);
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_orders) {
                Intent intent = new Intent(StatisticsActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            } else if (id == R.id.nav_menu) {
                startActivity(new Intent(StatisticsActivity.this, MenuActivity.class));
                finish();
            }
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // Xử lý nút Back của điện thoại
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    finish();
                }
            }
        });
    }

    private void calculateStatistics() {
        db.collection("Orders")
                .whereEqualTo("status", "delivered")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        int orderCount = 0;
                        double totalRevenue = 0;

                        for (QueryDocumentSnapshot document : task.getResult()) {
                            orderCount++;
                            if (document.contains("totalAmount")) {
                                totalRevenue += document.getDouble("totalAmount");
                            }
                        }

                        tvTotalOrders.setText(String.valueOf(orderCount));
                        tvTotalRevenue.setText(String.format("%,.0f VNĐ", totalRevenue));
                    } else {
                        Toast.makeText(this, "Lỗi khi tải dữ liệu thống kê", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}