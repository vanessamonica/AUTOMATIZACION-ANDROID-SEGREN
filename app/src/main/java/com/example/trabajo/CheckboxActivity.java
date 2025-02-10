package com.example.trabajo;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class CheckboxActivity extends AppCompatActivity {

    private com.github.gcacace.signaturepad.views.SignaturePad signaturePad;
    private LinearLayout linearLayoutCheckboxes;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkbox);

        // Inicializar Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Obtener datos del Intent
        String dni = getIntent().getStringExtra("dni");
        String nombres = getIntent().getStringExtra("nombres");
        String apellidos = getIntent().getStringExtra("apellidos");
        String lugar = getIntent().getStringExtra("lugar");
        String tension = getIntent().getStringExtra("tension");

        // Inicializar vistas
        linearLayoutCheckboxes = findViewById(R.id.linearLayoutCheckboxes);
        signaturePad = findViewById(R.id.signaturePad);
        Button btnGuardar = findViewById(R.id.btn_guardar);

        configurarCheckboxes(lugar);

        // Configuración correcta del SignaturePad
        signaturePad.setPenColor(Color.BLACK);
        signaturePad.setMinWidth(3f);
        signaturePad.setMaxWidth(5f);

        btnGuardar.setOnClickListener(v -> guardarFormulario());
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

        for (String item : eppItems) {
            CheckBox checkBox = new CheckBox(this);
            checkBox.setText(item);
            checkBox.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));
            linearLayoutCheckboxes.addView(checkBox);
        }
    }

    private void guardarFormulario() {
        // Obtener datos del Intent
        String dni = getIntent().getStringExtra("dni");
        String nombres = getIntent().getStringExtra("nombres");
        String apellidos = getIntent().getStringExtra("apellidos");
        String lugar = getIntent().getStringExtra("lugar");
        String tension = getIntent().getStringExtra("tension");
        long fechaMillis = getIntent().getLongExtra("fecha", 0);
        Date fechaSeleccionada = new Date(fechaMillis);

        // Validar fecha
        if(fechaMillis == 0) {
            Toast.makeText(this, "Fecha no válida", Toast.LENGTH_SHORT).show();
            return;
        }
        // Validar campos
        if (dni == null || nombres == null || apellidos == null ||
                dni.isEmpty() || nombres.isEmpty() || apellidos.isEmpty()) {
            Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        // Obtener firma
        Bitmap firmaBitmap = signaturePad.getSignatureBitmap();
        String firmaBase64 = "";
        if (firmaBitmap != null) {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            firmaBitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream);
            firmaBase64 = Base64.encodeToString(byteArrayOutputStream.toByteArray(), Base64.DEFAULT);
        }

        // Crear objeto para Firestore
        Map<String, Object> formulario = new HashMap<>();
        formulario.put("dni", dni);
        formulario.put("nombres", nombres);
        formulario.put("apellidos", apellidos);
        formulario.put("lugar", lugar);
        formulario.put("tension", tension);
        formulario.put("fecha", fechaSeleccionada);
        formulario.put("firma", firmaBase64);

        // Guardar en Firestore
        db.collection("formularios")
                .add(formulario)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Datos guardados correctamente ✅", Toast.LENGTH_SHORT).show();

                    // Redirigir a OperariosActivity (o la pantalla que contenga los botones)
                    Intent intent = new Intent(this, OperariosActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP); // Limpiar el stack de actividades
                    startActivity(intent);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}