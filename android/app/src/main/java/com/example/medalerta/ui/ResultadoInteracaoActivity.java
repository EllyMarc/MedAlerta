package com.example.medalerta.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.medalerta.data.remote.dto.AlertaInteracaoDto;
import com.example.medalerta.databinding.ActivityAnalysisResultsBinding;
import com.example.medalerta.ui.adapter.InteracoesAdapter;
import com.example.medalerta.utils.Constants;
import com.example.medalerta.viewmodel.AnaliseInteracaoViewModel;

import java.util.ArrayList;
import java.util.List;

public class ResultadoInteracaoActivity extends AppCompatActivity {

    private ActivityAnalysisResultsBinding binding;
    private AnaliseInteracaoViewModel viewModel;
    private InteracoesAdapter adapter;
    private ArrayList<Integer> idsMedicamentos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAnalysisResultsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(AnaliseInteracaoViewModel.class);

        configurarAcoes();
        configurarListaInteracoes();
        observarViewModel();

        idsMedicamentos = getIntent().getIntegerArrayListExtra(Constants.EXTRA_IDS_MEDICAMENTOS);
        if (idsMedicamentos != null && !idsMedicamentos.isEmpty()) {
            mostrarCarregando(true);
            viewModel.consultarInteracoesNoBD(idsMedicamentos);
        } else {
            Toast.makeText(this, "Nenhum medicamento selecionado.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void configurarAcoes() {
        binding.tvBack.setOnClickListener(v -> finish());
        binding.btnReturnSelection.setOnClickListener(v -> finish());

        binding.btnRetry.setOnClickListener(v -> {
            if (idsMedicamentos != null && !idsMedicamentos.isEmpty()) {
                mostrarCarregando(true);
                viewModel.consultarInteracoesNoBD(idsMedicamentos);
            }
        });

        binding.btnNewAnalysis.setOnClickListener(v -> {
            Intent intent = new Intent(this, BuscaMedicamentoActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void configurarListaInteracoes() {
        adapter = new InteracoesAdapter();
        RecyclerView rvInteracoes = new RecyclerView(this);
        rvInteracoes.setLayoutManager(new LinearLayoutManager(this));
        rvInteracoes.setAdapter(adapter);
        rvInteracoes.setNestedScrollingEnabled(false);

        binding.llInteractionCards.removeAllViews();
        binding.llInteractionCards.addView(rvInteracoes);
    }

    private void mostrarCarregando(boolean carregando) {
        binding.llAnalysisLoading.setVisibility(carregando ? View.VISIBLE : View.GONE);
        binding.pbAnalysis.setVisibility(carregando ? View.VISIBLE : View.GONE);
        if (carregando) {
            binding.llAnalysisError.setVisibility(View.GONE);
            binding.llInteractions.setVisibility(View.GONE);
            binding.tvResultSummary.setVisibility(View.GONE);
        }
    }

    private void observarViewModel() {
        viewModel.getAlertas().observe(this, alertas -> {
            mostrarCarregando(false);
            atualizarContadores(alertas);

            binding.tvResultSummary.setVisibility(View.VISIBLE);
            binding.btnReturnSelection.setVisibility(View.VISIBLE);
            binding.btnNewAnalysis.setVisibility(View.VISIBLE);
            binding.tvResultAdvice.setVisibility(View.VISIBLE);

            if (alertas == null || alertas.isEmpty()) {
                binding.llInteractions.setVisibility(View.GONE);
                binding.tvResultSummary.setText("Nenhuma interação encontrada para os medicamentos selecionados.");
            } else {
                binding.llInteractions.setVisibility(View.VISIBLE);
                binding.tvResultSummary.setText("Interações encontradas: " + alertas.size());
                adapter.atualizarAlertas(alertas);
            }
        });

        viewModel.getErro().observe(this, mensagemErro -> {
            mostrarCarregando(false);
            if (mensagemErro != null && !mensagemErro.isEmpty()) {
                binding.llAnalysisError.setVisibility(View.VISIBLE);
                binding.tvServiceError.setVisibility(View.VISIBLE);
                binding.tvServiceError.setText(mensagemErro);
                binding.btnReturnSelection.setVisibility(View.VISIBLE);
                binding.btnNewAnalysis.setVisibility(View.VISIBLE);
                binding.tvResultAdvice.setVisibility(View.VISIBLE);
                Toast.makeText(this, mensagemErro, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void atualizarContadores(List<AlertaInteracaoDto> alertas) {
        int graves = 0;
        int moderadas = 0;
        int leves = 0;

        if (alertas != null) {
            for (AlertaInteracaoDto alerta : alertas) {
                String gravidade = alerta.getGravidade() != null ? alerta.getGravidade().trim() : "";
                if ("Grave".equalsIgnoreCase(gravidade)) {
                    graves++;
                } else if ("Moderada".equalsIgnoreCase(gravidade)) {
                    moderadas++;
                } else if (!gravidade.isEmpty()) {
                    leves++;
                }
            }
        }

        binding.tvSevereCount.setText(String.valueOf(graves));
        binding.tvModerateCount.setText(String.valueOf(moderadas));
        binding.tvMildCount.setText(String.valueOf(leves));
    }
}