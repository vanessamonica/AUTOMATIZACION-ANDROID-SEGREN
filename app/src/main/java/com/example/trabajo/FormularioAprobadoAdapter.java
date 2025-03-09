package com.example.trabajo;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FormularioAprobadoAdapter extends RecyclerView.Adapter<FormularioAprobadoAdapter.ViewHolder> {
    private List<Formulario> formularios;

    public FormularioAprobadoAdapter(List<Formulario> formularios) {
        this.formularios = formularios;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_aprobado, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Formulario form = formularios.get(position);
        holder.tvNombre.setText(form.getNombres() + " " + form.getApellidos());
        holder.tvEstado.setText("APROBADO");
        holder.tvEstado.setTextColor(Color.GREEN);
    }

    @Override
    public int getItemCount() {
        return formularios.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvEstado;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvEstado = itemView.findViewById(R.id.tvEstado);
        }
    }
}