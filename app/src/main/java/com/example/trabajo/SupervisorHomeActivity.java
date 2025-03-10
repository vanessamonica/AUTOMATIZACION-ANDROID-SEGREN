package com.example.trabajo;

import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

public class SupervisorHomeActivity extends AppCompatActivity {
    private Button btnCompletarFormulario, btnRevisarHistoricos;
    private String dniSupervisor;
    private String nombreSupervisor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_supervisor_home);

        btnCompletarFormulario = findViewById(R.id.btnCompletarFormulario);
        btnRevisarHistoricos = findViewById(R.id.btnRevisarHistoricos);

        // Obtener datos del supervisor del Intent
        dniSupervisor = getIntent().getStringExtra("dniSupervisor");
        nombreSupervisor = getIntent().getStringExtra("nombreSupervisor");

        btnCompletarFormulario.setOnClickListener(v -> {
            CompletarFormularioFragment fragment = new CompletarFormularioFragment();
            Bundle args = new Bundle();
            args.putString("dniSupervisor", getIntent().getStringExtra("dniSupervisor"));
            args.putString("nombreSupervisor", getIntent().getStringExtra("nombreSupervisor"));
            fragment.setArguments(args);
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit();
        });


        btnRevisarHistoricos.setOnClickListener(v -> {
            // Crea una instancia del fragmento de Revisar Históricos
            Fragment fragment = new RevisarHistoricosFragment();
            FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
            transaction.replace(R.id.fragment_container, fragment);
            transaction.addToBackStack(null);
            transaction.commit();
        });
    }
}
