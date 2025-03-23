package com.example.trabajo.supervisores.formulario.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trabajo.Formulario;
import com.example.trabajo.R;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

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
        holder.tvTension.setText("Tensión: " + form.getTension());
        holder.tvLugar.setText("Subestación: " + form.getLugar());

        if(form.getFecha() != null){
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            holder.tvFecha.setText(sdf.format(form.getFecha()));
        }

        holder.tvEstado.setText("APROBADO");
        holder.tvEstado.setTextColor(Color.GREEN);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvEstado, tvFecha, tvTension, tvLugar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvEstado = itemView.findViewById(R.id.tvEstado);
            tvFecha = itemView.findViewById(R.id.tvFecha);
            tvTension = itemView.findViewById(R.id.tvTension);
            tvLugar = itemView.findViewById(R.id.tvLugar);
        }
    }


    @Override
    public int getItemCount() {
        return formularios.size();
    }
}
