package com.example.restaurantapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.restaurantapp.adapters.MenuAdapter;
import com.example.restaurantapp.models.MenuItem;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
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
    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        // Ánh xạ View
        rvMenu = findViewById(R.id.rvMenu);
        fabAddFood = findViewById(R.id.fabAddFood);
        rvMenu.setLayoutManager(new LinearLayoutManager(this));

        menuList = new ArrayList<>();
        db = FirebaseFirestore.getInstance();

        menuAdapter = new MenuAdapter(menuList, itemId -> deleteFood(itemId));
        rvMenu.setAdapter(menuAdapter);

        fabAddFood.setOnClickListener(v -> showAddFoodDialog());

        listenToMenuRealtime();

        // Cấu hình Drawer Layout
        drawerLayout = findViewById(R.id.drawerLayout);
        NavigationView navigationView = findViewById(R.id.navigationView);
        Toolbar toolbar = findViewById(R.id.toolbar);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.app_name, R.string.app_name);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Xử lý sự kiện click Menu
        navigationView.setCheckedItem(R.id.nav_menu);
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_orders) {
                Intent intent = new Intent(MenuActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            } else if (id == R.id.nav_stats) {
                startActivity(new Intent(MenuActivity.this, StatisticsActivity.class));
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

    private void showAddFoodDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Thêm món ăn mới");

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

            db.collection("Menu").add(newItem)
                    .addOnSuccessListener(documentReference -> Toast.makeText(this, "Đã thêm món thành công!", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(this, "Lỗi thêm món", Toast.LENGTH_SHORT).show());
        });

        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    private void deleteFood(String itemId) {
        db.collection("Menu").document(itemId).delete()
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Đã xóa món ăn!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Xóa thất bại", Toast.LENGTH_SHORT).show());
    }
}