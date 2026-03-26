package com.example.offlinepay;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import com.google.android.material.card.MaterialCardView;
import java.util.*;

public class MainActivity extends AppCompatActivity {

    private static final int PICK_IMAGE = 100;
    TextView txtBalanceFooter, txtAccNo, txtHolderName, txtBankName;
    Button btnHost, btnSend, btnHistory, btnSync;
    ImageView imgProfile;
    MaterialCardView cardAccountInfo;
    LinearLayout containerRecentHistory;
    int balance;
    SharedPreferences sp;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);

        sp = getSharedPreferences("wallet", MODE_PRIVATE);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
        }

        imgProfile = findViewById(R.id.imgProfile);
        txtBalanceFooter = findViewById(R.id.txtBalanceFooter);
        txtAccNo = findViewById(R.id.txtAccNo);
        txtHolderName = findViewById(R.id.txtHolderName);
        txtBankName = findViewById(R.id.txtBankName);
        btnHost = findViewById(R.id.btnHost);
        btnSend = findViewById(R.id.btnSend);
        btnHistory = findViewById(R.id.btnHistory);
        btnSync = findViewById(R.id.btnSync);
        cardAccountInfo = findViewById(R.id.cardAccountInfo);
        containerRecentHistory = findViewById(R.id.containerRecentHistory);

        loadAccountData();

        imgProfile.setOnClickListener(v -> {
            Intent gallery = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI);
            startActivityForResult(gallery, PICK_IMAGE);
        });

        cardAccountInfo.setOnClickListener(v -> showAddAccountDialog());

        loadBalance();
        updateBalance();
        updateRecentHistory();

        btnHost.setOnClickListener(v -> {
            startActivity(new Intent(this, ReceiveMoneyActivity.class));
        });

        btnSend.setOnClickListener(v -> {
            startActivity(new Intent(this, SendAmountActivity.class));
        });
        
        btnSync.setOnClickListener(v -> startActivity(new Intent(this, SyncActivity.class)));
        btnHistory.setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
    }

    private void loadAccountData() {
        String holderName = sp.getString("holderName", "Set Holder Name");
        String accNo = sp.getString("accNo", "Set Account Number");
        String bankName = sp.getString("bankName", "Set Bank Name");
        
        txtHolderName.setText(holderName);
        txtAccNo.setText("A/C: " + accNo);
        txtBankName.setText("Bank: " + bankName);
    }

    private void showAddAccountDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add/Update Account");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_account, null);
        EditText edtHolder = view.findViewById(R.id.edtHolderName);
        EditText edtAcc = view.findViewById(R.id.edtAccountNumber);
        EditText edtBank = view.findViewById(R.id.edtBankName);
        EditText edtUpi = view.findViewById(R.id.edtUpiId);

        edtHolder.setText(sp.getString("holderName", ""));
        edtAcc.setText(sp.getString("accNo", ""));
        edtBank.setText(sp.getString("bankName", ""));
        edtUpi.setText(sp.getString("upiId", ""));

        builder.setView(view);
        builder.setPositiveButton("Save", (dialog, which) -> {
            String holder = edtHolder.getText().toString().trim();
            String acc = edtAcc.getText().toString().trim();
            String bank = edtBank.getText().toString().trim();
            String upi = edtUpi.getText().toString().trim();

            if (holder.isEmpty() || acc.isEmpty() || bank.isEmpty() || upi.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            sp.edit()
                .putString("holderName", holder)
                .putString("accNo", acc)
                .putString("bankName", bank)
                .putString("upiId", upi)
                .putString("name", holder)
                .apply();

            loadAccountData();
            Toast.makeText(this, "Account updated successfully", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && requestCode == PICK_IMAGE) {
            Uri imageUri = data.getData();
            imgProfile.setImageURI(imageUri);
        }
    }

    void loadBalance() {
        balance = sp.getInt("balance", 1000);
    }

    void updateRecentHistory() {
        containerRecentHistory.removeAllViews();
        String recent = sp.getString("recent", "");
        if (recent.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No recent transfers");
            empty.setPadding(20, 20, 20, 20);
            containerRecentHistory.addView(empty);
            return;
        }

        String[] lines = recent.split("\n");
        int count = 0;
        for (String line : lines) {
            if (line.isEmpty()) continue;
            if (count >= 5) break; // Updated to show 5 recent transactions

            View itemView = LayoutInflater.from(this).inflate(R.layout.item_history, containerRecentHistory, false);
            TextView txtType = itemView.findViewById(R.id.txtType);
            TextView txtAmount = itemView.findViewById(R.id.txtAmount);
            TextView txtTime = itemView.findViewById(R.id.txtTime);
            TextView txtIcon = itemView.findViewById(R.id.txtIcon);

            try {
                String type = line.split(" ₹")[0];
                String amount = line.split(" ₹")[1];
                txtType.setText(type);
                txtAmount.setText("₹ " + amount);
                txtTime.setText("Just now");

                // RED for sent or Add to Bank
                if (type.toLowerCase().contains("sent") || type.toLowerCase().contains("synced") || type.toLowerCase().contains("to bank")) {
                    txtIcon.setText("↗");
                    txtIcon.setBackgroundResource(R.drawable.circle_bg_red);
                } else {
                    txtIcon.setText("↙");
                    txtIcon.setBackgroundResource(R.drawable.circle_bg_green);
                }
            } catch (Exception e) {
                txtType.setText(line);
            }

            containerRecentHistory.addView(itemView);
            count++;
        }
    }

    void updateBalance() {
        String balStr = "₹ " + balance;
        txtBalanceFooter.setText("Available Balance: " + balStr);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBalance();
        updateBalance();
        updateRecentHistory();
        loadAccountData();
    }
}
