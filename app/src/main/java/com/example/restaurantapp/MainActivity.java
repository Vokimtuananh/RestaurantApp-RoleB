package com.example.restaurantapp;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.viewpager2.widget.ViewPager2;
import com.example.restaurantapp.adapters.ViewPagerAdapter;
import com.example.restaurantapp.fragments.OrderListFragment;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import java.util.Arrays;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private androidx.appcompat.widget.Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Ánh xạ các thành phần giao diện
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        toolbar = findViewById(R.id.toolbar);
        TabLayout tabLayout = findViewById(R.id.tabLayout);
        ViewPager2 viewPager = findViewById(R.id.viewPager);

        // 2. Cấu hình nút Hamburger (3 gạch) để mở Menu
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.app_name, R.string.app_name);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // 3. Xử lý sự kiện khi bấm vào các mục trong Menu trượt
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_menu) {
                // Chuyển sang trang Quản lý Thực đơn
                startActivity(new Intent(MainActivity.this, MenuActivity.class));
            } else if (id == R.id.nav_stats) {
                // Chuyển sang trang Thống kê
                startActivity(new Intent(MainActivity.this, StatisticsActivity.class));
            }

            // Đóng menu sau khi chọn xong
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // 4. Code cấu hình ViewPager 3 Tab (GIỮ NGUYÊN NHƯ CŨ)
        ViewPagerAdapter pagerAdapter = new ViewPagerAdapter(this);
        pagerAdapter.addFragment(new OrderListFragment(Arrays.asList("pending")), "Đơn mới");
        pagerAdapter.addFragment(new OrderListFragment(Arrays.asList("confirmed", "preparing")), "Đang xử lý");
        pagerAdapter.addFragment(new OrderListFragment(Arrays.asList("ready", "delivered", "cancelled")), "Hoàn thành");

        viewPager.setAdapter(pagerAdapter);

        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> tab.setText(pagerAdapter.getTitle(position))
        ).attach();
        // Xử lý nút Back chuẩn mới (Đặt ở cuối hàm onCreate)
        getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    // Nếu Menu đang mở thì đóng Menu lại
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    // Nếu Menu đã đóng thì thoát app
                    finish();
                }
            }
        });
    }
}