package com.example.trabajo.operarios;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trabajo.R;
import com.example.trabajo.operarios.historicos.HistoricosActivity;

public class OperariosActivity extends AppCompatActivity {

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_operarios);

        Button btnCompletar = findViewById(R.id.btn_completar_formulario);
        Button btnHistoricos = findViewById(R.id.btn_revisar_historicos);

        btnCompletar.setOnClickListener(v -> {
            startActivity(new Intent(OperariosActivity.this, FormularioHostActivity.class));
        });

        btnHistoricos.setOnClickListener(v -> {
            startActivity(new Intent(this, HistoricosActivity.class));
        });
    }
}
