package com.example.trabajo;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.github.gcacace.signaturepad.views.SignaturePad;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CheckboxFragment extends Fragment {

    private SignaturePad signaturePad;
    private LinearLayout linearLayoutCheckboxes;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    public CheckboxFragment() {
        // Constructor vacío requerido
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Infla el layout para este fragmento (asegúrate de crear fragment_checkbox.xml)
        View view = inflater.inflate(R.layout.fragment_checkbox, container, false);

        // Inicializar Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Obtener datos del Bundle (enviados desde FormularioFragment)
        Bundle bundle = getArguments();
        String dni = bundle.getString("dni");
        String nombres = bundle.getString("nombres");
        String apellidos = bundle.getString("apellidos");
        String lugar = bundle.getString("lugar");
        String tension = bundle.getString("tension");
        long fechaMillis = bundle.getLong("fecha", 0);
        Date fechaSeleccionada = new Date(fechaMillis);

        // Inicializar vistas
        linearLayoutCheckboxes = view.findViewById(R.id.linearLayoutCheckboxes);
        signaturePad = view.findViewById(R.id.signaturePad);
        Button btnGuardar = view.findViewById(R.id.btn_guardar);

        // Configurar los checkboxes según el lugar
        configurarCheckboxes(lugar);

        // Configuración del SignaturePad
        signaturePad.setPenColor(Color.BLACK);
        signaturePad.setMinWidth(3f);
        signaturePad.setMaxWidth(5f);

        btnGuardar.setOnClickListener(v -> guardarFormulario(dni, nombres, apellidos, lugar, tension, fechaSeleccionada));

        return view;
    }

    private void configurarCheckboxes(String lugar) {
        // Limpiar checkboxes anteriores
        linearLayoutCheckboxes.removeAllViews();

        List<String> eppItems = new ArrayList<>();

        if (lugar != null) {
            if (lugar.equalsIgnoreCase("SOCABAYA")) {
                eppItems.addAll(Arrays.asList(
                        "Traje completo ignífugo categoría 1(25 cal/cm²)",
                        "Botas dieléctricas",
                        "Guantes dieléctricos(clase 2)",
                        "Capucha contra arco eléctrico",
                        "Pértiga y detector de tensión"
                ));
            } else if (lugar.equalsIgnoreCase("JESUS")) {
                eppItems.addAll(Arrays.asList(
                        "Traje completo ignífugo categoría 4(> 40 cal/cm²)",
                        "Botas dieléctricas",
                        "Guantes dieléctricos (clase 4)",
                        "Capucha completa con visor contra arco",
                        "Pértiga y detector de tensión"
                ));
            }
        }

        // Crear y agregar los CheckBox al LinearLayout
        for (String item : eppItems) {
            CheckBox checkBox = new CheckBox(getActivity());
            checkBox.setText(item);
            checkBox.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
            linearLayoutCheckboxes.addView(checkBox);
        }
    }

    private void guardarFormulario(String dni, String nombres, String apellidos, String lugar, String tension, Date fechaSeleccionada) {
        // Validar campos básicos
        if (dni == null || nombres == null || apellidos == null ||
                dni.isEmpty() || nombres.isEmpty() || apellidos.isEmpty()) {
            Toast.makeText(getActivity(), "Complete todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        // Obtener firma del SignaturePad
        Bitmap firmaBitmap = signaturePad.getSignatureBitmap();
        String firmaBase64 = "";
        if (firmaBitmap != null) {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            firmaBitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream);
            firmaBase64 = Base64.encodeToString(byteArrayOutputStream.toByteArray(), Base64.DEFAULT);
        }

        // Obtener los checkboxes seleccionados
        ArrayList<String> checkboxesSeleccionados = new ArrayList<>();
        int childCount = linearLayoutCheckboxes.getChildCount();
        for (int i = 0; i < childCount; i++) {
            View child = linearLayoutCheckboxes.getChildAt(i);
            if (child instanceof CheckBox) {
                CheckBox checkBox = (CheckBox) child;
                if (checkBox.isChecked()) {
                    checkboxesSeleccionados.add(checkBox.getText().toString());
                }
            }
        }

        // Crear objeto para guardar en Firestore
        Map<String, Object> formulario = new HashMap<>();
        formulario.put("dni", dni);
        formulario.put("nombres", nombres);
        formulario.put("apellidos", apellidos);
        formulario.put("lugar", lugar);
        formulario.put("tension", tension);
        formulario.put("fecha", fechaSeleccionada);
        formulario.put("firma", firmaBase64);
        formulario.put("checkboxes", checkboxesSeleccionados);

        db.collection("formularios")
                .add(formulario)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(getActivity(), "Datos guardados correctamente ✅", Toast.LENGTH_SHORT).show();
                    // Redirigir a la vista que contiene los botones "Completar formularios" y "revisar históricos"
                    Intent intent = new Intent(getActivity(), OperariosActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getActivity(), "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}
