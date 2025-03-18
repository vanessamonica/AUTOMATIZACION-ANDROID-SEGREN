package com.example.trabajo;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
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
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.gcacace.signaturepad.views.SignaturePad;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldPath;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;
import com.itextpdf.io.image.ImageData;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GenerarReporteFragment extends Fragment {

    private SignaturePad signatureView;
    private Button btnGuardar, btnDescargar, btnBorrarFirma, btnIrCompletarFormulario;
    private RecyclerView recyclerAprobados;
    private TextView tvMensajeAprobado; // Muestra "Personal Aprobado"

    // Datos del supervisor recibidos en el Bundle
    private String dniSupervisor;
    private String nombreSupervisor;

    // Lista local para guardar los formularios aprobados (con sus DocumentReferences)
    private List<Formulario> aprobadosList = new ArrayList<>();
    private Map<String, String> eppNombres = new HashMap<>();

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            dniSupervisor = getArguments().getString("dniSupervisor");
            nombreSupervisor = getArguments().getString("nombreSupervisor");
            // Logs para verificar valores
            Log.d("GenerarReporte", "DNI recibido: " + dniSupervisor);
            Log.d("GenerarReporte", "Nombre recibido: " + nombreSupervisor);
        }
        cargarNombresEPP();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_generar_reporte, container, false);

        signatureView = view.findViewById(R.id.signatureView);
        signatureView.setSaveEnabled(false);
        btnGuardar = view.findViewById(R.id.btnGuardarReporte);
        btnDescargar = view.findViewById(R.id.btnDescargarReporte);
        btnBorrarFirma = view.findViewById(R.id.btnBorrarFirma);
        recyclerAprobados = view.findViewById(R.id.recyclerAprobados);
        tvMensajeAprobado = view.findViewById(R.id.tvMensajeAprobado);
        btnIrCompletarFormulario = view.findViewById(R.id.btnIrCompletarFormulario);

        tvMensajeAprobado.setVisibility(View.GONE);
        btnIrCompletarFormulario.setVisibility(View.GONE);

        // Recuperar la lista de formularios aprobados (se pasan en "formIds")
        List<String> formIds = getArguments().getStringArrayList("formIds");
        Log.d("GenerarReporte", "Recibidos formIds: " + formIds);
        inicializarVistas(view);
        cargarFormulariosAprobados(formIds);

        btnBorrarFirma.setOnClickListener(v -> signatureView.clear());
        btnGuardar.setOnClickListener(v -> guardarReporte(formIds));
        btnDescargar.setOnClickListener(v -> descargarReporte());
        btnIrCompletarFormulario.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), SupervisorHomeActivity.class);
            intent.putExtra("dniSupervisor", dniSupervisor);
            intent.putExtra("nombreSupervisor", nombreSupervisor);
            startActivity(intent);
        });

        return view;
    }
    private void inicializarVistas(View view) {
        btnGuardar = view.findViewById(R.id.btnGuardarReporte);
        btnDescargar = view.findViewById(R.id.btnDescargarReporte);
        btnBorrarFirma = view.findViewById(R.id.btnBorrarFirma);
        recyclerAprobados = view.findViewById(R.id.recyclerAprobados);
        tvMensajeAprobado = view.findViewById(R.id.tvMensajeAprobado);
        btnIrCompletarFormulario = view.findViewById(R.id.btnIrCompletarFormulario);

        btnBorrarFirma.setOnClickListener(v -> signatureView.clear());
        btnDescargar.setOnClickListener(v -> descargarReporte());
    }

    private void cargarNombresEPP() {
        FirebaseFirestore.getInstance().collection("epp")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        eppNombres.put(doc.getId(), doc.getString("nombre"));
                    }
                });
    }
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (signatureView != null) {
            signatureView.clear();
            signatureView = null;
        }
    }
    private void cargarFormulariosAprobados(List<String> formIds) {
        if (formIds == null || formIds.isEmpty()) {
            Toast.makeText(getContext(), "No hay formularios aprobados", Toast.LENGTH_SHORT).show();
            return;
        }
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collectionGroup("formularios")
                .whereIn(FieldPath.documentId(), formIds)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    aprobadosList.clear();
                    List<Formulario> aprobados = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Formulario form = doc.toObject(Formulario.class);
                        if (form != null) {
                            form.setId(doc.getReference().getPath());
                            form.setRef(doc.getReference());
                            aprobados.add(form);
                        }
                    }
                    aprobadosList.addAll(aprobados);
                    configurarRecyclerView(aprobados);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Error al cargar personal aprobado", Toast.LENGTH_SHORT).show();
                    Log.e("GenerarReporte", "Error en cargarFormulariosAprobados", e);
                });
    }

    private void configurarRecyclerView(List<Formulario> aprobados) {
        recyclerAprobados.setLayoutManager(new LinearLayoutManager(getContext()));

        // Corrección: Quitar el paréntesis de cierre incorrecto
        recyclerAprobados.setAdapter(new FormularioAdapter(aprobados, false, null, true) {
            @Override
            public void onBindViewHolder(@NonNull FormularioViewHolder holder, int position) {
                Formulario form = aprobados.get(position);
                // Mostrar solo el nombre completo
                holder.tvNombre.setText(form.getNombres() + " " + form.getApellidos());
                // Ocultar otros campos
                holder.tvDni.setVisibility(View.GONE);
                holder.tvFecha.setVisibility(View.GONE);
                holder.tvLugar.setVisibility(View.GONE);
                holder.tvTension.setVisibility(View.GONE);
                holder.tvCheckboxes.setVisibility(View.GONE);
                holder.tvFirma.setVisibility(View.GONE);
                // Mostrar el estado (verde si aprobado, rojo si no)
                holder.tvEstado.setVisibility(View.VISIBLE);
                if (form.isAprobado()) {
                    holder.tvEstado.setText("APROBADO");
                    holder.tvEstado.setTextColor(Color.GREEN);
                } else {
                    holder.tvEstado.setText("NO APROBADO");
                    holder.tvEstado.setTextColor(Color.RED);
                }
                holder.checkBox.setVisibility(View.GONE);
            }
        });
    }

    private void guardarReporte(List<String> formIds) {
        Bitmap signature = signatureView.getSignatureBitmap();
        if (signature == null) {
            Toast.makeText(getContext(), "La firma es obligatoria", Toast.LENGTH_SHORT).show();
            return;
        }

        // Convertir firma a Base64
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        signature.compress(Bitmap.CompressFormat.PNG, 100, baos);
        String firmaBase64 = Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT);

        // Crear objeto reporte con TODOS los campos
        Map<String, Object> reporte = new HashMap<>();
        reporte.put("dni_supervisor", dniSupervisor); // <-- Añadido
        reporte.put("nombre_supervisor", nombreSupervisor); // <-- Añadido
        reporte.put("fecha", new Date());
        reporte.put("firma", firmaBase64);
        reporte.put("formularios", formIds);
        reporte.put("estado", "FIRMADO"); // <-- Asegurar este campo

        // Guardar en colección 'reportes'
        FirebaseFirestore.getInstance().collection("reportes")
                .add(reporte)
                .addOnSuccessListener(documentReference -> {
                    btnGuardar.setEnabled(false);
                    tvMensajeAprobado.setText("Personal Aprobado");
                    tvMensajeAprobado.setTextColor(Color.GREEN);
                    tvMensajeAprobado.setVisibility(View.VISIBLE);
                    btnIrCompletarFormulario.setVisibility(View.VISIBLE);
                    Toast.makeText(getContext(), "Reporte guardado", Toast.LENGTH_SHORT).show();

                    // Opcional: Guardar en 'aprobados_supervisor'
                    Map<String, Object> aprobacion = new HashMap<>();
                    aprobacion.put("dni_supervisor", dniSupervisor);
                    aprobacion.put("nombre_supervisor", nombreSupervisor);
                    aprobacion.put("fecha_aprobacion", new Date());
                    aprobacion.put("estado", "FIRMADO");
                    aprobacion.put("formularios", formIds);

                    FirebaseFirestore.getInstance().collection("aprobados_supervisor")
                            .add(aprobacion)
                            .addOnSuccessListener(docRef -> {
                                Toast.makeText(getContext(), "Aprobación registrada", Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(getContext(), "Error al registrar aprobación", Toast.LENGTH_SHORT).show();
                            });

                    actualizarFormulariosAprobados();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Error al guardar reporte: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e("Firestore", "Error", e);
                });
    }

    private void actualizarFormulariosAprobados() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        WriteBatch batch = db.batch();
        for (Formulario form : aprobadosList) {
            if (form.getRef() != null) {
                batch.update(form.getRef(), "aprobado", true);
                form.setAprobado(true); // Actualizamos localmente
            }
        }
        batch.commit()
                .addOnSuccessListener(aVoid -> {
                    Log.d("GenerarReporte", "Campo 'aprobado' actualizado a true");
                    recyclerAprobados.getAdapter().notifyDataSetChanged();
                })
                .addOnFailureListener(e -> Log.e("GenerarReporte", "Error al actualizar 'aprobado'", e));
    }

    private void descargarReporte() {
//        new GenerarPDFTask().execute();
    }

//    private class GenerarPDFTask extends AsyncTask<Void, Void, File> {
//        @Override
//        protected File doInBackground(Void... voids) {
//            try {
//                return generarPDF();
//            } catch (Exception e) {
//                Log.e("PDF Error", e.getMessage(), e);
//                return null;
//            }
//        }
//
//        @Override
//        protected void onPostExecute(File pdfFile) {
//            if (pdfFile != null) {
//                compartirPDF(pdfFile);
//            } else {
//                Toast.makeText(getContext(), "Error al generar el PDF", Toast.LENGTH_SHORT).show();
//            }
//        }
//    }
//
//    private File generarPDF() throws Exception {
//        File pdfFile = new File(requireContext().getExternalFilesDir(null),
//                "Reporte_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".pdf");
//
//        try (PdfWriter writer = new PdfWriter(pdfFile);
//             PdfDocument pdf = new PdfDocument(writer);
//             Document document = new Document(pdf)) {
//
//            agregarCabecera(document);
//            agregarDatosSupervisor(document);
//            agregarPersonalAprobado(document);
//            agregarFirma(document);
//
//            return pdfFile;
//        }
//    }

//    private void agregarCabecera(Document document) throws Exception {
//        // Logo
//        Bitmap bitmap = BitmapFactory.decodeResource(getResources(), R.drawable.logo_empresa);
//        ByteArrayOutputStream logoStream = new ByteArrayOutputStream();
//        bitmap.compress(Bitmap.CompressFormat.PNG, 100, logoStream);
//        ImageData imageData = ImageDataFactory.create(logoStream.toByteArray());
//        document.add(new Image(imageData).setWidth(100).setHorizontalAlignment(HorizontalAlignment.LEFT));
//
//        // Encabezado
//        document.add(new Paragraph("CUMPLIMIENTO DE NORMATIVA DE SEGURIDAD ELECTRICA")
//                .setTextAlignment(TextAlignment.CENTER)
//                .setBold()
//                .setFontSize(16));
//    }

//    private void agregarDatosSupervisor(Document document) {
//        Table table = new Table(new float[]{2, 3});
//        table.setWidth(UnitValue.createPercentValue(100));
//
//        agregarFilaTabla(table, "Supervisor:", nombreSupervisor);
//        agregarFilaTabla(table, "DNI Supervisor:", dniSupervisor);
//        agregarFilaTabla(table, "Fecha:", new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()));
//
//        document.add(table);
//    }

//    private void agregarPersonalAprobado(Document document) {
//        document.add(new Paragraph("Personal Aprobado:")
//                .setBold()
//                .setMarginTop(20));
//
//        Table table = new Table(new float[]{1, 3, 2, 4, 2});
//        table.setWidth(UnitValue.createPercentValue(100));
//
//        // Encabezados
//        table.addHeaderCell(crearCelda("N°", true));
//        table.addHeaderCell(crearCelda("Nombre", true));
//        table.addHeaderCell(crearCelda("DNI", true));
//        table.addHeaderCell(crearCelda("EPPs Utilizados", true));
//        table.addHeaderCell(crearCelda("Fecha", true));
//
//        // Datos
//        int index = 1;
//        for (Formulario form : aprobadosList) {
//            table.addCell(crearCelda(String.valueOf(index++), false));
//            table.addCell(crearCelda(form.getNombres() + " " + form.getApellidos(), false));
//            table.addCell(crearCelda(form.getDni(), false));
//            table.addCell(crearCelda(obtenerEPPsFormateados(form.getEpps()), false));
//            table.addCell(crearCelda(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(form.getFecha()), false));
//        }
//
//        document.add(table);
//    }

//    private String obtenerEPPsFormateados(Map<String, Boolean> epps) {
//        StringBuilder sb = new StringBuilder();
//        for (Map.Entry<String, Boolean> entry : epps.entrySet()) {
//            if (entry.getValue()) {
//                sb.append("- ").append(eppNombres.get(entry.getKey())).append("\n");
//            }
//        }
//        return sb.toString();
//    }

//    private void agregarFirma(Document document) throws Exception {
//        if (signatureView.getSignatureBitmap() != null) {
//            ByteArrayOutputStream stream = new ByteArrayOutputStream();
//            signatureView.getSignatureBitmap().compress(Bitmap.CompressFormat.PNG, 100, stream);
//            Image firmaImg = new Image(ImageDataFactory.create(stream.toByteArray()))
//                    .setWidth(150)
//                    .setHorizontalAlignment(HorizontalAlignment.RIGHT);
//            document.add(firmaImg);
//        }
//    }

//    private Cell crearCelda(String texto, boolean isHeader) {
//        return new Cell()
//                .add(new Paragraph(texto)
//                        .setTextAlignment(TextAlignment.LEFT)
//                        .setFontSize(isHeader ? 12 : 10)
//                .setPadding(5);
//    }

//    private void agregarFilaTabla(Table table, String titulo, String valor) {
//        table.addCell(crearCelda(titulo, true));
//        table.addCell(crearCelda(valor, false));
//    }

//    private void compartirPDF(File pdfFile) {
//        Uri contentUri = FileProvider.getUriForFile(
//                requireContext(),
//                requireContext().getPackageName() + ".fileprovider",
//                pdfFile
//        );
//
//        Intent shareIntent = new Intent(Intent.ACTION_SEND);
//        shareIntent.setType("application/pdf");
//        shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
//        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//        startActivity(Intent.createChooser(shareIntent, "Compartir Reporte"));
//    }
}