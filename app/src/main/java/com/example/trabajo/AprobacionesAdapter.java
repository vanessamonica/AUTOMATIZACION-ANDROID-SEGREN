package com.example.trabajo;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AprobacionesAdapter extends RecyclerView.Adapter<AprobacionesAdapter.ViewHolder> {

    private List<Aprobacion> aprobaciones;
    private Fragment fragment;

    public AprobacionesAdapter(List<Aprobacion> aprobaciones, Fragment fragment) {
        this.aprobaciones = aprobaciones;
        this.fragment = fragment;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_aprobacion, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Aprobacion aprobacion = aprobaciones.get(position);

        holder.tvSupervisor.setText(aprobacion.getNombre_supervisor());
        holder.tvFecha.setText(new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                .format(aprobacion.getFecha_aprobacion().toDate()));
        holder.tvCantidad.setText("Formularios: " + aprobacion.getFormularios().size());
        holder.tvEstado.setText(aprobacion.getEstado());

        holder.btnDetalle.setOnClickListener(v -> {
            // Iniciar nueva actividad para el detalle
            Intent intent = new Intent(fragment.getActivity(), DetalleAprobacionActivity.class);
            intent.putStringArrayListExtra("formularios", new ArrayList<>(aprobacion.getFormularios()));
            fragment.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return aprobaciones.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvSupervisor, tvFecha, tvEstado, tvCantidad;
        Button btnDetalle;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSupervisor = itemView.findViewById(R.id.tvSupervisor);
            tvFecha = itemView.findViewById(R.id.tvFecha);
            tvEstado = itemView.findViewById(R.id.tvEstado);
            tvCantidad = itemView.findViewById(R.id.tvCantidad);
            btnDetalle = itemView.findViewById(R.id.btnDetalle);
        }
    }
}