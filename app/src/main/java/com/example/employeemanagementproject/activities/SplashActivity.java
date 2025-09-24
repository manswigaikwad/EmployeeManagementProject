package com.example.employeemanagementproject.activities;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import androidx.appcompat.app.AppCompatActivity;
import com.example.employeemanagementproject.databinding.ActivitySplashBinding;

public class SplashActivity extends AppCompatActivity {
    private ActivitySplashBinding binding;
    private static final long SPLASH_DURATION = 2000; // 2 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Start animations
        startSplashAnimations();

        // Navigate to login after delay
        new Handler(Looper.getMainLooper()).postDelayed(this::navigateToLogin, SPLASH_DURATION);
    }

    private void startSplashAnimations() {
        // Logo animation
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(binding.splashLogo, View.SCALE_X, 0.5f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(binding.splashLogo, View.SCALE_Y, 0.5f, 1f);
        ObjectAnimator alpha = ObjectAnimator.ofFloat(binding.splashLogo, View.ALPHA, 0f, 1f);

        AnimatorSet logoAnimSet = new AnimatorSet();
        logoAnimSet.playTogether(scaleX, scaleY, alpha);
        logoAnimSet.setDuration(1000);
        logoAnimSet.setInterpolator(new AccelerateDecelerateInterpolator());

        // App name fade in
        ObjectAnimator textFadeIn = ObjectAnimator.ofFloat(binding.appName, View.ALPHA, 0f, 1f);
        textFadeIn.setStartDelay(500);
        textFadeIn.setDuration(500);

        // Play all animations
        AnimatorSet allAnimSet = new AnimatorSet();
        allAnimSet.playTogether(logoAnimSet, textFadeIn);
        allAnimSet.start();
    }

    private void navigateToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
        finish();
        // Add smooth transition animation
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
} 