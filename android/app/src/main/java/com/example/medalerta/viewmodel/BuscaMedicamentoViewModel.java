package com.example.medalerta.viewmodel;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.medalerta.data.remote.RetrofitCliente;
import com.example.medalerta.data.remote.dto.MedicamentosDto;
import com.example.medalerta.model.Medicamento;
import com.example.medalerta.utils.Constants;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BuscaMedicamentoViewModel extends ViewModel {

    private final MutableLiveData<List<MedicamentosDto>> resultadosBusca = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<Medicamento>> listaPrescricao = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> carregando = new MutableLiveData<>(false);
    private final MutableLiveData<String> mensagemErro = new MutableLiveData<>();

    private final List<MedicamentosDto> cacheMedicamentos = new ArrayList<>();

    public BuscaMedicamentoViewModel() {
    }

    public MutableLiveData<List<MedicamentosDto>> getResultadosBusca() {
        return resultadosBusca;
    }

    public MutableLiveData<List<Medicamento>> getListaPrescricao() {
        return listaPrescricao;
    }

    public MutableLiveData<Boolean> getCarregando() {
        return carregando;
    }

    public MutableLiveData<String> getMensagemErro() {
        return mensagemErro;
    }

    public void buscarMedicamentos(String termo) {
        if (termo == null || termo.trim().length() < 2) {
            resultadosBusca.setValue(new ArrayList<>());
            return;
        }

        String termoLimpo = termo.trim();

        if (!cacheMedicamentos.isEmpty()) {
            filtrarLocalmente(termoLimpo);
            return;
        }

        carregando.setValue(true);
        RetrofitCliente.getApiService().getMedicamentos().enqueue(new Callback<List<MedicamentosDto>>() {
            @Override
            public void onResponse(Call<List<MedicamentosDto>> call, Response<List<MedicamentosDto>> response) {
                carregando.setValue(false);

                if (response.isSuccessful() && response.body() != null) {
                    cacheMedicamentos.clear();
                    cacheMedicamentos.addAll(response.body());
                    filtrarLocalmente(termoLimpo);
                } else {
                    resultadosBusca.setValue(new ArrayList<>());
                    mensagemErro.setValue("Erro ao buscar medicamentos (HTTP " + response.code() + ").");
                }
            }

            @Override
            public void onFailure(Call<List<MedicamentosDto>> call, Throwable throwable) {
                carregando.setValue(false);
                resultadosBusca.setValue(new ArrayList<>());
                mensagemErro.setValue("Falha na conexão com a API.");
            }
        });
    }

    private void filtrarLocalmente(String termo) {
        List<MedicamentosDto> filtrados = new ArrayList<>();
        String termoBusca = termo.toLowerCase();

        for (MedicamentosDto med : cacheMedicamentos) {
            boolean matchNome = med.getNomeComercial() != null &&
                    med.getNomeComercial().toLowerCase().contains(termoBusca);

            boolean matchPrincipio = false;
            if (med.getPrincipiosAtivos() != null) {
                for (String principio : med.getPrincipiosAtivos()) {
                    if (principio != null && principio.toLowerCase().contains(termoBusca)) {
                        matchPrincipio = true;
                        break;
                    }
                }
            }

            if (matchNome || matchPrincipio) {
                filtrados.add(med);
            }
        }

        resultadosBusca.setValue(filtrados);
    }

    public void adicionarMedicamento(Medicamento medicamento) {
        if (medicamento == null) return;

        List<Medicamento> atual = listaPrescricao.getValue();
        if (atual != null) {
            if (atual.size() >= Constants.MAX_MEDICAMENTOS) {
                mensagemErro.setValue("Limite máximo de " + Constants.MAX_MEDICAMENTOS + " medicamentos atingido.");
                return;
            }

            for (Medicamento m : atual) {
                if (Objects.equals(m.getId(), medicamento.getId())) {
                    mensagemErro.setValue("Este medicamento já foi adicionado.");
                    return;
                }
            }

            List<Medicamento> novaLista = new ArrayList<>(atual);
            novaLista.add(medicamento);
            listaPrescricao.setValue(novaLista);
        }
    }

    public void removerMedicamento(Medicamento medicamento) {
        if (medicamento == null) return;

        List<Medicamento> atual = listaPrescricao.getValue();
        if (atual != null) {
            List<Medicamento> novaLista = new ArrayList<>();
            for (Medicamento m : atual) {
                if (!Objects.equals(m.getId(), medicamento.getId())) {
                    novaLista.add(m);
                }
            }
            listaPrescricao.setValue(novaLista);
        }
    }
}