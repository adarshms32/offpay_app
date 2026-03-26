package com.example.offlinepay;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class SyncVerifyActivity extends AppCompatActivity {

    private EditText edtVerifyUpi;
    private TextView txtAmountDisplay, txtSyncActionTitle;
    private ImageView imgSyncType;
    private String currentInput = "";
    private String myUpi = "";
    private int amount = 0;
    private String syncType = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sync_verify);

        edtVerifyUpi = findViewById(R.id.edtVerifyUpi);
        txtAmountDisplay = findViewById(R.id.txtAmountDisplay);
        txtSyncActionTitle = findViewById(R.id.txtSyncActionTitle);
        imgSyncType = findViewById(R.id.imgSyncType);
        Button btnConfirmSync = findViewById(R.id.btnConfirmSync);
        ImageButton btnBack = findViewById(R.id.btnBack);
        ImageButton btnBackspace = findViewById(R.id.btnBackspace);
        GridLayout numericKeypad = findViewById(R.id.numericKeypad);

        amount = getIntent().getIntExtra("amount", 0);
        syncType = getIntent().getStringExtra("syncType");
        
        SharedPreferences sp = getSharedPreferences("wallet", MODE_PRIVATE);
        myUpi = sp.getString("upiId", "user@bank");

        txtAmountDisplay.setText("₹ " + String.format("%,d", amount) + ".00");
        
        if ("buy".equals(syncType)) {
            txtSyncActionTitle.setText("Adding to Wallet from Bank");
            imgSyncType.setImageResource(R.drawable.ic_money);
            imgSyncType.setColorFilter(getResources().getColor(R.color.secondary));
        } else {
            txtSyncActionTitle.setText("Syncing Wallet to Bank");
            imgSyncType.setImageResource(R.drawable.ic_money);
            imgSyncType.setColorFilter(getResources().getColor(R.color.accent));
        }

        btnBack.setOnClickListener(v -> finish());

        // Keypad logic
        for (int i = 0; i < numericKeypad.getChildCount(); i++) {
            View child = numericKeypad.getChildAt(i);
            if (child instanceof Button) {
                Button b = (Button) child;
                b.setOnClickListener(v -> {
                    currentInput += b.getText().toString();
                    updateInput();
                });
            }
        }

        btnBackspace.setOnClickListener(v -> {
            if (currentInput.length() > 0) {
                currentInput = currentInput.substring(0, currentInput.length() - 1);
                updateInput();
            }
        });

        btnConfirmSync.setOnClickListener(v -> {
            if (currentInput.isEmpty()) {
                Toast.makeText(this, "Please enter your UPI ID to confirm", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!currentInput.equalsIgnoreCase(myUpi)) {
                Toast.makeText(this, "Security Check Failed: UPI ID mismatch!", Toast.LENGTH_LONG).show();
                currentInput = "";
                updateInput();
                return;
            }

            processSync();
        });
    }

    private void updateInput() {
        edtVerifyUpi.setText(currentInput);
    }

    private void processSync() {
        SharedPreferences sp = getSharedPreferences("wallet", MODE_PRIVATE);
        int walletBalance = sp.getInt("balance", 1000);
        int bankBalance = sp.getInt("demo_bank", 5000);

        String displayType = "";
        String statusType = "";

        if ("buy".equals(syncType)) {
            bankBalance -= amount;
            walletBalance += amount;
            displayType = "Added to Wallet";
            statusType = "received";
        } else {
            walletBalance -= amount;
            bankBalance += amount;
            displayType = "Synced to Bank";
            statusType = "sent";
        }

        String historyEntry = displayType + " ₹" + amount;
        String time = java.text.DateFormat.getDateTimeInstance().format(new java.util.Date());
        String oldFull = sp.getString("history", "");
        String oldRecent = sp.getString("recent", "");

        sp.edit()
                .putInt("balance", walletBalance)
                .putInt("demo_bank", bankBalance)
                .putString("history", oldFull + "\n" + historyEntry + " at " + time)
                .putString("recent", historyEntry + "\n" + oldRecent)
                .apply();

        Intent intent = new Intent(this, TransactionStatusActivity.class);
        intent.putExtra("amount", amount);
        intent.putExtra("details", displayType + " successfully");
        intent.putExtra("type", statusType);
        startActivity(intent);
        finish();
    }
}
