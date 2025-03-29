package com.example.trabajo.supervisores.formulario;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trabajo.FormularioModelo;
import com.example.trabajo.R;
import com.example.trabajo.supervisores.adapters.AprobacionGrupoAdapter;
import com.example.trabajo.supervisores.adapters.FormularioAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ReporteCumplimientoFragment extends Fragment {
    private String dniSupervisor;
    private String nombreSupervisor;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            dniSupervisor = getArguments().getString("dniSupervisor");
            nombreSupervisor = getArguments().getString("nombreSupervisor");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_reporte_cumplimiento, container, false);

        Button btnPendientes = view.findViewById(R.id.btnPendientes);
        Button btnAprobados = view.findViewById(R.id.btnAprobados);

        cargarFragmentoInicial();

        btnPendientes.setOnClickListener(v -> cambiarFragmento(new PendienteFragment()));
        btnAprobados.setOnClickListener(v -> cambiarFragmento(new AprobadoFragment()));

        return view;
    }

    private void cargarFragmentoInicial() {
        cambiarFragmento(new PendienteFragment());
    }

    private void cambiarFragmento(Fragment fragment) {
        Bundle args = new Bundle();
        args.putString("dniSupervisor", dniSupervisor);
        args.putString("nombreSupervisor", nombreSupervisor);
        fragment.setArguments(args);

        getChildFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}