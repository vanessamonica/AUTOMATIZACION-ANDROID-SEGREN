package com.example.trabajo;

// Importaciones comunes necesarias
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;
import com.example.trabajo.FormularioPathAdapter;

public class DetalleAprobacionFragment extends Fragment {

    private RecyclerView recyclerView;
    private FirebaseFirestore db;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_detalle_aprobacion, container, false);

        db = FirebaseFirestore.getInstance();
        recyclerView = view.findViewById(R.id.recyclerFormularios);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        cargarFormularios();

        return view;
    }

    // En DetalleAprobacionFragment.java
    private void cargarFormularios() {
        List<String> formulariosPaths = getArguments().getStringArrayList("formularios");
        List<Formulario> formularios = new ArrayList<>();
        List<Task<DocumentSnapshot>> tasks = new ArrayList<>();

        for(String path : formulariosPaths) {
            tasks.add(db.document(path).get());
        }

        Tasks.whenAllSuccess(tasks).addOnSuccessListener(documentSnapshots -> {
            for(Object doc : documentSnapshots) {
                DocumentSnapshot document = (DocumentSnapshot) doc;
                Formulario formulario = document.toObject(Formulario.class);
                if(formulario != null) {
                    formulario.setId(document.getId());
                    formularios.add(formulario);
                }
            }
            FormularioAdapter adapter = new FormularioAdapter(formularios, false, null, true);
            recyclerView.setAdapter(adapter);
        });
    }

}