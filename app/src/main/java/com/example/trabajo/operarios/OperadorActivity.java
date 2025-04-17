package com.example.trabajo.operarios;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trabajo.modelos.FormularioModelo;
import com.example.trabajo.R;
import com.example.trabajo.ViewModelBase;
import com.example.trabajo.dataset.DataRepository;
import com.example.trabajo.dialogs.AdvertenciaDialog;
import com.example.trabajo.operarios.formulario.FormularioFragment;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class OperadorActivity extends AppCompatActivity implements AdvertenciaDialog.AdvertenciaDialogListener {
    private RecyclerView recyclerView;
    private final List<FormularioModelo> formularioModelos = new ArrayList<>();
    private ViewModelBase viewModelBase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_operador);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        AdvertenciaDialog advertenciaDialog = new AdvertenciaDialog(this);
        advertenciaDialog.showAdvertencia(this);

        // Inicializar el ViewModel
        ViewModelOperador viewModelOperador = new ViewModelProvider(this).get(ViewModelOperador.class);
        viewModelBase = new ViewModelProvider(this).get(ViewModelBase.class);

        // Configurar el listener para LiveData
        viewModelOperador.getFragment().observe(this, dialogFragment -> {
            dialogFragment.show(getSupportFragmentManager(), "popup_fragment");
        });

        FloatingActionButton fabAgregarInspeccion = findViewById(R.id.fabAgregarInspeccion);
        fabAgregarInspeccion.setOnClickListener(v -> {
            FormularioFragment popupFragment = new FormularioFragment();
            popupFragment.show(getSupportFragmentManager(), "popup_fragment");
        });

        recyclerView = findViewById(R.id.rcvFormularios);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

    }

    private void cargarDatos() {
        DataRepository.getInstance().cargarOperadorFormularios(this, formularioModelos, recyclerView);
        DataRepository.getInstance().loadLugaresTension(this, viewModelBase);
    }

    @Override
    public void onAdvertenciaOnClick(String resultado) {
        cargarDatos();
    }


}