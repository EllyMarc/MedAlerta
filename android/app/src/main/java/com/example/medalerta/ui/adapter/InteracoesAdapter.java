package com.example.medalerta.ui.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.medalerta.R;
import com.example.medalerta.data.remote.dto.AlertaInteracaoDto;

import java.util.ArrayList;
import java.util.List;

public class InteracoesAdapter extends RecyclerView.Adapter<InteracoesAdapter.ViewHolder> {

    private final List<AlertaInteracaoDto> alertas = new ArrayList<>();

    public void atualizarAlertas(List<AlertaInteracaoDto> novosAlertas) {
        this.alertas.clear();
        if (novosAlertas != null) {
            this.alertas.addAll(novosAlertas);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_2, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AlertaInteracaoDto alerta = alertas.get(position);
        String gravidade = alerta.getGravidade() != null ? alerta.getGravidade() : "";
        String titulo = alerta.getPrincipioA() + " + " + alerta.getPrincipioB()
                + (gravidade.isEmpty() ? "" : " (" + gravidade + ")");

        holder.tvTitulo.setText(titulo);
        holder.tvDescricao.setText(alerta.getDescricao());


        if ("Grave".equalsIgnoreCase(gravidade)) {
            holder.itemView.setBackgroundColor(Color.parseColor("#FFEBEE"));
            holder.tvTitulo.setTextColor(Color.parseColor("#C62828"));
        } else if ("Moderada".equalsIgnoreCase(gravidade)) {
            holder.itemView.setBackgroundColor(Color.parseColor("#FFF8E1"));
            holder.tvTitulo.setTextColor(Color.parseColor("#F57F17"));
        } else {
            holder.itemView.setBackgroundColor(Color.parseColor("#E8F5E9"));
            holder.tvTitulo.setTextColor(Color.parseColor("#2E7D32"));
        }
    }

    @Override
    public int getItemCount() {
        return alertas.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvDescricao;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDescricao = itemView.findViewById(android.R.id.text1);
            tvTitulo = itemView.findViewById(android.R.id.text2);
        }
    }
}