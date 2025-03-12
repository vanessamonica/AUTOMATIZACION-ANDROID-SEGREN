package com.example.trabajo;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

public class CompletarFormularioFragment extends Fragment {
    private String dniSupervisor;
    private String nombreSupervisor;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Recupera los datos del Bundle
        if (getArguments() != null) {
            dniSupervisor = getArguments().getString("dniSupervisor");
            nombreSupervisor = getArguments().getString("nombreSupervisor");
            Log.d("CompletarForm", "DNI: " + dniSupervisor + ", Nombre: " + nombreSupervisor);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_completar_formulario, container, false);
        Button btnReporte = view.findViewById(R.id.btnReporteCumplimiento);

        btnReporte.setOnClickListener(v -> {
            ReporteCumplimientoFragment fragment = new ReporteCumplimientoFragment();
            Bundle args = new Bundle();
            args.putString("dniSupervisor", dniSupervisor);
            args.putString("nombreSupervisor", nombreSupervisor);
            fragment.setArguments(args);
            FragmentTransaction transaction = getActivity().getSupportFragmentManager().beginTransaction();
            transaction.replace(R.id.fragment_container, fragment);
            transaction.addToBackStack(null);
            transaction.commit();
        });

        return view;
    }
}
