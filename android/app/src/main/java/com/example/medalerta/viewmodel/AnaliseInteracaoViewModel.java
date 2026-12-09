package com.example.medalerta.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.medalerta.data.remote.RetrofitCliente;
import com.example.medalerta.data.remote.dto.AlertaInteracaoDto;
import com.example.medalerta.data.remote.dto.SolicitacaoAnaliseDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AnaliseInteracaoViewModel extends ViewModel {

    private final MutableLiveData<List<AlertaInteracaoDto>> alertas = new MutableLiveData<>();
    private final MutableLiveData<String> erro = new MutableLiveData<>();

    public LiveData<List<AlertaInteracaoDto>> getAlertas() {
        return alertas;
    }

    public LiveData<String> getErro() {
        return erro;
    }

    public void consultarInteracoesNoBD(List<Integer> medicamentosIds) {
        SolicitacaoAnaliseDto solicitacao = new SolicitacaoAnaliseDto(medicamentosIds);

        RetrofitCliente.getApiService().analisarInteracoes(solicitacao)
                .enqueue(new Callback<List<AlertaInteracaoDto>>() {
                    @Override
                    public void onResponse(Call<List<AlertaInteracaoDto>> call, Response<List<AlertaInteracaoDto>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            alertas.setValue(response.body());
                        } else {
                            erro.setValue("Erro ao consultar interações (HTTP " + response.code() + ").");
                        }
                    }

                    @Override
                    public void onFailure(Call<List<AlertaInteracaoDto>> call, Throwable t) {
                        erro.setValue("Falha de conexão com a API: " + t.getMessage());
                    }
                });
    }
}