package com.example.restaurantapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.restaurantapp.adapters.MenuAdapter;
import com.example.restaurantapp.models.MenuItem;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class MenuActivity extends AppCompatActivity {

    private RecyclerView rvMenu;
    private MenuAdapter menuAdapter;
    private List<MenuItem> menuList;
    private FloatingActionButton fabAddFood;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        rvMenu = findViewById(R.id.rvMenu);
        fabAddFood = findViewById(R.id.fabAddFood);
        rvMenu.setLayoutManager(new LinearLayoutManager(this));

        menuList = new ArrayList<>();
        db = FirebaseFirestore.getInstance();

        menuAdapter = new MenuAdapter(menuList, itemId -> deleteFood(itemId));
        rvMenu.setAdapter(menuAdapter);

        fabAddFood.setOnClickListener(v -> showAddFoodDialog());

        listenToMenuRealtime();
    }

    // 1. Lắng nghe danh sách món ăn thời gian thực từ Firestore
    private void listenToMenuRealtime() {
        db.collection("Menu")
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;

                    menuList.clear();
                    if (value != null) {
                        for (QueryDocumentSnapshot doc : value) {
                            MenuItem item = doc.toObject(MenuItem.class);
                            item.setItemId(doc.getId());
                            menuList.add(item);
                        }
                    }
                    menuAdapter.notifyDataSetChanged();
                });
    }

    // 2. Hiển thị Dialog Form để điền thông tin món mới
    private void showAddFoodDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Thêm món ăn mới");

        // Gắn giao diện động gồm các ô nhập liệu
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_food, null);
        builder.setView(view);

        EditText edtName = view.findViewById(R.id.edtFoodName);
        EditText edtPrice = view.findViewById(R.id.edtFoodPrice);
        EditText edtDesc = view.findViewById(R.id.edtFoodDesc);

        builder.setPositiveButton("Thêm", (dialog, which) -> {
            String name = edtName.getText().toString().trim();
            String priceStr = edtPrice.getText().toString().trim();
            String desc = edtDesc.getText().toString().trim();

            if (name.isEmpty() || priceStr.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập tên và giá món!", Toast.LENGTH_SHORT).show();
                return;
            }

            double price = Double.parseDouble(priceStr);
            MenuItem newItem = new MenuItem(name, price, desc);

            // Đẩy dữ liệu lên Firestore
            db.collection("Menu").add(newItem)
                    .addOnSuccessListener(documentReference -> Toast.makeText(this, "Đã thêm món thành công!", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(this, "Lỗi thêm món", Toast.LENGTH_SHORT).show());
        });

        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    // 3. Xóa món ăn khỏi Firestore
    private void deleteFood(String itemId) {
        db.collection("Menu").document(itemId).delete()
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Đã xóa món ăn!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Xóa thất bại", Toast.LENGTH_SHORT).show());
    }
}