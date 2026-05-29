package com.example.restaurantapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.restaurantapp.models.Order;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class OrderDetailActivity extends AppCompatActivity {

    private TextView tvStatus;
    private Button btnAction, btnCancel;
    private FirebaseFirestore db;
    private String orderId;
    private Order currentOrder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);

        tvStatus = findViewById(R.id.tvStatusDetail);
        btnAction = findViewById(R.id.btnAction);
        btnCancel = findViewById(R.id.btnCancel);

        db = FirebaseFirestore.getInstance();
        orderId = getIntent().getStringExtra("ORDER_ID");

        if (orderId != null) {
            loadOrderDetail();
        }
    }

    private void loadOrderDetail() {
        db.collection("Orders").document(orderId)
                .addSnapshotListener((doc, e) -> {
                    if (e != null || doc == null || !doc.exists()) return;

                    currentOrder = doc.toObject(Order.class);
                    tvStatus.setText("Trạng thái: " + currentOrder.getStatus());

                    updateUIButtons(currentOrder.getStatus());
                });
    }

    // Logic thay đổi nút bấm dựa trên trạng thái
    private void updateUIButtons(String status) {
        btnCancel.setVisibility(View.VISIBLE); // Luôn cho phép hủy (trừ khi đã giao)

        switch (status) {
            case "pending":
                btnAction.setText("Xác nhận đơn");
                btnAction.setOnClickListener(v -> updateStatus("confirmed", "confirmedAt"));
                break;
            case "confirmed":
                btnAction.setText("Bắt đầu nấu");
                btnAction.setOnClickListener(v -> updateStatus("preparing", null));
                break;
            case "preparing":
                btnAction.setText("Món đã sẵn sàng");
                btnAction.setOnClickListener(v -> updateStatus("ready", "readyAt"));
                break;
            default:
                btnAction.setVisibility(View.GONE);
                btnCancel.setVisibility(View.GONE);
                break;
        }

        btnCancel.setOnClickListener(v -> updateStatus("cancelled", null)); // Thực tế nên có Dialog nhập lý do
    }

    // Cập nhật trạng thái lên Firestore kèm theo Timestamp
    private void updateStatus(String newStatus, String timestampField) {
        DocumentReference orderRef = db.collection("Orders").document(orderId);

        Map<String, Object> updates = new HashMap<>();
        updates.put("status", newStatus);

        // Nếu có trường thời gian cần lưu (confirmedAt, readyAt)
        if (timestampField != null) {
            updates.put(timestampField, FieldValue.serverTimestamp());
        }

        orderRef.update(updates)
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Đã cập nhật: " + newStatus, Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Lỗi cập nhật", Toast.LENGTH_SHORT).show());
    }
}