package com.example.trabajo;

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
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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

    private FirebaseFirestore db;
    private FormularioAdapter adapter;
    private List<Formulario> formularios = new ArrayList<>();
    private List<String> selectedFormIds = new ArrayList<>();
    private Map<String, Formulario> formulariosSeleccionados = new HashMap<>();
    private Map<String, String> lugaresMapping = new HashMap<>();

    // Views
    private RecyclerView recyclerView;
    private Calendar calendario;
    private String dniSupervisor;
    private String nombreSupervisor;
    private AutoCompleteTextView spSubestacionDialog;
    private AutoCompleteTextView spTensionDialog;
    private EditText etFechaDialog;
    private AlertDialog filtroDialog;

    private FormularioAdapter.OnFormularioSelectListener selectListener =
            new FormularioAdapter.OnFormularioSelectListener() {
                @Override
                public void onFormularioSelected(String formId, boolean selected) {
                    if (selected) {
                        if (!selectedFormIds.contains(formId)) {
                            selectedFormIds.add(formId);
                        }
                        Formulario form = findFormularioById(formId);
                        if (form != null) {
                            formulariosSeleccionados.put(formId, form);
                        }
                    } else {
                        selectedFormIds.remove(formId);
                        formulariosSeleccionados.remove(formId);
                    }
                }

                @Override
                public boolean isFormularioSelected(String formId) {
                    return selectedFormIds.contains(formId);
                }
            };

    private Formulario findFormularioById(String id) {
        for (Formulario form : formularios) {
            if (form.getId().equals(id)) {
                return form;
            }
        }
        return null;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            dniSupervisor = getArguments().getString("dniSupervisor");
            nombreSupervisor = getArguments().getString("nombreSupervisor");
            Log.d("ReporteCumplimiento", "DNI: " + dniSupervisor + ", Nombre: " + nombreSupervisor);
        }
        db = FirebaseFirestore.getInstance();
        calendario = Calendar.getInstance();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_reporte_cumplimiento, container, false);

        FloatingActionButton fabFiltro = view.findViewById(R.id.fabFiltro);
        fabFiltro.setOnClickListener(v -> mostrarDialogoFiltros());

        recyclerView = view.findViewById(R.id.recyclerFormularios);
        Button btnGenerarReporte = view.findViewById(R.id.btnGenerarReporte);

        adapter = new FormularioAdapter(formularios, true, selectListener);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        btnGenerarReporte.setOnClickListener(v -> generarReporte());
        cargarTodos();

        return view;
    }

    private void mostrarDialogoFiltros() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_filtro, null);

        spSubestacionDialog = dialogView.findViewById(R.id.spSubestacionDialog);
        spTensionDialog = dialogView.findViewById(R.id.spTensionDialog);
        etFechaDialog = dialogView.findViewById(R.id.etFechaFiltroDialog);
        Button btnAplicar = dialogView.findViewById(R.id.btnAplicarFiltro);

        spSubestacionDialog.setOnItemClickListener((parent, v, position, id) -> {
            String nombreSubestacion = parent.getItemAtPosition(position).toString();
            String idSubestacion = nombreSubestacion.equalsIgnoreCase("Todos") ? null : lugaresMapping.get(nombreSubestacion);
            actualizarTensionesDialog(idSubestacion);
        });

        etFechaDialog.setOnClickListener(v -> mostrarDatePickerDialog());
        btnAplicar.setOnClickListener(v -> aplicarFiltrosDesdeDialogo());

        cargarSubestacionesDialog();

        builder.setView(dialogView);
        filtroDialog = builder.create();
        filtroDialog.show();
    }

    private void cargarSubestacionesDialog() {
        db.collection("lugares").get().addOnSuccessListener(querySnapshot -> {
            List<String> subestaciones = new ArrayList<>();
            subestaciones.add("Todos");
            for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                String nombre = capitalizeWords(doc.getId());
                subestaciones.add(nombre);
                lugaresMapping.put(nombre, doc.getId());
            }
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    requireContext(),
                    android.R.layout.simple_dropdown_item_1line,
                    subestaciones
            );
            spSubestacionDialog.setAdapter(adapter);
            cargarTodasTensiones();
        });
    }

    private void actualizarTensionesDialog(String idSubestacion) {
        if (idSubestacion != null) {
            db.collection("lugares").document(idSubestacion)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            List<String> tensiones = (List<String>) documentSnapshot.get("voltajes");
                            List<String> opciones = new ArrayList<>();
                            opciones.add("Todos");
                            if (tensiones != null) opciones.addAll(tensiones);

                            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                    requireContext(),
                                    android.R.layout.simple_dropdown_item_1line,
                                    opciones
                            );
                            spTensionDialog.setAdapter(adapter);
                        }
                    });
        } else {
            db.collection("lugares")
                    .get()
                    .addOnSuccessListener(querySnapshot -> {
                        java.util.Set<String> tensionesSet = new java.util.HashSet<>();
                        for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                            List<String> tensiones = (List<String>) doc.get("voltajes");
                            if (tensiones != null) tensionesSet.addAll(tensiones);
                        }
                        List<String> opciones = new ArrayList<>();
                        opciones.add("Todos");
                        opciones.addAll(tensionesSet);
                        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                requireContext(),
                                android.R.layout.simple_dropdown_item_1line,
                                opciones
                        );
                        spTensionDialog.setAdapter(adapter);
                    });
        }
    }
    private void cargarTodasTensiones() {
        db.collection("lugares")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    Set<String> tensionesSet = new HashSet<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        List<String> tensiones = (List<String>) doc.get("voltajes");
                        if (tensiones != null) tensionesSet.addAll(tensiones);
                    }
                    List<String> opciones = new ArrayList<>(tensionesSet);
                    opciones.add(0, "Todos");

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            requireContext(),
                            android.R.layout.simple_dropdown_item_1line,
                            opciones
                    );
                    spTensionDialog.setAdapter(adapter);
                });
    }
    private void mostrarDatePickerDialog() {
        DatePickerDialog dialog = new DatePickerDialog(requireActivity(),
                (view, year, month, dayOfMonth) -> {
                    calendario.set(year, month, dayOfMonth);
                    SimpleDateFormat sdf = new SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy", new Locale("es", "ES"));
                    etFechaDialog.setText(sdf.format(calendario.getTime()));
                },
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void aplicarFiltrosDesdeDialogo() {
        String subestacion = spSubestacionDialog.getText().toString().trim();
        String tension = spTensionDialog.getText().toString().trim();
        String fecha = etFechaDialog.getText().toString().trim();

        subestacion = ("Todos".equalsIgnoreCase(subestacion) || subestacion.isEmpty()) ? null : subestacion;
        tension = ("Todos".equalsIgnoreCase(tension) || tension.isEmpty()) ? null : tension;
        fecha = (fecha.isEmpty()) ? null : fecha;

        cargarFormularios(subestacion, tension, fecha);

        if (filtroDialog != null && filtroDialog.isShowing()) {
            filtroDialog.dismiss();
        }
        Toast.makeText(requireContext(), "Filtrando...", Toast.LENGTH_SHORT).show();
    }

    private void cargarTodos() {
        db.collectionGroup("formularios")
                .whereEqualTo("aprobado", false)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!isAdded()) return;
                    formularios.clear();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Formulario form = doc.toObject(Formulario.class);
                        form.setId(doc.getReference().getPath());
                        form.setRef(doc.getReference());
                        formularios.add(form);
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    if (isAdded()) {
                        Toast.makeText(requireContext(), "Error al cargar formularios", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private String capitalizeWords(String input) {
        if (input == null || input.isEmpty()) return input;
        return Arrays.stream(input.split("_"))
                .map(word -> word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase())
                .collect(Collectors.joining(" "));
    }

    private void cargarFormularios(String subestacion, String tension, String fecha) {
        Query query = db.collectionGroup("formularios")
                .whereEqualTo("aprobado", false);

        if (subestacion != null) {
            query = query.whereEqualTo("lugar", lugaresMapping.get(subestacion));
        }
        if (tension != null) {
            query = query.whereEqualTo("tension", tension);
        }
        if (fecha != null) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy", new Locale("es", "ES"));
                Date fechaFiltro = sdf.parse(fecha);
                Calendar cal = Calendar.getInstance();
                cal.setTime(fechaFiltro);
                cal.set(Calendar.HOUR_OF_DAY, 0);
                cal.set(Calendar.MINUTE, 0);
                Date startDate = cal.getTime();
                cal.set(Calendar.HOUR_OF_DAY, 23);
                cal.set(Calendar.MINUTE, 59);
                Date endDate = cal.getTime();
                query = query.whereGreaterThanOrEqualTo("fecha", startDate)
                        .whereLessThanOrEqualTo("fecha", endDate);
            } catch (Exception e) {
                Toast.makeText(getContext(), "Formato de fecha inválido", Toast.LENGTH_SHORT).show();
                return;
            }
        }
        query.get().addOnSuccessListener(querySnapshot -> {
            if (!isAdded()) return;

            formularios.clear();
            for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                Formulario form = doc.toObject(Formulario.class);
                form.setId(doc.getReference().getPath());
                form.setRef(doc.getReference());
                formularios.add(form);
            }

            adapter.notifyDataSetChanged();

            if (formularios.isEmpty() && isAdded()) {
                Toast.makeText(requireContext(), "No hay formularios pendientes", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e -> {
            if (isAdded()) {
                Toast.makeText(requireContext(), "Error al cargar formularios", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void generarReporte() {
        if (selectedFormIds.isEmpty()) {
            Toast.makeText(getContext(), "Seleccione al menos un formulario", Toast.LENGTH_SHORT).show();
            return;
        }
        GenerarReporteFragment fragment = new GenerarReporteFragment();
        Bundle args = new Bundle();
        args.putStringArrayList("formIds", new ArrayList<>(selectedFormIds));
        args.putString("dniSupervisor", dniSupervisor);
        args.putString("nombreSupervisor", nombreSupervisor);
        fragment.setArguments(args);
        getActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
    }
}