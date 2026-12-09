package com.example.medalerta.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.medalerta.R;
import com.example.medalerta.data.remote.dto.MedicamentosDto;

import java.util.ArrayList;
import java.util.List;

public class BuscaResultadoAdapter extends RecyclerView.Adapter<BuscaResultadoAdapter.ViewHolder> {


        private final List<MedicamentosDto> resultados = new ArrayList<>();
        private OnItemClickListener listener;

        public interface OnItemClickListener{
            void onItemClick(MedicamentosDto medicamento);
        }

        public void setOnItemClickListener(OnItemClickListener listener){
        this.listener = listener;
    }

        public void atualizarResultados(List<MedicamentosDto> novosResultados){
        this.resultados.clear();
        if(novosResultados!=null){
            this.resultados.addAll(novosResultados);
        }
        notifyDataSetChanged();
    }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_1, parent, false);
        return new ViewHolder(view);
    }

        @Override
        public int getItemCount() {
        return resultados.size();
    }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MedicamentosDto item = resultados.get(position);
        holder.tvNome.setText(item.getNomeComercial());
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(item);
            }
        });
    }

        public static class ViewHolder extends RecyclerView.ViewHolder{
            TextView tvNome;
            public ViewHolder(@NonNull View itemView){
                super(itemView);
                tvNome = itemView.findViewById(android.R.id.text1);
            }
        }

    }

