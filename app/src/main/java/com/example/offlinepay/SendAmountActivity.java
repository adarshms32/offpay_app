package com.example.offlinepay;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class SendAmountActivity extends AppCompatActivity {

    private TextView txtDisplayAmount, txtAvailableBalance;
    private String currentInput = "";
    private int walletBalance = 0;
    private SharedPreferences sp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_send_amount);

        sp = getSharedPreferences("wallet", MODE_PRIVATE);
        walletBalance = sp.getInt("balance", 1000);

        txtDisplayAmount = findViewById(R.id.txtDisplayAmount);
        txtAvailableBalance = findViewById(R.id.txtAvailableBalance);
        txtAvailableBalance.setText("Wallet Balance: ₹ " + walletBalance);

        ImageButton btnBack = findViewById(R.id.btnBack);
        Button btnClear = findViewById(R.id.btnClear);
        ImageButton btnBackspace = findViewById(R.id.btnBackspace);
        Button btnProceed = findViewById(R.id.btnProceed);
        GridLayout numericKeypad = findViewById(R.id.numericKeypad);

        btnBack.setOnClickListener(v -> finish());

        // Keypad logic
        for (int i = 0; i < numericKeypad.getChildCount(); i++) {
            View child = numericKeypad.getChildAt(i);
            if (child instanceof Button) {
                Button b = (Button) child;
                if (b.getId() == R.id.btnClear) continue;
                b.setOnClickListener(v -> {
                    if (currentInput.length() < 7) {
                        currentInput += b.getText().toString();
                        updateDisplay();
                    }
                });
            }
        }

        btnClear.setOnClickListener(v -> {
            currentInput = "";
            updateDisplay();
        });

        btnBackspace.setOnClickListener(v -> {
            if (currentInput.length() > 0) {
                currentInput = currentInput.substring(0, currentInput.length() - 1);
                updateDisplay();
            }
        });

        btnProceed.setOnClickListener(v -> {
            if (currentInput.isEmpty() || Integer.parseInt(currentInput) <= 0) {
                Toast.makeText(this, "Please enter a valid amount", Toast.LENGTH_SHORT).show();
                return;
            }

            int amount = Integer.parseInt(currentInput);
            if (amount > walletBalance) {
                Toast.makeText(this, "Insufficient Wallet Balance", Toast.LENGTH_SHORT).show();
                return;
            }

            showImpressiveConfirmationDialog(amount);
        });
    }

    private void updateDisplay() {
        if (currentInput.isEmpty()) {
            txtDisplayAmount.setText("₹ 0");
        } else {
            try {
                txtDisplayAmount.setText("₹ " + String.format("%,d", Long.parseLong(currentInput)));
            } catch (Exception e) {
                txtDisplayAmount.setText("₹ " + currentInput);
            }
        }
    }

    private void showImpressiveConfirmationDialog(int amount) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_payment_confirm, null);
        AlertDialog dialog = new AlertDialog.Builder(this, R.style.TransparentDialog)
                .setView(dialogView)
                .create();

        TextView txtAmount = dialogView.findViewById(R.id.txtConfirmAmount);
        txtAmount.setText("₹ " + String.format("%,d", amount) + ".00");

        dialogView.findViewById(R.id.btnConfirmPay).setOnClickListener(v -> {
            dialog.dismiss();
            Intent intent = new Intent(this, SendUpiActivity.class);
            intent.putExtra("amount", amount);
            startActivity(intent);
            finish();
        });

        dialogView.findViewById(R.id.btnCancelPay).setOnClickListener(v -> dialog.dismiss());

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        
        dialog.show();
    }
}
