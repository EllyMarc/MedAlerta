package com.example.medalerta.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.medalerta.data.remote.dto.MedicamentosDto;
import com.example.medalerta.databinding.ActivityNewAnalysisBinding;
import com.example.medalerta.model.Medicamento;
import com.example.medalerta.utils.Constants;
import com.example.medalerta.viewmodel.BuscaMedicamentoViewModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BuscaMedicamentoActivity extends AppCompatActivity {

    private ActivityNewAnalysisBinding binding;
    private BuscaMedicamentoViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNewAnalysisBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(BuscaMedicamentoViewModel.class);

        configurarNavegacao();
        configurarCampoBusca();
        observarViewModel();

        binding.btnAnalyze.setOnClickListener(v -> navegarParaResultados());
    }

    private void configurarNavegacao() {
        binding.tvBack.setOnClickListener(v -> finish());
    }

    private void configurarCampoBusca() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String termo = s != null ? s.toString().trim() : "";

                if (termo.length() >= 2) {
                    binding.llSearchResults.setVisibility(View.VISIBLE);
                    binding.llNoResults.setVisibility(View.GONE);
                    binding.llSearchError.setVisibility(View.GONE);
                    viewModel.buscarMedicamentos(termo);
                } else {
                    binding.llSearchResults.setVisibility(View.GONE);
                    binding.llSearchMatches.removeAllViews();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void observarViewModel() {
        viewModel.getListaPrescricao().observe(this, this::renderizarPrescricao);

        viewModel.getResultadosBusca().observe(this, this::renderizarResultadosBusca);

        viewModel.getCarregando().observe(this, carregando -> {
            boolean estaCarregando = Boolean.TRUE.equals(carregando);
            binding.llSearchLoading.setVisibility(estaCarregando ? View.VISIBLE : View.GONE);
            binding.pbSearch.setVisibility(estaCarregando ? View.VISIBLE : View.GONE);
        });

        viewModel.getMensagemErro().observe(this, mensagem -> {
            if (mensagem != null && !mensagem.isEmpty()) {
                Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void renderizarResultadosBusca(List<MedicamentosDto> resultados) {
        binding.llSearchMatches.removeAllViews();

        String termoAtual = binding.etSearch.getText() != null
                ? binding.etSearch.getText().toString().trim()
                : "";

        if (termoAtual.length() < 2) {
            binding.llSearchResults.setVisibility(View.GONE);
            return;
        }

        binding.llSearchResults.setVisibility(View.VISIBLE);

        if (resultados == null || resultados.isEmpty()) {
            binding.llNoResults.setVisibility(View.VISIBLE);
            return;
        }

        binding.llNoResults.setVisibility(View.GONE);
        LayoutInflater inflater = LayoutInflater.from(this);

        for (MedicamentosDto dto : resultados) {

            View itemView = inflater.inflate(
                    android.R.layout.simple_list_item_2,
                    binding.llSearchMatches,
                    false
            );

            TextView titulo = itemView.findViewById(android.R.id.text1);
            TextView subtitulo = itemView.findViewById(android.R.id.text2);

            titulo.setText(dto.getNome());

            String nomePrincipio = dto.getPrincipioAtivo() != null
                    ? dto.getPrincipioAtivo().getNome()
                    : "";

            subtitulo.setText(nomePrincipio);

            itemView.setOnClickListener(v -> {
                Medicamento med = new Medicamento(
                        String.valueOf(dto.getMedId()),
                        dto.getNome(),
                        Collections.singletonList(nomePrincipio)
                );

                viewModel.adicionarMedicamento(med);

                binding.etSearch.setText("");
                binding.llSearchMatches.removeAllViews();
                binding.llSearchResults.setVisibility(View.GONE);
            });

            binding.llSearchMatches.addView(itemView);
        }
    }

    private void renderizarPrescricao(List<Medicamento> lista) {
        binding.llSelectedMedications.removeAllViews();

        int total = lista != null ? lista.size() : 0;

        binding.tvSelectedCount.setText("Selecionados (" + total + ")");
        binding.llEmptySelection.setVisibility(total == 0 ? View.VISIBLE : View.GONE);
        binding.btnAnalyze.setEnabled(total >= Constants.MIN_MEDICAMENTOS);

        if (lista == null || lista.isEmpty()) {
            return;
        }

        LayoutInflater inflater = LayoutInflater.from(this);

        for (Medicamento med : lista) {
            View rowView = inflater.inflate(
                    android.R.layout.simple_list_item_2,
                    binding.llSelectedMedications,
                    false
            );

            TextView nome = rowView.findViewById(android.R.id.text1);
            TextView info = rowView.findViewById(android.R.id.text2);

            nome.setText(med.getNome());
            info.setText("Toque para remover");

            rowView.setOnClickListener(v -> viewModel.removerMedicamento(med));

            binding.llSelectedMedications.addView(rowView);
        }
    }

    private void navegarParaResultados() {
        List<Medicamento> lista = viewModel.getListaPrescricao().getValue();

        if (lista != null && lista.size() >= Constants.MIN_MEDICAMENTOS) {
            ArrayList<Integer> ids = new ArrayList<>();

            for (Medicamento m : lista) {
                try {
                    ids.add(Integer.parseInt(m.getId()));
                } catch (NumberFormatException e) {
                    Toast.makeText(
                            this,
                            "ID inválido para o medicamento: " + m.getNome(),
                            Toast.LENGTH_SHORT
                    ).show();
                    return;
                }
            }

            Intent intent = new Intent(this, ResultadoInteracaoActivity.class);
            intent.putIntegerArrayListExtra(Constants.EXTRA_IDS_MEDICAMENTOS, ids);
            startActivity(intent);
        }
    }
}