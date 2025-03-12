package com.example.trabajo;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;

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

        // Recuperar datos del Intent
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

        // Actualiza la UI mostrando el nombre del supervisor
        tvSupervisorNombre.setText("Bienvenido, " + nombreSupervisor);

        btnCompletarFormulario.setOnClickListener(v -> {
            CompletarFormularioFragment fragment = new CompletarFormularioFragment();
            Bundle args = new Bundle();
            args.putString("dniSupervisor", dniSupervisor);
            args.putString("nombreSupervisor", nombreSupervisor);
            fragment.setArguments(args);
            FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
            transaction.replace(R.id.fragment_container, fragment);
            transaction.addToBackStack(null);
            transaction.commit();
        });

        btnRevisarHistoricos.setOnClickListener(v -> {
            FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
            transaction.replace(R.id.fragment_container, new RevisarHistoricosFragment());
            transaction.addToBackStack(null);
            transaction.commit();
        });
    }
}
