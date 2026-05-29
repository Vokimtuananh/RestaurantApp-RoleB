package com.example.restaurantapp.fragments;

import android.content.Intent;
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
import androidx.recyclerview.widget.RecyclerView;

import com.example.restaurantapp.OrderDetailActivity;
import com.example.restaurantapp.R;
import com.example.restaurantapp.adapters.OrderAdapter;
import com.example.restaurantapp.models.Order;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class OrderListFragment extends Fragment {

    private RecyclerView recyclerView;
    private OrderAdapter adapter;
    private List<Order> orderList;
    private FirebaseFirestore db;
    private List<String> statusFilters;

    // Constructor nhận vào danh sách trạng thái muốn lọc
    public OrderListFragment(List<String> statusFilters) {
        this.statusFilters = statusFilters;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_order_list, container, false);

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        orderList = new ArrayList<>();

        adapter = new OrderAdapter(orderList, orderId -> {
            // Khi click vào đơn hàng, mở màn hình chi tiết
            Intent intent = new Intent(getContext(), OrderDetailActivity.class);
            intent.putExtra("ORDER_ID", orderId);
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        loadOrdersRealtime();

        return view;
    }

    private void loadOrdersRealtime() {
        // Dùng whereIn để lọc nhiều trạng thái cùng lúc
        db.collection("Orders")
                .whereIn("status", statusFilters)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Log.e("Firestore", "Error: ", error);
                        return;
                    }
                    orderList.clear();
                    if (value != null) {
                        for (QueryDocumentSnapshot doc : value) {
                            Order order = doc.toObject(Order.class);
                            order.setOrderId(doc.getId());
                            orderList.add(order);
                        }
                    }
                    adapter.notifyDataSetChanged();
                });
    }
}