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

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FormularioAdapter extends RecyclerView.Adapter<FormularioAdapter.FormularioViewHolder> {
    private List<Formulario> formularios;
    private boolean showCheckbox;
    private OnFormularioSelectListener selectListener;

    // Interfaz para manejar la selección
    public interface OnFormularioSelectListener {
        void onFormularioSelected(String formId, boolean selected);
        boolean isFormularioSelected(String formId);
    }

    // Constructor
    public FormularioAdapter(List<Formulario> formularios, boolean showCheckbox, OnFormularioSelectListener selectListener) {
        this.formularios = formularios;
        this.showCheckbox = showCheckbox;
        this.selectListener = selectListener;
    }

    @Override
    public FormularioViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_formulario, parent, false);
        return new FormularioViewHolder(view);
    }

    @Override
    public void onBindViewHolder(FormularioViewHolder holder, int position) {
        Formulario form = formularios.get(position);

        // Mostrar nombre completo (nombres + apellidos)
        String nombreCompleto = form.getNombres() + " " + form.getApellidos();
        holder.tvNombre.setText(nombreCompleto);

        // Mostrar DNI
        holder.tvDni.setText("DNI: " + form.getDni());

        // Mostrar fecha formateada
        String fechaStr = DateFormat.format("EEEE, d 'de' MMMM 'de' yyyy", form.getFecha()).toString();
        holder.tvFecha.setText("Fecha: " + fechaStr);

        // Mostrar lugar y tensión
        holder.tvLugar.setText("Lugar: " + form.getLugar());
        holder.tvTension.setText("Tensión: " + form.getTension());

        // Mostrar la lista de EPP o mensaje si está vacío
        if (form.getCheckboxes() != null && !form.getCheckboxes().isEmpty()) {
            String checkStr = TextUtils.join(", ", form.getCheckboxes());
            holder.tvCheckboxes.setText("EPP: " + checkStr);
        } else {
            holder.tvCheckboxes.setText("EPP: No seleccionado");
        }

        // Mostrar firma decodificada, si existe
        if (form.getFirma() != null && !form.getFirma().isEmpty()) {
            byte[] decodedBytes = Base64.decode(form.getFirma(), Base64.DEFAULT);
            Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
            holder.ivFirma.setImageBitmap(bitmap);
            holder.ivFirma.setVisibility(View.VISIBLE);
        } else {
            holder.ivFirma.setVisibility(View.GONE);
        }

        // Configurar CheckBox si se usa selección
        if (showCheckbox && selectListener != null) {
            holder.checkBox.setVisibility(View.VISIBLE);
            // Evitar que el listener se dispare al reutilizar la vista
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
        TextView tvNombre, tvDni, tvFecha, tvLugar, tvTension, tvCheckboxes;
        ImageView ivFirma;
        CheckBox checkBox;
        TextView tvEstado;
        public FormularioViewHolder(View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvDni = itemView.findViewById(R.id.tvDni);
            tvFecha = itemView.findViewById(R.id.tvFecha);
            tvLugar = itemView.findViewById(R.id.tvLugar);
            tvTension = itemView.findViewById(R.id.tvTension);
            tvCheckboxes = itemView.findViewById(R.id.tvCheckboxes);
            ivFirma = itemView.findViewById(R.id.ivFirma);
            checkBox = itemView.findViewById(R.id.checkBox);
            tvEstado = itemView.findViewById(R.id.tvEstado);
        }
    }
}
