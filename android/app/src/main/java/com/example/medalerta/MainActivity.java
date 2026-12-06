package com.example.medalerta;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.medalerta.databinding.ActivityMainBinding;
import com.example.medalerta.databinding.ActivitySplashBinding;

public class MainActivity extends AppCompatActivity {

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private ActivityMainBinding binding;

    private boolean homeVisible = false;

    private final Runnable openHome = this::showHome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(
                getWindow(), false
        );

        if (savedInstanceState != null
                && savedInstanceState.getBoolean("homeVisible")) {

            showHome();

        } else {

            showSplash();

        }
    }

    private void showSplash() {

        ActivitySplashBinding splash =
                ActivitySplashBinding.inflate(getLayoutInflater());

        setContentView(splash.getRoot());

        applyInsets(splash.getRoot());

        handler.postDelayed(openHome, 1000);
    }

    private void showHome() {

        homeVisible = true;

        binding = ActivityMainBinding.inflate(
                getLayoutInflater()
        );

        setContentView(binding.getRoot());

        applyInsets(binding.getRoot());

        configureNotice();
        configureActions();
    }

    private void configureNotice() {

        TextView title = findViewById(
                R.id.textNoticeTitle
        );

        TextView message = findViewById(
                R.id.textNoticeMessage
        );

        title.setText(
                "Apoio à avaliação profissional"
        );

        message.setText(
                "Não substitui a avaliação clínica "
                + "nem comprova segurança medicamentosa."
        );
    }

    private void configureActions() {

        binding.buttonNewAnalysis.setOnClickListener(view -> {

            Toast.makeText(
                    this,
                    "Nova análise — em desenvolvimento",
                    Toast.LENGTH_SHORT
            ).show();

        });

        binding.buttonHistory.setOnClickListener(view -> {

            Toast.makeText(
                    this,
                    "Histórico — em desenvolvimento",
                    Toast.LENGTH_SHORT
            ).show();

        });
    }

    private void applyInsets(View root) {

        ViewCompat.setOnApplyWindowInsetsListener(
                root,
                (view, windowInsets) -> {

                    Insets insets = windowInsets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                            | WindowInsetsCompat.Type.displayCutout()
                    );

                    view.setPadding(
                            insets.left,
                            insets.top,
                            insets.right,
                            insets.bottom
                    );

                    return windowInsets;
                }
        );

        ViewCompat.requestApplyInsets(root);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {

        outState.putBoolean("homeVisible", homeVisible);

        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {

        handler.removeCallbacksAndMessages(null);

        super.onDestroy();
    }
}
