package com.example.trabajo.operarios.formulario;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.Spanned;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.trabajo.R;
import com.example.trabajo.ViewModelBase;
import com.example.trabajo.operarios.ViewModelOperador;
import com.example.trabajo.operarios.modelos.FormularioSmallModelo;
import com.example.trabajo.utils.CalendarUtils;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FormularioFragment extends DialogFragment {
    private EditText etDni, etNombres, etApellidos, etFecha;
    private AutoCompleteTextView spLugar, spTension;
    private FirebaseFirestore db;
    private ArrayAdapter<String> lugaresAdapter, tensionesAdapter;
    // Mapa para relacionar el nombre mostrado con el ID real del documento en Firestore
    private Map<String, String> lugaresMapping = new HashMap<>();
    private ViewModelOperador viewModelOperador;
    private ViewModelBase viewModelBase;

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(R.layout.fragment_formulario);

        // Ajustar el tamaño del diálogo
        dialog.getWindow().setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        );

        db = FirebaseFirestore.getInstance();
        viewModelOperador = new ViewModelProvider(requireActivity()).get(ViewModelOperador.class);
        viewModelBase = new ViewModelProvider(requireActivity()).get(ViewModelBase.class);

        // Inicializar vistas
        etDni = dialog.findViewById(R.id.et_dni);
        etNombres = dialog.findViewById(R.id.et_nombres);
        etApellidos = dialog.findViewById(R.id.et_apellidos);
        etFecha = dialog.findViewById(R.id.et_fecha);
        spLugar = dialog.findViewById(R.id.sp_lugar);
        spTension = dialog.findViewById(R.id.sp_tension);
        Button btnSiguiente = dialog.findViewById(R.id.btn_siguiente);

        // Configuración de fecha
        etFecha.setOnClickListener(v -> mostrarDatePicker());

        etDni.setFilters(new InputFilter[]{
                new InputFilter.LengthFilter(8),
                new InputFilter() {
                    @Override
                    public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
                        for (int i = start; i < end; i++) {
                            if (!Character.isDigit(source.charAt(i))) {
                                return "";
                            }
                        }
                        return null;
                    }
                }
        });


        // Cargar lugares desde Firestore
        //loadLugaresFromFirestore();

        // Cuando se selecciona un lugar, se obtiene el ID real desde el mapa
        loadLugarTension();

        btnSiguiente.setOnClickListener(v -> {
            if (!validarCampos()) return;
            FormularioSmallModelo formularioModelo = new FormularioSmallModelo();
            formularioModelo.setDni(etDni.getText().toString().trim());
            formularioModelo.setNombres(etNombres.getText().toString().trim());
            formularioModelo.setApellidos(etApellidos.getText().toString().trim());
            formularioModelo.setLugar(spLugar.getText().toString().trim());
            formularioModelo.setTension(spTension.getText().toString().trim());
//            formularioModelo.setFecha(calendario.getTimeInMillis());
//            formularioModelo.setFecha(BlpUtils.getTimeInMillis());
            formularioModelo.setFecha(CalendarUtils.StringToDate(etFecha.getText().toString().toString()));

            viewModelOperador.setFormularioEntity(formularioModelo);
            viewModelOperador.goFragment(new CheckboxFragment());
        });

        return dialog;
    }

    private void loadLugarTension() {
        HashMap<String, List<String>> lugarTensiones = viewModelBase.getLugarTensiones();
        List<String> lugarList = new ArrayList<>(lugarTensiones.keySet());
        lugarList.sort((valor1, valor2) -> {
            return valor1 != null && valor2 != null ? valor1.compareTo(valor2) : 0;
        });

        lugaresAdapter = new ArrayAdapter<>(
                getActivity(),
                android.R.layout.simple_dropdown_item_1line,
                lugarList
        );
        spLugar.setAdapter(lugaresAdapter);

        spLugar.setOnItemClickListener((parent, v, position, id) -> {
            String nombreSubestacion = parent.getItemAtPosition(position).toString();
            final List<String> tensionList = new ArrayList<>();
            tensionList.addAll(lugarTensiones.get(nombreSubestacion));

            spTension.clearListSelection();
            tensionesAdapter = new ArrayAdapter<>(
                    getActivity(),
                    android.R.layout.simple_dropdown_item_1line,
                    tensionList);
            spTension.setAdapter(tensionesAdapter);
            spTension.setText(tensionList.get(0), false);

        });

    }

    private void mostrarDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(getActivity(),
                (view, year, month, dayOfMonth) -> {
                    etFecha.setText(CalendarUtils.getDatetimeText(year, month, dayOfMonth));
                },
                CalendarUtils.getYear(),
                CalendarUtils.getMonth(),
                CalendarUtils.getDayOfMonth()
        );

        dialog.setTitle("Seleccione la fecha");
        dialog.show();
    }

    private boolean validarCampos() {
        String dni = etDni.getText().toString().trim();
        String nombres = etNombres.getText().toString().trim();
        String apellidos = etApellidos.getText().toString().trim();
        String fechaText = etFecha.getText().toString().trim();
        String lugar = spLugar.getText().toString().trim();
        String tension = spTension.getText().toString().trim();
        if (dni.isEmpty() || nombres.isEmpty() || apellidos.isEmpty() || fechaText.isEmpty() ||
                lugar.isEmpty() || tension.isEmpty()) {
            Toast.makeText(getActivity(), "Complete todos los campos", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (!dni.matches("\\d{8}")) {
            Toast.makeText(getActivity(), "El DNI debe contener 8 dígitos", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }


}
