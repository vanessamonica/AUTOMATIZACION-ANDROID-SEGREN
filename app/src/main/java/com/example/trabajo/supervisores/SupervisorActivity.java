package com.example.trabajo.supervisores;

import android.os.Bundle;
import android.util.Log;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;

import com.example.trabajo.R;
import com.example.trabajo.supervisores.formulario.AprobadoFragment;
import com.example.trabajo.supervisores.formulario.ReporteCumplimientoFragment;

public class SupervisorActivity extends AppCompatActivity {
    private String dniSupervisor;
    private String nombreSupervisor;

    @Override
    public void onBackPressed() {
        if (getSupportFragmentManager().getBackStackEntryCount() > 1) {
            getSupportFragmentManager().popBackStack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_completar_formulario);

        if (getIntent().hasExtra("dniSupervisor") && getIntent().hasExtra("nombreSupervisor")) {
            dniSupervisor = getIntent().getStringExtra("dniSupervisor");
            nombreSupervisor = getIntent().getStringExtra("nombreSupervisor");

            Log.d("CompletarFormulario", "DNI: " + dniSupervisor + ", Nombre: " + nombreSupervisor);
        } else {
            Log.e("CompletarFormulario", "No se recibieron datos del supervisor");
            finish();
            return;
        }

//        Bundle args = new Bundle();
//        args.putString("dniSupervisor", dniSupervisor);
//        args.putString("nombreSupervisor", nombreSupervisor);
//
//        ReporteCumplimientoFragment fragment = new ReporteCumplimientoFragment();
//        fragment.setArguments(args);
//
//        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
//        transaction.replace(R.id.fragment_container, fragment);
//        transaction.commit();
        Bundle args = new Bundle();
        args.putString("dniSupervisor", dniSupervisor);
        args.putString("nombreSupervisor", nombreSupervisor);

        AprobadoFragment fragment = new AprobadoFragment();
        fragment.setArguments(args);

        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.commit();

    }
}
