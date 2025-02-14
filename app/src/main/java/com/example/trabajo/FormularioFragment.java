package com.example.trabajo;

import android.app.DatePickerDialog;
import android.graphics.Color;
import android.os.Bundle;
<<<<<<< HEAD
import android.text.InputFilter;
import android.text.Spanned;
import android.util.Base64;
=======
>>>>>>> f5f22d434c617be38942203b34a890ff4add4ab3
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
<<<<<<< HEAD
=======
import android.widget.Spinner;
>>>>>>> f5f22d434c617be38942203b34a890ff4add4ab3
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
<<<<<<< HEAD
import java.util.regex.Matcher;
import java.util.regex.Pattern;
=======
>>>>>>> f5f22d434c617be38942203b34a890ff4add4ab3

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
<<<<<<< HEAD
        lugaresTension.put("Socabaya", Arrays.asList("10kV", "33kV", "138kV", "220kV"));
        lugaresTension.put("Parque Industrial", Arrays.asList("10kV", "33kV", "138kV"));
        lugaresTension.put("Jesus", Arrays.asList("10kV", "22.9kV", "33kV", "138kV"));
        lugaresTension.put("Chilina", Arrays.asList("10kV", "33kV"));
        lugaresTension.put("San Lázaro", Arrays.asList("10kV", "33kV"));
        lugaresTension.put("Challapampa", Arrays.asList("10kV", "33kV"));
        lugaresTension.put("San Luis", Arrays.asList("10kV", "33kV"));
        lugaresTension.put("Goyeneche", Arrays.asList("10kV", "33kV"));
        lugaresTension.put("Cono Norte", Arrays.asList("10kV", "22.9kV", "33kV"));
        lugaresTension.put("Paucarpata", Arrays.asList("10kV", "33kV"));
        lugaresTension.put("Tiabaya", Arrays.asList("10kV", "33kV"));
        lugaresTension.put("Porongoche", Arrays.asList("10kV", "33kV"));
        lugaresTension.put("Lambramani", Arrays.asList("10kV", "33kV"));
        lugaresTension.put("Real Plaza", Arrays.asList("10kV", "33kV"));
        lugaresTension.put("Base Islay", Arrays.asList("10kV", "33kV", "138kV"));
        lugaresTension.put("Mollendo", Arrays.asList("10kV", "33kV"));
        lugaresTension.put("Matarani", Arrays.asList("10kV", "33kV"));
        lugaresTension.put("Agua Lima", Arrays.asList("10kV", "33kV"));
        lugaresTension.put("La Curva", Arrays.asList("10kV", "33kV"));
        lugaresTension.put("Cocachacra", Arrays.asList("10kV", "33kV"));
        lugaresTension.put("Chucarapi", Arrays.asList("10kV", "33kV"));
        lugaresTension.put("Reparticion", Arrays.asList("10kV", "22.9kV", "138kV"));
        lugaresTension.put("Majes", Arrays.asList("10kV", "22.9kV", "60kV", "138kV"));
        lugaresTension.put("Corire", Arrays.asList("22.9kV", "60kV"));
        lugaresTension.put("Chuquibamba", Arrays.asList("22.9kV", "60kV"));
        lugaresTension.put("Camaná", Arrays.asList("10kV", "22.9kV", "138kV"));
        lugaresTension.put("Jahuay", Arrays.asList("22.9kV", "33kV"));
        lugaresTension.put("La huerta", Arrays.asList("22.9kV", "33kV", "60kV", "138kV"));
        lugaresTension.put("Ocoña", Arrays.asList("10kV", "33kV"));
        lugaresTension.put("Caravelí", Arrays.asList("10kV", "33kV"));
        lugaresTension.put("Callalli", Arrays.asList("22.9kV", "60kV", "138kV"));
        lugaresTension.put("Bella Unión", Arrays.asList("22.9kV", "60kV"));
        lugaresTension.put("Chala", Arrays.asList("22.9kV", "60kV"));
        lugaresTension.put("Central Atico", Arrays.asList("10kV", "0.6kV"));
=======
        lugaresTension.put("SOCABAYA", Arrays.asList("10KV", "33KV", "138KV", "220KV"));
        lugaresTension.put("JESUS", Arrays.asList("10KV", "22.9", "33", "138"));
>>>>>>> f5f22d434c617be38942203b34a890ff4add4ab3

        // Inicializar vistas
        etDni = view.findViewById(R.id.et_dni);
        etNombres = view.findViewById(R.id.et_nombres);
        etApellidos = view.findViewById(R.id.et_apellidos);
        etFecha = view.findViewById(R.id.et_fecha);
        spLugar = view.findViewById(R.id.sp_lugar);
        spTension = view.findViewById(R.id.sp_tension);
        Button btnSiguiente = view.findViewById(R.id.btn_siguiente);

<<<<<<< HEAD
        // Establecer restricciones para DNI y nombres
        // Para DNI: se puede establecer un filtro de longitud en el XML o aquí
        etDni.setFilters(new InputFilter[] { new InputFilter.LengthFilter(8) });

        // Para nombres y apellidos: solo letras y espacios.
        InputFilter soloLetrasFilter = new InputFilter() {
            Pattern pattern = Pattern.compile("[a-zA-Z ]+");
            @Override
            public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
                Matcher matcher = pattern.matcher(source);
                if (!matcher.matches()) {
                    return "";
                }
                return null;
            }
        };
        etNombres.setFilters(new InputFilter[]{ soloLetrasFilter });
        etApellidos.setFilters(new InputFilter[]{ soloLetrasFilter });

        etFecha.setOnClickListener(v -> mostrarDatePicker(dateSetListener));

=======
        etFecha.setOnClickListener(v -> mostrarDatePicker(dateSetListener));


        // Configurar el Spinner de lugares
>>>>>>> f5f22d434c617be38942203b34a890ff4add4ab3
        // Configurar el AutoCompleteTextView para lugares con su adapter
        ArrayAdapter<CharSequence> adapterLugar = ArrayAdapter.createFromResource(
                getActivity(),
                R.array.lugares,
                android.R.layout.simple_dropdown_item_1line);
        spLugar.setAdapter(adapterLugar);

<<<<<<< HEAD
        spLugar.setOnItemClickListener((parent, view1, position, id) -> {
            String lugarSeleccionado = parent.getItemAtPosition(position).toString();
            actualizarTensiones(lugarSeleccionado);
        });

        spLugar.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view1, int position, long id) {
=======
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
>>>>>>> f5f22d434c617be38942203b34a890ff4add4ab3
                actualizarTensiones(parent.getItemAtPosition(position).toString());
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

<<<<<<< HEAD
        btnSiguiente.setOnClickListener(v -> {
            // Validaciones:
=======
        // Al pulsar el botón se valida y se pasa al fragmento de Checkbox
        btnSiguiente.setOnClickListener(v -> {
>>>>>>> f5f22d434c617be38942203b34a890ff4add4ab3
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
<<<<<<< HEAD
            // Validar DNI: 8 dígitos
            String dniStr = etDni.getText().toString().trim();
            if (dniStr.length() != 8 || !dniStr.matches("\\d{8}")) {
                Toast.makeText(getActivity(), "El DNI debe contener 8 dígitos", Toast.LENGTH_SHORT).show();
                return;
            }
            // Validar nombres y apellidos: solo letras y espacios
            String nombresStr = etNombres.getText().toString().trim();
            String apellidosStr = etApellidos.getText().toString().trim();
            if (!nombresStr.matches("[a-zA-Z ]+") || !apellidosStr.matches("[a-zA-Z ]+")) {
                Toast.makeText(getActivity(), "Los nombres y apellidos solo deben contener letras", Toast.LENGTH_SHORT).show();
                return;
            }
=======
>>>>>>> f5f22d434c617be38942203b34a890ff4add4ab3

            // Crear instancia del fragmento CheckboxFragment y pasarle los datos mediante Bundle
            CheckboxFragment checkboxFragment = new CheckboxFragment();
            Bundle bundle = new Bundle();
<<<<<<< HEAD
            bundle.putString("dni", dniStr);
            bundle.putString("nombres", nombresStr);
            bundle.putString("apellidos", apellidosStr);
=======
            bundle.putString("dni", etDni.getText().toString());
            bundle.putString("nombres", etNombres.getText().toString());
            bundle.putString("apellidos", etApellidos.getText().toString());
>>>>>>> f5f22d434c617be38942203b34a890ff4add4ab3
            bundle.putString("lugar", spLugar.getText().toString());
            bundle.putString("tension", spTension.getText().toString());
            bundle.putLong("fecha", calendario.getTimeInMillis());
            checkboxFragment.setArguments(bundle);

<<<<<<< HEAD
=======
            // Reemplazar el fragmento actual por CheckboxFragment
>>>>>>> f5f22d434c617be38942203b34a890ff4add4ab3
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
<<<<<<< HEAD
    }
=======

}
>>>>>>> f5f22d434c617be38942203b34a890ff4add4ab3
}
