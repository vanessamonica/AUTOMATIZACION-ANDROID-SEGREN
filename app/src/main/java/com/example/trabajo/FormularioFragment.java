package com.example.trabajo;

import android.app.DatePickerDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class FormularioFragment extends Fragment {

    private EditText etDni, etNombres, etApellidos, etFecha;
    private AutoCompleteTextView spLugar, spTension;
    private Calendar calendario;
    private HashMap<String, List<String>> lugaresTension = new HashMap<>();

    private DatePickerDialog.OnDateSetListener dateSetListener = (view, year, month, dayOfMonth) -> {
        calendario.set(Calendar.YEAR, year);
        calendario.set(Calendar.MONTH, month);
        calendario.set(Calendar.DAY_OF_MONTH, dayOfMonth);
        actualizarFechaEnEditText();
    };

    public FormularioFragment() {
        // Constructor vacío requerido
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Infla el layout para este fragmento (asegúrate de crear fragment_formulario.xml)
        View view = inflater.inflate(R.layout.fragment_formulario, container, false);
        calendario = Calendar.getInstance();

        // Configurar el mapa de tensiones
        lugaresTension.put("SOCABAYA", Arrays.asList("10KV", "33KV", "138KV", "220KV"));
        lugaresTension.put("JESUS", Arrays.asList("10KV", "22.9", "33", "138"));

        // Inicializar vistas
        etDni = view.findViewById(R.id.et_dni);
        etNombres = view.findViewById(R.id.et_nombres);
        etApellidos = view.findViewById(R.id.et_apellidos);
        etFecha = view.findViewById(R.id.et_fecha);
        spLugar = view.findViewById(R.id.sp_lugar);
        spTension = view.findViewById(R.id.sp_tension);
        Button btnSiguiente = view.findViewById(R.id.btn_siguiente);

        etFecha.setOnClickListener(v -> mostrarDatePicker(dateSetListener));


        // Configurar el Spinner de lugares
        // Configurar el AutoCompleteTextView para lugares con su adapter
        ArrayAdapter<CharSequence> adapterLugar = ArrayAdapter.createFromResource(
                getActivity(),
                R.array.lugares,
                android.R.layout.simple_dropdown_item_1line);
        spLugar.setAdapter(adapterLugar);

// Usar OnItemClickListener para detectar la selección
        spLugar.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String lugarSeleccionado = parent.getItemAtPosition(position).toString();
                actualizarTensiones(lugarSeleccionado);
            }
        });


        spLugar.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                actualizarTensiones(parent.getItemAtPosition(position).toString());
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Al pulsar el botón se valida y se pasa al fragmento de Checkbox
        btnSiguiente.setOnClickListener(v -> {
            if (etFecha.getText().toString().isEmpty()) {
                Toast.makeText(getActivity(), "Seleccione una fecha", Toast.LENGTH_SHORT).show();
                return;
            }
            if (etDni.getText().toString().isEmpty() ||
                    etNombres.getText().toString().isEmpty() ||
                    etApellidos.getText().toString().isEmpty()) {
                Toast.makeText(getActivity(), "Complete todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            // Crear instancia del fragmento CheckboxFragment y pasarle los datos mediante Bundle
            CheckboxFragment checkboxFragment = new CheckboxFragment();
            Bundle bundle = new Bundle();
            bundle.putString("dni", etDni.getText().toString());
            bundle.putString("nombres", etNombres.getText().toString());
            bundle.putString("apellidos", etApellidos.getText().toString());
            bundle.putString("lugar", spLugar.getText().toString());
            bundle.putString("tension", spTension.getText().toString());
            bundle.putLong("fecha", calendario.getTimeInMillis());
            checkboxFragment.setArguments(bundle);

            // Reemplazar el fragmento actual por CheckboxFragment
            getActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, checkboxFragment)
                    .addToBackStack(null)
                    .commit();
        });

        return view;
    }

    private void mostrarDatePicker(DatePickerDialog.OnDateSetListener listener) {
        DatePickerDialog dialog = new DatePickerDialog(getActivity(),
                listener,
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH));
        dialog.setTitle("Seleccione la fecha");
        dialog.show();
    }

    private void actualizarFechaEnEditText() {
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy", new Locale("es", "ES"));
        etFecha.setText(sdf.format(calendario.getTime()));
        etFecha.setTextColor(Color.BLACK);
    }

    private void actualizarTensiones(String lugar) {
        List<String> tensiones = lugaresTension.get(lugar);
        if (tensiones != null) {
            ArrayAdapter<String> adapterTension = new ArrayAdapter<>(
                    getActivity(),
                    android.R.layout.simple_dropdown_item_1line,
                    tensiones);
            spTension.setAdapter(adapterTension);
        } else {
            spTension.setAdapter(null);
        }

}
}
