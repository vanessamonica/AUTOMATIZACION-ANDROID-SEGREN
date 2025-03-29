package com.example.trabajo.supervisores.formulario.adapter;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import android.widget.ToggleButton;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trabajo.Formulario;
import com.example.trabajo.R;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AprobacionGrupoAdapter extends RecyclerView.Adapter<AprobacionGrupoAdapter.ViewHolder> {
    private List<Map<String, Object>> gruposAprobados;
    private FirebaseFirestore db;
    private Context context;

    public AprobacionGrupoAdapter(List<Map<String, Object>> gruposAprobados, Context context) {
        this.gruposAprobados = gruposAprobados;
        this.db = FirebaseFirestore.getInstance();
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_aprobacion, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Map<String, Object> grupo = gruposAprobados.get(position);
        int numeroSecuencia = (int) grupo.get("numero_secuencia");
        String numeroFormateado = String.format(Locale.getDefault(), "%03d", numeroSecuencia);
        holder.tvNombre.setText("Aprobación: " + numeroFormateado);
        holder.tvFecha.setText("Fecha y hora: " + grupo.get("fecha_aprobacion").toString());
        holder.tvEstado.setText(grupo.get("estado").toString());

        Object formulariosObj = grupo.get("formularios");
        final List<String> finalFormularios;

        if (formulariosObj instanceof List) {
            finalFormularios = (List<String>) formulariosObj;
        } else if (formulariosObj instanceof String) {
            String formulariosStr = (String) formulariosObj;
            finalFormularios = Arrays.asList(formulariosStr.split(","));
        } else {
            finalFormularios = new ArrayList<>();
        }

        holder.tvCantidad.setText("Nº Formularios: " + finalFormularios.size());

        holder.btnDetalle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                cargarDetallesFormularios(finalFormularios, holder);
                holder.recyclerDetalle.setVisibility(View.VISIBLE);
            } else {
                holder.recyclerDetalle.setVisibility(View.GONE);
            }
        });

        // Se separa la generación del PDF en otra clase
        holder.btnReporte.setOnClickListener(v -> generarReportePDF(grupo));
    }

    private void cargarDetallesFormularios(List<String> formulariosPaths, ViewHolder holder) {
        List<Task<DocumentSnapshot>> tasks = new ArrayList<>();
        List<Formulario> formularios = new ArrayList<>();

        for (String idFormulario : formulariosPaths) {
            DocumentReference docRef = db.collection("formularios").document(idFormulario);
            tasks.add(docRef.get());
        }

        Tasks.whenAllSuccess(tasks).addOnSuccessListener(results -> {
            for (Object result : results) {
                DocumentSnapshot doc = (DocumentSnapshot) result;
                Formulario form = doc.toObject(Formulario.class);
                if (form != null) {
                    form.setId(doc.getId());
                    formularios.add(form);
                }
            }
            FormularioAprobadoAdapter detalleAdapter = new FormularioAprobadoAdapter(formularios);
            holder.recyclerDetalle.setAdapter(detalleAdapter);
            holder.recyclerDetalle.setVisibility(View.VISIBLE);
        });
    }

    private void generarReportePDF(Map<String, Object> grupo) {
        List<String> formulariosIds = (List<String>) grupo.get("formularios");
        List<Task<DocumentSnapshot>> tasks = new ArrayList<>();

        for (String id : formulariosIds) {
            DocumentReference docRef = db.collection("formularios").document(id);
            tasks.add(docRef.get());
        }

        Tasks.whenAllSuccess(tasks).addOnSuccessListener(results -> {
            // Llamada a la nueva clase para la generación del PDF
            new PdfReportHelper(context).generateReport(grupo, results);
        });
    }

    public void actualizarDatos(List<Map<String, Object>> nuevosDatos) {
        gruposAprobados.clear();
        gruposAprobados.addAll(nuevosDatos);
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return gruposAprobados.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre;
        TextView tvFecha, tvEstado, tvCantidad;
        ImageButton btnReporte;
        ToggleButton btnDetalle;
        RecyclerView recyclerDetalle;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvFecha = itemView.findViewById(R.id.tvFecha);
            tvEstado = itemView.findViewById(R.id.tvEstado);
            tvCantidad = itemView.findViewById(R.id.tvCantidad);
            btnDetalle = itemView.findViewById(R.id.btnDetalle);
            btnReporte = itemView.findViewById(R.id.btnReporte);
            recyclerDetalle = itemView.findViewById(R.id.recyclerDetalle);
            recyclerDetalle.setLayoutManager(new LinearLayoutManager(itemView.getContext()));
        }
    }
}
