package com.example.offlinepay;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

public class SyncActivity extends AppCompatActivity {

    private TextView txtMainDisplay, txtBankBalance, txtCardAccNo, txtCardHolderName, txtCardBankName, txtPrompt, txtInputHint;
    private MaterialButton btnMainAction, btnBuyToken, btnSyncToken;
    private LinearLayout transferActions;
    private String currentInput = "";
    private String savedUpiPin = "";
    private int bankBalance = 0;
    private boolean isVerified = false;
    private SharedPreferences sp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sync);

        sp = getSharedPreferences("wallet", MODE_PRIVATE);
        
        // Card Views
        txtCardBankName = findViewById(R.id.txtCardBankName);
        txtCardAccNo = findViewById(R.id.txtCardAccNo);
        txtCardHolderName = findViewById(R.id.txtCardHolderName);
        txtBankBalance = findViewById(R.id.txtBankBalance);
        
        // Input Views
        txtMainDisplay = findViewById(R.id.txtMainDisplay);
        txtPrompt = findViewById(R.id.txtPrompt);
        txtInputHint = findViewById(R.id.txtInputHint);
        
        // Action Views
        btnMainAction = findViewById(R.id.btnMainAction);
        btnBuyToken = findViewById(R.id.btnBuyToken);
        btnSyncToken = findViewById(R.id.btnSyncToken);
        transferActions = findViewById(R.id.transferActions);
        
        ImageButton btnBack = findViewById(R.id.btnBack);
        ImageButton btnBackspace = findViewById(R.id.btnBackspace);
        GridLayout numericKeypad = findViewById(R.id.numericKeypad);

        loadInitialData();

        btnBack.setOnClickListener(v -> finish());

        // Keypad setup
        for (int i = 0; i < numericKeypad.getChildCount(); i++) {
            View child = numericKeypad.getChildAt(i);
            if (child instanceof Button) {
                Button b = (Button) child;
                b.setOnClickListener(v -> {
                    String val = b.getText().toString();
                    if (val.equals("CLEAR")) {
                        currentInput = "";
                    } else if (isVerified) {
                        if (currentInput.length() < 7) {
                            currentInput += val;
                        }
                    } else {
                        currentInput += val;
                    }
                    updateDisplay();
                });
            }
        }

        btnBackspace.setOnClickListener(v -> {
            if (currentInput.length() > 0) {
                currentInput = currentInput.substring(0, currentInput.length() - 1);
                updateDisplay();
            }
        });

        btnMainAction.setOnClickListener(v -> handleMainAction());
        btnBuyToken.setOnClickListener(v -> processTransaction("buy"));
        btnSyncToken.setOnClickListener(v -> processTransaction("sync"));
    }

    private void loadInitialData() {
        savedUpiPin = sp.getString("upiId", "");
        bankBalance = sp.getInt("demo_bank", 5000);
        String holder = sp.getString("holderName", "USER HOLDER").toUpperCase();
        String bank = sp.getString("bankName", "OFFLINE BANK").toUpperCase();
        String accNo = sp.getString("accNo", "0000 0000 0000 0000");

        txtCardBankName.setText(bank);
        txtCardHolderName.setText(holder);
        
        // Mask account number
        if (accNo.length() > 4) {
            String masked = "**** **** **** " + accNo.substring(accNo.length() - 4);
            txtCardAccNo.setText(masked);
        } else {
            txtCardAccNo.setText("**** **** **** " + accNo);
        }

        txtBankBalance.setText("₹ ••••••");
        resetToVerifyMode();
    }

    private void resetToVerifyMode() {
        isVerified = false;
        currentInput = "";
        txtPrompt.setText("Secure your session");
        txtMainDisplay.setText("Enter UPI PIN");
        txtInputHint.setText("to reveal balance and transfer");
        btnMainAction.setText("Verify Account");
        btnMainAction.setVisibility(View.VISIBLE);
        transferActions.setVisibility(View.GONE);
        txtBankBalance.setText("₹ ••••••");
    }

    private void updateDisplay() {
        if (currentInput.isEmpty()) {
            if (isVerified) {
                txtMainDisplay.setText("₹ 0");
            } else {
                txtMainDisplay.setText("Enter UPI PIN");
            }
        } else {
            if (isVerified) {
                try {
                    txtMainDisplay.setText("₹ " + String.format("%,d", Long.parseLong(currentInput)));
                } catch (Exception e) {
                    txtMainDisplay.setText("₹ " + currentInput);
                }
            } else {
                // Mask PIN entry
                StringBuilder masked = new StringBuilder();
                for (int i = 0; i < currentInput.length(); i++) masked.append("•");
                txtMainDisplay.setText(masked.toString());
            }
        }
    }

    private void handleMainAction() {
        if (!isVerified) {
            if (currentInput.equals(savedUpiPin)) {
                isVerified = true;
                currentInput = "";
                txtPrompt.setText("Verification Successful");
                txtInputHint.setText("Enter amount to transfer");
                btnMainAction.setVisibility(View.GONE);
                transferActions.setVisibility(View.VISIBLE);
                txtBankBalance.setText("₹ " + String.format("%,d", bankBalance) + ".00");
                updateDisplay();
                Toast.makeText(this, "Balance Revealed", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "UPI PIN Mismatch!", Toast.LENGTH_SHORT).show();
                currentInput = "";
                updateDisplay();
            }
        }
    }

    private void processTransaction(String type) {
        if (currentInput.isEmpty()) {
            Toast.makeText(this, "Enter amount", Toast.LENGTH_SHORT).show();
            return;
        }

        int amount = Integer.parseInt(currentInput);
        int walletBalance = sp.getInt("balance", 1000);

        if (type.equals("buy")) {
            if (bankBalance < amount) {
                Toast.makeText(this, "Insufficient Bank Balance", Toast.LENGTH_SHORT).show();
                return;
            }
            bankBalance -= amount;
            walletBalance += amount;
            finishTransaction("Added to OffPay", "received", amount, bankBalance, walletBalance);
        } else {
            if (walletBalance < amount) {
                Toast.makeText(this, "Insufficient OffPay Balance", Toast.LENGTH_SHORT).show();
                return;
            }
            walletBalance -= amount;
            bankBalance += amount;
            finishTransaction("Add to Bank", "sent", amount, bankBalance, walletBalance);
        }
    }

    private void finishTransaction(String label, String statusType, int amount, int newBank, int newWallet) {
        String historyEntry = label + " ₹" + amount;
        String time = java.text.DateFormat.getDateTimeInstance().format(new java.util.Date());
        String oldFull = sp.getString("history", "");
        String oldRecent = sp.getString("recent", "");

        sp.edit()
                .putInt("balance", newWallet)
                .putInt("demo_bank", newBank)
                .putString("history", oldFull + "\n" + historyEntry + " at " + time)
                .putString("recent", historyEntry + "\n" + oldRecent)
                .apply();

        Intent intent = new Intent(this, TransactionStatusActivity.class);
        intent.putExtra("amount", amount);
        intent.putExtra("details", label + " successfully");
        intent.putExtra("type", statusType);
        startActivity(intent);
        finish();
    }
}
