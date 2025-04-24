package com.example.trabajo.supervisores.adapters;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.pdf.PdfDocument;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.util.Base64;
import android.util.Log;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.example.trabajo.modelos.FormularioModelo;
import com.example.trabajo.R;
import com.google.firebase.firestore.DocumentSnapshot;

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
            int pageWidth = 842;   // A4 horizontal
            int pageHeight = 595;
            int margin = 40;       // Margen interno para la información
            int pageNumber = 1;

            // =================== CONFIGURACIÓN DE PINCELES Y ESTILOS ===================
            Paint borderPaint = new Paint();
            borderPaint.setColor(Color.BLACK);
            borderPaint.setStrokeWidth(1.5f);
            borderPaint.setStyle(Paint.Style.STROKE);

            Paint textPaint = new Paint();
            textPaint.setTextSize(10);
            textPaint.setColor(Color.BLACK);

            Paint titlePaint = new Paint();
            titlePaint.setTextSize(11);
            titlePaint.setColor(Color.BLACK);
            titlePaint.setFakeBoldText(true);

            Paint labelPaint = new Paint(textPaint);
            labelPaint.setFakeBoldText(true);

            Paint linePaint = new Paint();
            linePaint.setColor(Color.BLACK);
            linePaint.setStrokeWidth(1f);

            // Fondo blanco para celdas
            Paint whitePaint = new Paint();
            whitePaint.setStyle(Paint.Style.FILL);
            whitePaint.setColor(Color.WHITE);

            // =================== VARIABLES CONFIGURABLES (Obtenidas desde "grupo") ===================
            String codigoDoc     = (grupo.get("codigoDoc") != null)     ? grupo.get("codigoDoc").toString()     : "FMNE-00-1";
            String versionDoc    = (grupo.get("versionDoc") != null)    ? grupo.get("versionDoc").toString()    : "01";
            String requiereCorteSi  = (grupo.get("requiereCorteSi") != null)  ? grupo.get("requiereCorteSi").toString()  : "X";
            String requiereCorteNo  = (grupo.get("requiereCorteNo") != null)  ? grupo.get("requiereCorteNo").toString()  : "";
            String horasCorte       = (grupo.get("horasCorte") != null)       ? grupo.get("horasCorte").toString()       : "3 HORAS";
            String comentarios      = (grupo.get("comentarios") != null)      ? grupo.get("comentarios").toString()      : "";
            String actividadMto     = (grupo.get("actividadMto") != null)     ? grupo.get("actividadMto").toString()     : "ACTIVIDAD A DESARROLLAR EN MTTO DE SUBESTACION";

            // =================== PROCESAR FIRMA DEL SUPERVISOR ======================
            Bitmap firmaSupervisor = null;
            if (grupo.get("firma") != null) {
                try {
                    String firmaBase64 = (String) grupo.get("firma");
                    byte[] decoded = Base64.decode(firmaBase64, Base64.DEFAULT);
                    firmaSupervisor = BitmapFactory.decodeByteArray(decoded, 0, decoded.length);
                } catch (Exception e) {
                    Log.e("PDF", "Error decodificando firma del supervisor", e);
                }
            }

            // =================== AGRUPAR FORMULARIOS POR SUBESTACIÓN =================
            Map<String, List<FormularioModelo>> subestaciones = new HashMap<>();
            for (Object result : results) {
                if (result instanceof DocumentSnapshot) {
                    DocumentSnapshot doc = (DocumentSnapshot) result;
                    FormularioModelo form = doc.toObject(FormularioModelo.class);
                    if (form != null) {
                        String subestacion = (form.getLugar() != null) ? form.getLugar() : "Sin especificar";
                        if (!subestaciones.containsKey(subestacion)) {
                            subestaciones.put(subestacion, new ArrayList<FormularioModelo>());
                        }
                        subestaciones.get(subestacion).add(form);
                    }
                }
            }

            int totalSubestaciones = subestaciones.size();

            // ================== CREAR PÁGINAS PARA CADA SUBESTACIÓN =================
            for (Map.Entry<String, List<FormularioModelo>> entry : subestaciones.entrySet()) {
                PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create();
                PdfDocument.Page page = document.startPage(pageInfo);
                Canvas canvas = page.getCanvas();

                // DIBUJAR MARCO GENERAL
                RectF outerRect = new RectF(margin / 2f, margin / 2f, pageWidth - margin / 2f, pageHeight - margin / 2f);
                canvas.drawRect(outerRect, borderPaint);

                int y = margin;  // posición vertical de inicio

                // =============== ENCABEZADO SUPERIOR (3 COLUMNAS) ===============
                int headerHeight = 75;
                float left = margin;
                float topHeader = y;
                float right = pageWidth - margin;
                float bottomHeader = y + headerHeight;
                float top = y;
                float bottom = y + headerHeight;

                // Fondo blanco y borde
                canvas.drawRect(left, top, right, bottom, whitePaint);
                canvas.drawRect(left, top, right, bottom, borderPaint);

                // Columnas: 35% - 40% - 25%
                float totalHeaderWidth = right - left;
                float col1Width = totalHeaderWidth * 0.35f;
                float col2Width = totalHeaderWidth * 0.40f;
                float col3Width = totalHeaderWidth * 0.25f;

                float col1Left = left;
                float col1Right = col1Left + col1Width;
                float col2Left = col1Right;
                float col2Right = col2Left + col2Width;
                float col3Left = col2Right;
                float col3Right = right;

                // ----------- Columna 1: Logo -----------
                // Borde interno
                canvas.drawRect(col1Left, top, col1Right, bottom, borderPaint);

                // "logo_empresa" en el centro
                Bitmap logoBmp = BitmapFactory.decodeResource(context.getResources(), R.drawable.nfpa2_logo);
                if (logoBmp != null) {
                    int availableHeight = (int)(bottom - top - 10);
                    int availableWidth  = (int)(col1Right - col1Left - 10);

                    // Por si el logo es muy grande
                    int scaledW = availableWidth;
                    int scaledH = availableHeight;
                    float aspectLogo = (float)logoBmp.getWidth() / (float)logoBmp.getHeight();
                    float aspectCell = (float)scaledW / (float)scaledH;

                    if (aspectLogo > aspectCell) {
                        scaledH = (int)(scaledW / aspectLogo);
                    } else {
                        scaledW = (int)(scaledH * aspectLogo);
                    }

                    Bitmap scaledLogo = Bitmap.createScaledBitmap(logoBmp, scaledW, scaledH, true);

                    float centerX = col1Left + (col1Width - scaledW) / 2;
                    float centerY = top + (headerHeight - scaledH) / 2;
                    canvas.drawBitmap(scaledLogo, centerX, centerY, null);
                }

                // ----------- Columna 2: FORMATO + TÍTULO -----------
                canvas.drawRect(col2Left, top, col2Right, bottom, borderPaint);

                float col2Height = bottom - top;
                float row2Height = col2Height / 2f;

                float fila1Top = top;
                float fila1Bottom = fila1Top + row2Height;
                drawCenteredText(canvas, "FORMATO", titlePaint,
                        col2Left, fila1Top,
                        (col2Right - col2Left),
                        row2Height);

                float fila2Top = fila1Bottom;
                float fila2Bottom = bottom;
                drawCenteredText(canvas,
                        "CUMPLIMIENTO DE NORMATIVA SEGURIDAD ELECTRICA",
                        titlePaint,
                        col2Left, fila2Top,
                        (col2Right - col2Left),
                        row2Height);

                // Columna 3: Mostrar variables (Código, Versión, Fecha y Página)
                canvas.drawRect(col3Left, topHeader, col3Right, bottomHeader, borderPaint);
                float spacing = 2;
                float tSize = textPaint.getTextSize();
                float padX = col3Left + 5;
                float padY = topHeader + tSize + 5;
                canvas.drawText("Código: " + codigoDoc, padX, padY, textPaint);
                padY += tSize + spacing;
                canvas.drawText("Versión: " + versionDoc, padX, padY, textPaint);
                padY += tSize + spacing;
                String fechaStr = "Fecha: " + new SimpleDateFormat("dd/MM/yyyy").format(new Date());
                canvas.drawText(fechaStr, padX, padY, textPaint);
                padY += tSize + spacing;
                String paginaStr = "Página: " + pageNumber + " de " + totalSubestaciones;
                canvas.drawText(paginaStr, padX, padY, textPaint);


                y += headerHeight + 10;  // Avanzar debajo del bloque

                // =============== TABLA DE DATOS DEL SUPERVISOR ===============
                int rowHeight = 25;
                int supTableHeight = rowHeight * 4;
                float supLeft = margin;
                float supRight = pageWidth - margin;
                float supTop = y;
                float supBottom = supTop + supTableHeight;

                // Fondo y borde
                canvas.drawRect(supLeft, supTop, supRight, supBottom, whitePaint);
                canvas.drawRect(supLeft, supTop, supRight, supBottom, borderPaint);

                float tableWidth = supRight - supLeft;
                float halfWidth = tableWidth / 2f;

                // Fila 1: “NOMBRE SUPERVISOR”
                float row1Top = supTop;
                float row1Bottom = row1Top + rowHeight;
                // Línea vertical a la mitad
                canvas.drawLine(supLeft + halfWidth, row1Top, supLeft + halfWidth, row1Bottom, linePaint);

                drawTextWithLabel(canvas,
                        "NOMBRE SUPERVISOR:",
                        (grupo.get("nombre_supervisor") != null ? grupo.get("nombre_supervisor").toString() : ""),
                        supLeft + 5, row1Top + 5, halfWidth - 10, rowHeight, labelPaint, textPaint);

                drawTextWithLabel(canvas,
                        "Prioridad:",
                        "PROGRAMADO",  // en el futuro se puede venir de la BD
                        supLeft + halfWidth + 5, row1Top + 5, halfWidth - 10, rowHeight, labelPaint, textPaint);

                // Fila 2: SUBESTACIÓN (celda a lo ancho)
                float row2Top = row1Bottom;
                float row2Bottom = row2Top + rowHeight;
                canvas.drawLine(supLeft, row2Top, supRight, row2Top, linePaint);
                drawTextWithLabel(canvas,
                        "SUBESTACIÓN:",
                        entry.getKey(), // subestación
                        supLeft + 5, row2Top + 5, tableWidth - 10, rowHeight, labelPaint, textPaint);

                // ================= Fila 3: FECHA y REQUIERE CORTE =================
                float row3Top = row2Bottom;
                float row3Bottom = row3Top + rowHeight;
                canvas.drawLine(supLeft, row3Top, supRight, row3Top, linePaint);

                String fechaAprob = (grupo.get("fecha_aprobacion") != null)
                        ? grupo.get("fecha_aprobacion").toString()
                        : new SimpleDateFormat("dd/MM/yyyy").format(new Date());
                drawTextWithLabel(canvas,
                        "FECHA:",
                        fechaAprob,
                        supLeft + 5, row3Top + 5, halfWidth - 10, rowHeight, labelPaint, textPaint);

                canvas.drawLine(supLeft + halfWidth, row3Top, supLeft + halfWidth, row3Bottom, linePaint);

                float rightCellLeft = supLeft + halfWidth;
                float rightCellWidth = halfWidth;

                float labelPortion = rightCellWidth * 0.40f;
                float miniTablePortion = rightCellWidth - labelPortion;

                canvas.drawLine(rightCellLeft + labelPortion, row3Top, rightCellLeft + labelPortion, row3Bottom, linePaint);

                drawTextWithLabel(canvas,
                        "REQUIERE CORTE:",
                        "",
                        rightCellLeft + 5, row3Top + 5, labelPortion - 10, rowHeight, labelPaint, textPaint);

                float miniLeft = rightCellLeft + labelPortion;
                float miniRight = supRight;
                float miniCellWidth = (miniRight - miniLeft) / 3f;

                canvas.drawLine(miniLeft + miniCellWidth, row3Top, miniLeft + miniCellWidth, row3Bottom, linePaint);
                canvas.drawLine(miniLeft + miniCellWidth * 2, row3Top, miniLeft + miniCellWidth * 2, row3Bottom, linePaint);
                float midRowY = row3Top + rowHeight / 2f;
                canvas.drawLine(miniLeft, midRowY, miniRight, midRowY, linePaint);

                drawCenteredText(canvas, "SI", textPaint, miniLeft, row3Top, miniCellWidth, rowHeight / 2f);
                drawCenteredText(canvas, requiereCorteSi, textPaint, miniLeft + miniCellWidth, row3Top, miniCellWidth, rowHeight / 2f);
                drawCenteredText(canvas, "Horas", textPaint, miniLeft + miniCellWidth * 2, row3Top, miniCellWidth, rowHeight / 2f);

                drawCenteredText(canvas, "NO", textPaint, miniLeft, midRowY, miniCellWidth, rowHeight / 2f);
                drawCenteredText(canvas, "", textPaint, miniLeft + miniCellWidth, midRowY, miniCellWidth, rowHeight / 2f);
                drawCenteredText(canvas, requiereCorteNo, textPaint, miniLeft + miniCellWidth * 2, midRowY, miniCellWidth, rowHeight / 2f);


                // Fila 4: COMENTARIOS
                float row4Top = row3Bottom;
                float row4Bottom = row4Top + rowHeight;
                canvas.drawLine(supLeft, row4Top, supRight, row4Top, linePaint);
                drawTextWithLabel(canvas,
                        "COMENTARIOS:",
                        comentarios,
                        supLeft + 5, row4Top + 5, tableWidth - 10, rowHeight, labelPaint, textPaint);

                y += supTableHeight + 15;

                // =============== ACTIVIDAD A DESARROLLAR ===============
                canvas.drawText("ACTIVIDAD A DESARROLLAR EN MTTO DE SUBESTACION", margin, y, labelPaint);
                y += 25;

                // =============== TABLA PRINCIPAL DE REGISTROS ===============
                y = drawMainTable(document, page, canvas, margin, y, entry.getValue(), textPaint, linePaint, borderPaint, whitePaint);

                // =============== FIRMA DE SUPERVISOR ===============
                int espacioNecesarioFirma = 60;
                if (y + espacioNecesarioFirma > pageHeight - margin) {
                    // No hay espacio suficiente, crear nueva página
                    document.finishPage(page);

                    PdfDocument.PageInfo newPageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create();
                    page = document.startPage(newPageInfo);
                    canvas = page.getCanvas();

                    // Redibujar el borde en la nueva página
                    RectF outerRectNew = new RectF(margin / 2f, margin / 2f, pageWidth - margin / 2f, pageHeight - margin / 2f);
                    canvas.drawRect(outerRectNew, borderPaint);

                    y = margin; // Reiniciar posición Y en la nueva página
                }

                y += 25;
                canvas.drawText("FIRMA DE SUPERVISOR:", margin, y, labelPaint);

                if (firmaSupervisor != null) {
                    int firmaWidth = 100;
                    int firmaHeight = 50;
                    Bitmap scaledFirma = Bitmap.createScaledBitmap(firmaSupervisor, firmaWidth, firmaHeight, true);
                    canvas.drawBitmap(scaledFirma, margin + 120, y - 15, null);
                } else {
                    canvas.drawText("FIRMADO: NO DISPONIBLE", margin + 120, y, textPaint);
                }

                document.finishPage(page);
                pageNumber++;
            }

            // GUARDAR DOCUMENTO PDF
            savePDF(document, grupo);

        } catch (Exception e) {
            if (context != null) {
                Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
            Log.e("PDF", "Error", e);
        }
    }

    // ============================================================
    // ============ TABLA PRINCIPAL DE FORMULARIOS  ==============
    // ============================================================
    private int drawMainTable(PdfDocument document,
                              PdfDocument.Page page,
                              Canvas canvas,
                              int margin,
                              int y,
                              List<FormularioModelo> formularioModelos,
                              Paint textPaint,
                              Paint linePaint,
                              Paint borderPaint,
                              Paint whitePaint) {

        // Cabecera
        Paint headerBgPaint = new Paint();
        headerBgPaint.setColor(Color.parseColor("#3F51B5")); // un azul oscuro
        headerBgPaint.setStyle(Paint.Style.FILL);

        Paint headerTextPaint = new Paint(textPaint);
        headerTextPaint.setColor(Color.WHITE);
        headerTextPaint.setFakeBoldText(true);

        // Columnas
        String[] headers = { "N°", "HORA-FECHA", "DNI", "APELLIDOS Y NOMBRE", "EPPs SELECCIONADOS", "FIRMA" };
        float[] colWidths = { 30, 100, 70, 160, 250, 130 };

        float tableLeft = margin;
        float pageWidth = page.getInfo().getPageWidth();
        float totalWidth = pageWidth - 2 * margin;

        int headerHeight = 25;
        // Fondo y borde del encabezado
        canvas.drawRect(tableLeft, y, tableLeft + totalWidth, y + headerHeight, headerBgPaint);
        canvas.drawRect(tableLeft, y, tableLeft + totalWidth, y + headerHeight, borderPaint);

        // Texto de cabecera y líneas verticales
        float x = tableLeft;
        for (int i = 0; i < headers.length; i++) {
            if (i > 0) {
                canvas.drawLine(x, y, x, y + headerHeight, linePaint);
            }
            drawCenteredText(canvas, headers[i], headerTextPaint, x, y, colWidths[i], headerHeight);
            x += colWidths[i];
        }
        y += headerHeight;
        // Línea inferior del encabezado
        canvas.drawLine(tableLeft, y, tableLeft + totalWidth, y, linePaint);

        int contador = 1;

        for (FormularioModelo form : formularioModelos) {
            // Verificar si se requiere una nueva página
            if (y > page.getInfo().getPageHeight() - margin - 100) {
                document.finishPage(page);
                PdfDocument.PageInfo newPageInfo = new PdfDocument.PageInfo.Builder(
                        page.getInfo().getPageWidth(),
                        page.getInfo().getPageHeight(),
                        document.getPages().size() + 1
                ).create();

                page = document.startPage(newPageInfo);
                canvas = page.getCanvas();
                y = margin;

                // Redibujar cabecera
                canvas.drawRect(tableLeft, y, tableLeft + totalWidth, y + headerHeight, headerBgPaint);
                canvas.drawRect(tableLeft, y, tableLeft + totalWidth, y + headerHeight, borderPaint);

                x = tableLeft;
                for (int i = 0; i < headers.length; i++) {
                    if (i > 0) {
                        canvas.drawLine(x, y, x, y + headerHeight, linePaint);
                    }
                    drawCenteredText(canvas, headers[i], headerTextPaint, x, y, colWidths[i], headerHeight);
                    x += colWidths[i];
                }
                y += headerHeight;
                canvas.drawLine(tableLeft, y, tableLeft + totalWidth, y, linePaint);
            }

            // Calcular altura de fila (por EPPs)
            int rowHeight = 30; // Mínimo mayor que antes, para permitir espacio a la firma pequeña
            if (form.getCheckboxes() != null && !form.getCheckboxes().isEmpty()) {
                rowHeight = Math.max(rowHeight, (form.getCheckboxes().size() * 14) + 10);
            }

            float rowTop = y;
            float rowBottom = y + rowHeight;

            // Fondo fila
            canvas.drawRect(tableLeft, rowTop, tableLeft + totalWidth, rowBottom, whitePaint);
            // Borde fila
            canvas.drawRect(tableLeft, rowTop, tableLeft + totalWidth, rowBottom, borderPaint);

            // Dibujar celdas
            x = tableLeft;
            // Líneas verticales en las columnas
            for (int col = 0; col < colWidths.length; col++) {
                if (col > 0) {
                    canvas.drawLine(x, rowTop, x, rowBottom, linePaint);
                }
                x += colWidths[col];
            }

            // Regresar x para escribir
            x = tableLeft;

            // 1) N°
            drawCenteredText(canvas, String.valueOf(contador++), textPaint, x, rowTop, colWidths[0], rowHeight);
            x += colWidths[0];

            // 2) HORA-FECHA
            String fechaStr = "Fecha no disp.";
            if (form.getFechaSeleccionada() != null) {
                fechaStr = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(form.getFechaSeleccionada());
            }
            drawCenteredText(canvas, fechaStr, textPaint, x, rowTop, colWidths[1], rowHeight);
            x += colWidths[1];

            // 3) DNI
            drawCenteredText(canvas,
                    (form.getDni() != null ? form.getDni() : ""),
                    textPaint, x, rowTop, colWidths[2], rowHeight);
            x += colWidths[2];

            // 4) APELLIDOS Y NOMBRE
            String nombreCompleto = ((form.getApellidos() != null ? form.getApellidos() : "")
                    + " " + (form.getNombres() != null ? form.getNombres() : "")).trim();
            drawCenteredText(canvas, nombreCompleto, textPaint, x, rowTop, colWidths[3], rowHeight);
            x += colWidths[3];

            // 5) EPPs SELECCIONADOS (multilínea)
            if (form.getCheckboxes() != null && !form.getCheckboxes().isEmpty()) {
                StringBuilder eppsText = new StringBuilder();
                for (String epp : form.getCheckboxes()) {
                    eppsText.append("• ").append(epp).append("\n");
                }
                TextPaint tp = new TextPaint(textPaint);
                StaticLayout layout = new StaticLayout(
                        eppsText.toString(),
                        tp,
                        (int)colWidths[4],
                        Layout.Alignment.ALIGN_NORMAL,
                        1.0f,
                        0f,
                        false
                );
                canvas.save();
                canvas.translate(x + 5, rowTop + 5);
                layout.draw(canvas);
                canvas.restore();
            } else {
                drawCenteredText(canvas, "Sin EPPs", textPaint, x, rowTop, colWidths[4], rowHeight);
            }
            x += colWidths[4];

            // 6) FIRMA (si existe, sino “PENDIENTE”)
            if (form.getFirma() != null) {
                try {
                    byte[] firmaBytes = Base64.decode(form.getFirma(), Base64.DEFAULT);
                    Bitmap firmaOp = BitmapFactory.decodeByteArray(firmaBytes, 0, firmaBytes.length);
                    if (firmaOp != null) {
                        // Escalar a ~70x30
                        Bitmap smallSig = Bitmap.createScaledBitmap(firmaOp, 70, 30, true);
                        float sigX = x + (colWidths[5] - 70) / 2; // centrado horizontal
                        float sigY = rowTop + (rowHeight - 30) / 2; // centrado vertical
                        canvas.drawBitmap(smallSig, sigX, sigY, null);
                    } else {
                        drawCenteredText(canvas, "FIRMADO", textPaint, x, rowTop, colWidths[5], rowHeight);
                    }
                } catch (Exception ex) {
                    drawCenteredText(canvas, "FIRMADO", textPaint, x, rowTop, colWidths[5], rowHeight);
                }
            } else {
                drawCenteredText(canvas, "PENDIENTE", textPaint, x, rowTop, colWidths[5], rowHeight);
            }

            y += rowHeight;
            // Línea final de la fila
            canvas.drawLine(tableLeft, y, tableLeft + totalWidth, y, linePaint);
        }

        return y;
    }


    // ============================================================
    // ===================== GUARDAR PDF ==========================
    // ============================================================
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

        String supervisorName = (grupo.get("nombre_supervisor") != null) ? grupo.get("nombre_supervisor").toString() : "desconocido";
        String fileName = "Reporte_" + supervisorName + "_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".pdf";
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
            showPDFOptions(file);

        } catch (IOException e) {
            if (context != null) {
                Toast.makeText(context, "Error al guardar PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        } finally {
            document.close();
        }
    }

    // ============================================================
    // ================== ABRIR O COMPARTIR PDF ==================
    // ============================================================
    private void showPDFOptions(File file) {
        if (context == null) return;
        Uri contentUri = FileProvider.getUriForFile(
                context.getApplicationContext(),
                context.getPackageName() + ".fileprovider",
                file
        );

        Intent openIntent = new Intent(Intent.ACTION_VIEW);
        openIntent.setDataAndType(contentUri, "application/pdf");
        openIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        openIntent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("application/pdf");
        shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        Intent chooserIntent = Intent.createChooser(openIntent, "Abrir o compartir PDF");
        chooserIntent.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Intent[]{shareIntent});

        PackageManager pm = context.getPackageManager();
        if (openIntent.resolveActivity(pm) != null || shareIntent.resolveActivity(pm) != null) {
            context.startActivity(chooserIntent);
        } else {
            Toast.makeText(context, "No se encontró ninguna aplicación para abrir PDF", Toast.LENGTH_SHORT).show();
        }
    }


    // ============================================================
    // ================== FUNCIONES AUXILIARES ====================
    // ============================================================
    private void drawCenteredText(Canvas canvas, String text, Paint paint,
                                  float left, float top, float width, float height) {
        paint.setTextAlign(Paint.Align.LEFT);
        float textWidth = paint.measureText(text);

        float x = left + (width - textWidth) / 2;
        Paint.FontMetrics fm = paint.getFontMetrics();
        float textHeight = fm.descent - fm.ascent;
        float y = top + (height - textHeight) / 2 - fm.ascent;

        canvas.drawText(text, x, y, paint);
    }

    private void drawTextWithLabel(Canvas canvas,
                                   String label,
                                   String value,
                                   float left,
                                   float top,
                                   float width,
                                   float height,
                                   Paint labelPaint,
                                   Paint valuePaint) {
        float paddingLeft = 5;
        float baseline = top + paddingLeft + valuePaint.getTextSize();
        String text = label + " " + (value != null ? value : "");
        canvas.drawText(text, left + paddingLeft, baseline, valuePaint);
    }
}
