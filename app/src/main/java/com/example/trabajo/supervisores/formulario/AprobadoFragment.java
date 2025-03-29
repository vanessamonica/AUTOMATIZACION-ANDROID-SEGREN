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
    private AprobacionGrupoAdapter aprobacionAdapter;
    private RecyclerView rcvAprobados;
    // Datos del supervisor recibidos en el Bundle
    private String dniSupervisor;
    private String nombreSupervisor;
    private static final String ARG_PARAM1 = "dniSupervisor";
    private static final String ARG_PARAM2 = "nombreSupervisor";

    // Lista local para guardar los formularios aprobados (con sus DocumentReferences)
    private List<FormularioModelo> aprobadosList = new ArrayList<>();

    public AprobadoFragment() {
        // Required empty public constructor
    }


    public static AprobadoFragment newInstance(String dniSupervisor, String nombreSupervisor) {
        AprobadoFragment fragment = new AprobadoFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, dniSupervisor);
        args.putString(ARG_PARAM2, nombreSupervisor);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            dniSupervisor = getArguments().getString("dniSupervisor");
            nombreSupervisor = getArguments().getString("nombreSupervisor");
            // Logs para verificar valores
            Log.d("GenerarReporte", "DNI recibido: " + dniSupervisor);
            Log.d("GenerarReporte", "Nombre recibido: " + nombreSupervisor);
        }
        db = FirebaseFirestore.getInstance();

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_aprobado, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rcvAprobados = view.findViewById(R.id.rcvAprobados);
        // Inicializar el adapter de aprobados si es necesario
        if (aprobacionAdapter == null) {
            aprobacionAdapter = new AprobacionGrupoAdapter(new ArrayList<>(), getContext());
        }
        rcvAprobados.setAdapter(aprobacionAdapter); // Cambiar al adapter de aprobados

        cargarGruposAprobados();
    }

    private void cargarGruposAprobados() {
        db.collection("aprobados_supervisor")
                .whereEqualTo("dni_supervisor", dniSupervisor)
                .orderBy("fecha_aprobacion", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Map<String, Object>> grupos = new ArrayList<>();
                    int totalDocumentos = querySnapshot.size();
                    int contador = 1; // Iniciar desde 1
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