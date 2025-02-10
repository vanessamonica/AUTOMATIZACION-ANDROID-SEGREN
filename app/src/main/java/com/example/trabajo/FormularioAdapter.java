package com.example.trabajo;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class FormularioAdapter extends RecyclerView.Adapter<FormularioAdapter.ViewHolder> {

    private List<Formulario> formularios;

    public FormularioAdapter(List<Formulario> formularios) {
        this.formularios = formularios;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_formulario, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Formulario form = formularios.get(position);
        holder.tvNombre.setText(form.getNombres() + " " + form.getApellidos());
        holder.tvDni.setText("DNI: " + form.getDni());
        holder.tvLugar.setText("Lugar: " + form.getLugar());

        // Formatear fecha
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        holder.tvFecha.setText(sdf.format(form.getFecha()));
    }

    @Override
    public int getItemCount() {
        return formularios.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvDni, tvLugar, tvFecha;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvDni = itemView.findViewById(R.id.tvDni);
            tvLugar = itemView.findViewById(R.id.tvLugar);
            tvFecha = itemView.findViewById(R.id.tvFecha);
        }
    }
}