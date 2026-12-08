package com.example.medalerta.presentation.results;

import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.os.BundleCompat;

import com.example.medalerta.R;
import com.example.medalerta.data.demo.DemoData;
import com.example.medalerta.databinding.ActivityAnalysisResultsBinding;
import com.example.medalerta.presentation.ScreenInsets;
import com.example.medalerta.presentation.analysis.NewAnalysisActivity;
import com.example.medalerta.presentation.components.InteractionCardView;
import com.example.medalerta.presentation.details.InteractionDetailsActivity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class AnalysisResultsActivity extends AppCompatActivity {
    public static final String EXTRA_MEDICATIONS = "selected_medications";
    public static final String EXTRA_DEMO_FAILURE = "demo_failure";

    private enum Screen { LOADING, ERROR, RESULTS }

    private ActivityAnalysisResultsBinding binding;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Set<String> medicationIds = new LinkedHashSet<>();
    private final Runnable completeAnalysis = this::completeDemoAnalysis;
    private List<InteractionItem> interactions = Collections.emptyList();
    private Screen screen = Screen.LOADING;
    private String failure = "";
    private boolean demonstration = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ArrayList<String> received = getIntent().getStringArrayListExtra(EXTRA_MEDICATIONS);
        if (received != null) {
            for (String id : received) {
                if (id != null && !id.isEmpty()) {
                    medicationIds.add(id);
                }
            }
        }
        if (medicationIds.size() < 2) {
            finish();
            return;
        }

        binding = ActivityAnalysisResultsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ScreenInsets.apply(this, false);
        configureActions();

        if (savedInstanceState != null) {
            restoreResults(savedInstanceState);
        } else if ((getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
            String requested = getIntent().getStringExtra(EXTRA_DEMO_FAILURE);
            if ("connection".equals(requested) || "service".equals(requested)
                    || "invalid".equals(requested)) {
                failure = requested;
            }
        }

        if (screen == Screen.LOADING) {
            requestAnalysis();
        } else {
            render();
        }
    }

    private void configureActions() {
        binding.tvBack.setOnClickListener(v -> finish());
        binding.btnReturnSelection.setOnClickListener(v -> finish());
        binding.btnNewAnalysis.setOnClickListener(v -> restartAnalysis());
        binding.btnRetry.setOnClickListener(v -> {
            failure = "";
            requestAnalysis();
        });
    }

    private void requestAnalysis() {
        showLoading(true);
        handler.removeCallbacks(completeAnalysis);
        handler.postDelayed(completeAnalysis, 1200);
    }

    private void showLoading(boolean demonstration) {
        this.demonstration = demonstration;
        screen = Screen.LOADING;
        render();
    }

    private void completeDemoAnalysis() {
        if (!failure.isEmpty()) {
            showError(failure);
            return;
        }
        List<InteractionItem> items;
        try {
            items = new DemoData(this).analyze(medicationIds);
        } catch (IllegalArgumentException invalidSelection) {
            showError("invalid");
            return;
        }
        showResults(items, true);
    }

    private void showResults(List<InteractionItem> items, boolean demonstration) {
        interactions = new ArrayList<>(items);
        this.demonstration = demonstration;
        screen = Screen.RESULTS;
        render();
    }

    private void showError(String kind) {
        failure = kind;
        screen = Screen.ERROR;
        render();
    }

    private void render() {
        boolean loading = screen == Screen.LOADING;
        boolean error = screen == Screen.ERROR;
        boolean results = screen == Screen.RESULTS;
        boolean hasInteractions = results && !interactions.isEmpty();

        binding.tvResultsHeader.setText(results ? R.string.med_ui_resultados : R.string.med_ui_nova_analise);
        binding.viewLoadingSpacer.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.llAnalysisLoading.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.viewLoadingFooter.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.llAnalysisError.setVisibility(error ? View.VISIBLE : View.GONE);
        binding.tvLoadingNote.setVisibility(loading && demonstration ? View.VISIBLE : View.GONE);
        binding.tvErrorNote.setVisibility(error && demonstration ? View.VISIBLE : View.GONE);
        binding.tvResultSummary.setVisibility(results ? View.VISIBLE : View.GONE);
        binding.noticeResult.setVisibility(results ? View.VISIBLE : View.GONE);
        binding.llInteractions.setVisibility(hasInteractions ? View.VISIBLE : View.GONE);
        binding.viewEmptyResultSpacer.setVisibility(results && !hasInteractions ? View.VISIBLE : View.GONE);
        binding.tvResultAdvice.setVisibility(hasInteractions ? View.VISIBLE : View.GONE);
        binding.btnReturnSelection.setVisibility(error || hasInteractions ? View.VISIBLE : View.GONE);
        binding.btnReturnSelection.setText(error ? R.string.med_ui_voltar_a_selecao
                : R.string.med_ui_editar_medicamentos);
        binding.btnNewAnalysis.setVisibility(results ? View.VISIBLE : View.GONE);

        if (loading) {
            binding.tvResultStage.setText(R.string.med_ui_analise_em_andamento);
            binding.tvResultTitle.setText(R.string.med_ui_consultando_a_base);
        } else if (error) {
            renderError();
        } else {
            renderResults(hasInteractions);
        }
    }

    private void renderError() {
        binding.tvResultStage.setText(R.string.med_ui_consulta_interrompida);
        binding.llConnectionError.setVisibility("connection".equals(failure) ? View.VISIBLE : View.GONE);
        binding.tvServiceError.setVisibility("service".equals(failure) ? View.VISIBLE : View.GONE);
        binding.noticeInvalidResponse.setVisibility("invalid".equals(failure) ? View.VISIBLE : View.GONE);
        switch (failure) {
            case "service":
                binding.tvResultTitle.setText(R.string.med_service_unavailable);
                break;
            case "invalid":
                binding.tvResultTitle.setText(R.string.med_invalid_response);
                binding.noticeInvalidResponse.setNotice(
                        getText(R.string.med_invalid_response_notice_title),
                        getText(R.string.med_invalid_response_notice_message));
                break;
            default:
                binding.tvResultTitle.setText(R.string.med_ui_nao_foi_possivel_analisar);
                break;
        }
    }

    private void renderResults(boolean hasInteractions) {
        binding.tvResultStage.setText(R.string.med_ui_etapa_02_resultados);
        binding.btnNewAnalysis.setBackgroundTintList(AppCompatResources.getColorStateList(this,
                hasInteractions ? R.color.med_soft : R.color.med_button_background));
        binding.btnNewAnalysis.setTextColor(AppCompatResources.getColorStateList(this,
                hasInteractions ? R.color.med_primary : R.color.med_button_text));
        int count = medicationIds.size();
        binding.tvResultTitle.setText(hasInteractions ? R.string.med_ui_interacoes_encontradas
                : R.string.med_ui_nenhuma_interacao_encontrada);

        if (hasInteractions) {
            String medications = getResources().getQuantityString(R.plurals.med_result_medications,
                    count, count);
            String registered = getResources().getQuantityString(R.plurals.med_result_interactions,
                    interactions.size(), interactions.size());
            binding.tvResultSummary.setText(getString(R.string.med_result_summary, medications, registered));
        } else {
            binding.tvResultSummary.setText(getResources().getQuantityString(
                    R.plurals.med_result_without_interaction, count, count));
        }

        if (demonstration) {
            binding.noticeResult.setNotice(
                    getText(hasInteractions ? R.string.med_demo_result_title : R.string.med_empty_result_title),
                    getText(hasInteractions ? R.string.med_demo_result_notice : R.string.med_empty_result_notice));
        } else {
            binding.noticeResult.setNotice(
                    getText(R.string.med_home_notice_title),
                    getText(R.string.med_home_notice_message));
        }

        renderInteractionCards();
    }

    private void renderInteractionCards() {
        binding.llInteractionCards.removeAllViews();
        int[] counts = new int[InteractionItem.Severity.values().length];

        for (InteractionItem interaction : interactions) {
            counts[interaction.severity.ordinal()]++;
            InteractionCardView card = new InteractionCardView(this);
            card.bind(interaction, v -> InteractionDetailsActivity.open(this, interaction, demonstration));

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            params.topMargin = Math.round(12 * getResources().getDisplayMetrics().density);
            binding.llInteractionCards.addView(card, params);
        }

        binding.tvMildCount.setText(String.valueOf(counts[InteractionItem.Severity.MILD.ordinal()]));
        binding.tvModerateCount.setText(String.valueOf(counts[InteractionItem.Severity.MODERATE.ordinal()]));
        binding.tvSevereCount.setText(String.valueOf(counts[InteractionItem.Severity.SEVERE.ordinal()]));
    }

    private void restartAnalysis() {
        Intent intent = new Intent(this, NewAnalysisActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }

    private void restoreResults(Bundle state) {
        screen = Screen.valueOf(state.getString("screen", Screen.LOADING.name()));
        failure = state.getString("failure", "");
        demonstration = state.getBoolean("demonstration", true);
        InteractionItem[] items = BundleCompat.getSerializable(state, "interactions", InteractionItem[].class);
        if (items != null) {
            interactions = Arrays.asList(items);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putString("screen", screen.name());
        outState.putString("failure", failure);
        outState.putBoolean("demonstration", demonstration);
        outState.putSerializable("interactions", interactions.toArray(new InteractionItem[0]));
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(completeAnalysis);
        super.onDestroy();
    }
}
