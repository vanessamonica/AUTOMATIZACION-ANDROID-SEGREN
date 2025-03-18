package com.example.trabajo;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class DetalleAprobacionActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle);

        DetalleAprobacionFragment fragment = new DetalleAprobacionFragment();
        fragment.setArguments(getIntent().getExtras());

        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}