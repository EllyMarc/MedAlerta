package com.example.medalerta.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.medalerta.R;
import com.example.medalerta.model.Medicamento;

import java.util.ArrayList;
import java.util.List;

public class MedicamentosAdapter extends RecyclerView.Adapter<MedicamentosAdapter.ViewHolder> {

    private final List<Medicamento> medicamentos = new ArrayList<>();
    private OnRemoverClickListener removerClickListener;

    public interface OnRemoverClickListener {
        void onRemoverClick(Medicamento medicamento);
    }

    public void setOnRemoverClickListener(OnRemoverClickListener listener) {
        this.removerClickListener = listener;
    }

    public void atualizarLista(List<Medicamento> novaLista) {
        this.medicamentos.clear();
        if (novaLista != null) {
            this.medicamentos.addAll(novaLista);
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
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Medicamento item = medicamentos.get(position);
        holder.tvNome.setText(item.getNome());

        holder.itemView.setOnClickListener(v -> {
            if (removerClickListener != null) {
                removerClickListener.onRemoverClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return medicamentos.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNome;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNome = itemView.findViewById(android.R.id.text1);
        }
    }
}