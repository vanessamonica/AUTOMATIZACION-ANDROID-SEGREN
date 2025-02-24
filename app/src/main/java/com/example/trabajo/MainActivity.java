package com.example.trabajo;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        FirebaseFirestoreSettings settings = new FirebaseFirestoreSettings.Builder()
                .setPersistenceEnabled(true)
                .build();
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.setFirestoreSettings(settings);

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