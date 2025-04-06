package com.example.trabajo.supervisores.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trabajo.FormularioModelo;
import com.example.trabajo.R;
import com.example.trabajo.utils.CalendarUtils;

import java.util.Date;
import java.util.List;

//Adapter detalle de la aprobacion. El detalle es los formularios que fueron aprobados.
public class FormAprobadoDetalleAdapter extends RecyclerView.Adapter<FormAprobadoDetalleAdapter.ViewHolder> {
    private List<FormularioModelo> formularioModelos;

    public FormAprobadoDetalleAdapter(List<FormularioModelo> formularioModelos) {
        this.formularioModelos = formularioModelos;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_aprobado, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FormularioModelo form = formularioModelos.get(position);

        holder.tvNombre.setText(form.getNombres() + " " + form.getApellidos());
        holder.tvTension.setText("Tensión: " + form.getTension());
        holder.tvLugar.setText("Subestación: " + form.getLugar());

        Date fecha = form.getFechaSeleccionada(); // or form.getFechaSeleccionada()
        if (fecha != null) {
//            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            holder.tvFecha.setText("Fecha: " + CalendarUtils.getShortDate(fecha));
//            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
//            holder.tvFecha.setText("Fecha y hora: " + sdf.format(fecha));
        } else {
            holder.tvFecha.setText("Fecha: -");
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
        return formularioModelos.size();
    }
}