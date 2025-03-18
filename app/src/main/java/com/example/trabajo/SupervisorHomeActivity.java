package com.example.trabajo;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SupervisorHomeActivity extends AppCompatActivity {
    private Button btnCompletarFormulario, btnRevisarHistoricos;
    private String dniSupervisor;
    private String nombreSupervisor;
    private TextView tvSupervisorNombre;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_supervisor_home);

        tvSupervisorNombre = findViewById(R.id.tvSupervisorNombre);
        btnCompletarFormulario = findViewById(R.id.btnCompletarFormulario);
        btnRevisarHistoricos = findViewById(R.id.btnRevisarHistoricos);

        Intent intent = getIntent();
        if (intent == null || !intent.hasExtra("dniSupervisor") || !intent.hasExtra("nombreSupervisor")) {
            Toast.makeText(this, "Error: Credenciales incompletas", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        dniSupervisor = intent.getStringExtra("dniSupervisor");
        nombreSupervisor = intent.getStringExtra("nombreSupervisor");

        Log.d("SupervisorHome", "DNI recibido: " + dniSupervisor);
        Log.d("SupervisorHome", "Nombre recibido: " + nombreSupervisor);

        tvSupervisorNombre.setText("Bienvenido, " + nombreSupervisor);

        btnCompletarFormulario.setOnClickListener(v -> {
            Intent i = new Intent(SupervisorHomeActivity.this, CompletarFormularioActivity.class);
            i.putExtra("dniSupervisor", dniSupervisor);
            i.putExtra("nombreSupervisor", nombreSupervisor);
            startActivity(i);
        });

        btnRevisarHistoricos.setOnClickListener(v -> {
            Intent i = new Intent(SupervisorHomeActivity.this, HistorialActivity.class);
            i.putExtra("dniSupervisor", dniSupervisor);
            i.putExtra("nombreSupervisor", nombreSupervisor);
            startActivity(i);
        });
    }
}
