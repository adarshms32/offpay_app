package com.example.offlinepay;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

public class SendUpiActivity extends AppCompatActivity {

    private EditText edtTargetUpi;
    private String currentInput = "";
    private String myUpi = "";
    private int amount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_send_upi);

        edtTargetUpi = findViewById(R.id.edtTargetUpi);
        TextView txtAmountDisplay = findViewById(R.id.txtAmountDisplay);
        TextView txtMyNameDisplay = findViewById(R.id.txtMyNameDisplay);
        MaterialButton btnPay = findViewById(R.id.btnVerifyAndSend);
        ImageButton btnBack = findViewById(R.id.btnBack);
        ImageButton btnBackspace = findViewById(R.id.btnBackspace);
        GridLayout numericKeypad = findViewById(R.id.numericKeypad);

        amount = getIntent().getIntExtra("amount", 0);
        myUpi = getSharedPreferences("wallet", MODE_PRIVATE).getString("upiId", "0000");
        String myName = getSharedPreferences("wallet", MODE_PRIVATE).getString("holderName", "User");

        txtAmountDisplay.setText("₹ " + amount + ".00");
        txtMyNameDisplay.setText(myName);

        btnBack.setOnClickListener(v -> finish());

        // Set up custom keypad listeners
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

        btnPay.setOnClickListener(v -> {
            if (currentInput.isEmpty()) {
                Toast.makeText(this, "Please enter your UPI PIN to confirm", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!currentInput.equals(myUpi)) {
                Toast.makeText(this, "Security Check Failed: UPI PIN mismatch!", Toast.LENGTH_LONG).show();
                // Clear input on failure for security
                currentInput = "";
                updateInput();
                return;
            }

            processPayment();
        });
    }

    private void updateInput() {
        // Mask the PIN display
        StringBuilder masked = new StringBuilder();
        for (int i = 0; i < currentInput.length(); i++) {
            masked.append("•");
        }
        edtTargetUpi.setText(masked.toString());
        // Automatically scroll to end
        edtTargetUpi.setSelection(masked.length());
    }

    private void processPayment() {
        new Thread(() -> {
            boolean ok = HotspotClient.send(amount, this);
            runOnUiThread(() -> {
                if (ok) {
                    int balance = getSharedPreferences("wallet", MODE_PRIVATE).getInt("balance", 1000);
                    getSharedPreferences("wallet", MODE_PRIVATE).edit().putInt("balance", balance - amount).apply();
                    
                    String historyEntry = "Sent ₹" + amount;
                    String time = java.text.DateFormat.getDateTimeInstance().format(new java.util.Date());
                    String oldFull = getSharedPreferences("wallet", MODE_PRIVATE).getString("history", "");
                    String oldRecent = getSharedPreferences("wallet", MODE_PRIVATE).getString("recent", "");
                    getSharedPreferences("wallet", MODE_PRIVATE).edit()
                        .putString("history", oldFull + "\n" + historyEntry + " at " + time)
                        .putString("recent", historyEntry + "\n" + oldRecent)
                        .apply();

                    Intent intent = new Intent(this, TransactionStatusActivity.class);
                    intent.putExtra("amount", amount);
                    intent.putExtra("details", "Payment Successful");
                    intent.putExtra("type", "sent");
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(this, "Connection Error: Ensure Receiver's Hotspot is ON", Toast.LENGTH_LONG).show();
                }
            });
        }).start();
    }
}
