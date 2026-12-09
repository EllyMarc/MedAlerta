package com.example.medalerta.data.remote;

import com.example.medalerta.data.remote.dto.AlertaInteracaoDto;
import com.example.medalerta.data.remote.dto.MedicamentosDto;
import com.example.medalerta.data.remote.dto.SolicitacaoAnaliseDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface APIService {

    @GET("api/medicamentos")
    Call<List<MedicamentosDto>> getMedicamentos();

    @POST("api/interacoes/analisar")
    Call<List<AlertaInteracaoDto>> analisarInteracoes (@Body SolicitacaoAnaliseDto solicitacao);


}
