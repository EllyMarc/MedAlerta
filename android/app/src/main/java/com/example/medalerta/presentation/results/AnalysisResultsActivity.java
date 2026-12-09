package com.example.medalerta.presentation.results;

import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.os.BundleCompat;

import com.example.medalerta.R;
import com.example.medalerta.data.remote.RetrofitCliente;
import com.example.medalerta.data.remote.dto.AlertaInteracaoDto;
import com.example.medalerta.data.remote.dto.SolicitacaoAnaliseDto;
import com.example.medalerta.databinding.ActivityAnalysisResultsBinding;
import com.example.medalerta.presentation.ScreenInsets;
import com.example.medalerta.presentation.analysis.NewAnalysisActivity;
import com.example.medalerta.presentation.components.InteractionCardView;
import com.example.medalerta.presentation.details.InteractionDetailsActivity;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AnalysisResultsActivity extends AppCompatActivity {
    public static final String EXTRA_MEDICATIONS = "selected_medications";
    public static final String EXTRA_DEMO_FAILURE = "demo_failure";

    private enum Screen { LOADING, ERROR, RESULTS }

    private ActivityAnalysisResultsBinding binding;

    private final Set<String> medicationIds = new LinkedHashSet<>();

    private List<InteractionItem> interactions = Collections.emptyList();

    private Screen screen = Screen.LOADING;
    private String failure = "";
    private boolean demonstration = false;

    private Call<List<AlertaInteracaoDto>> analysisCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ArrayList<String> received =
                getIntent().getStringArrayListExtra(EXTRA_MEDICATIONS);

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

            if ("connection".equals(requested)
                    || "service".equals(requested)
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
        if (analysisCall != null) {
            analysisCall.cancel();
        }

        showLoading(false);

        if (!failure.isEmpty()) {
            showError(failure);
            return;
        }

        List<Integer> ids = new ArrayList<>();

        try {
            for (String id : medicationIds) {
                ids.add(Integer.parseInt(id));
            }
        } catch (NumberFormatException exception) {
            showError("invalid");
            return;
        }

        SolicitacaoAnaliseDto solicitacao =
                new SolicitacaoAnaliseDto(ids);

        analysisCall = RetrofitCliente.getApiService()
                .analisarInteracoes(solicitacao);

        analysisCall.enqueue(new Callback<List<AlertaInteracaoDto>>() {
            @Override
            public void onResponse(
                    Call<List<AlertaInteracaoDto>> call,
                    Response<List<AlertaInteracaoDto>> response) {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                if (response.isSuccessful() && response.body() != null) {
                    try {
                        List<InteractionItem> items =
                                convertInteractions(response.body());

                        showResults(items, false);

                    } catch (IllegalArgumentException exception) {
                        showError("invalid");
                    }

                } else if (response.code() >= 500) {
                    showError("service");

                } else {
                    showError("invalid");
                }
            }

            @Override
            public void onFailure(
                    Call<List<AlertaInteracaoDto>> call,
                    Throwable throwable) {

                if (call.isCanceled() || isFinishing() || isDestroyed()) {
                    return;
                }

                if (throwable instanceof IOException) {
                    showError("connection");
                } else {
                    showError("invalid");
                }
            }
        });
    }

    private List<InteractionItem> convertInteractions(
            List<AlertaInteracaoDto> response) {

        List<InteractionItem> items = new ArrayList<>();

        for (AlertaInteracaoDto alerta : response) {
            if (alerta == null
                    || alerta.getPrincipioA() == null
                    || alerta.getPrincipioB() == null
                    || alerta.getGravidade() == null
                    || alerta.getDescricao() == null) {

                throw new IllegalArgumentException("Resposta inválida da API");
            }

            InteractionItem.Severity severity =
                    convertSeverity(alerta.getGravidade());

            String principioA = alerta.getPrincipioA();
            String principioB = alerta.getPrincipioB();

            InteractionItem item = new InteractionItem(
                    severity,
                    principioA,
                    principioB,
                    principioA + " + " + principioB,
                    alerta.getDescricao()
            );

            items.add(item);
        }

        return items;
    }

    private InteractionItem.Severity convertSeverity(String gravidade) {
        switch (gravidade.trim().toLowerCase(Locale.ROOT)) {
            case "leve":
                return InteractionItem.Severity.MILD;

            case "moderada":
                return InteractionItem.Severity.MODERATE;

            case "grave":
                return InteractionItem.Severity.SEVERE;

            default:
                throw new IllegalArgumentException("Gravidade desconhecida");
        }
    }

    private void showLoading(boolean demonstration) {
        this.demonstration = demonstration;
        screen = Screen.LOADING;
        render();
    }

    private void showResults(
            List<InteractionItem> items,
            boolean demonstration) {

        interactions = new ArrayList<>(items);
        this.demonstration = demonstration;
        failure = "";
        screen = Screen.RESULTS;

        render();
    }

    private void showError(String kind) {
        failure = kind;
        demonstration = false;
        screen = Screen.ERROR;

        render();
    }

    private void render() {
        boolean loading = screen == Screen.LOADING;
        boolean error = screen == Screen.ERROR;
        boolean results = screen == Screen.RESULTS;

        boolean hasInteractions = results && !interactions.isEmpty();

        binding.tvResultsHeader.setText(
                results ? R.string.med_ui_resultados : R.string.med_ui_nova_analise);

        binding.viewLoadingSpacer.setVisibility(
                loading ? View.VISIBLE : View.GONE);

        binding.llAnalysisLoading.setVisibility(
                loading ? View.VISIBLE : View.GONE);

        binding.viewLoadingFooter.setVisibility(
                loading ? View.VISIBLE : View.GONE);

        binding.llAnalysisError.setVisibility(
                error ? View.VISIBLE : View.GONE);

        binding.tvLoadingNote.setVisibility(
                loading && demonstration ? View.VISIBLE : View.GONE);

        binding.tvErrorNote.setVisibility(
                error && demonstration ? View.VISIBLE : View.GONE);

        binding.tvResultSummary.setVisibility(
                results ? View.VISIBLE : View.GONE);

        binding.noticeResult.setVisibility(
                results ? View.VISIBLE : View.GONE);

        binding.llInteractions.setVisibility(
                hasInteractions ? View.VISIBLE : View.GONE);

        binding.viewEmptyResultSpacer.setVisibility(
                results && !hasInteractions ? View.VISIBLE : View.GONE);

        binding.tvResultAdvice.setVisibility(
                hasInteractions ? View.VISIBLE : View.GONE);

        binding.btnReturnSelection.setVisibility(
                error || hasInteractions ? View.VISIBLE : View.GONE);

        binding.btnReturnSelection.setText(
                error ? R.string.med_ui_voltar_a_selecao
                        : R.string.med_ui_editar_medicamentos);

        binding.btnNewAnalysis.setVisibility(
                results ? View.VISIBLE : View.GONE);

        if (loading) {
            binding.tvResultStage.setText(
                    R.string.med_ui_analise_em_andamento);

            binding.tvResultTitle.setText(
                    R.string.med_ui_consultando_a_base);

        } else if (error) {
            renderError();

        } else {
            renderResults(hasInteractions);
        }
    }

    private void renderError() {
        binding.tvResultStage.setText(
                R.string.med_ui_consulta_interrompida);

        binding.llConnectionError.setVisibility(
                "connection".equals(failure) ? View.VISIBLE : View.GONE);

        binding.tvServiceError.setVisibility(
                "service".equals(failure) ? View.VISIBLE : View.GONE);

        binding.noticeInvalidResponse.setVisibility(
                "invalid".equals(failure) ? View.VISIBLE : View.GONE);

        switch (failure) {
            case "service":
                binding.tvResultTitle.setText(
                        R.string.med_service_unavailable);
                break;

            case "invalid":
                binding.tvResultTitle.setText(
                        R.string.med_invalid_response);

                binding.noticeInvalidResponse.setNotice(
                        getText(R.string.med_invalid_response_notice_title),
                        getText(R.string.med_invalid_response_notice_message));
                break;

            default:
                binding.tvResultTitle.setText(
                        R.string.med_ui_nao_foi_possivel_analisar);
                break;
        }
    }

    private void renderResults(boolean hasInteractions) {
        binding.tvResultStage.setText(
                R.string.med_ui_etapa_02_resultados);

        binding.btnNewAnalysis.setBackgroundTintList(
                AppCompatResources.getColorStateList(
                        this,
                        hasInteractions
                                ? R.color.med_soft
                                : R.color.med_button_background));

        binding.btnNewAnalysis.setTextColor(
                AppCompatResources.getColorStateList(
                        this,
                        hasInteractions
                                ? R.color.med_primary
                                : R.color.med_button_text));

        int count = medicationIds.size();

        binding.tvResultTitle.setText(
                hasInteractions
                        ? R.string.med_ui_interacoes_encontradas
                        : R.string.med_ui_nenhuma_interacao_encontrada);

        if (hasInteractions) {
            String medications = getResources().getQuantityString(
                    R.plurals.med_result_medications,
                    count,
                    count);

            String registered = getResources().getQuantityString(
                    R.plurals.med_result_interactions,
                    interactions.size(),
                    interactions.size());

            binding.tvResultSummary.setText(
                    getString(R.string.med_result_summary, medications, registered));

        } else {
            binding.tvResultSummary.setText(
                    getResources().getQuantityString(
                            R.plurals.med_result_without_interaction,
                            count,
                            count));
        }

        binding.noticeResult.setNotice(
                getText(R.string.med_home_notice_title),
                getText(R.string.med_home_notice_message));

        renderInteractionCards();
    }

    private void renderInteractionCards() {
        binding.llInteractionCards.removeAllViews();

        int[] counts = new int[InteractionItem.Severity.values().length];

        for (InteractionItem interaction : interactions) {
            counts[interaction.severity.ordinal()]++;

            InteractionCardView card = new InteractionCardView(this);

            card.bind(
                    interaction,
                    v -> InteractionDetailsActivity.open(
                            this,
                            interaction,
                            demonstration));

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);

            params.topMargin = Math.round(
                    12 * getResources().getDisplayMetrics().density);

            binding.llInteractionCards.addView(card, params);
        }

        binding.tvMildCount.setText(
                String.valueOf(counts[InteractionItem.Severity.MILD.ordinal()]));

        binding.tvModerateCount.setText(
                String.valueOf(counts[InteractionItem.Severity.MODERATE.ordinal()]));

        binding.tvSevereCount.setText(
                String.valueOf(counts[InteractionItem.Severity.SEVERE.ordinal()]));
    }

    private void restartAnalysis() {
        Intent intent = new Intent(this, NewAnalysisActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        startActivity(intent);
        finish();
    }

    private void restoreResults(Bundle state) {
        screen = Screen.valueOf(
                state.getString("screen", Screen.LOADING.name()));

        failure = state.getString("failure", "");

        demonstration = state.getBoolean("demonstration", false);

        InteractionItem[] items = BundleCompat.getSerializable(
                state,
                "interactions",
                InteractionItem[].class);

        if (items != null) {
            interactions = Arrays.asList(items);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putString("screen", screen.name());
        outState.putString("failure", failure);
        outState.putBoolean("demonstration", demonstration);

        outState.putSerializable(
                "interactions",
                interactions.toArray(new InteractionItem[0]));

        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {
        if (analysisCall != null) {
            analysisCall.cancel();
        }

        super.onDestroy();
    }
}
