package com.example.medalerta.presentation.home;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.medalerta.R;
import com.example.medalerta.databinding.ActivityMainBinding;
import com.example.medalerta.presentation.ScreenInsets;
import com.example.medalerta.presentation.analysis.NewAnalysisActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityMainBinding binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ScreenInsets.apply(this, false);

        binding.noticeHome.setNotice(
                getText(R.string.med_home_notice_title),
                getText(R.string.med_home_notice_message));
        binding.btnNewAnalysis.setOnClickListener(v ->
                startActivity(new Intent(this, NewAnalysisActivity.class)));
    }
}
