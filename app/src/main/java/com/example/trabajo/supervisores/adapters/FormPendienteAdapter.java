package com.example.trabajo.supervisores.adapters;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.text.TextUtils;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trabajo.FormularioModelo;
import com.example.trabajo.R;
import com.example.trabajo.utils.CalendarUtils;

import java.util.ArrayList;
import java.util.List;

public class FormPendienteAdapter extends RecyclerView.Adapter<FormPendienteAdapter.FormPendienteViewHolder> {
    private List<String> selectedIds;
    private List<FormularioModelo> formularioModelos;
    //    private boolean showCheckbox;
    private FormularioAdapter.OnFormularioSelectListener selectListener;
//    private boolean esModoAprobados;

//    public void setEsModoAprobados(boolean esAprobados) {
//        this.esModoAprobados = esAprobados;
//        notifyDataSetChanged(); // Forzar actualización de vistas
//    }

//    public void setMostrarCheckboxes(boolean mostrar) {
//        this.showCheckbox = mostrar;
//        notifyDataSetChanged();
//    }

    public interface OnFormularioSelectListener {
        void onFormularioSelected(String formId, boolean selected);

        boolean isFormularioSelected(String formId);
    }

    public FormPendienteAdapter(List<FormularioModelo> formularioModelos,
//                             boolean showCheckbox,
                                FormularioAdapter.OnFormularioSelectListener selectListener
//                             boolean esModoAprobados
    ) {
        this.formularioModelos = formularioModelos;
//        this.showCheckbox = showCheckbox;
        this.selectListener = selectListener;
//        this.esModoAprobados = esModoAprobados;
        this.selectedIds = new ArrayList<>();

    }

    public void restaurarSelecciones(List<String> selecciones) {
        this.selectedIds.clear();
        if (selecciones != null) {
            this.selectedIds.addAll(selecciones);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FormPendienteAdapter.FormPendienteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_formulario_pendiente, parent, false);
        return new FormPendienteAdapter.FormPendienteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FormPendienteAdapter.FormPendienteViewHolder holder, int position) {
        FormularioModelo form = formularioModelos.get(position);

        holder.ivFirma.setVisibility(View.GONE); // Siempre ocultar imagen de firma
        holder.tvNombre.setText(form.getNombres() + " " + form.getApellidos());
        holder.tvDni.setText("DNI: " + form.getDni());
        holder.checkBox.setChecked(selectedIds.contains(form.getId()));
        // Configuración de fecha
        if (form.getFechaSeleccionada() != null) {
            String fechaStr = CalendarUtils.getShortDate(form.getFechaSeleccionada());
            holder.tvFecha.setText("Fecha: " + fechaStr);
        } else {
            holder.tvFecha.setText("Fecha: -");
        }

        holder.tvLugar.setText("Lugar: " + form.getLugar());
        holder.tvTension.setText("Tensión: " + form.getTension());

        // Configuración EPP
        if (form.getCheckboxes() != null && !form.getCheckboxes().isEmpty()) {
            holder.tvCheckboxes.setText("EPP: " + TextUtils.join(", ", form.getCheckboxes()));
        } else {
            holder.tvCheckboxes.setText("EPP: No seleccionado");
        }

        // Configuración firma (solo texto)
        holder.tvFirma.setText("Firma: " + (form.getFirma() != null && !form.getFirma().isEmpty() ? "Sí" : "No"));

//        if (esModoAprobados) {
//            // MODO APROBADOS
//            holder.checkBox.setVisibility(View.GONE);
//            holder.tvEstado.setVisibility(View.VISIBLE);
//            if (form.isAprobado()) {
//                holder.tvEstado.setText("APROBADO");
//                holder.tvEstado.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.verde_aprobado));
//            } else {
//                holder.tvEstado.setText("CREADO");
//                holder.tvEstado.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.rojo_rechazado));
//            }
//            // Mostrar todos los datos excepto checkbox e imagen
//            holder.tvDni.setVisibility(View.VISIBLE);
//            holder.tvFecha.setVisibility(View.VISIBLE);
//            holder.tvLugar.setVisibility(View.VISIBLE);
//            holder.tvTension.setVisibility(View.VISIBLE);
//            holder.tvCheckboxes.setVisibility(View.VISIBLE);
//            holder.tvFirma.setVisibility(View.VISIBLE);
//
//        } else {
//            // MODO PENDIENTES
//            holder.checkBox.setVisibility(showCheckbox ? View.VISIBLE : View.GONE);
//            holder.tvEstado.setVisibility(View.GONE);
//
//            // Mostrar todos los datos
//            holder.tvDni.setVisibility(View.VISIBLE);
//            holder.tvFecha.setVisibility(View.VISIBLE);
//            holder.tvLugar.setVisibility(View.VISIBLE);
//            holder.tvTension.setVisibility(View.VISIBLE);
//            holder.tvCheckboxes.setVisibility(View.VISIBLE);
//            holder.tvFirma.setVisibility(View.VISIBLE);
//        }

        // Mostrar todos los datos
        holder.tvDni.setVisibility(View.VISIBLE);
        holder.tvFecha.setVisibility(View.VISIBLE);
        holder.tvLugar.setVisibility(View.VISIBLE);
        holder.tvTension.setVisibility(View.VISIBLE);
        holder.tvCheckboxes.setVisibility(View.VISIBLE);
        holder.tvFirma.setVisibility(View.VISIBLE);
        // Manejo de checkboxes solo para pendientes
        holder.checkBox.setChecked(selectListener.isFormularioSelected(form.getId()));
        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            selectListener.onFormularioSelected(form.getId(), isChecked);
        });
//        if (!esModoAprobados && selectListener != null) {
//            holder.checkBox.setChecked(selectListener.isFormularioSelected(form.getId()));
//            holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
//                selectListener.onFormularioSelected(form.getId(), isChecked);
//            });
//        } else {
//            holder.checkBox.setOnCheckedChangeListener(null);
//        }

        // Ocultar EPP y firma en aprobados si es necesario
//        if (esModoAprobados) {
//            holder.tvCheckboxes.setVisibility(View.GONE);
//            holder.tvFirma.setVisibility(View.GONE);
//            holder.ivFirma.setVisibility(View.GONE);
//        }
//        // Si no se usa checkbox, se muestra el estado.
//        if (!showCheckbox) {
//            // Si el formulario ya está aprobado, mostrar "APROBADO" en verde; de lo contrario, "NO APROBADO" en rojo.
//            if (form.isAprobado()) {
//                holder.tvEstado.setVisibility(View.VISIBLE);
//                holder.tvEstado.setText("APROBADO");
//                holder.tvEstado.setTextColor(android.graphics.Color.GREEN);
//            } else {
//                holder.tvEstado.setVisibility(View.VISIBLE);
//                holder.tvEstado.setText("NO APROBADO");
//                holder.tvEstado.setTextColor(android.graphics.Color.RED);
//            }
//        } else {
//            holder.tvEstado.setVisibility(View.GONE);
//        }

        // Configurar CheckBox si se usa selección.
        holder.checkBox.setVisibility(View.VISIBLE);
        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(selectListener.isFormularioSelected(form.getId()));
        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (form.getId() != null) { // Validación adicional
                selectListener.onFormularioSelected(form.getId(), isChecked);
            }
        });
//        if (showCheckbox && selectListener != null) {
//            holder.checkBox.setVisibility(View.VISIBLE);
//            holder.checkBox.setOnCheckedChangeListener(null);
//            holder.checkBox.setChecked(selectListener.isFormularioSelected(form.getId()));
//            holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
//                if (form.getId() != null) { // Validación adicional
//                    selectListener.onFormularioSelected(form.getId(), isChecked);
//                }
//            });
//        } else {
//            holder.checkBox.setVisibility(View.GONE);
//        }

        if (form.getFirma() != null && !form.getFirma().isEmpty()) {
            new FormPendienteAdapter.LoadImageTask(holder.ivFirma).execute(form.getFirma());
        }
    }


    // Clase interna para carga de imágenes en segundo plano
    private static class LoadImageTask extends AsyncTask<String, Void, Bitmap> {
        private final ImageView imageView;

        LoadImageTask(ImageView imageView) {
            this.imageView = imageView;
        }

        @Override
        protected Bitmap doInBackground(String... strings) {
            byte[] decodedBytes = Base64.decode(strings[0], Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
        }

        @Override
        protected void onPostExecute(Bitmap bitmap) {
            imageView.setImageBitmap(bitmap);
        }
    }


    @Override
    public int getItemCount() {
        return formularioModelos.size();
    }

    public static class FormPendienteViewHolder extends RecyclerView.ViewHolder {
        public TextView tvNombre;
        public TextView tvDni;
        public TextView tvFecha;
        public TextView tvLugar;
        public TextView tvTension;
        public TextView tvCheckboxes;
        public TextView tvFirma;
        //        public TextView tvEstado;
        ImageView ivFirma;
        public CheckBox checkBox;

        public FormPendienteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreFormPendiente);
            tvDni = itemView.findViewById(R.id.tvDniFormPendiente);
            tvFecha = itemView.findViewById(R.id.tvFechaFormPendiente);
            tvLugar = itemView.findViewById(R.id.tvLugarFormPendiente);
            tvTension = itemView.findViewById(R.id.tvTensionFormPendiente);
            tvCheckboxes = itemView.findViewById(R.id.tvCheckboxesFormPendiente);
            tvFirma = itemView.findViewById(R.id.tvFirmaFormPendiente);
            ivFirma = itemView.findViewById(R.id.ivFirmaFormPendiente);
            checkBox = itemView.findViewById(R.id.checkBoxFormPendiente);
        }
    }
}
