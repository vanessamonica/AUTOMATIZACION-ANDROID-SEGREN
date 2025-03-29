package com.example.trabajo.supervisores.formulario;

import android.graphics.Color;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.example.trabajo.FormularioModelo;
import com.example.trabajo.R;
import com.example.trabajo.supervisores.adapters.AprobacionGrupoAdapter;
import com.example.trabajo.supervisores.adapters.FormularioAdapter;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldPath;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Map;


public class AprobadoFragment extends Fragment {
    private FirebaseFirestore db;
    private String dniSupervisor;
    private AprobacionGrupoAdapter aprobacionAdapter;
    private RecyclerView recyclerView;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            dniSupervisor = getArguments().getString("dniSupervisor");
        }
        db = FirebaseFirestore.getInstance();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_aprobado, container, false);

        recyclerView = view.findViewById(R.id.recyclerAprobados);
        aprobacionAdapter = new AprobacionGrupoAdapter(new ArrayList<>(), getContext());
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(aprobacionAdapter);

        cargarGruposAprobados();

        return view;
    }

    private void cargarGruposAprobados() {
        db.collection("aprobados_supervisor")
                .whereEqualTo("dni_supervisor", dniSupervisor)
                .orderBy("fecha_aprobacion", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Map<String, Object>> grupos = new ArrayList<>();
                    int totalDocumentos = querySnapshot.size();
                    int contador = 1;
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Map<String, Object> data = doc.getData();
                        data.put("numero_secuencia", totalDocumentos - contador + 1);
                        contador++;
                        com.google.firebase.Timestamp timestamp = (com.google.firebase.Timestamp) data.get("fecha_aprobacion");
                        if (timestamp != null) {
                            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                            data.put("fecha_aprobacion", sdf.format(timestamp.toDate()));
                        }
                        grupos.add(data);
                    }
                    aprobacionAdapter.actualizarDatos(grupos);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Error al cargar aprobaciones", Toast.LENGTH_SHORT).show();
                });
    }
}