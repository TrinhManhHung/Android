package com.example.miniproject2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.miniproject2.database.AppDatabase;
import com.example.miniproject2.database.entities.Order;
import com.example.miniproject2.database.entities.OrderDetail;
import com.example.miniproject2.database.entities.Product;

import java.util.List;

public class InvoiceActivity extends AppCompatActivity {
    private TextView tvInvoiceDetails;
    private Button btnBackHome;
    private AppDatabase db;
    private int orderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_invoice);

        db = AppDatabase.getDatabase(this);
        orderId = getIntent().getIntExtra("orderId", -1);

        tvInvoiceDetails = findViewById(R.id.tvInvoiceDetails);
        btnBackHome = findViewById(R.id.btnBackHome);

        loadInvoice();

        btnBackHome.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void loadInvoice() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Order order = db.orderDao().getOrderById(orderId);
            List<OrderDetail> details = db.orderDetailDao().getOrderDetailsByOrderId(orderId);
            
            StringBuilder sb = new StringBuilder();
            sb.append("Order ID: ").append(order.orderId).append("\n");
            sb.append("Date: ").append(order.orderDate).append("\n");
            sb.append("Status: ").append(order.status).append("\n\n");
            sb.append("Products:\n");
            
            double total = 0;
            for (OrderDetail detail : details) {
                Product product = db.productDao().getProductById(detail.productId);
                if (product != null) {
                    sb.append("- ").append(product.productName)
                      .append(" : $").append(product.price).append("\n");
                    total += product.price;
                }
            }
            
            sb.append("\nTotal: $").append(String.format("%.2f", total));
            
            final String invoiceText = sb.toString();
            runOnUiThread(() -> tvInvoiceDetails.setText(invoiceText));
        });
    }
}
