package com.example.trabajo.supervisores.formulario;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trabajo.modelos.FormularioModelo;
import com.example.trabajo.R;
import com.example.trabajo.ViewModelBase;
import com.example.trabajo.dataset.DataRepository;
import com.example.trabajo.modelos.DateNumberModel;
import com.example.trabajo.supervisores.ViewModelSupervisor;
import com.example.trabajo.supervisores.adapters.AprobacionGrupoAdapter;
import com.example.trabajo.supervisores.adapters.FormPendienteAdapter;
import com.example.trabajo.supervisores.adapters.FormularioAdapter;
import com.example.trabajo.utils.CalendarUtils;
import com.example.trabajo.utils.ProgressDialogManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class PendienteFragment extends Fragment {
    private FirebaseFirestore db;
    private List<FormularioModelo> formularioModelos = new ArrayList<>();
    private List<String> selectedFormIds = new ArrayList<>();
    private Map<String, FormularioModelo> formulariosSeleccionados = new HashMap<>();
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
    //    private Button btnAprobados, btnPendientes;
    private FloatingActionButton fabFiltro;
    private Button btnGenerarReporte;
    private boolean mostrarCheckboxes = true;
    private int tabActivo = R.id.btnPendientes;
    private boolean esModoAprobados = false;
    //private FormularioAdapter formularioAdapter;
    private FormPendienteAdapter formularioAdapter;
    private AprobacionGrupoAdapter aprobacionAdapter;
    private ViewModelSupervisor viewModelSupervisor;
    private ViewModelBase viewModelBase;

    private final FormularioAdapter.OnFormularioSelectListener selectListener =
            new FormularioAdapter.OnFormularioSelectListener() {
                @Override
                public void onFormularioSelected(String formId, boolean selected) {
                    if (formId == null) return;
                    if (selected) {
                        if (!selectedFormIds.contains(formId)) {
                            selectedFormIds.add(formId);
                        }
                        FormularioModelo form = findFormularioById(formId);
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

    private FormularioModelo findFormularioById(String id) {
        if (id == null) return null; // Añadir validación de null

        for (FormularioModelo form : formularioModelos) {
            if (form != null && form.getId() != null && form.getId().equals(id)) {
                return form;
            }
        }
        return null;
    }

    private void actualizarVisibilidadBotonReporte() {
        if (btnGenerarReporte != null) {
            btnGenerarReporte.setVisibility(
                    !selectedFormIds.isEmpty() && !esModoAprobados
                            ? View.VISIBLE
                            : View.GONE
            );
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            dniSupervisor = getArguments().getString("dniSupervisor");
            nombreSupervisor = getArguments().getString("nombreSupervisor");
        }
        db = FirebaseFirestore.getInstance();
        calendario = Calendar.getInstance();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_pendiente, container, false);
        viewModelBase = new ViewModelProvider(requireActivity()).get(ViewModelBase.class);
        recyclerView = view.findViewById(R.id.recyclerFormularios);
        fabFiltro = view.findViewById(R.id.fabFiltro);
        btnGenerarReporte = view.findViewById(R.id.btnGenerarReporte);

        configurarRecyclerView();
        configurarListeners();
        cargarFormulariosPendientes();

        viewModelSupervisor = new ViewModelProvider(requireActivity()).get(ViewModelSupervisor.class);
        viewModelSupervisor.getRemoveFormularios().observe(requireActivity(), forms -> {
            for (FormularioModelo f : forms) {
                formularioModelos.remove(f);
            }
            recyclerView.getAdapter().notifyDataSetChanged();
            btnGenerarReporte.setVisibility(
                    View.GONE
            );
        });

        return view;
    }

    private void cargarFormulariosPendientes() {
        ProgressDialogManager.getInstance().showProgressDialog(requireContext(), "Cargando datos ...");
        Query query = db.collection("formularios")
                .whereEqualTo("aprobado", false)
                .orderBy("fechaCreacion", Query.Direction.DESCENDING);

        query.get().addOnSuccessListener(querySnapshot -> {
            formularioModelos.clear();
            for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                FormularioModelo form = doc.toObject(FormularioModelo.class);
                if (form != null) {
                    form.setId(doc.getId());
                    form.setRef(doc.getReference());
                    formularioModelos.add(form);
                }
            }
            formularioAdapter.restaurarSelecciones(selectedFormIds); // Restaurar selecciones
            formularioAdapter.notifyDataSetChanged();
            ProgressDialogManager.getInstance().dismissProgressDialog();
        }).addOnFailureListener(e -> {
            ProgressDialogManager.getInstance().dismissProgressDialog();
            Toast.makeText(getContext(), "Error al cargar formularios", Toast.LENGTH_SHORT).show();
        });

    }

    private void configurarRecyclerView() {
        formularioAdapter = new FormPendienteAdapter(formularioModelos, selectListener);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(formularioAdapter);
    }
//    private void configurarRecyclerView() {
//        formularioAdapter = new FormularioAdapter(formularioModelos, true, selectListener, false);
//        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
//        recyclerView.setAdapter(formularioAdapter);
//    }

    private void configurarListeners() {
        fabFiltro.setOnClickListener(v -> mostrarDialogoFiltros());
        btnGenerarReporte.setOnClickListener(v -> generarReporte());
    }

    private void mostrarDialogoFiltros() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_filtro, null);

        spSubestacionDialog = dialogView.findViewById(R.id.spSubestacionDialog);
        spTensionDialog = dialogView.findViewById(R.id.spTensionDialog);
        etFechaDialog = dialogView.findViewById(R.id.etFechaFiltroDialog);
        ImageButton btnImgCalendar = dialogView.findViewById(R.id.btnImgCalendar);
        Button btnAplicar = dialogView.findViewById(R.id.btnAplicarFiltro);

        //actualizado begin
        HashMap<String, List<String>> lugarTensiones = viewModelBase.getLugarTensiones();
        List<String> lugarList = new ArrayList<>(lugarTensiones.keySet());
        lugarList.sort((valor1, valor2) -> {
            return valor1 != null && valor2 != null ? valor1.compareTo(valor2) : 0;
        });

        lugarList.add(0, "--Todos--");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                lugarList
        );
        spSubestacionDialog.setAdapter(adapter);
        //actualizado end

        spSubestacionDialog.setOnItemClickListener((parent, v, position, id) -> {
            String nombreSubestacion = parent.getItemAtPosition(position).toString();
            final List<String> tensionList = new ArrayList<>();
            tensionList.add(0, "--Todos--");
            List<String> temp = lugarTensiones.get(nombreSubestacion);
            if (temp != null) {
                tensionList.addAll(lugarTensiones.get(nombreSubestacion));
            }
            ArrayAdapter<String> adapterTension = new ArrayAdapter<>(
                    requireContext(),
                    android.R.layout.simple_dropdown_item_1line,
                    tensionList
            );
            spTensionDialog.setAdapter(adapterTension);
            spTensionDialog.setText(tensionList.get(0), false);
        });


//        etFechaDialog.setOnClickListener(v -> mostrarDatePickerDialog());

        btnImgCalendar.setOnClickListener(v -> mostrarDatePickerDialog());

        TextInputLayout textInputLayout = dialogView.findViewById(R.id.TextInputLayoutFechaFiltro);
        textInputLayout.setEndIconOnClickListener(view -> {
            etFechaDialog.setText("");
        });

        btnAplicar.setOnClickListener(v -> aplicarFiltrosDesdeDialogo());

        //cargarSubestacionesDialog();

        builder.setView(dialogView);
        filtroDialog = builder.create();
        filtroDialog.show();
//        Log.d("PendienteFragment", BlpUtils.getCurrentDatetime());

    }

    private void mostrarDatePickerDialog() {
        DateNumberModel dateNumberModel = CalendarUtils.getDateNumber();
        DatePickerDialog dialog = new DatePickerDialog(getActivity(),
                (view, year, month, dayOfMonth) -> {
                    etFechaDialog.setText(CalendarUtils.dateToString(year, month, dayOfMonth));
                },
                dateNumberModel.getYear(),
                dateNumberModel.getMonth(),
                dateNumberModel.getDayOfMonth()
        );

        dialog.setTitle("Seleccione la fecha");
        dialog.show();
    }

    private void aplicarFiltrosDesdeDialogo() {
        String subestacion = spSubestacionDialog.getText().toString().trim();
        String tension = spTensionDialog.getText().toString().trim();
        String fecha = etFechaDialog.getText().toString().trim();

        subestacion = ("--Todos--".equalsIgnoreCase(subestacion) || subestacion.isEmpty()) ? null : subestacion;
        tension = ("--Todos--".equalsIgnoreCase(tension) || tension.isEmpty()) ? null : tension;
        fecha = (fecha.isEmpty()) ? null : fecha;

        cargarFormularios(subestacion, tension, fecha);

        if (filtroDialog != null && filtroDialog.isShowing()) {
            filtroDialog.dismiss();
        }

    }

    private void cargarFormularios(String subestacion, String tension, String fecha) {
        DataRepository.getInstance().cargarFormulariosFiltrados(
                requireContext(),
                subestacion,
                tension,
                fecha,
                new DataRepository.OnFormularioFilteredListener() {
                    @Override
                    public void onFormularioFilteredLoaded(List<FormularioModelo> formularios) {
                        formularioModelos.clear();
                        formularioModelos.addAll(formularios);
                        formularioAdapter.restaurarSelecciones(selectedFormIds);
                        formularioAdapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(getContext(), "Error: " + error, Toast.LENGTH_SHORT).show();
                    }
                });

    }
//    private void cargarFormularios(String subestacion, String tension, String fecha) {
//        Query query = db.collection("formularios")
//                .whereEqualTo("aprobado", false);
//
//        if (subestacion != null) {
////            query = query.whereEqualTo("lugar", lugaresMapping.get(subestacion));
//            query = query.whereEqualTo("lugar", subestacion);
//        }
//        if (tension != null) {
//            query = query.whereEqualTo("tension", tension);
//        }
//        if (fecha != null) {
//            try {
//                Date startDate = BlpUtils.startDate(fecha);
//                Date endDate = BlpUtils.endDate(fecha);
//                query = query.whereGreaterThanOrEqualTo("fechaSeleccionada", startDate)
//                        .whereLessThanOrEqualTo("fechaSeleccionada", endDate);
//            } catch (Exception e) {
//                Toast.makeText(getContext(), "Formato de fecha inválido", Toast.LENGTH_SHORT).show();
//                return;
//            }
//        }
//        query.get().addOnSuccessListener(querySnapshot -> {
//            if (!isAdded()) return;
//            formularioModelos.clear();
//            for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
//                FormularioModelo form = doc.toObject(FormularioModelo.class);
//                if (form != null) {
//                    form.setId(doc.getId()); // <--- Usar doc.getId() en lugar de getReference().getPath()
//                    form.setRef(doc.getReference());
//                    formularioModelos.add(form);
//                }
//            }
//            formularioAdapter.restaurarSelecciones(selectedFormIds); // <--- Restaurar ANTES de notificar
//            formularioAdapter.notifyDataSetChanged();
//
//            if (formularioModelos.isEmpty() && isAdded()) {
//                Toast.makeText(getContext(), "No se encontro formularios", Toast.LENGTH_SHORT).show();
//            }
//        }).addOnFailureListener(e -> {
//            if (isAdded()) {
//                Toast.makeText(getContext(), "Error al cargar formularios", Toast.LENGTH_SHORT).show();
//            }
//        });
//    }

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
//            actualizarVisibilidadBotonReporte();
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


        viewModelSupervisor.setFormularioModelo(new ArrayList(formulariosSeleccionados.values()));

        GenerarReporteFragment popupFragment = new GenerarReporteFragment();
        Bundle args = new Bundle();
        args.putStringArrayList("formIds", new ArrayList<>(selectedFormIds));
        args.putString("dniSupervisor", dniSupervisor);
        args.putString("nombreSupervisor", nombreSupervisor);
        popupFragment.setArguments(args);
        popupFragment.show(getActivity().getSupportFragmentManager(), "popup_fragment");

    }
}