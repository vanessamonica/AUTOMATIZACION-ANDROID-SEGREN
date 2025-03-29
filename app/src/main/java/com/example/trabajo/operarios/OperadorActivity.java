package com.example.trabajo.operarios;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trabajo.Formulario;
import com.example.trabajo.R;
import com.example.trabajo.operarios.formulario.FormularioFragment;
import com.example.trabajo.operarios.historicos.HistoricosActivity;
import com.example.trabajo.supervisores.formulario.adapter.FormularioAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class OperadorActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private FormularioAdapter adapter;
    private FirebaseFirestore db;
    private List<Formulario> formularios = new ArrayList<>();
    private ViewModelOperador viewModelOperador;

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

        // Configurar el listener para LiveData
        viewModelOperador.getFragment().observe(this, dialogFragment -> {
            // Mostrar el mensaje en un Toast
            //Toast.makeText((Context) this, message, Toast.LENGTH_SHORT).show();
            dialogFragment.show(getSupportFragmentManager(), "popup_fragment");
        });

        FloatingActionButton fabAgregarInspeccion = findViewById(R.id.fabAgregarInspeccion);
        fabAgregarInspeccion.setOnClickListener(v -> {
            FormularioFragment popupFragment = new FormularioFragment();
            popupFragment.show(getSupportFragmentManager(), "popup_fragment");
        });


        recyclerView = findViewById(R.id.rcvFormularios);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        db = FirebaseFirestore.getInstance();
        cargarDatos();


    }

    private void cargarDatos() {
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(() -> {
            db.collectionGroup("formularios")
                    .orderBy("fechaCreacion", Query.Direction.DESCENDING) // Ordenar por fecha descendente
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            formularios.clear();
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                Formulario form = document.toObject(Formulario.class);
                                form.setId(document.getId());
                                formularios.add(form);
                            }
                            adapter = new FormularioAdapter(formularios, false, null, true);
                            recyclerView.setAdapter(adapter);
                        } else {
                            Toast.makeText(this, "Error al cargar datos", Toast.LENGTH_SHORT).show();
                        }
                    }).addOnFailureListener(error ->{
                        error.printStackTrace();
                    });
        });
    }

    private void handleQueryResult(QuerySnapshot querySnapshot) {
        // Lógica para manejar los resultados de la consulta
        System.out.println("Número de documentos encontrados: " + querySnapshot.size());
        querySnapshot.forEach(document -> {
            System.out.println("Datos: " + document.getData());
        });
    }

//    private void cargarDatos() {
//        db.collectionGroup("formularios")
//                .get()
//                .addOnCompleteListener(task -> {
//                    if (task.isSuccessful()) {
//                        formularios.clear();
//                        for (QueryDocumentSnapshot document : task.getResult()) {
//                            Formulario form = document.toObject(Formulario.class);
//                            form.setId(document.getId());
//                            formularios.add(form);
//                        }
//                        // Instanciar adaptador con null como listener
//                        adapter = new FormularioAdapter(formularios, false, null, true); // Modo aprobados
//                        recyclerView.setAdapter(adapter);
//                    } else {
//                        Toast.makeText(this, "Error al cargar datos", Toast.LENGTH_SHORT).show();
//                    }
//                });
//    }
}