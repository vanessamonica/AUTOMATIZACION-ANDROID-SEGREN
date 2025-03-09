package com.example.trabajo;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.DocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class FiltrarFormulariosFragment extends Fragment {
    private Spinner spinnerEstacion, spinnerTension;
    private EditText etFecha;
    private Button btnFiltrar, btnGenerarReporte;
    private RecyclerView recyclerViewFormularios;
    private ApprovalFormularioAdapter adapter;
    private List<Formulario> formularioList;
    private FirebaseFirestore db;
    private Calendar calendario;

    public FiltrarFormulariosFragment() {
        // Constructor vacío
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState){
        View view = inflater.inflate(R.layout.fragment_filtrar_formularios, container, false);

        spinnerEstacion = view.findViewById(R.id.spinnerEstacion);
        spinnerTension = view.findViewById(R.id.spinnerTension);
        etFecha = view.findViewById(R.id.etFecha);
        btnFiltrar = view.findViewById(R.id.btnFiltrar);
        btnGenerarReporte = view.findViewById(R.id.btnGenerarReporte);
        recyclerViewFormularios = view.findViewById(R.id.recyclerViewFormularios);

        db = FirebaseFirestore.getInstance();
        formularioList = new ArrayList<>();
        adapter = new ApprovalFormularioAdapter(formularioList);
        recyclerViewFormularios.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewFormularios.setAdapter(adapter);

        calendario = Calendar.getInstance();
        etFecha.setFocusable(false);
        etFecha.setOnClickListener(v -> mostrarDatePicker());

        // Cargar las estaciones desde Firestore en el spinner
        cargarEstaciones();

        // Cuando se seleccione una estación, se cargan las tensiones correspondientes
        spinnerEstacion.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                String estacionSeleccionada = spinnerEstacion.getSelectedItem().toString();
                cargarTensiones(estacionSeleccionada);
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) { }
        });

        // Cargar inicialmente todos los formularios pendientes (sin aplicar filtros)
        cargarFormularios(null, null, null);

        btnFiltrar.setOnClickListener(v -> {
            String estacion = spinnerEstacion.getSelectedItem() != null ?
                    spinnerEstacion.getSelectedItem().toString() : null;
            String tension = spinnerTension.getSelectedItem() != null ?
                    spinnerTension.getSelectedItem().toString() : null;
            String fecha = etFecha.getText().toString().trim();
            if(fecha.isEmpty()) fecha = null;
            cargarFormularios(estacion, tension, fecha);
        });

        btnGenerarReporte.setOnClickListener(v -> {
            // Navegar al fragmento para generar reporte
            FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
            transaction.replace(R.id.fragment_container, new GenerarReporteFragment());
            transaction.addToBackStack(null);
            transaction.commit();
        });

        return view;
    }

    private void mostrarDatePicker(){
        DatePickerDialog dialog = new DatePickerDialog(getContext(),
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        calendario.set(year, month, dayOfMonth);
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                        etFecha.setText(sdf.format(calendario.getTime()));
                    }
                },
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void cargarEstaciones(){
        db.collection("lugares").get().addOnSuccessListener(querySnapshot -> {
            List<String> estaciones = new ArrayList<>();
            int count = querySnapshot.size();
            Toast.makeText(getContext(), "Estaciones encontradas: " + count, Toast.LENGTH_SHORT).show();
            for(DocumentSnapshot doc : querySnapshot.getDocuments()){
                String nombre = doc.getString("nombre");
                if(nombre != null){
                    estaciones.add(nombre);
                    // Log para depurar: Log.d("FiltrarFormFragment", "Estacion: " + nombre);
                }
            }
            if(estaciones.isEmpty()){
                Toast.makeText(getContext(), "No se encontraron estaciones en la colección 'lugares'", Toast.LENGTH_LONG).show();
            }
            ArrayAdapter<String> adapterEstaciones = new ArrayAdapter<>(getContext(),
                    android.R.layout.simple_spinner_item, estaciones);
            adapterEstaciones.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerEstacion.setAdapter(adapterEstaciones);
        }).addOnFailureListener(e -> {
            Toast.makeText(getContext(), "Error al cargar estaciones: " + e.getMessage(), Toast.LENGTH_LONG).show();
        });
    }

    private void cargarTensiones(String estacion){
        db.collection("lugares").whereEqualTo("nombre", estacion).get().addOnSuccessListener(querySnapshot -> {
            List<String> tensiones = new ArrayList<>();
            if(!querySnapshot.isEmpty()){
                DocumentSnapshot doc = querySnapshot.getDocuments().get(0);
                List<String> listTensiones = (List<String>) doc.get("voltajes");
                if(listTensiones != null){
                    tensiones.addAll(listTensiones);
                } else {
                    Toast.makeText(getContext(), "El documento no tiene el campo 'voltajes'", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(getContext(), "No se encontró la estación: " + estacion, Toast.LENGTH_SHORT).show();
            }
            if(tensiones.isEmpty()){
                Toast.makeText(getContext(), "No se encontraron tensiones para la estación seleccionada", Toast.LENGTH_SHORT).show();
            }
            ArrayAdapter<String> adapterTensiones = new ArrayAdapter<>(getContext(),
                    android.R.layout.simple_spinner_item, tensiones);
            adapterTensiones.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerTension.setAdapter(adapterTensiones);
        }).addOnFailureListener(e -> {
            Toast.makeText(getContext(), "Error al cargar tensiones: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void cargarFormularios(String estacion, String tension, String fecha) {
        Query query = db.collection("formularios")
                .whereEqualTo("aprobado", false);
        // Si se desea aplicar algún filtro, se añaden
        if (estacion != null) {
            query = query.whereEqualTo("lugar", estacion);
        }
        if (tension != null) {
            query = query.whereEqualTo("tension", tension);
        }
        if (fecha != null) {
            // Se asume que en Firestore el campo "fecha" se guarda en formato "yyyy-MM-dd"
            query = query.whereEqualTo("fecha", fecha);
        }

        query.get().addOnSuccessListener(querySnapshot -> {
            formularioList.clear();
            querySnapshot.forEach(documentSnapshot -> {
                Formulario formulario = documentSnapshot.toObject(Formulario.class);
                formulario.setId(documentSnapshot.getId());
                formularioList.add(formulario);
            });
            adapter.notifyDataSetChanged();
        });
    }
}
