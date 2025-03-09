package com.example.trabajo;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.text.DateFormat;
import java.util.List;

public class ApprovalFormularioAdapter extends RecyclerView.Adapter<ApprovalFormularioAdapter.ViewHolder> {
    private List<Formulario> formularios;

    public ApprovalFormularioAdapter(List<Formulario> formularios) {
        this.formularios = formularios;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_formulario_approval, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Formulario formulario = formularios.get(position);
        String nombreCompleto = formulario.getNombres() + " " + formulario.getApellidos();
        holder.tvNombre.setText(nombreCompleto);
        holder.tvDni.setText("DNI: " + formulario.getDni());
        holder.tvLugar.setText("Lugar: " + formulario.getLugar());
        holder.tvTension.setText("Tensión: " + formulario.getTension());
        String fechaStr = DateFormat.getDateInstance().format(formulario.getFecha());
        holder.tvFecha.setText("Fecha: " + fechaStr);
        // El CheckBox inicialmente sin marcar. Puedes guardar el estado en el modelo o en otra estructura.
        holder.checkBox.setChecked(false);
        // Al marcar o desmarcar, actualiza el modelo (por ejemplo, agregar un campo 'aprobado' o usar el adapter para saber qué formularios aprobar).
        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Aquí puedes actualizar el estado en Firestore si lo deseas o almacenar en el modelo.
            // Ejemplo (si agregaras un campo boolean 'aprobado'):
            // formulario.setAprobado(isChecked);
        });
    }

    @Override
    public int getItemCount() {
        return formularios.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvDni, tvLugar, tvTension, tvFecha;
        CheckBox checkBox;
        public ViewHolder(View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvDni = itemView.findViewById(R.id.tvDni);
            tvLugar = itemView.findViewById(R.id.tvLugar);
            tvTension = itemView.findViewById(R.id.tvTension);
            tvFecha = itemView.findViewById(R.id.tvFecha);
            checkBox = itemView.findViewById(R.id.checkBox);
        }
    }
}
