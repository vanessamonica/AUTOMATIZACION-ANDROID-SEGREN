package com.example.trabajo;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.FirebaseApp;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        FirebaseApp.initializeApp(this);

        Button btnSupervisores = findViewById(R.id.btn_supervisores);
        Button btnOperarios = findViewById(R.id.btn_operarios);

        btnSupervisores.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, LoginSupervisoresActivity.class));
        });

        btnOperarios.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, OperariosActivity.class));
        });
    }
}