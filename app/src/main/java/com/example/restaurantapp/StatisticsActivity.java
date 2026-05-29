package com.example.restaurantapp;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class StatisticsActivity extends AppCompatActivity {

    private TextView tvTotalOrders, tvTotalRevenue;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        tvTotalOrders = findViewById(R.id.tvTotalOrders);
        tvTotalRevenue = findViewById(R.id.tvTotalRevenue);
        db = FirebaseFirestore.getInstance();

        calculateStatistics();
    }

    private void calculateStatistics() {
        // Chỉ lấy những đơn hàng đã giao thành công (delivered)
        db.collection("Orders")
                .whereEqualTo("status", "delivered")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        int orderCount = 0;
                        double totalRevenue = 0;

                        // Vòng lặp cộng dồn doanh thu
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            orderCount++;
                            // Ép kiểu cẩn thận để tránh lỗi crash nếu dữ liệu nhập thiếu
                            if (document.contains("totalAmount")) {
                                totalRevenue += document.getDouble("totalAmount");
                            }
                        }

                        // Hiển thị lên màn hình
                        tvTotalOrders.setText(String.valueOf(orderCount));
                        tvTotalRevenue.setText(String.format("%,.0f VNĐ", totalRevenue));

                    } else {
                        Toast.makeText(this, "Lỗi khi tải dữ liệu thống kê", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}