package com.example.trabajo;

import android.os.Bundle;
import android.util.Log;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;

public class CompletarFormularioActivity extends AppCompatActivity {
    private String dniSupervisor;
    private String nombreSupervisor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_completar_formulario);

        // Recupera los extras enviados desde la actividad de origen
        if (getIntent().hasExtra("dniSupervisor") && getIntent().hasExtra("nombreSupervisor")) {
            dniSupervisor = getIntent().getStringExtra("dniSupervisor");
            nombreSupervisor = getIntent().getStringExtra("nombreSupervisor");

            Log.d("CompletarFormulario", "DNI: " + dniSupervisor + ", Nombre: " + nombreSupervisor);
        } else {
            Log.e("CompletarFormulario", "No se recibieron datos del supervisor");
            finish(); // Cierra la actividad si no tiene la información necesaria
            return;
        }

        // Pasa los datos al fragmento
        Bundle args = new Bundle();
        args.putString("dniSupervisor", dniSupervisor);
        args.putString("nombreSupervisor", nombreSupervisor);

        CompletarFormularioFragment fragment = new CompletarFormularioFragment();
        fragment.setArguments(args);

        // Agrega el fragmento al contenedor de esta actividad
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.commit();
    }
}
