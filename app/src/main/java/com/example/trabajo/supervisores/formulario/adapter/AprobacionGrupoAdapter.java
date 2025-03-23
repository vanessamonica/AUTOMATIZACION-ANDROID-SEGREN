package com.example.trabajo.supervisores.formulario.adapter;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Environment;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import com.example.trabajo.Formulario;
import com.example.trabajo.R;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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

        holder.tvSupervisor.setText(grupo.get("nombre_supervisor").toString());
        holder.tvFecha.setText(grupo.get("fecha_aprobacion").toString());
        holder.tvEstado.setText(grupo.get("estado").toString());

        Object formulariosObj = grupo.get("formularios");
        final List<String> finalFormularios; // Variable final

        if (formulariosObj instanceof List) {
            finalFormularios = (List<String>) formulariosObj;
        } else if (formulariosObj instanceof String) {
            String formulariosStr = (String) formulariosObj;
            finalFormularios = Arrays.asList(formulariosStr.split(","));
        } else {
            finalFormularios = new ArrayList<>(); // Caso por defecto
        }

        holder.tvCantidad.setText("Formularios aprobados: " + finalFormularios.size());

        holder.btnDetalle.setOnClickListener(v -> {
            if (holder.recyclerDetalle.getVisibility() == View.VISIBLE) {
                holder.recyclerDetalle.setVisibility(View.GONE);
                holder.btnVolver.setVisibility(View.GONE);
                holder.btnDetalle.setVisibility(View.VISIBLE);
            } else {
                cargarDetallesFormularios(finalFormularios, holder); // Usar finalFormularios
                holder.recyclerDetalle.setVisibility(View.VISIBLE);
                holder.btnVolver.setVisibility(View.VISIBLE);
                holder.btnDetalle.setVisibility(View.GONE);
            }
        });

        holder.btnVolver.setOnClickListener(v -> {
            holder.recyclerDetalle.setVisibility(View.GONE);
            holder.btnVolver.setVisibility(View.GONE);
            holder.btnDetalle.setVisibility(View.VISIBLE);
        });
        holder.btnReporte.setOnClickListener(v -> generarReportePDF(grupo));
    }

    private void cargarDetallesFormularios(List<String> formulariosPaths, ViewHolder holder) {
        List<Task<DocumentSnapshot>> tasks = new ArrayList<>();
        List<Formulario> formularios = new ArrayList<>();

        for (String path : formulariosPaths) {
            tasks.add(db.document(path).get());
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
            // Mostrar en RecyclerView anidado
            FormularioAprobadoAdapter detalleAdapter = new FormularioAprobadoAdapter(formularios);
            holder.recyclerDetalle.setAdapter(detalleAdapter);
            holder.recyclerDetalle.setVisibility(View.VISIBLE);
        });
    }

    private void generarReportePDF(Map<String, Object> grupo) {
        List<Task<DocumentSnapshot>> tasks = new ArrayList<>();
        List<String> formulariosPaths = (List<String>) grupo.get("formularios");

        for (String path : formulariosPaths) {
            tasks.add(db.document(path).get());
        }

        Tasks.whenAllSuccess(tasks).addOnSuccessListener(results -> {
            PdfDocument document = new PdfDocument();
            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
            PdfDocument.Page page = document.startPage(pageInfo);
            Canvas canvas = page.getCanvas();
            Paint paint = new Paint();
            paint.setColor(Color.BLACK);
            paint.setTextSize(12);

            int y = 50;

            // Encabezado
            canvas.drawText("Reporte de Aprobación", 50, y, paint);
            y += 20;
            canvas.drawText("Supervisor: " + grupo.get("nombre_supervisor"), 50, y, paint);
            y += 20;
            canvas.drawText("Fecha: " + grupo.get("fecha_aprobacion"), 50, y, paint);
            y += 30;

            // Detalles de los formularios
            for (Object result : results) {
                DocumentSnapshot doc = (DocumentSnapshot) result;
                Formulario form = doc.toObject(Formulario.class);
                if (form != null) {
                    String texto = String.format(
                            "Nombre: %s %s\nDNI: %s\nLugar: %s\nTensión: %s\nEPP: %s",
                            form.getNombres(),
                            form.getApellidos(),
                            form.getDni(),
                            form.getLugar(),
                            form.getTension(),
                            TextUtils.join(", ", form.getCheckboxes())
                    );
                    canvas.drawText(texto, 50, y, paint);
                    y += 100; // Espacio entre formularios
                }
            }

            document.finishPage(page);

            // **Cambiar la ubicación de guardado**
            File appDir = new File(context.getExternalFilesDir(null), "Reportes");
            if (!appDir.exists() && !appDir.mkdirs()) {
                Toast.makeText(context, "Error creando directorio", Toast.LENGTH_SHORT).show();
                return;
            }

            String fileName = "Reporte_" + System.currentTimeMillis() + ".pdf";
            File file = new File(appDir, fileName);

            try {
                FileOutputStream fos = new FileOutputStream(file);
                document.writeTo(fos);
                document.close();
                fos.close();

                // **Verificar creación real del archivo**
                if (file.exists()) {
                    Toast.makeText(context, "PDF guardado en: " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();

                    Uri contentUri = FileProvider.getUriForFile(
                            context,
                            context.getPackageName() + ".fileprovider",
                            file
                    );

                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setDataAndType(contentUri, "application/pdf");
                    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

// Forzar selector de apps
                    Intent chooser = Intent.createChooser(intent, "Abrir con...");
                    context.startActivity(chooser);

// Verifica si hay una app para abrir PDFs
                    try {
                        if (intent.resolveActivity(context.getPackageManager()) != null) {
                            context.startActivity(intent);
                        } else {
                            Toast.makeText(context, "Instala un lector de PDF", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(context, "Error al abrir: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(context, "Error: Archivo no creado", Toast.LENGTH_SHORT).show();
                }
            } catch (IOException e) {
                Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(context, "Error cargando datos: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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
        TextView tvSupervisor, tvFecha, tvEstado, tvCantidad;
        Button btnDetalle, btnReporte;
        RecyclerView recyclerDetalle;
        Button btnVolver;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            btnVolver = itemView.findViewById(R.id.btnVolver);
            tvSupervisor = itemView.findViewById(R.id.tvSupervisor);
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