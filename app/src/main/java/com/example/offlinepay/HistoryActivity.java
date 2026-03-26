package com.example.offlinepay;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import java.util.*;

public class HistoryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_history);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        ListView list = findViewById(R.id.listHistory);

        String history = getSharedPreferences("wallet", MODE_PRIVATE)
                .getString("history", "");

        List<String> items = new ArrayList<>(Arrays.asList(history.split("\n")));
        items.removeIf(String::isEmpty);
        Collections.reverse(items);

        list.setAdapter(new HistoryAdapter(items));
    }

    private class HistoryAdapter extends ArrayAdapter<String> {
        public HistoryAdapter(List<String> items) {
            super(HistoryActivity.this, 0, items);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_history, parent, false);
            }

            String fullText = getItem(position);
            TextView txtType = convertView.findViewById(R.id.txtType);
            TextView txtAmount = convertView.findViewById(R.id.txtAmount);
            TextView txtTime = convertView.findViewById(R.id.txtTime);
            TextView txtIcon = convertView.findViewById(R.id.txtIcon);

            try {
                // Format: "Type ₹Amount at Time"
                String[] parts = fullText.split(" at ");
                String left = parts[0];
                String time = parts[1];

                String type = left.split(" ₹")[0];
                String amount = left.split(" ₹")[1];

                txtType.setText(type);
                txtAmount.setText("₹ " + amount);
                txtTime.setText(time);

                // RED for sent or Add to Bank (money leaving the OffPay wallet)
                if (type.toLowerCase().contains("sent") || type.toLowerCase().contains("synced") || type.toLowerCase().contains("to bank")) {
                    txtIcon.setText("↗");
                    txtIcon.setBackgroundResource(R.drawable.circle_bg_red);
                } else {
                    txtIcon.setText("↙");
                    txtIcon.setBackgroundResource(R.drawable.circle_bg_green);
                }

            } catch (Exception e) {
                txtType.setText(fullText);
                txtAmount.setText("");
                txtTime.setText("");
            }

            return convertView;
        }
    }
}
