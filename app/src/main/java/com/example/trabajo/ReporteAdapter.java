package com.example.trabajo;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DateFormat;
import java.util.List;

public class ReporteAdapter extends RecyclerView.Adapter<ReporteAdapter.ReporteViewHolder> {
    private List<Formulario> formularios;

    public ReporteAdapter(List<Formulario> formularios) {
        this.formularios = formularios;
    }

    @Override
    public ReporteViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_reporte, parent, false);
        return new ReporteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ReporteViewHolder holder, int position) {
        Formulario formulario = formularios.get(position);
        String nombreCompleto = formulario.getNombres() + " " + formulario.getApellidos();
        holder.tvNombreOperario.setText(nombreCompleto);
        holder.tvEstado.setText("COMPLETO");
        holder.tvEstado.setTextColor(Color.GREEN);
        String fechaStr = DateFormat.getDateInstance().format(formulario.getFecha());
        holder.tvFecha.setText(fechaStr);
    }

    @Override
    public int getItemCount() {
        return formularios.size();
    }

    public static class ReporteViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombreOperario, tvEstado, tvFecha;
        public ReporteViewHolder(View itemView) {
            super(itemView);
            tvNombreOperario = itemView.findViewById(R.id.tvNombreOperario);
            tvEstado = itemView.findViewById(R.id.tvEstado);
            tvFecha = itemView.findViewById(R.id.tvFecha);
        }
    }
}
