package com.example.trabajo.supervisores.adapters;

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
import android.util.Log;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.example.trabajo.FormularioModelo;
import com.example.trabajo.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PdfReportHelper {
    private Context context;

    public PdfReportHelper(Context context) {
        this.context = context;
    }

    public void generateReport(Map<String, Object> grupo, List<Object> results) {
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
            titlePaint.setColor(context.getResources().getColor(R.color.primary_color));
            titlePaint.setFakeBoldText(true);

            Paint textPaint = new Paint();
            textPaint.setTextSize(10);
            textPaint.setColor(Color.BLACK);

            Paint linePaint = new Paint();
            linePaint.setColor(Color.BLACK);
            linePaint.setStrokeWidth(1f);

            // Agrupar formularios por subestación
            Map<String, List<FormularioModelo>> subestaciones = new HashMap<>();
            for (Object result : results) {
                if (result instanceof com.google.firebase.firestore.DocumentSnapshot) {
                    com.google.firebase.firestore.DocumentSnapshot doc = (com.google.firebase.firestore.DocumentSnapshot) result;
                    FormularioModelo form = doc.toObject(FormularioModelo.class);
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
            for (Map.Entry<String, List<FormularioModelo>> entry : subestaciones.entrySet()) {
                String subestacion = entry.getKey();
                List<FormularioModelo> formularioModelos = entry.getValue();

                // Crear nueva página para cada subestación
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
                y = drawMainTable(document, page, canvas, margin, y, formularioModelos, textPaint, linePaint);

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
                              List<FormularioModelo> formularioModelos, Paint textPaint, Paint linePaint) {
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
        for (FormularioModelo form : formularioModelos) {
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
            Date fechaSeleccionada = form.getFechaSeleccionada();
            String fecha = (fechaSeleccionada != null)
                    ? new SimpleDateFormat("dd/MM/yyyy HH:mm").format(fechaSeleccionada)
                    : "Fecha no disponible";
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

            // Dibujar línea separadora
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

        } catch (IOException e) {
            if (context != null) {
                Toast.makeText(context, "Error al guardar PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void showPDFOptions(File file) {
        if (context == null) return;
        Uri contentUri = FileProvider.getUriForFile(
                context.getApplicationContext(),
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

        PackageManager pm = context.getPackageManager();
        if (openIntent.resolveActivity(pm) != null || shareIntent.resolveActivity(pm) != null) {
            context.startActivity(chooserIntent);
        } else {
            Toast.makeText(context, "No se encontró ninguna aplicación para abrir PDF", Toast.LENGTH_SHORT).show();
        }
    }

    private float getTotalWidth(float[] widths) {
        float total = 0;
        for (float w : widths) total += w;
        return total;
    }
}
