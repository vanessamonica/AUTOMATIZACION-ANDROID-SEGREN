package com.example.trabajo.supervisores;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import com.example.trabajo.R;
import com.example.trabajo.ViewModelBase;
import com.example.trabajo.dataset.DataRepository;
import com.example.trabajo.dialogs.AdvertenciaDialog;
import com.example.trabajo.supervisores.formulario.AprobadoFragment;
import com.example.trabajo.supervisores.formulario.InfoSupervisorFragment;
import com.example.trabajo.supervisores.formulario.PendienteFragment;

public class SupervisorActivity extends AppCompatActivity implements AdvertenciaDialog.AdvertenciaDialogListener{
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
        setContentView(R.layout.activity_supervisor);

        // Inicializar el ViewModel
        ViewModelBase viewModelBase = new ViewModelProvider(this).get(ViewModelBase.class);

        if (getIntent().hasExtra("dniSupervisor") && getIntent().hasExtra("nombreSupervisor")) {
            dniSupervisor = getIntent().getStringExtra("dniSupervisor");
            nombreSupervisor = getIntent().getStringExtra("nombreSupervisor");
            Log.d("CompletarFormulario", "DNI: " + dniSupervisor + ", Nombre: " + nombreSupervisor);
        } else {
            Log.e("CompletarFormulario", "No se recibieron datos del supervisor");
            finish();
        }

        Button btnPendientes = findViewById(R.id.btnPendientes);
        Button btnAprobados = findViewById(R.id.btnAprobados);
        Button btnNormasSupervisor = findViewById(R.id.btnNormasSupervisor);

        // Cargar datos iniciales
        DataRepository.getInstance().loadLugaresTension(this, viewModelBase);

        btnPendientes.setOnClickListener(v -> cambiarFragmento(new PendienteFragment()));
        btnAprobados.setOnClickListener(v -> cambiarFragmento(new AprobadoFragment()));
        btnNormasSupervisor.setOnClickListener(v -> cambiarFragmento(new InfoSupervisorFragment()));

        AdvertenciaDialog advertenciaDialog = new AdvertenciaDialog(this);
        advertenciaDialog.showAdvertencia(this);

    }

    private void cambiarFragmento(Fragment fragment) {
        Bundle args = new Bundle();
        args.putString("dniSupervisor", dniSupervisor);
        args.putString("nombreSupervisor", nombreSupervisor);
        fragment.setArguments(args);

        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment).commit();
    }

    @Override
    public void onAdvertenciaOnClick(String resultado) {
        cambiarFragmento(new PendienteFragment());
    }

}
