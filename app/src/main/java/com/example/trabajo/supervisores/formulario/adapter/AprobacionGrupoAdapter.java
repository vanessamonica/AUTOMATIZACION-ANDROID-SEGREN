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
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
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
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;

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

import org.w3c.dom.Text;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.BreakIterator;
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
        final List<String> finalFormularios; // Variable final

        if (formulariosObj instanceof List) {
            finalFormularios = (List<String>) formulariosObj;
        } else if (formulariosObj instanceof String) {
            String formulariosStr = (String) formulariosObj;
            finalFormularios = Arrays.asList(formulariosStr.split(","));
        } else {
            finalFormularios = new ArrayList<>(); // Caso por defecto
        }

        holder.tvCantidad.setText("Nº Formularios: " + finalFormularios.size());

        /*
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
        */

        holder.btnDetalle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                cargarDetallesFormularios(finalFormularios, holder); // Usar finalFormularios
                holder.recyclerDetalle.setVisibility(View.VISIBLE);
            } else {
                holder.recyclerDetalle.setVisibility(View.GONE);
            }
        });

        holder.btnReporte.setOnClickListener(v -> generarReportePDF(grupo));
    }


    private void cargarDetallesFormularios(List<String> formulariosPaths, ViewHolder holder) {
        List<Task<DocumentSnapshot>> tasks = new ArrayList<>();
        List<Formulario> formularios = new ArrayList<>();

        for (String idFormulario : formulariosPaths) {
            // Agregar la colección "formularios" al ID del documento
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
            try {
                PdfDocument document = new PdfDocument();
                int anchoPagina = 842;  // A4 landscape
                int altoPagina = 595;
                int margin = 40;
                int y = margin;
                int pageNumber = 1;

                // Configuración de estilos
                Paint titlePaint = new Paint();
                titlePaint.setTextSize(16);
                titlePaint.setColor(context.getResources().getColor(R.color.color_primary));
                titlePaint.setFakeBoldText(true);

                Paint textPaint = new Paint();
                textPaint.setTextSize(10);
                textPaint.setColor(Color.BLACK);

                Paint linePaint = new Paint();
                linePaint.setColor(Color.BLACK);
                linePaint.setStrokeWidth(1f);

                // Agrupar formularios por subestación
                Map<String, List<Formulario>> subestaciones = new HashMap<>();
                for (Object result : results) {
                    if (result instanceof DocumentSnapshot) {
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
                }

                // Procesar cada subestación
                for (Map.Entry<String, List<Formulario>> entry : subestaciones.entrySet()) {
                    String subestacion = entry.getKey();
                    List<Formulario> formularios = entry.getValue();

                    // Crear nueva página para cada subestación si es necesario
                    PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(anchoPagina, altoPagina, pageNumber).create();
                    PdfDocument.Page page = document.startPage(pageInfo);
                    Canvas canvas = page.getCanvas();
                    y = margin; // Resetear posición Y para nueva página

                    // Dibujar logo
                    Bitmap logo = BitmapFactory.decodeResource(context.getResources(), R.drawable.logo_empresa);
                    if (logo != null) {
                        Bitmap scaledLogo = Bitmap.createScaledBitmap(logo, 40, 40, true);
                        canvas.drawBitmap(scaledLogo, margin, y, null);
                    }

                    // Información de la empresa
                    canvas.drawText("Código: FMNE-00-1", anchoPagina - 200, y + 35, textPaint);
                    canvas.drawText("Versión: 01", anchoPagina - 200, y + 50, textPaint);
                    canvas.drawText("Fecha: " + new SimpleDateFormat("dd/MM/yyyy").format(new Date()), anchoPagina - 200, y + 65, textPaint);
                    canvas.drawText("Página: " + pageNumber + " de " + subestaciones.size(), anchoPagina - 200, y + 80, textPaint);
                    y += 100;

                    // Sección de datos con subestación
                    drawDataSection(canvas, margin, y, grupo, subestacion, textPaint);
                    y += 80;

                    // Tabla principal con líneas de separación
                    y = drawMainTable(document, page, canvas, margin, y, formularios, textPaint, linePaint);

                    document.finishPage(page);
                    pageNumber++;
                }

                // Guardar archivo
                savePDF(document, grupo);

            } catch (Exception e) {
                if (context != null) {
                    Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
                Log.e("PDF", "Error", e);
            }
        });
    }

    private void drawDataSection(Canvas canvas, int margin, int y, Map<String, Object> grupo, String subestacion, Paint textPaint) {

        float columnWidth = (842 - 2 * margin) / 2;
        int lineHeight = 25; // Altura fija para cada línea

        // Configurar estilo para etiquetas
        Paint labelPaint = new Paint(textPaint);
        labelPaint.setFakeBoldText(true);
        labelPaint.setColor(Color.parseColor("#333333")); // Color más oscuro para etiquetas

        // Dibujar información del supervisor (formato de dos columnas)
        canvas.drawText("NOMBRE SUPERVISOR:", margin, y, labelPaint);
        canvas.drawText(grupo.get("nombre_supervisor").toString(), margin + 150, y, textPaint);
        canvas.drawText("Prioridad:", margin + columnWidth, y, labelPaint);
        canvas.drawText("PROGRAMADO", margin + columnWidth + 80, y, textPaint);
        y += lineHeight;

        // Dibujar subestación (ocupando todo el ancho)
        canvas.drawText("SUBESTACIÓN:", margin, y, labelPaint);
        canvas.drawText(subestacion, margin + 100, y, textPaint);
        y += lineHeight;

        // Segunda línea de dos columnas
        canvas.drawText("FECHA:", margin, y, labelPaint);
        canvas.drawText(grupo.get("fecha_aprobacion").toString(), margin + 60, y, textPaint);
        y += lineHeight;
        y += lineHeight + 10; // Espacio adicional antes de la tabla
    }

    private int drawMainTable(PdfDocument document, PdfDocument.Page page, Canvas canvas, int margin, int y,
                              List<Formulario> formularios, Paint textPaint, Paint linePaint) {
        // Configurar estilos
        Paint headerPaint = new Paint();
        headerPaint.setColor(Color.parseColor("#3F51B5"));
        headerPaint.setTextSize(12);
        headerPaint.setFakeBoldText(true);
        headerPaint.setColor(Color.WHITE);
        headerPaint.setTextAlign(Paint.Align.CENTER); // Encabezados centrados

        Paint headerBgPaint = new Paint();
        headerBgPaint.setColor(Color.parseColor("#3F51B5"));

        // Encabezados de la tabla (centrados)
        String[] headers = {"N°", "HORA-FECHA", "DNI", "NOMBRE", "EPPs SELECCIONADOS", "FIRMA"};
        float[] widths = {40, 120, 90, 150, 250, 100};
        float totalWidth = getTotalWidth(widths);
        int rowPadding = 20; // Más espacio entre filas

        // Dibujar encabezado de tabla
        canvas.drawRect(margin, y - 10, margin + totalWidth, y + 25, headerBgPaint);

        // Dibujar encabezados centrados
        float x = margin;
        for (int i = 0; i < headers.length; i++) {
            float centerX = x + (widths[i] / 2);
            canvas.drawText(headers[i], centerX, y, headerPaint);
            x += widths[i];
        }
        y += 30;

        // Línea bajo el encabezado
        canvas.drawLine(margin, y - 5, margin + totalWidth, y - 5, linePaint);
        y += 10;

        // Configurar alineación izquierda para datos
        textPaint.setTextAlign(Paint.Align.LEFT);
        int textPadding = 10; // Padding izquierdo para datos

        // Datos de la tabla (alineados a la izquierda)
        int contador = 1;
        for (Formulario form : formularios) {
            if (y > 500) { // Cambio de página si es necesario
                document.finishPage(page);
                PdfDocument.PageInfo newPageInfo = new PdfDocument.PageInfo.Builder(842, 595, document.getPages().size() + 1).create();
                page = document.startPage(newPageInfo);
                canvas = page.getCanvas();
                y = margin;

                // Redibujar encabezado (centrado)
                canvas.drawRect(margin, y - 10, margin + totalWidth, y + 25, headerBgPaint);
                x = margin;
                for (int i = 0; i < headers.length; i++) {
                    float centerX = x + (widths[i] / 2);
                    canvas.drawText(headers[i], centerX, y, headerPaint);
                    x += widths[i];
                }
                y += 30;
                canvas.drawLine(margin, y - 5, margin + totalWidth, y - 5, linePaint);
                y += 10;
            }

            x = margin;
            int maxLines = 1;

            // Número (centrado pero con padding izquierdo)
            canvas.drawText(String.valueOf(contador++), x + textPadding, y, textPaint);
            x += widths[0];

            // Fecha
            String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(form.getFecha());
            canvas.drawText(fecha, x + textPadding, y, textPaint);
            x += widths[1];

            // DNI
            canvas.drawText(form.getDni(), x + textPadding, y, textPaint);
            x += widths[2];

            // Nombre
            canvas.drawText(form.getApellidos() + " " + form.getNombres(), x + textPadding, y, textPaint);
            x += widths[3];

            // EPPs
            if (form.getCheckboxes() != null && !form.getCheckboxes().isEmpty()) {
                StringBuilder eppsText = new StringBuilder();
                for (String epp : form.getCheckboxes()) {
                    eppsText.append("• ").append(epp).append("\n");
                }

                int lineCount = form.getCheckboxes().size();
                if (lineCount > maxLines) maxLines = lineCount;

                StaticLayout layout = new StaticLayout(
                        eppsText.toString(),
                        new TextPaint(textPaint),
                        (int) (widths[4] - 2 * textPadding), // Considerar padding
                        Layout.Alignment.ALIGN_NORMAL,
                        1.0f,
                        0.0f,
                        false
                );
                canvas.save();
                canvas.translate(x + textPadding, y - (lineCount > 1 ? 10 : 0));
                layout.draw(canvas);
                canvas.restore();
            } else {
                canvas.drawText("Sin EPPs", x + textPadding, y, textPaint);
            }
            x += widths[4];

            // Firma
            canvas.drawText(form.getFirma() != null ? "FIRMADO" : "PENDIENTE", x + textPadding, y, textPaint);

            // Calcular altura de fila
            int rowHeight = (maxLines * 18) + rowPadding;

            // Dibujar línea separadora (más abajo para no tocar texto)
            y += rowHeight - 5;
            canvas.drawLine(margin, y, margin + totalWidth, y, linePaint);
            y += 10;
        }

        return y;
    }

    private void savePDF(PdfDocument document, Map<String, Object> grupo) {
        if (context == null) return;
        File downloadsDir;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            downloadsDir = new File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "Reportes");
        } else {
            downloadsDir = new File(Environment.getExternalStorageDirectory(), "Documents/Reportes");
        }

        if (!downloadsDir.exists() && !downloadsDir.mkdirs()) {
            Toast.makeText(context, "Error creando directorio", Toast.LENGTH_SHORT).show();
            return;
        }

        String fileName = "Reporte_" + grupo.get("nombre_supervisor") + "_" +
                new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".pdf";
        File file = new File(downloadsDir, fileName);

        try (FileOutputStream fos = new FileOutputStream(file)) {
            document.writeTo(fos);

            MediaScannerConnection.scanFile(
                    context,
                    new String[]{file.getAbsolutePath()},
                    new String[]{"application/pdf"},
                    null
            );

            Toast.makeText(context, "PDF guardado en: " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();

            // Mostrar opciones para abrir o compartir
            showPDFOptions(file);

            if (context != null) {
                Toast.makeText(context, "PDF guardado en: " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
                showPDFOptions(file);
            }
        } catch (IOException e) {
            if (context != null) {
                Toast.makeText(context, "Error al guardar PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void showPDFOptions(File file) {
        if (context == null) return;
        Uri contentUri = FileProvider.getUriForFile(
                context.getApplicationContext(), // Usar contexto de la aplicación
                context.getPackageName() + ".fileprovider",
                file
        );

        // Intent para abrir el PDF
        Intent openIntent = new Intent(Intent.ACTION_VIEW);
        openIntent.setDataAndType(contentUri, "application/pdf");
        openIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        openIntent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);

        // Intent para compartir el PDF
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("application/pdf");
        shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        // Crear chooser con ambas opciones
        Intent chooserIntent = Intent.createChooser(openIntent, "Abrir o compartir PDF");
        chooserIntent.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Intent[]{shareIntent});

        // Verificar si hay alguna app que pueda manejar el intent
        PackageManager pm = context.getPackageManager();
        if (openIntent.resolveActivity(pm) != null || shareIntent.resolveActivity(pm) != null) {
            context.startActivity(chooserIntent);
        } else {
            Toast.makeText(context, "No se encontró ninguna aplicación para abrir PDF", Toast.LENGTH_SHORT).show();
        }
    }
    private void sharePDF(File file) {
        Uri contentUri = FileProvider.getUriForFile(
                context,
                context.getPackageName() + ".fileprovider",
                file
        );

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("application/pdf");
        intent.putExtra(Intent.EXTRA_STREAM, contentUri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        context.startActivity(Intent.createChooser(intent, "Compartir Reporte"));
    }

    private void drawEPPCell(Canvas canvas, float x, float y, boolean tieneEPP, float width, Paint textPaint) {
        Paint bgPaint = new Paint();
        bgPaint.setColor(tieneEPP ? Color.GREEN : Color.RED);
        canvas.drawRect(x, y - 15, x + width, y + 5, bgPaint);
        canvas.drawText(tieneEPP ? "✓" : "✗", x + (width/2) - 5, y, textPaint);
    }

    private void drawSignatureSection(Canvas canvas, int margin, int y, Map<String, Object> grupo, Paint textPaint) {
        try {
            String firmaBase64 = (String) grupo.get("firma");
            byte[] firmaBytes = Base64.decode(firmaBase64, Base64.DEFAULT);
            Bitmap firma = BitmapFactory.decodeByteArray(firmaBytes, 0, firmaBytes.length);

            if (firma != null) {
                Bitmap scaledFirma = Bitmap.createScaledBitmap(firma, 200, 100, true);
                canvas.drawBitmap(scaledFirma, margin, y + 30, null);
                canvas.drawText("FIRMA SUPERVISOR: " + grupo.get("nombre_supervisor"), margin, y + 140, textPaint);
            }
        } catch (Exception e) {
            canvas.drawText("FIRMA SUPERVISOR: ___________________________", margin, y + 30, textPaint);
        }
    }

    private PdfDocument drawHeader(PdfDocument document, Bitmap logo, Map<String, Object> grupo, int margin, int y) {
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(842, 595, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        // Logo
        canvas.drawBitmap(logo, margin, y, null);

        // Encabezado
        Paint textPaint = new Paint();
        textPaint.setTextSize(12);
        textPaint.setColor(Color.BLACK);

        canvas.drawText("FORMATO", 842 - 200, y + 20, textPaint);
        canvas.drawText("Código: FMNE-00-1", 842 - 200, y + 35, textPaint);
        canvas.drawText("Versión: 01", 842 - 200, y + 50, textPaint);
        canvas.drawText("Fecha: " + grupo.get("fecha_aprobacion"), 842 - 200, y + 65, textPaint);

        document.finishPage(page);
        return document;
    }

    private int drawTableHeader(Canvas canvas, int margin, int y, float[] widths, String[] headers,
                                Paint headerPaint, Paint linePaint, int bgColor) {

        Paint bgPaint = new Paint();
        bgPaint.setColor(bgColor);

        float x = margin;
        float top = y - 15;
        float bottom = y + 30;

        // Fondo del encabezado
        canvas.drawRect(margin, top, margin + getTotalWidth(widths), bottom, bgPaint);

        // Texto del encabezado
        for (int i = 0; i < headers.length; i++) {
            canvas.drawText(headers[i], x + 5, y, headerPaint);
            x += widths[i];
        }

        // Bordes
        canvas.drawLine(margin, top, margin + getTotalWidth(widths), top, linePaint);
        canvas.drawLine(margin, bottom, margin + getTotalWidth(widths), bottom, linePaint);

        return y + 35;
    }

    private int drawTableRow(Canvas canvas, int margin, int y, float[] widths, Formulario form,
                             int numero, Paint textPaint, Paint linePaint) {

        float x = margin;

        // Número
        canvas.drawText(String.valueOf(numero), x + 5, y, textPaint);
        x += widths[0];

        // DNI
        canvas.drawText(form.getDni(), x + 5, y, textPaint);
        x += widths[1];

        // Nombre
        canvas.drawText(form.getApellidos() + " " + form.getNombres(), x + 5, y, textPaint);
        x += widths[2];

        // EPPs
        List<String> epps = form.getCheckboxes();
        float textY = y;
        for (String epp : epps) {
            canvas.drawText("- " + epp, x + 5, textY, textPaint);
            textY += 15;
        }
        x += widths[3];

        // Firma
        canvas.drawText("FIRMA VALIDADA", x + 5, y, textPaint);

        // Línea inferior
        canvas.drawLine(margin, y + 15, margin + getTotalWidth(widths), y + 15, linePaint);

        return y + 20;
    }

    private int drawSignature(Canvas canvas, int margin, int y, Map<String, Object> grupo, Paint textPaint) {
        try {
            String firmaBase64 = (String) grupo.get("firma");
            byte[] firmaBytes = Base64.decode(firmaBase64, Base64.DEFAULT);
            Bitmap firma = BitmapFactory.decodeByteArray(firmaBytes, 0, firmaBytes.length);

            if (firma != null) {
                Bitmap scaledFirma = Bitmap.createScaledBitmap(firma, 200, 100, true);
                canvas.drawBitmap(scaledFirma, margin, y + 20, null);
                canvas.drawText(grupo.get("nombre_supervisor").toString(),
                        margin + 210, y + 70, textPaint);
                y += 120;
            }
        } catch (Exception e) {
            Log.e("PDF", "Error en firma: ", e);
            canvas.drawText("FIRMA SUPERVISOR: _________________________", margin, y + 30, textPaint);
            y += 60;
        }
        return y;
    }

    private float getTotalWidth(float[] widths) {
        float total = 0;
        for (float w : widths) total += w;
        return total;
    }

    private Map<String, List<Formulario>> groupBySubestacion(List<Object> results) {
        Map<String, List<Formulario>> subestaciones = new HashMap<>();

        return subestaciones;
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
        //Button btnVolver;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            //btnVolver = itemView.findViewById(R.id.btnVolver);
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