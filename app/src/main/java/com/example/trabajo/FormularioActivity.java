package com.example.trabajo;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class FormularioActivity extends AppCompatActivity {

    private EditText etDni, etNombres, etApellidos, etFecha;
    private Spinner spLugar, spTension;
    private Calendar calendario;
    private HashMap<String, List<String>> lugaresTension = new HashMap<>();

    private DatePickerDialog datePickerDialog;
    private DatePickerDialog.OnDateSetListener dateSetListener = (view, year, month, dayOfMonth) -> {
        calendario.set(Calendar.YEAR, year);
        calendario.set(Calendar.MONTH, month);
        calendario.set(Calendar.DAY_OF_MONTH, dayOfMonth);
        actualizarFechaEnEditText();
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formulario);

        // Inicializar calendario
        calendario = Calendar.getInstance();

        // Configurar mapas de tensiones
        lugaresTension.put("SOCABAYA", Arrays.asList("10KV", "33KV", "138KV", "220KV"));
        lugaresTension.put("JESUS", Arrays.asList("10KV", "22.9", "33", "138"));

        // Inicializar vistas
        etDni = findViewById(R.id.et_dni);
        etNombres = findViewById(R.id.et_nombres);
        etApellidos = findViewById(R.id.et_apellidos);
        etFecha = findViewById(R.id.et_fecha);
        spLugar = findViewById(R.id.sp_lugar);
        spTension = findViewById(R.id.sp_tension);
        Button btnSiguiente = findViewById(R.id.btn_siguiente);

        etFecha.setOnClickListener(v -> mostrarDatePicker(dateSetListener));
        findViewById(R.id.btn_calendario).setOnClickListener(v -> mostrarDatePicker(dateSetListener));

        // Configurar Spinner de lugares
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.lugares,
                android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spLugar.setAdapter(adapter);

        spLugar.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                actualizarTensiones(parent.getItemAtPosition(position).toString());
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Listener único para el botón
        btnSiguiente.setOnClickListener(v -> {
            if (etFecha.getText().toString().isEmpty()) {
                Toast.makeText(this, "Seleccione una fecha", Toast.LENGTH_SHORT).show();
                return;
            }

            if (etDni.getText().toString().isEmpty() ||
                    etNombres.getText().toString().isEmpty() ||
                    etApellidos.getText().toString().isEmpty()) {

                Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(FormularioActivity.this, CheckboxActivity.class);
            intent.putExtra("dni", etDni.getText().toString());
            intent.putExtra("nombres", etNombres.getText().toString());
            intent.putExtra("apellidos", etApellidos.getText().toString());
            intent.putExtra("lugar", spLugar.getSelectedItem().toString());
            intent.putExtra("tension", spTension.getSelectedItem().toString());
            intent.putExtra("fecha", calendario.getTimeInMillis());
            startActivity(intent);
        });
    }

    private void mostrarDatePicker(DatePickerDialog.OnDateSetListener dateSetListener) {
        DatePickerDialog dialog = new DatePickerDialog(
                FormularioActivity.this,
                dateSetListener,
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH)
        );

        dialog.setTitle("Seleccione la fecha"); // Título personalizado
        dialog.show();
    }

    private void actualizarFechaEnEditText() {
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy", new Locale("es", "ES"));
        etFecha.setText(sdf.format(calendario.getTime()));
        etFecha.setTextColor(Color.BLACK); // Cambiar color para confirmación visual
    }

    private void actualizarTensiones(String lugar) {
        List<String> tensiones = lugaresTension.get(lugar);
        if (tensiones != null) {
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_item, tensiones);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spTension.setAdapter(adapter);
        }
    }
}