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

import com.example.trabajo.FormularioModelo;
import com.example.trabajo.R;
import com.example.trabajo.ViewModelBase;
import com.example.trabajo.dataset.DataRepository;
import com.example.trabajo.operarios.formulario.FormularioFragment;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class OperadorActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private FormOperadorAdapter adapter;
    private List<FormularioModelo> formularioModelos = new ArrayList<>();
    private ViewModelOperador viewModelOperador;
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

        // Inicializar el ViewModel
        viewModelOperador = new ViewModelProvider(this).get(ViewModelOperador.class);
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

        cargarDatos();

    }

    private void cargarDatos() {
        DataRepository.getInstance().cargarOperadorFormularios(this, formularioModelos, recyclerView);
        DataRepository.getInstance().loadLugaresTension(this, viewModelBase);
    }
//    private void cargarDatos() {
//        ExecutorService executorService = Executors.newSingleThreadExecutor();
//        executorService.execute(() -> {
//            ProgressDialogManager.getInstance().showProgressDialog(this, "Cargando datos ...");
//            db.collection("formularios")
//                    .orderBy("fechaCreacion", Query.Direction.DESCENDING) // Ordenar por fecha descendente
//                    .get()
//                    .addOnCompleteListener(task -> {
//                        if (task.isSuccessful()) {
//                            formularioModelos.clear();
//                            for (QueryDocumentSnapshot document : task.getResult()) {
//                                FormularioModelo form = document.toObject(FormularioModelo.class);
//                                form.setId(document.getId());
//                                formularioModelos.add(form);
//                            }
//                            adapter = new FormularioAdapter(formularioModelos, false, null, true);
//                            recyclerView.setAdapter(adapter);
//                        } else {
//                            Toast.makeText(this, "Error al cargar datos", Toast.LENGTH_SHORT).show();
//                        }
//                        ProgressDialogManager.getInstance().dismissProgressDialog();
//                    }).addOnFailureListener(error -> {
//                        error.printStackTrace();
//                        ProgressDialogManager.getInstance().dismissProgressDialog();
//                    });
//        });
//    }

//    private void handleQueryResult(QuerySnapshot querySnapshot) {
//        // Lógica para manejar los resultados de la consulta
//        System.out.println("Número de documentos encontrados: " + querySnapshot.size());
//        querySnapshot.forEach(document -> {
//            System.out.println("Datos: " + document.getData());
//        });
//    }

}