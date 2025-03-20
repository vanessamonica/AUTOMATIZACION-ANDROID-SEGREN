package com.example.trabajo.operarios;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trabajo.operarios.formulario.FormularioFragment;
import com.example.trabajo.R;

public class FormularioHostActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formulario_host);

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new FormularioFragment())
                    .commit();
        }
    }
}
