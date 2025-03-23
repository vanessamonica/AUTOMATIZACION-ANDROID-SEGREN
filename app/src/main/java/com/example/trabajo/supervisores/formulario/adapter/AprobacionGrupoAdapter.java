package com.example.trabajo.supervisores.formulario.adapter;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Environment;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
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
import java.util.HashMap;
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
            // Cambiar a orientación horizontal
            int anchoPagina = 842;  // A4 landscape (842 x 595)
            int altoPagina = 595;
            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(anchoPagina, altoPagina, 1).create();
            PdfDocument.Page page = document.startPage(pageInfo);
            Canvas canvas = page.getCanvas();
            Paint paint = new Paint();

            // Configuraciones iniciales
            int margin = 40;
            int y = margin;
            int currentPage = 1;
            int maxY = altoPagina - 100;  // Altura máxima antes de nueva página
            paint.setTextSize(10);
            paint.setColor(Color.BLACK);

            // Estilos
            Paint titlePaint = new Paint();
            titlePaint.setTextSize(14);
            titlePaint.setColor(Color.BLACK);
            titlePaint.setFakeBoldText(true);

            Paint headerPaint = new Paint();
            headerPaint.setTextSize(10);
            headerPaint.setColor(Color.BLACK);
            headerPaint.setFakeBoldText(true);

            // Encabezado
            canvas.drawText("LOGO DE EMPRESA", margin, y, titlePaint);
            canvas.drawText("FORMATO", anchoPagina - 200, y, paint);
            canvas.drawText("Código: FMNE-00-1", anchoPagina - 200, y + 15, paint);
            canvas.drawText("Versión: 01", anchoPagina - 200, y + 30, paint);
            canvas.drawText("Fecha: " + grupo.get("fecha_aprobacion"), anchoPagina - 200, y + 45, paint);
            canvas.drawText("Página: 1 de 1", anchoPagina - 200, y + 60, paint);
            y += 80;

            // Determinar subestaciones
            Map<String, List<Formulario>> subestaciones = new HashMap<>();
            for (Object result : results) {
                DocumentSnapshot doc = (DocumentSnapshot) result;
                Formulario form = doc.toObject(Formulario.class);
                if (form != null) {
                    String subestacion = form.getLugar() != null ? form.getLugar() : "Sin especificar";
                    if (!subestaciones.containsKey(subestacion)) {
                        subestaciones.put(subestacion, new ArrayList<>());
                    }
                    subestaciones.get(subestacion).add(form);
                }
            }

            // Encabezado principal
            canvas.drawText("CUMPLIMIENTO DE NORMATIVA SEGURIDAD ELECTRICA", margin, y, titlePaint);
            y += 30;

            // Datos del supervisor
            String nombreSupervisor = grupo.get("nombre_supervisor").toString();
            canvas.drawText("SUPERVISOR: " + nombreSupervisor, margin, y, headerPaint);
            canvas.drawText("FECHA: " + grupo.get("fecha_aprobacion"), anchoPagina - 250, y, headerPaint);
            y += 20;

            // Iterar por cada subestación
            int numSubestacion = 1;
            for (Map.Entry<String, List<Formulario>> entry : subestaciones.entrySet()) {
                String subestacion = entry.getKey();
                List<Formulario> formularios = entry.getValue();

                // Título de subestación
                String tituloSubestacion = subestaciones.size() > 1 ?
                        "SUBESTACIÓN " + numSubestacion + ": " + subestacion :
                        "SUBESTACIÓN: " + subestacion;

                canvas.drawText(tituloSubestacion, margin, y, headerPaint);
                y += 20;

                // Cabecera de la tabla
                String[] headers = {"N°", "DNI", "NOMBRE COMPLETO", "EPPs SELECCIONADOS", "FIRMA"};
                float[] columnWidths = {30, 100, 200, 300, 150};
                float x = margin;

                // Dibujar encabezados
                for (int i = 0; i < headers.length; i++) {
                    canvas.drawText(headers[i], x + 5, y, headerPaint);
                    x += columnWidths[i];
                    canvas.drawLine(x, y - 15, x, y + 20, paint);
                }
                y += 25;

                // Datos de los formularios
                int numero = 1;
                for (Formulario form : formularios) {
                    if (y > maxY) {
                        document.finishPage(page);
                        pageInfo = new PdfDocument.PageInfo.Builder(anchoPagina, altoPagina, currentPage + 1).create();
                        page = document.startPage(pageInfo);
                        canvas = page.getCanvas();
                        y = margin;
                        currentPage++;
                    }

                    x = margin;
                    canvas.drawText(String.valueOf(numero), x + 5, y, paint);
                    x += columnWidths[0];

                    canvas.drawText(form.getDni(), x + 5, y, paint);
                    x += columnWidths[1];

                    canvas.drawText(form.getApellidos() + " " + form.getNombres(), x + 5, y, paint);
                    x += columnWidths[2];

                    // En la sección de EPPs - Modificado para formato vertical
                    List<String> eppsSeleccionados = form.getCheckboxes();
                    StringBuilder eppsBuilder = new StringBuilder();
                    for (String epp : eppsSeleccionados) {
                        eppsBuilder.append("- ").append(epp).append("\n");
                    }
                    String epps = eppsBuilder.toString().trim();

// Calcular altura necesaria
                    int lineHeight = 15;
                    int lineCount = epps.split("\n").length;
                    float textHeight = lineCount * lineHeight;

// Verificar espacio en página
                    if (y + textHeight > maxY) {
                        document.finishPage(page);
                        pageInfo = new PdfDocument.PageInfo.Builder(anchoPagina, altoPagina, currentPage + 1).create();
                        page = document.startPage(pageInfo);
                        canvas = page.getCanvas();
                        y = margin;
                        currentPage++;
                    }

// Dibujar texto con saltos de línea
                    StaticLayout staticLayout = new StaticLayout(
                            epps,
                            new TextPaint(paint),
                            (int) columnWidths[3] - 10, // Ancho disponible
                            Layout.Alignment.ALIGN_NORMAL,
                            1.0f,
                            0.0f,
                            false
                    );

                    canvas.save();
                    canvas.translate(x + 5, y - 10); // Ajustar posición
                    staticLayout.draw(canvas);
                    canvas.restore();

                    x += columnWidths[3];
                    y += textHeight - 4; // Ajustar posición Y

                    canvas.drawText("SÍ", x + 11, y - lineHeight, paint);

                    y += 10;
                    numero++;

                    // Línea separadora
                    canvas.drawLine(margin, y, anchoPagina - margin, y, paint);
                    y += 2;
                }

                y += 20;
                numSubestacion++;
            }

            String firmaBase64 = (String) grupo.get("firma");
            if (firmaBase64 != null && !firmaBase64.isEmpty()) {
                try {
                    byte[] firmaBytes = Base64.decode(firmaBase64, Base64.DEFAULT);
                    Bitmap firmaBitmap = BitmapFactory.decodeByteArray(firmaBytes, 0, firmaBytes.length);

                    // Redimensionar si es necesario (ej: 200x100)
                    Bitmap firmaEscalada = Bitmap.createScaledBitmap(firmaBitmap, 200, 100, false);

                    // Dibujar en posición adecuada
                    canvas.drawBitmap(firmaEscalada, margin, y + 30, null);
                    canvas.drawText(nombreSupervisor, margin + 210, y + 50, paint);

                    y += 150; // Ajustar espacio después de la firma
                } catch (Exception e) {
                    Log.e("PDF", "Error cargando firma", e);
                    // Fallback a texto si hay error
                    canvas.drawText("FIRMA SUPERVISOR: ___________________________", margin, y + 30, headerPaint);
                    canvas.drawText(nombreSupervisor, margin + 150, y + 50, paint);
                    y += 80;
                }
            } else {
                canvas.drawText("FIRMA SUPERVISOR: ___________________________", margin, y + 30, headerPaint);
                canvas.drawText(nombreSupervisor, margin + 150, y + 50, paint);
                y += 80;
            }

            document.finishPage(page);

            // Guardar el PDF (mantener mismo código)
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