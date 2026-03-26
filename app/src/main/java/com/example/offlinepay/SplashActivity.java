package com.example.offlinepay;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AnticipateOvershootInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_splash);

        final View bgGlow = findViewById(R.id.bg_glow);
        final LinearLayout logoContainer = findViewById(R.id.logo_container);
        final View moneyParticle = findViewById(R.id.money_particle);
        final ProgressBar loader = findViewById(R.id.loader);

        // Professional Animation Sequence
        startProfessionalAnimation(bgGlow, logoContainer, moneyParticle, loader);

        logoContainer.postDelayed(() -> {
            String name = getSharedPreferences("wallet", MODE_PRIVATE).getString("name", "");
            if (name.isEmpty()) {
                startActivity(new Intent(this, SetupActivity.class));
            } else {
                startActivity(new Intent(this, MainActivity.class));
            }
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 4000);
    }

    private void startProfessionalAnimation(View bgGlow, View logoContainer, View particle, View loader) {
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int screenHeight = getResources().getDisplayMetrics().heightPixels;

        // 1. Initial State - Start from off-screen left and slightly rotated
        particle.setX(-300);
        particle.setY(screenHeight / 2f - 100);
        particle.setRotation(-45f);
        particle.setScaleX(0.5f);
        particle.setScaleY(0.5f);
        particle.setVisibility(View.VISIBLE);

        // 2. Impressive Particle Entrance: Slide + Spin + Scale
        ObjectAnimator particleMove = ObjectAnimator.ofFloat(particle, "translationX", screenWidth / 2f - particle.getWidth() / 2f - 30);
        ObjectAnimator particleRotate = ObjectAnimator.ofFloat(particle, "rotation", 0f, 720f);
        ObjectAnimator particleScaleX = ObjectAnimator.ofFloat(particle, "scaleX", 0.5f, 1.5f);
        ObjectAnimator particleScaleY = ObjectAnimator.ofFloat(particle, "scaleY", 0.5f, 1.5f);
        
        AnimatorSet entranceSet = new AnimatorSet();
        entranceSet.playTogether(particleMove, particleRotate, particleScaleX, particleScaleY);
        entranceSet.setDuration(1200);
        entranceSet.setInterpolator(new OvershootInterpolator(1.2f));

        // 3. Background Glow Fade In
        ObjectAnimator glowFade = ObjectAnimator.ofFloat(bgGlow, "alpha", 0f, 1f);
        glowFade.setDuration(1200);

        // 4. Impact Reveal
        particleMove.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                // Flash/Explosion effect on impact
                particle.animate()
                        .alpha(0f)
                        .scaleX(4f)
                        .scaleY(4f)
                        .rotationBy(180f)
                        .setDuration(400)
                        .setInterpolator(new DecelerateInterpolator())
                        .start();
                
                logoContainer.setAlpha(1f);
                ObjectAnimator scaleX = ObjectAnimator.ofFloat(logoContainer, "scaleX", 0.3f, 1.1f, 1f);
                ObjectAnimator scaleY = ObjectAnimator.ofFloat(logoContainer, "scaleY", 0.3f, 1.1f, 1f);
                ObjectAnimator fade = ObjectAnimator.ofFloat(logoContainer, "alpha", 0f, 1f);
                
                AnimatorSet logoSet = new AnimatorSet();
                logoSet.playTogether(scaleX, scaleY, fade);
                logoSet.setDuration(900);
                logoSet.setInterpolator(new AnticipateOvershootInterpolator());
                logoSet.start();

                loader.animate().alpha(1f).setStartDelay(600).setDuration(1000).start();
            }
        });

        AnimatorSet mainSet = new AnimatorSet();
        mainSet.playTogether(entranceSet, glowFade);
        mainSet.start();
        
        // Dynamic floating animation for the logo
        logoContainer.postDelayed(() -> {
            ObjectAnimator floatAnim = ObjectAnimator.ofFloat(logoContainer, "translationY", 0, -30, 0);
            floatAnim.setDuration(2500);
            floatAnim.setRepeatCount(ObjectAnimator.INFINITE);
            floatAnim.setInterpolator(new AccelerateDecelerateInterpolator());
            floatAnim.start();
            
            ObjectAnimator pulseX = ObjectAnimator.ofFloat(logoContainer, "scaleX", 1f, 1.03f, 1f);
            ObjectAnimator pulseY = ObjectAnimator.ofFloat(logoContainer, "scaleY", 1f, 1.03f, 1f);
            pulseX.setDuration(5000);
            pulseY.setDuration(5000);
            pulseX.setRepeatCount(ObjectAnimator.INFINITE);
            pulseY.setRepeatCount(ObjectAnimator.INFINITE);
            pulseX.start();
            pulseY.start();
        }, 2100);
    }
}
