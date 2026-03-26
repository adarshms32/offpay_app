package com.example.offlinepay;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ReceiveMoneyActivity extends AppCompatActivity {

    private View pulse1, pulse2;
    private TextView txtStatus, txtMyUpi;
    private boolean isReceived = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receive_money);

        pulse1 = findViewById(R.id.pulse1);
        pulse2 = findViewById(R.id.pulse2);
        txtStatus = findViewById(R.id.txtStatus);
        txtMyUpi = findViewById(R.id.txtMyUpiReceive);
        ImageButton btnBack = findViewById(R.id.btnBack);

        String upi = getSharedPreferences("wallet", MODE_PRIVATE).getString("upiId", "user@bank");
        txtMyUpi.setText("Your UPI: " + upi);

        btnBack.setOnClickListener(v -> finish());

        startPulseAnimation();
        startServer();
    }

    private void startPulseAnimation() {
        animatePulse(pulse1, 0);
        animatePulse(pulse2, 1000);
    }

    private void animatePulse(View view, int delay) {
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 2.5f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 2.5f);
        ObjectAnimator alpha = ObjectAnimator.ofFloat(view, "alpha", 0.3f, 0f);

        scaleX.setRepeatCount(ValueAnimator.INFINITE);
        scaleY.setRepeatCount(ValueAnimator.INFINITE);
        alpha.setRepeatCount(ValueAnimator.INFINITE);

        AnimatorSet set = new AnimatorSet();
        set.playTogether(scaleX, scaleY, alpha);
        set.setDuration(3000);
        set.setStartDelay(delay);
        set.setInterpolator(new AccelerateDecelerateInterpolator());
        set.start();
    }

    private void startServer() {
        HotspotServer.start((amount, senderAcc, senderUpi) -> {
            if (isReceived) return;
            isReceived = true;

            runOnUiThread(() -> {
                // Update balance
                int balance = getSharedPreferences("wallet", MODE_PRIVATE).getInt("balance", 1000);
                getSharedPreferences("wallet", MODE_PRIVATE).edit().putInt("balance", balance + amount).apply();
                
                // Save history
                String historyEntry = "Received ₹" + amount;
                String time = java.text.DateFormat.getDateTimeInstance().format(new java.util.Date());
                String oldFull = getSharedPreferences("wallet", MODE_PRIVATE).getString("history", "");
                String oldRecent = getSharedPreferences("wallet", MODE_PRIVATE).getString("recent", "");
                getSharedPreferences("wallet", MODE_PRIVATE).edit()
                    .putString("history", oldFull + "\n" + historyEntry + " at " + time)
                    .putString("recent", historyEntry + "\n" + oldRecent)
                    .apply();

                // Go to success screen
                Intent intent = new Intent(this, TransactionStatusActivity.class);
                intent.putExtra("amount", amount);
                intent.putExtra("details", "From: " + senderUpi);
                intent.putExtra("type", "received");
                startActivity(intent);
                finish();
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        HotspotServer.stop();
    }
}
