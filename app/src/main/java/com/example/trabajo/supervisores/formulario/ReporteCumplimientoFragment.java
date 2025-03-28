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

import com.example.trabajo.Formulario;
import com.example.trabajo.R;
import com.example.trabajo.supervisores.formulario.adapter.AprobacionGrupoAdapter;
import com.example.trabajo.supervisores.formulario.adapter.FormularioAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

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
    private Button btnAprobados, btnPendientes;
    private FloatingActionButton fabFiltro;
    private Button btnGenerarReporte;

    private boolean mostrarCheckboxes = true;
    private int tabActivo = R.id.btnPendientes;
    private DocumentSnapshot lastVisible;
    private boolean isLoading = false;
    private boolean esModoAprobados = false;
    private FormularioAdapter formularioAdapter;
    private AprobacionGrupoAdapter aprobacionAdapter;
    private int totalAprobaciones;

    private final FormularioAdapter.OnFormularioSelectListener selectListener =
            new FormularioAdapter.OnFormularioSelectListener() {
                @Override
                public void onFormularioSelected(String formId, boolean selected) {
                    if (formId == null) return;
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
                    actualizarVisibilidadBotonReporte();
                }

                @Override
                public boolean isFormularioSelected(String formId) {
                    return selectedFormIds.contains(formId);
                }
            };

    private void actualizarVisibilidadBotonReporte() {
        if (btnGenerarReporte != null) {
            btnGenerarReporte.setVisibility(
                    !selectedFormIds.isEmpty() && !esModoAprobados
                            ? View.VISIBLE
                            : View.GONE
            );
        }
    }
    private Formulario findFormularioById(String id) {
        if (id == null) return null; // Añadir validación de null

        for (Formulario form : formularios) {
            if (form != null && form.getId() != null && form.getId().equals(id)) {
                return form;
            }
        }
        return null;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!esModoAprobados) {
            cargarFormulariosPendientes();
        }
        formularioAdapter.restaurarSelecciones(selectedFormIds);
        actualizarVisibilidadBotonReporte();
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

        inicializarVistas(view);
        configurarRecyclerView();
        configurarListeners();
        cargarDatosIniciales();

        return view;
    }

    private void inicializarVistas(View view) {
        recyclerView = view.findViewById(R.id.recyclerFormularios);
        fabFiltro = view.findViewById(R.id.fabFiltro);
        btnGenerarReporte = view.findViewById(R.id.btnGenerarReporte);
        btnPendientes = view.findViewById(R.id.btnPendientes);
        btnAprobados = view.findViewById(R.id.btnAprobados);
    }

    private void configurarRecyclerView() {
        // Inicialmente en pendientes: se muestran datos completos (checkbox activado)
        formularioAdapter = new FormularioAdapter(formularios, true, selectListener, false);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(formularioAdapter);

        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener(){
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                if (layoutManager == null) return;
                int visibleItemCount = layoutManager.getChildCount();
                int totalItemCount = layoutManager.getItemCount();
                int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();
            }
        });
    }

    private void configurarListeners() {
        fabFiltro.setOnClickListener(v -> mostrarDialogoFiltros());
        btnGenerarReporte.setOnClickListener(v -> generarReporte());
        btnPendientes.setOnClickListener(v -> {
            esModoAprobados = false;
            resaltarBotonActivo(btnPendientes);
            mostrarPendientes();
        });
        btnAprobados.setOnClickListener(v -> {
            esModoAprobados = true;
            resaltarBotonActivo(btnAprobados);
            mostrarAprobados();
        });
    }

    private void cargarDatosIniciales() {
        esModoAprobados = false;
        resaltarBotonActivo(btnPendientes);
        cargarFormulariosPendientes();

        // Inicializar el adapter si es necesario
        if (formularioAdapter == null) {
            formularioAdapter = new FormularioAdapter(formularios, true, selectListener, false);
        }
    }

    private void mostrarAprobados() {
        esModoAprobados = true;
        tabActivo = R.id.btnAprobados;
        mostrarCheckboxes = false;
        btnGenerarReporte.setVisibility(View.GONE);
        fabFiltro.setVisibility(View.GONE);

        // Inicializar el adapter de aprobados si es necesario
        if (aprobacionAdapter == null) {
            aprobacionAdapter = new AprobacionGrupoAdapter(new ArrayList<>(), getContext());
        }
        recyclerView.setAdapter(aprobacionAdapter); // Cambiar al adapter de aprobados

        cargarGruposAprobados();
        resaltarBotonActivo(btnAprobados);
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

    private void mostrarPendientes() {
        esModoAprobados = false;
        tabActivo = R.id.btnPendientes;
        mostrarCheckboxes = true;
        btnGenerarReporte.setVisibility(View.VISIBLE);
        fabFiltro.setVisibility(View.VISIBLE);

        // Resetear el adapter de pendientes
        recyclerView.setAdapter(formularioAdapter);
        formularioAdapter.setEsModoAprobados(false);
        formularioAdapter.setMostrarCheckboxes(true);

        resaltarBotonActivo(btnPendientes);
        formularioAdapter.restaurarSelecciones(selectedFormIds);
        actualizarVisibilidadBotonReporte();
    }

    private void resaltarBotonActivo(Button botonActivo) {
        int colorActivo = ContextCompat.getColor(requireContext(), R.color.primary_color);
        int colorInactivo = ContextCompat.getColor(requireContext(), android.R.color.darker_gray);
        btnPendientes.setTextColor(botonActivo == btnPendientes ? colorActivo : colorInactivo);
        btnAprobados.setTextColor(botonActivo == btnAprobados ? colorActivo : colorInactivo);
    }
    private void actualizarAdapter() {
        formularioAdapter.setMostrarCheckboxes(true);
        formularioAdapter.setEsModoAprobados(false);
        formularioAdapter.notifyDataSetChanged();
    }
    private void cargarFormulariosAprobados() {
        lastVisible = null;
        formularios.clear();
        formularioAdapter.notifyDataSetChanged();

        db.collection("formularios")
                .whereEqualTo("aprobado", true)
                .orderBy("fecha", Query.Direction.ASCENDING)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!isAdded()) return;
                    procesarResultados(querySnapshot, "No hay formularios aprobados");
                }).addOnFailureListener(e -> {
                    if (isAdded()) {
                        Toast.makeText(getContext(), "Error al cargar aprobados", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void cargarFormulariosPendientes() {
        Query query = db.collection("formularios")
                .whereEqualTo("aprobado", false)
                .orderBy("fecha", Query.Direction.DESCENDING);

        query.get().addOnSuccessListener(querySnapshot -> {
            formularios.clear();
            for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                Formulario form = doc.toObject(Formulario.class);
                if (form != null) {
                    form.setId(doc.getId());
                    form.setRef(doc.getReference());
                    formularios.add(form);
                }
            }
            formularioAdapter.restaurarSelecciones(selectedFormIds); // Restaurar selecciones
            formularioAdapter.notifyDataSetChanged();
        });
    }

    private void cargarMasFormularios() {
        if (isLoading || lastVisible == null) return;
        isLoading = true;

        // Usar la misma referencia de Firestore para ambos modos
        Query nextQuery = db.collection("formularios")
                .whereEqualTo("aprobado", esModoAprobados) // Simplificado
                .orderBy("fecha", Query.Direction.DESCENDING)
                .startAfter(lastVisible);
        nextQuery.get().addOnSuccessListener(querySnapshot -> {
            isLoading = false;
            if (!isAdded()) return;
            if (!querySnapshot.isEmpty()) {
                lastVisible = querySnapshot.getDocuments().get(querySnapshot.size() - 1);
                formularios.addAll(querySnapshot.toObjects(Formulario.class));
                formularioAdapter.notifyDataSetChanged();
            }
        }).addOnFailureListener(e -> {
            isLoading = false;
            if (isAdded()) {
                Toast.makeText(getContext(), "Error al cargar más datos", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void procesarResultados(QuerySnapshot querySnapshot, String mensajeVacio) {
        formularios.clear();
        for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
            Formulario form = doc.toObject(Formulario.class);
            if (form != null) {
                form.setId(doc.getId()); // Solo el ID, no doc.getReference().getPath()
                form.setRef(doc.getReference());
                formularios.add(form);
            }
        }
        formularioAdapter.restaurarSelecciones(selectedFormIds);
        if (esModoAprobados) {
            aprobacionAdapter.notifyDataSetChanged();
        } else {
            formularioAdapter.notifyDataSetChanged();
        } // Notificar al adaptador aquí

        if (formularios.isEmpty() && isAdded()) {
            Toast.makeText(getContext(), mensajeVacio, Toast.LENGTH_SHORT).show();
        }
        actualizarVisibilidadBotonReporte();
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
        // Resetear estado de paginación
        lastVisible = null;
        formularios.clear();
        formularioAdapter.notifyDataSetChanged();

        db.collection("formularios")
                .whereEqualTo("aprobado", false)
                .orderBy("fecha", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!isAdded()) return;
                    procesarResultados(querySnapshot, "No hay formularios pendientes");
                })
                .addOnFailureListener(e -> {
                    if (isAdded()) {
                        Toast.makeText(requireContext(), "Error al cargar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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
        Query query = db.collection("formularios")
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
                if (form != null) {
                    form.setId(doc.getId()); // <--- Usar doc.getId() en lugar de getReference().getPath()
                    form.setRef(doc.getReference());
                    formularios.add(form);
                }
            }
            formularioAdapter.restaurarSelecciones(selectedFormIds); // <--- Restaurar ANTES de notificar
            formularioAdapter.notifyDataSetChanged();

            if (formularios.isEmpty() && isAdded()) {
                Toast.makeText(getContext(), "No hay formularios pendientes", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e -> {
            if (isAdded()) {
                Toast.makeText(getContext(), "Error al cargar formularios", Toast.LENGTH_SHORT).show();
            }
        });
    }
    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putStringArrayList("selectedFormIds", new ArrayList<>(selectedFormIds));
    }

    @Override
    public void onViewStateRestored(@Nullable Bundle savedInstanceState) {
        super.onViewStateRestored(savedInstanceState);
        if (savedInstanceState != null) {
            selectedFormIds = savedInstanceState.getStringArrayList("selectedFormIds");
            formularioAdapter.restaurarSelecciones(selectedFormIds);
            actualizarVisibilidadBotonReporte();
        }
    }
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (filtroDialog != null && filtroDialog.isShowing()) {
            filtroDialog.dismiss();
        }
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
                .addToBackStack("generar_reporte") // Añadir al back stack
                .commit();
    }
}