package com.example.trabajo.supervisores.formulario;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trabajo.R;
import com.example.trabajo.dataset.DataRepository;
import com.example.trabajo.supervisores.adapters.AprobacionGrupoAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


public class AprobadoFragment extends Fragment {
//    private FirebaseFirestore db;
    private String dniSupervisor;
    private AprobacionGrupoAdapter aprobacionAdapter;
    private RecyclerView recyclerView;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            dniSupervisor = getArguments().getString("dniSupervisor");
        }
//        db = FirebaseFirestore.getInstance();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_aprobado, container, false);

        recyclerView = view.findViewById(R.id.recyclerAprobados);
        aprobacionAdapter = new AprobacionGrupoAdapter(new ArrayList<>(), getContext());
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(aprobacionAdapter);

        cargarReporteFormularioAprobados();

        return view;
    }

    private void cargarReporteFormularioAprobados() {
        DataRepository.getInstance().cargarReporteFormularioAprobados(getContext(), dniSupervisor, new DataRepository.OnReporteFormularioAprobadoListener() {
            @Override
            public void onSuccess(List<Map<String, Object>> resultReporteAprobados) {
                aprobacionAdapter.actualizarDatos(resultReporteAprobados);
            }

            @Override
            public void onError(String errorMessage) {
                Toast.makeText(getContext(), "Error al cargar: " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }
//    private void cargarReporteFormularioAprobados() {
//        ProgressDialogManager.getInstance().showProgressDialog(getContext(), "Cargando datos ...");
//        db.collection("reportes")
//                .whereEqualTo("dni_supervisor", dniSupervisor)
//                .orderBy("fecha", Query.Direction.DESCENDING)
//                .get()
//                .addOnSuccessListener(querySnapshot -> {
//                    List<Map<String, Object>> grupos = new ArrayList<>();
//                    int totalDocumentos = querySnapshot.size();
//                    int contador = 1;
//
//                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
//                        Map<String, Object> data = doc.getData();
//                        data.put("numero_secuencia", totalDocumentos - contador + 1);
//                        contador++;
//                        data.put("fecha_aprobacion", CalendarUtils.timestampToString((com.google.firebase.Timestamp) data.get("fecha")));
//                        grupos.add(data);
//                    }
//                    aprobacionAdapter.actualizarDatos(grupos);
//                    ProgressDialogManager.getInstance().dismissProgressDialog();
//                })
//                .addOnFailureListener(e -> {
//                    Log.d("AprobadoFragment", e.getMessage());
//                    ProgressDialogManager.getInstance().dismissProgressDialog();
//                    Toast.makeText(getContext(), "Error al cargar aprobaciones: " + e.getMessage(), Toast.LENGTH_SHORT).show();
//                });
//    }

}