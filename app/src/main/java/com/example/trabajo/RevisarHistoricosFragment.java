package com.example.trabajo;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class RevisarHistoricosFragment extends Fragment {

    private RecyclerView recyclerView;
    private AprobacionesAdapter adapter;
    private FirebaseFirestore db;
    private String dniSupervisor;

    public RevisarHistoricosFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            dniSupervisor = getArguments().getString("dniSupervisor");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_revisar_historicos, container, false);

        db = FirebaseFirestore.getInstance();
        recyclerView = view.findViewById(R.id.recyclerAprobaciones);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        cargarAprobaciones();

        return view;
    }

    private void cargarAprobaciones() {
        db.collection("aprobados_supervisor")
                .whereEqualTo("dni_supervisor", dniSupervisor)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Aprobacion> aprobaciones = new ArrayList<>();
                    for (QueryDocumentSnapshot document : querySnapshot) {
                        Aprobacion aprobacion = document.toObject(Aprobacion.class);
                        aprobacion.setId(document.getId());
                        aprobaciones.add(aprobacion);
                    }
                    adapter = new AprobacionesAdapter(aprobaciones, this);
                    recyclerView.setAdapter(adapter);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Error al cargar datos", Toast.LENGTH_SHORT).show();
                });
    }
}