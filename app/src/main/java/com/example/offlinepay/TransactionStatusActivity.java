package com.example.offlinepay;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class TransactionStatusActivity extends AppCompatActivity {

    private MediaPlayer mediaPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction_status);

        View rootLayout = findViewById(R.id.rootLayout);
        View successCircle = findViewById(R.id.successCircle);
        TextView statusIcon = findViewById(R.id.statusIcon);
        TextView txtAmount = findViewById(R.id.txtAmount);
        TextView txtStatusMessage = findViewById(R.id.txtStatusMessage);
        TextView txtDetails = findViewById(R.id.txtDetails);
        Button btnDone = findViewById(R.id.btnDone);

        int amount = getIntent().getIntExtra("amount", 0);
        String details = getIntent().getStringExtra("details");
        String type = getIntent().getStringExtra("type"); // "sent" or "received"

        txtAmount.setText("₹ " + amount);
        txtDetails.setText(details);

        if ("received".equals(type)) {
            rootLayout.setBackgroundColor(0xFF00C853); // Green
            txtStatusMessage.setText("Money Received");
            statusIcon.setText("✓");
        } else {
            rootLayout.setBackgroundColor(0xFF1976D2); // Blue for sent
            txtStatusMessage.setText("Transaction Successful");
            statusIcon.setText("✓");
        }

        animateSuccess(successCircle, statusIcon, txtAmount, txtStatusMessage, txtDetails, btnDone);
        playCustomSound();

        btnDone.setOnClickListener(v -> finish());
    }

    private void playCustomSound() {
        try {
            // This will look for a file named 'payment_success' in res/raw/
            int resId = getResources().getIdentifier("payment_success", "raw", getPackageName());
            if (resId != 0) {
                mediaPlayer = MediaPlayer.create(this, resId);
                mediaPlayer.start();
                mediaPlayer.setOnCompletionListener(mp -> {
                    mp.release();
                    mediaPlayer = null;
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void animateSuccess(View circle, View icon, View amount, View msg, View details, View btn) {
        ObjectAnimator circleScaleX = ObjectAnimator.ofFloat(circle, "scaleX", 0f, 1f);
        ObjectAnimator circleScaleY = ObjectAnimator.ofFloat(circle, "scaleY", 0f, 1f);
        ObjectAnimator circleAlpha = ObjectAnimator.ofFloat(circle, "alpha", 0f, 1f);
        
        ObjectAnimator iconScaleX = ObjectAnimator.ofFloat(icon, "scaleX", 0f, 1.2f, 1f);
        ObjectAnimator iconScaleY = ObjectAnimator.ofFloat(icon, "scaleY", 0f, 1.2f, 1f);
        ObjectAnimator iconAlpha = ObjectAnimator.ofFloat(icon, "alpha", 0f, 1f);

        AnimatorSet iconSet = new AnimatorSet();
        iconSet.playTogether(circleScaleX, circleScaleY, circleAlpha, iconScaleX, iconScaleY, iconAlpha);
        iconSet.setDuration(800);
        iconSet.setInterpolator(new OvershootInterpolator());

        ObjectAnimator amountAlpha = ObjectAnimator.ofFloat(amount, "alpha", 0f, 1f);
        ObjectAnimator amountSlide = ObjectAnimator.ofFloat(amount, "translationY", 50f, 0f);
        
        ObjectAnimator msgAlpha = ObjectAnimator.ofFloat(msg, "alpha", 0f, 1f);
        ObjectAnimator msgSlide = ObjectAnimator.ofFloat(msg, "translationY", 50f, 0f);

        ObjectAnimator detailsAlpha = ObjectAnimator.ofFloat(details, "alpha", 0f, 1f);
        ObjectAnimator btnAlpha = ObjectAnimator.ofFloat(btn, "alpha", 0f, 1f);

        AnimatorSet textSet = new AnimatorSet();
        textSet.playTogether(amountAlpha, amountSlide, msgAlpha, msgSlide, detailsAlpha, btnAlpha);
        textSet.setDuration(600);
        textSet.setStartDelay(400);

        AnimatorSet main = new AnimatorSet();
        main.play(iconSet).before(textSet);
        main.start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
