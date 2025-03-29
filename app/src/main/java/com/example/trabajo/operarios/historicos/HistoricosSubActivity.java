package com.example.trabajo.operarios.historicos;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trabajo.Formulario;
import com.example.trabajo.supervisores.formulario.adapter.FormularioAdapter;
import com.example.trabajo.R;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class HistoricosSubActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FormularioAdapter adapter;
    private FirebaseFirestore db;
    private List<Formulario> formularios = new ArrayList<>();
    private String subestacion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historicos_sub);

        subestacion = getIntent().getStringExtra("subestacion");

        recyclerView = findViewById(R.id.recyclerHistoricosSub);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        db = FirebaseFirestore.getInstance();
        cargarDatos();
    }

    private void cargarDatos() {
        db.collection("formularios")
                .orderBy("fecha", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        formularios.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Formulario form = document.toObject(Formulario.class);
                            form.setId(document.getId());
                            formularios.add(form);
                        }
                        // Usar null como listener
                        adapter = new FormularioAdapter(formularios, false, null, true); // Modo aprobados
                        recyclerView.setAdapter(adapter);
                    } else {
                        Toast.makeText(HistoricosSubActivity.this, "Error al cargar datos", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
