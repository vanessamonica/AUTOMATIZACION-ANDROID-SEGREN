package com.example.trabajo;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FormularioAdapter extends RecyclerView.Adapter<FormularioAdapter.FormularioViewHolder> {
    private List<Formulario> formularios;
    private boolean showCheckbox;
    private OnFormularioSelectListener selectListener;

    public interface OnFormularioSelectListener {
        void onFormularioSelected(String formId, boolean selected);
        boolean isFormularioSelected(String formId);
    }

    public FormularioAdapter(List<Formulario> formularios, boolean showCheckbox, OnFormularioSelectListener selectListener) {
        this.formularios = formularios;
        this.showCheckbox = showCheckbox;
        this.selectListener = selectListener;
    }

    @NonNull
    @Override
    public FormularioViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_formulario, parent, false);
        return new FormularioViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FormularioViewHolder holder, int position) {
        Formulario form = formularios.get(position);

        // Se muestran todos los datos si se usa en modo de selección;
        // en modo de aprobación, se puede sobrescribir onBindViewHolder en el fragmento para mostrar solo el nombre y el estado.
        holder.tvNombre.setText(form.getNombres() + " " + form.getApellidos());
        holder.tvDni.setText("DNI: " + form.getDni());
        if (form.getFecha() != null) {
            String fechaStr = DateFormat.format("EEEE, d 'de' MMMM 'de' yyyy", form.getFecha()).toString();
            holder.tvFecha.setText("Fecha: " + fechaStr);
        } else {
            holder.tvFecha.setText("Fecha: -");
        }
        holder.tvLugar.setText("Lugar: " + form.getLugar());
        holder.tvTension.setText("Tensión: " + form.getTension());
        if (form.getCheckboxes() != null && !form.getCheckboxes().isEmpty()) {
            holder.tvCheckboxes.setText("EPP: " + TextUtils.join(", ", form.getCheckboxes()));
        } else {
            holder.tvCheckboxes.setText("EPP: No seleccionado");
        }
        if (form.getFirma() != null && !form.getFirma().isEmpty()) {
            holder.tvFirma.setText("Firma: Sí");
        } else {
            holder.tvFirma.setText("Firma: No");
        }

        // Si no se usa checkbox, se muestra el estado.
        if (!showCheckbox) {
            // Si el formulario ya está aprobado, mostrar "APROBADO" en verde; de lo contrario, "NO APROBADO" en rojo.
            if (form.isAprobado()) {
                holder.tvEstado.setVisibility(View.VISIBLE);
                holder.tvEstado.setText("APROBADO");
                holder.tvEstado.setTextColor(android.graphics.Color.GREEN);
            } else {
                holder.tvEstado.setVisibility(View.VISIBLE);
                holder.tvEstado.setText("NO APROBADO");
                holder.tvEstado.setTextColor(android.graphics.Color.RED);
            }
        } else {
            holder.tvEstado.setVisibility(View.GONE);
        }

        // Configurar CheckBox si se usa selección.
        if (showCheckbox && selectListener != null) {
            holder.checkBox.setVisibility(View.VISIBLE);
            holder.checkBox.setOnCheckedChangeListener(null);
            holder.checkBox.setChecked(selectListener.isFormularioSelected(form.getId()));
            holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                selectListener.onFormularioSelected(form.getId(), isChecked);
            });
        } else {
            holder.checkBox.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return formularios.size();
    }

    public static class FormularioViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvDni, tvFecha, tvLugar, tvTension, tvCheckboxes, tvFirma, tvEstado;
        ImageView ivFirma;
        CheckBox checkBox;



        public FormularioViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvDni = itemView.findViewById(R.id.tvDni);
            tvFecha = itemView.findViewById(R.id.tvFecha);
            tvLugar = itemView.findViewById(R.id.tvLugar);
            tvTension = itemView.findViewById(R.id.tvTension);
            tvCheckboxes = itemView.findViewById(R.id.tvCheckboxes);
            tvFirma = itemView.findViewById(R.id.tvFirma);
            tvEstado = itemView.findViewById(R.id.tvEstado);
            ivFirma = itemView.findViewById(R.id.ivFirma);
            checkBox = itemView.findViewById(R.id.checkBox);
        }
    }
}
