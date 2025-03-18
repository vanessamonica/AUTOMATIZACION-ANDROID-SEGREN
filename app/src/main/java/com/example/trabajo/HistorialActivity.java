package com.example.trabajo;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class HistorialActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial);

        String dniSupervisor = getIntent().getStringExtra("dniSupervisor");
        String nombreSupervisor = getIntent().getStringExtra("nombreSupervisor");

        // Mostrar en el toolbar o TextView
        TextView tvTitulo = findViewById(R.id.tvTitulo);
        tvTitulo.setText("Historial de " + nombreSupervisor);
        RevisarHistoricosFragment fragment = new RevisarHistoricosFragment();
        Bundle args = new Bundle();
        args.putString("dniSupervisor", dniSupervisor);
        fragment.setArguments(args);

        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}