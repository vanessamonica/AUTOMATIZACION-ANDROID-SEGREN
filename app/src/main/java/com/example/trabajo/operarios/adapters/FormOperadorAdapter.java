package com.example.trabajo.operarios.adapters;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.text.TextUtils;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trabajo.modelos.FormularioModelo;
import com.example.trabajo.R;
import com.example.trabajo.utils.CalendarUtils;

import java.util.List;

public class FormOperadorAdapter extends RecyclerView.Adapter<FormOperadorAdapter.FormOperadorViewHolder> {
    private List<FormularioModelo> formularioModelos;

    public FormOperadorAdapter(List<FormularioModelo> formularioModelos){
        this.formularioModelos = formularioModelos;
    }

    @NonNull
    @Override
    public FormOperadorAdapter.FormOperadorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_formulario_operador, parent, false);
        return new FormOperadorAdapter.FormOperadorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FormOperadorAdapter.FormOperadorViewHolder holder, int position) {
        FormularioModelo form = formularioModelos.get(position);

        holder.tvNombre.setText(form.getNombres() + " " + form.getApellidos());
        holder.tvDni.setText("DNI: " + form.getDni());
        // Configuración de fecha
        if (form.getFechaSeleccionada() != null) {
            String fechaStr = CalendarUtils.datetimeToString(form.getFechaSeleccionada());
            holder.tvFecha.setText("Fecha: " + fechaStr);
        } else {
            holder.tvFecha.setText("Fecha: -");
        }

        holder.tvLugar.setText("Lugar: " + form.getLugar());
        holder.tvTension.setText("Tensión: " + form.getTension());

        // Configuración EPP
        holder.tvCheckboxes.setText("EPP: " + TextUtils.join(", ", form.getCheckboxes()));


        // Configuración firma (solo texto)
        holder.tvFirma.setText("Firma: " + (form.getFirma() != null && !form.getFirma().isEmpty() ? "Sí" : "No"));

        if (form.isAprobado()) {
            holder.tvEstado.setText("APROBADO");
            holder.tvEstado.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.verde_aprobado));
        } else {
            holder.tvEstado.setText("CREADO");
            holder.tvEstado.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.rojo_rechazado));
        }

        if (form.getFirma() != null && !form.getFirma().isEmpty()) {
            new FormOperadorAdapter.LoadImageTask(holder.ivFirma).execute(form.getFirma());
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

    public static class FormOperadorViewHolder extends RecyclerView.ViewHolder {
        public TextView tvNombre;
        public TextView tvDni;
        public TextView tvFecha;
        public TextView tvLugar;
        public TextView tvTension;
        public TextView tvCheckboxes;
        public TextView tvFirma;
        public TextView tvEstado;
        ImageView ivFirma;


        public FormOperadorViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreFormOperador);
            tvDni = itemView.findViewById(R.id.tvDniFormOperador);
            tvFecha = itemView.findViewById(R.id.tvFechaFormOperador);
            tvLugar = itemView.findViewById(R.id.tvLugarFormOperador);
            tvTension = itemView.findViewById(R.id.tvTensionFormOperador);
            tvCheckboxes = itemView.findViewById(R.id.tvCheckboxesFormOperador);
            tvFirma = itemView.findViewById(R.id.tvFirmaFormOperador);
            tvEstado = itemView.findViewById(R.id.tvEstadoFormOperador);
            ivFirma = itemView.findViewById(R.id.ivFirmaFormOperador);

        }
    }
}
