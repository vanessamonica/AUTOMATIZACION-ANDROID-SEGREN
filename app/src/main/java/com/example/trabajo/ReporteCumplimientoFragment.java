package com.example.trabajo;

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
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.WriteBatch;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class ReporteCumplimientoFragment extends Fragment {

    private FirebaseFirestore db;
    private FormularioAdapter adapter;
    private List<Formulario> formularios = new ArrayList<>();
    private List<String> selectedFormIds = new ArrayList<>();
    // Mapa para guardar los formularios seleccionados (id -> formulario)
    private Map<String, Formulario> formulariosSeleccionados = new HashMap<>();
    private Map<String, String> lugaresMapping = new HashMap<>();

    // Views
    private AutoCompleteTextView spSubestacion, spTension;
    private EditText etFecha;
    private RecyclerView recyclerView;
    private Calendar calendario;
    private String dniSupervisor;
    private String nombreSupervisor;

    // Listener único para la selección de formularios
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

    // Método auxiliar para buscar un formulario en la lista actual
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
        // Recuperar datos del supervisor del Bundle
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
        db = FirebaseFirestore.getInstance();
        calendario = Calendar.getInstance();

        // Inicializar vistas
        spSubestacion = view.findViewById(R.id.spSubestacion);
        spSubestacion.setOnItemClickListener((parent, v, position, id) -> {
            String nombreSubestacion = parent.getItemAtPosition(position).toString();
            String idSubestacion = nombreSubestacion.equalsIgnoreCase("Todos")
                    ? null
                    : lugaresMapping.get(nombreSubestacion);
            actualizarTensiones(idSubestacion);
        });
        spTension = view.findViewById(R.id.spTension);
        etFecha = view.findViewById(R.id.etFechaFiltro);

        Button btnFiltrar = view.findViewById(R.id.btnFiltrar);
        recyclerView = view.findViewById(R.id.recyclerFormularios);
        Button btnGenerarReporte = view.findViewById(R.id.btnGenerarReporte);

        // Crear adaptador en modo selección y asignar el listener
        adapter = new FormularioAdapter(formularios, true, selectListener);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);
        cargarSubestaciones();

        // Configurar listeners para filtros y fecha
        etFecha.setOnClickListener(v -> mostrarDatePicker());
        btnFiltrar.setOnClickListener(v -> aplicarFiltros());
        btnGenerarReporte.setOnClickListener(v -> generarReporte());

        // Carga inicial: mostrar TODOS los formularios pendientes
        cargarTodos();
        return view;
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

    private void cargarSubestaciones() {
        db.collection("lugares")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!isAdded()) return;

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
                    spSubestacion.setAdapter(adapter);
                })
                .addOnFailureListener(e -> {
                    if (isAdded()) {
                        Toast.makeText(requireContext(), "Error cargando subestaciones", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void actualizarTensiones(String idSubestacion) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        if (idSubestacion != null) {
            // Se carga la tensión solo de la subestación seleccionada
            db.collection("lugares").document(idSubestacion)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (!isAdded()) return;
                        if (documentSnapshot.exists()) {
                            List<String> tensiones = (List<String>) documentSnapshot.get("voltajes");
                            List<String> opciones = new ArrayList<>();
                            opciones.add("Todos");
                            if (tensiones != null) {
                                opciones.addAll(tensiones);
                            }
                            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                    requireContext(),
                                    android.R.layout.simple_dropdown_item_1line,
                                    opciones
                            );
                            spTension.setAdapter(adapter);
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(requireContext(), "Error cargando tensiones", Toast.LENGTH_SHORT).show();
                    });
        } else {
            // No se seleccionó subestación, se consultan todos los documentos de "lugares" para juntar todas las tensiones
            db.collection("lugares")
                    .get()
                    .addOnSuccessListener(querySnapshot -> {
                        if (!isAdded()) return;
                        // Usamos un Set para evitar duplicados
                        java.util.Set<String> tensionesSet = new java.util.HashSet<>();
                        for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                            List<String> tensiones = (List<String>) doc.get("voltajes");
                            if (tensiones != null) {
                                tensionesSet.addAll(tensiones);
                            }
                        }
                        List<String> opciones = new ArrayList<>();
                        opciones.add("Todos");
                        opciones.addAll(tensionesSet);
                        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                requireContext(),
                                android.R.layout.simple_dropdown_item_1line,
                                opciones
                        );
                        spTension.setAdapter(adapter);
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(requireContext(), "Error cargando tensiones", Toast.LENGTH_SHORT).show();
                    });
        }
    }



    private String capitalizeWords(String input) {
        if (input == null || input.isEmpty()) return input;
        return Arrays.stream(input.split("_"))
                .map(word -> word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase())
                .collect(Collectors.joining(" "));
    }

    // Método para aplicar filtros manualmente
    private void aplicarFiltros() {
        String subestacion = spSubestacion.getText().toString().trim();
        String tension = spTension.getText().toString().trim();
        String fecha = etFecha.getText().toString().trim();

        // Convertir "Todos" o cadena vacía a null para que no se aplique ese filtro
        subestacion = ("Todos".equalsIgnoreCase(subestacion) || subestacion.isEmpty()) ? null : subestacion;
        tension = ("Todos".equalsIgnoreCase(tension) || tension.isEmpty()) ? null : tension;
        fecha = (fecha.isEmpty()) ? null : fecha;

        cargarFormularios(subestacion, tension, fecha);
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

            List<Formulario> nuevosFormularios = new ArrayList<>();
            for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                Formulario form = doc.toObject(Formulario.class);
                form.setId(doc.getReference().getPath());
                form.setRef(doc.getReference());
                nuevosFormularios.add(form);
            }
            formularios.clear();
            formularios.addAll(nuevosFormularios);
            if (formularios.isEmpty() && isAdded()) {
                Toast.makeText(requireContext(), "No hay formularios pendientes", Toast.LENGTH_SHORT).show();
            }
            adapter.notifyDataSetChanged();
        }).addOnFailureListener(e -> {
            if (isAdded()) {
                Toast.makeText(requireContext(), "Error al cargar formularios", Toast.LENGTH_SHORT).show();
            }
        });
    }


    // Método para obtener el formulario seleccionado (desde el mapa)
    private Formulario obtenerFormularioSeleccionado(String id) {
        return formulariosSeleccionados.get(id);
    }

    private void mostrarDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(requireActivity(),
                (view, year, month, dayOfMonth) -> {
                    calendario.set(year, month, dayOfMonth);
                    SimpleDateFormat sdf = new SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy", new Locale("es", "ES"));
                    etFecha.setText(sdf.format(calendario.getTime()));
                },
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH));
        dialog.setTitle("Seleccione la fecha");
        dialog.show();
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
