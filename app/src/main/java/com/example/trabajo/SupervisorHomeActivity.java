package com.example.trabajo;

import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

public class SupervisorHomeActivity extends AppCompatActivity {
    private Button btnCompletarFormulario, btnRevisarHistoricos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_supervisor_home);

        btnCompletarFormulario = findViewById(R.id.btnCompletarFormulario);
        btnRevisarHistoricos = findViewById(R.id.btnRevisarHistoricos);

        btnCompletarFormulario.setOnClickListener(v -> {
            // Crea una instancia del fragmento de Completar Formulario
            Fragment fragment = new CompletarFormularioFragment();
            FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
            transaction.replace(R.id.fragment_container, fragment);
            transaction.addToBackStack(null);
            transaction.commit();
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
