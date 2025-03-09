package com.example.trabajo;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

public class CompletarFormularioFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_completar_formulario, container, false);

        Button btnEpp = view.findViewById(R.id.btnEppEspecifico);
        Button btnReporte = view.findViewById(R.id.btnReporteCumplimiento);

        btnReporte.setOnClickListener(v -> {
            Fragment fragment = new ReporteCumplimientoFragment();
            getActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit();
        });

        return view;
    }
}
