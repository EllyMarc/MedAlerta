package com.example.medalerta;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.UUID;

public class AnalysisActivity extends AppCompatActivity {

    public static final String EXTRA_MEDICATIONS =
            "selected_medications";

    public static final String HISTORY_PREFS =
            "medalerta_demo_history";

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private ArrayList<String> medicationIds;

    private String analysisId;

    private String screen = "loading";

    private boolean hasInteraction;

    private MaterialButton saveButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(
                getWindow(), false
        );

        ArrayList<String> received =
                getIntent().getStringArrayListExtra(
                        EXTRA_MEDICATIONS
                );

        medicationIds = new ArrayList<>();

        if (received != null) {
            for (String id : received) {

                if (("A".equals(id)
                        || "B".equals(id)
                        || "C".equals(id))
                        && !medicationIds.contains(id)) {

                    medicationIds.add(id);
                }
            }
        }

        if (medicationIds.size() < 2) {
            finish();
            return;
        }

        // Regra exclusivamente fictícia
        hasInteraction =
                medicationIds.contains("A")
                && medicationIds.contains("B");

        analysisId = UUID.randomUUID().toString();

        if (savedInstanceState != null) {

            analysisId = savedInstanceState.getString(
                    "analysis_id", analysisId
            );

            screen = savedInstanceState.getString(
                    "screen", "loading"
            );
        }

        getOnBackPressedDispatcher().addCallback(
                this,
                new OnBackPressedCallback(true) {

                    @Override
                    public void handleOnBackPressed() {
                        navigateBack();
                    }
                }
        );

        switch (screen) {

            case "results":
                showResults();
                break;

            case "details":
                showDetails();
                break;

            default:
                showLoading();
        }
    }

    private void showLoading() {

        screen = "loading";

        setContentView(
                R.layout.activity_analysis_loading
        );

        configureScreen();

        // Simulação de carregamento, sem acesso à API
        handler.postDelayed(this::showResults, 1200);
    }

    private void showResults() {

        screen = "results";

        handler.removeCallbacksAndMessages(null);

        if (hasInteraction) {

            setContentView(
                    R.layout.activity_analysis_results
            );

            configureScreen();

            setText(
                    R.id.result_summary,
                    medicationIds.size()
                    + " medicamentos · 1 interação cadastrada"
            );

            configureNotice(
                    "Amostra fictícia",
                    "Resultado demonstrativo, sem significado clínico."
            );

            View card = findViewById(
                    R.id.result_interaction
            );

            TextView pair = card.findViewById(
                    R.id.textInteractionPair
            );

            pair.setText(
                    "Medicamento A + Medicamento B"
            );

            View details = card.findViewById(
                    R.id.buttonInteractionDetails
            );

            details.setOnClickListener(v -> showDetails());

            card.setOnClickListener(v -> showDetails());

            findViewById(R.id.button_edit_selection)
                    .setOnClickListener(v -> finish());

        } else {

            setContentView(
                    R.layout.activity_analysis_empty
            );

            configureScreen();

            setText(
                    R.id.result_summary,
                    medicationIds.size()
                    + " medicamentos analisados"
            );

            configureNotice(
                    "Limite da consulta",
                    "Base fictícia de demonstração. "
                    + "Nenhuma interação cadastrada foi encontrada. "
                    + "Isso não comprova segurança."
            );
        }

        saveButton = findViewById(
                R.id.button_save_history
        );

        saveButton.setOnClickListener(
                v -> saveResult()
        );

        updateSaveButton();

        findViewById(R.id.button_restart_analysis)
                .setOnClickListener(v -> restartAnalysis());
    }

    private void showDetails() {

        if (!hasInteraction) {
            showResults();
            return;
        }

        screen = "details";

        setContentView(
                R.layout.activity_interaction_details
        );

        configureScreen();

        configureNotice(
                "Avaliação profissional",
                "Consulte fontes validadas."
        );

        findViewById(R.id.button_return_results)
                .setOnClickListener(v -> showResults());
    }

    private void configureScreen() {

        applyInsets();

        findViewById(R.id.result_back)
                .setOnClickListener(v -> navigateBack());
    }

    private void configureNotice(
            String title,
            String message) {

        View notice = findViewById(
                R.id.result_notice
        );

        TextView titleView = notice.findViewById(
                R.id.textNoticeTitle
        );

        TextView messageView = notice.findViewById(
                R.id.textNoticeMessage
        );

        titleView.setText(title);
        messageView.setText(message);
    }

    private void setText(int id, String value) {

        TextView view = findViewById(id);

        view.setText(value);
    }

    private SharedPreferences history() {

        return getSharedPreferences(
                HISTORY_PREFS, MODE_PRIVATE
        );
    }

    private void saveResult() {

        if (history().contains(analysisId)) {
            updateSaveButton();
            return;
        }

        try {

            JSONObject result = new JSONObject();

            result.put("id", analysisId);
            result.put("createdAt", System.currentTimeMillis());
            result.put("medications", new JSONArray(medicationIds));
            result.put("medicationCount", medicationIds.size());
            result.put("grave", hasInteraction ? 1 : 0);
            result.put("moderada", 0);
            result.put("leve", 0);
            result.put("demonstration", true);

            boolean saved = history()
                    .edit()
                    .putString(analysisId, result.toString())
                    .commit();

            if (!saved) {
                throw new IllegalStateException(
                        "Falha no armazenamento"
                );
            }

            updateSaveButton();

            Toast.makeText(
                    this,
                    "Resultado demonstrativo salvo.",
                    Toast.LENGTH_SHORT
            ).show();

        } catch (Exception error) {

            Toast.makeText(
                    this,
                    "Não foi possível salvar o resultado.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void updateSaveButton() {

        boolean saved = history().contains(analysisId);

        saveButton.setEnabled(!saved);

        saveButton.setText(
                saved
                        ? "Salvo no histórico"
                        : "Salvar no histórico"
        );
    }

    private void restartAnalysis() {

        Intent intent = new Intent(
                this,
                NewAnalysisActivity.class
        );

        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        startActivity(intent);

        finish();
    }

    private void navigateBack() {

        if ("details".equals(screen)) {

            showResults();

        } else {

            handler.removeCallbacksAndMessages(null);

            finish();
        }
    }

    private void applyInsets() {

        View root = findViewById(android.R.id.content);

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

        outState.putString("screen", screen);

        outState.putString("analysis_id", analysisId);

        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {

        handler.removeCallbacksAndMessages(null);

        super.onDestroy();
    }
}
