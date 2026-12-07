package com.example.medalerta.presentation.results;
import com.example.medalerta.data.repository.DemoHistoryRepository;
import com.example.medalerta.data.repository.DemoAnalysisRepository;
import com.example.medalerta.R;
import com.example.medalerta.presentation.history.HistoryActivity;
import com.example.medalerta.presentation.analysis.NewAnalysisActivity;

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
    private AnalysisViewModel vm;


    public static final String EXTRA_MEDICATIONS =
            "selected_medications";

    public static final String HISTORY_PREFS =
            DemoHistoryRepository.PREFS_NAME;

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private ArrayList<String> medicationIds;







    // MEDALERTA_STATES_V1
    public static final String EXTRA_DEMO_FAILURE = "demo_failure";


    // HISTORY_MODE_V1



    private MaterialButton saveButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        vm = new androidx.lifecycle.ViewModelProvider(this).get(AnalysisViewModel.class);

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

                if ((DemoAnalysisRepository.isSupportedMedication(id))
                        && !medicationIds.contains(id)) {

                    medicationIds.add(id);
                }
            }
        }

        
        String historyId = getIntent().getStringExtra(
                HistoryActivity.EXTRA_HISTORY_ID
        );

        JSONObject savedRecord = null;

        if (historyId != null) {

            try {

                String raw = history().getString(
                        historyId, null
                );

                savedRecord = new JSONObject(raw);

                if (!savedRecord.optBoolean("demonstration")
                        || !historyId.equals(savedRecord.optString("id"))
                        || savedRecord.getInt("grave") < 0
                        || savedRecord.getInt("grave") > 1
                        || savedRecord.getInt("moderada") != 0
                        || savedRecord.getInt("leve") != 0) {

                    throw new IllegalStateException(
                            "Registro não suportado"
                    );
                }

                JSONArray storedIds =
                        savedRecord.getJSONArray("medications");

                medicationIds.clear();

                for (int i = 0; i < storedIds.length(); i++) {

                    String id = storedIds.getString(i);

                    if ((DemoAnalysisRepository.isSupportedMedication(id))
                            && !medicationIds.contains(id)) {

                        medicationIds.add(id);
                    }
                }

                if (savedRecord.getInt("grave") == 1
                        && !(medicationIds.contains("A")
                        && medicationIds.contains("B"))) {

                    throw new IllegalStateException(
                            "Registro inconsistente"
                    );
                }

                vm.historyMode = true;

                vm.savedAt = savedRecord.getLong("createdAt");

            } catch (Exception error) {

                Toast.makeText(
                        this,
                        getString(R.string.med_java_nao_foi_possivel_abrir_a_analise_sa_afd3518e70),
                        Toast.LENGTH_SHORT
                ).show();

                finish();
                return;
            }
        }

        if (medicationIds.size() < 2) {
            finish();
            return;
        }

        // Regra exclusivamente fictícia
        vm.hasInteraction = DemoAnalysisRepository.hasRegisteredInteraction(medicationIds);

        vm.analysisId = UUID.randomUUID().toString();

        if (vm.historyMode) {

            vm.analysisId = historyId;

            vm.hasInteraction =
                    savedRecord.optInt("grave") > 0;

            vm.screen = "results";
        }

        if (savedInstanceState != null) {

            vm.analysisId = savedInstanceState.getString(
                    "analysis_id", vm.analysisId
            );

            vm.screen = savedInstanceState.getString(
                    "screen", "loading"
            );
        }

        if (!vm.historyMode && (getApplicationInfo().flags & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
            String requested = getIntent().getStringExtra(EXTRA_DEMO_FAILURE);
            if (savedInstanceState != null) requested = savedInstanceState.getString("failure", "");
            if ("connection".equals(requested) || "service".equals(requested) || "invalid".equals(requested)) {
                vm.failure = requested;
            }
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

        switch (vm.screen) {

            case "results":
                showResults();
                break;

            case "error":
                if (vm.failure.isEmpty()) showLoading(); else showFailure();
                break;

            case "details":
                showDetails();
                break;

            default:
                showLoading();
        }
    }

    private void showLoading() {

        vm.screen = "loading";

        setContentView(
                R.layout.activity_analysis_loading
        );

        configureScreen();

        // Simulação de carregamento, sem acesso à API
        handler.removeCallbacksAndMessages(null);
        handler.postDelayed(() -> {
            if (vm.failure.isEmpty()) showResults();
            else showFailure();
        }, 1200);
    }

    private void showFailure() {
        vm.screen = "error";
        handler.removeCallbacksAndMessages(null);
        setContentView(R.layout.activity_analysis_error);
        configureScreen();
        View connection = findViewById(R.id.connection_panel);
        View service = findViewById(R.id.service_error_body);
        View invalid = findViewById(R.id.invalid_panel);
        connection.setVisibility("connection".equals(vm.failure) ? View.VISIBLE : View.GONE);
        service.setVisibility("service".equals(vm.failure) ? View.VISIBLE : View.GONE);
        invalid.setVisibility("invalid".equals(vm.failure) ? View.VISIBLE : View.GONE);
        if ("service".equals(vm.failure)) {
            setText(R.id.analysis_error_title, getString(R.string.med_java_servico_indisponivel_f72c7c1359));
        } else if ("invalid".equals(vm.failure)) {
            setText(R.id.analysis_error_title, getString(R.string.med_java_resposta_invalida_03d8d313bc));
            configureNotice(getString(R.string.med_java_nao_foi_possivel_realizar_a_analise_51cbbb256a),
                    getString(R.string.med_java_os_dados_retornados_pelo_servico_na_89804429f5));
        } else {
            setText(R.id.analysis_error_title, getString(R.string.med_ui_nao_foi_possivel_analisar));
        }
        findViewById(R.id.button_retry_analysis).setOnClickListener(v -> {
            vm.failure = "";
            showLoading();
        });
        findViewById(R.id.button_return_selection).setOnClickListener(v -> finish());
    }

    private void showResults() {

        vm.screen = "results";

        handler.removeCallbacksAndMessages(null);

        if (vm.hasInteraction) {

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
                    getString(R.string.med_java_amostra_ficticia_ca8992554c),
                    getString(R.string.med_java_resultado_demonstrativo_sem_signifi_71bf6150ad)
            );

            View card = findViewById(
                    R.id.result_interaction
            );

            TextView pair = card.findViewById(
                    R.id.textInteractionPair
            );

            pair.setText(
                    getString(R.string.med_ui_medicamento_a_medicamento_b)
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
                    getString(R.string.med_java_limite_da_consulta_7198bce99c),
                    getString(R.string.med_java_base_ficticia_de_demonstracao_nenhu_10e30d3d9e)
            );
        }

        saveButton = findViewById(
                R.id.button_save_history
        );

        saveButton.setOnClickListener(
                v -> saveResult()
        );

        updateSaveButton();

        if (vm.historyMode) {

            configureSavedResult();
        }

        findViewById(R.id.button_restart_analysis)
                .setOnClickListener(v -> restartAnalysis());
    }

    private void configureSavedResult() {

        String date = new java.text.SimpleDateFormat(
                "dd MMM yyyy · HH:mm",
                new java.util.Locale("pt", "BR")
        ).format(new java.util.Date(vm.savedAt));

        saveButton.setEnabled(true);

        saveButton.setText(getString(R.string.med_java_voltar_ao_historico_f7a2fc9b46));

        saveButton.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                    androidx.core.content.ContextCompat.getColor(
                        this, R.color.med_soft
                    )
                )
        );

        saveButton.setTextColor(
                androidx.core.content.ContextCompat.getColor(
                    this, R.color.med_primary
                )
        );

        saveButton.setOnClickListener(v -> finish());

        if (vm.hasInteraction) {

            setText(
                    R.id.result_summary,
                    getString(R.string.med_java_salvo_em_1_s_63034cd2b7, String.valueOf(date))
            );

            View editButton = findViewById(
                    R.id.button_edit_selection
            );

            if (editButton != null) {

                editButton.setVisibility(View.GONE);
            }

        } else {

            java.util.List<String> names =
                    new java.util.ArrayList<>();

            for (String id : medicationIds) {
                names.add("Medicamento " + id);
            }

            setText(
                    R.id.result_summary,
                    String.join(" + ", names)
            );

            TextView stage = findViewById(
                    R.id.saved_result_stage
            );

            stage.setText(
                    getString(R.string.med_java_salvo_em_1_s_3a500db996, String.valueOf(date.toUpperCase(
                            new java.util.Locale("pt", "BR")
                    )))
            );

            configureNotice(
                    getString(R.string.med_java_amostra_ficticia_limite_da_consulta_4e4e0d4393),
                    getString(R.string.med_java_nenhuma_interacao_cadastrada_na_bas_a60fe8b014)
            );
        }
    }

    private void showDetails() {

        if (!vm.hasInteraction) {
            showResults();
            return;
        }

        vm.screen = "details";

        setContentView(
                R.layout.activity_interaction_details
        );

        configureScreen();

        configureNotice(
                getString(R.string.med_java_avaliacao_profissional_fb0a20fb40),
                getString(R.string.med_java_consulte_fontes_validadas_94dfb9fff9)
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

        return DemoHistoryRepository.preferences(this);
    }

    private void saveResult() {

        if (history().contains(vm.analysisId)) {
            updateSaveButton();
            return;
        }

        try {

            JSONObject result = new JSONObject();

            result.put("id", vm.analysisId);
            result.put("createdAt", System.currentTimeMillis());
            result.put("medications", new JSONArray(medicationIds));
            result.put("medicationCount", medicationIds.size());
            result.put("grave", vm.hasInteraction ? 1 : 0);
            result.put("moderada", 0);
            result.put("leve", 0);
            result.put("demonstration", true);

            boolean saved = history()
                    .edit()
                    .putString(vm.analysisId, result.toString())
                    .commit();

            if (!saved) {
                throw new IllegalStateException(
                        "Falha no armazenamento"
                );
            }

            updateSaveButton();

            Toast.makeText(
                    this,
                    getString(R.string.med_java_resultado_demonstrativo_salvo_f19f28d688),
                    Toast.LENGTH_SHORT
            ).show();

        } catch (Exception error) {

            Toast.makeText(
                    this,
                    getString(R.string.med_java_nao_foi_possivel_salvar_o_resultado_755dddb979),
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void updateSaveButton() {

        boolean saved = history().contains(vm.analysisId);

        saveButton.setEnabled(!saved);

        saveButton.setText(
                saved ? getString(R.string.med_java_salvo_no_historico_5b1ccef518) : getString(R.string.med_ui_salvar_no_historico)
        );
    }

    private void restartAnalysis() {

        Intent intent = new Intent(
                this,
                NewAnalysisActivity.class
        );

        if (!vm.historyMode) {
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        }

        startActivity(intent);

        finish();
    }

    private void navigateBack() {

        if ("details".equals(vm.screen)) {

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

        outState.putString("screen", vm.screen);
        outState.putString("failure", vm.failure);

        outState.putString("analysis_id", vm.analysisId);

        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {

        handler.removeCallbacksAndMessages(null);

        super.onDestroy();
    }
}
