package com.example.trabajo.operarios.formulario;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.Spanned;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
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
import com.example.trabajo.operarios.ViewModelOperador;
import com.example.trabajo.operarios.modelos.FormularioModelo;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.HashMap;
import java.util.Map;

public class FormularioFragment extends DialogFragment {
    private EditText etDni, etNombres, etApellidos, etFecha;
    private AutoCompleteTextView spLugar, spTension;
    private Calendar calendario;
    private FirebaseFirestore db;
    private ArrayAdapter<String> lugaresAdapter, tensionesAdapter;
    // Mapa para relacionar el nombre mostrado con el ID real del documento en Firestore
    private Map<String, String> lugaresMapping = new HashMap<>();


    private ViewModelOperador viewModelOperador;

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

        calendario = Calendar.getInstance();
        db = FirebaseFirestore.getInstance();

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

        etDni.setFilters(new InputFilter[] {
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
        loadLugaresFromFirestore();

        // Cuando se selecciona un lugar, se obtiene el ID real desde el mapa
        spLugar.setOnItemClickListener((parent, view1, position, id) -> {
            String displaySelected = parent.getItemAtPosition(position).toString();
            String lugarId = lugaresMapping.get(displaySelected);
            actualizarTensiones(lugarId);
        });
        spLugar.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view1, int position, long id) {
                String displaySelected = parent.getItemAtPosition(position).toString();
                String lugarId = lugaresMapping.get(displaySelected);
                actualizarTensiones(lugarId);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        /*
        btnSiguiente.setOnClickListener(v -> {
            if (!validarCampos()) return;
            // Recupera el display seleccionado y obtiene el ID real
            String displayLugar = spLugar.getText().toString().trim();
            String lugarId = lugaresMapping.get(displayLugar);
            // Preparar el Bundle con los datos (usando el ID real para 'lugar')
            Bundle formularioEntity = new Bundle();
            formularioEntity.putString("dni", etDni.getText().toString().trim());
            formularioEntity.putString("nombres", etNombres.getText().toString().trim());
            formularioEntity.putString("apellidos", etApellidos.getText().toString().trim());
            formularioEntity.putString("lugar", lugarId);
            formularioEntity.putString("tension", spTension.getText().toString().trim());
            formularioEntity.putLong("fecha", calendario.getTimeInMillis());

            // Navegar al siguiente fragmento (CheckboxFragment)
            CheckboxFragment checkboxFragment = new CheckboxFragment();
            checkboxFragment.setArguments(formularioEntity);
            getActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, checkboxFragment)
                    .addToBackStack(null)
                    .commit();
        });
*/

        viewModelOperador = new ViewModelProvider(requireActivity()).get(ViewModelOperador.class);



        btnSiguiente.setOnClickListener(v -> {
            if (!validarCampos()) return;
            String displayLugar = spLugar.getText().toString().trim();
            String lugarId = lugaresMapping.get(displayLugar);

            FormularioModelo formularioModelo = new FormularioModelo();
            formularioModelo.setDni(etDni.getText().toString().trim());
            formularioModelo.setNombres(etNombres.getText().toString().trim());
            formularioModelo.setApellidos(etApellidos.getText().toString().trim());
            formularioModelo.setLugar(lugarId);
            formularioModelo.setTension(spTension.getText().toString().trim());
            formularioModelo.setFecha(calendario.getTimeInMillis());
            viewModelOperador.setFormularioEntity(formularioModelo);

            viewModelOperador.goFragment(new CheckboxFragment());
        });

        return dialog;
    }


    /*
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_formulario, container, false);
        calendario = Calendar.getInstance();
        db = FirebaseFirestore.getInstance();

        // Inicializar vistas
        etDni = view.findViewById(R.id.et_dni);
        etNombres = view.findViewById(R.id.et_nombres);
        etApellidos = view.findViewById(R.id.et_apellidos);
        etFecha = view.findViewById(R.id.et_fecha);
        spLugar = view.findViewById(R.id.sp_lugar);
        spTension = view.findViewById(R.id.sp_tension);
        Button btnSiguiente = view.findViewById(R.id.btn_siguiente);

        // Configuración de fecha
        etFecha.setOnClickListener(v -> mostrarDatePicker());

        etDni.setFilters(new InputFilter[] {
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
        loadLugaresFromFirestore();

        // Cuando se selecciona un lugar, se obtiene el ID real desde el mapa
        spLugar.setOnItemClickListener((parent, view1, position, id) -> {
            String displaySelected = parent.getItemAtPosition(position).toString();
            String lugarId = lugaresMapping.get(displaySelected);
            actualizarTensiones(lugarId);
        });
        spLugar.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view1, int position, long id) {
                String displaySelected = parent.getItemAtPosition(position).toString();
                String lugarId = lugaresMapping.get(displaySelected);
                actualizarTensiones(lugarId);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        btnSiguiente.setOnClickListener(v -> {
            if (!validarCampos()) return;
            // Recupera el display seleccionado y obtiene el ID real
            String displayLugar = spLugar.getText().toString().trim();
            String lugarId = lugaresMapping.get(displayLugar);
            // Preparar el Bundle con los datos (usando el ID real para 'lugar')
            Bundle bundle = new Bundle();
            bundle.putString("dni", etDni.getText().toString().trim());
            bundle.putString("nombres", etNombres.getText().toString().trim());
            bundle.putString("apellidos", etApellidos.getText().toString().trim());
            bundle.putString("lugar", lugarId);
            bundle.putString("tension", spTension.getText().toString().trim());
            bundle.putLong("fecha", calendario.getTimeInMillis());

            // Navegar al siguiente fragmento (CheckboxFragment)
            CheckboxFragment checkboxFragment = new CheckboxFragment();
            checkboxFragment.setArguments(bundle);
            getActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, checkboxFragment)
                    .addToBackStack(null)
                    .commit();
        });

        return view;
    }
*/
    // Método para cargar lugares desde Firestore y transformar los nombres para visualización
    private void loadLugaresFromFirestore() {
        db.collection("lugares")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<String> lugaresList = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        String id = doc.getId(); // p.ej., "ocona"
                        String displayName = capitalizeWords(id); // p.ej., "Ocoña"
                        // Guarda la relación displayName -> id
                        lugaresMapping.put(displayName, id);
                        lugaresList.add(displayName);
                    }
                    lugaresAdapter = new ArrayAdapter<>(getActivity(),
                            android.R.layout.simple_dropdown_item_1line, lugaresList);
                    spLugar.setAdapter(lugaresAdapter);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getActivity(), "Error cargando lugares", Toast.LENGTH_SHORT).show();
                });
    }

    // Método para actualizar las tensiones (voltajes) para el lugar seleccionado.
    private void actualizarTensiones(String lugar) {
        db.collection("lugares").document(lugar)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    List<String> voltajes = (List<String>) documentSnapshot.get("voltajes");
                    if (voltajes != null) {
                        tensionesAdapter = new ArrayAdapter<>(getActivity(),
                                android.R.layout.simple_dropdown_item_1line, voltajes);
                        spTension.setAdapter(tensionesAdapter);
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getActivity(), "Error cargando tensiones", Toast.LENGTH_SHORT).show();
                });
    }

    private void mostrarDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(getActivity(),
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

    // Método para transformar un string a "Título" (cada palabra con mayúscula inicial)
    private String capitalizeWords(String input) {
        if (input == null || input.isEmpty()) return input;
        String[] words = input.split(" ");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (word.equalsIgnoreCase("ocona")) {
                sb.append("Ocoña");
            } else {
                sb.append(Character.toUpperCase(word.charAt(0)));
                if (word.length() > 1) {
                    sb.append(word.substring(1).toLowerCase());
                }
            }
            sb.append(" ");
        }
        return sb.toString().trim();
    }
}
