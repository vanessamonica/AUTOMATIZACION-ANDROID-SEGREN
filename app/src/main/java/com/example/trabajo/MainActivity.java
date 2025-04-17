package com.example.trabajo;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.trabajo.dataset.DataRepository;
import com.example.trabajo.modelos.LugarModel;
import com.example.trabajo.normas.NormasActivity;
import com.example.trabajo.operarios.OperadorActivity;
import com.example.trabajo.operarios.ViewModelOperador;
import com.example.trabajo.supervisores.SupervisorActivity;
import com.example.trabajo.utils.SystemUtils;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.FirebaseApp;
import com.google.firebase.appcheck.FirebaseAppCheck;
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerRol;
    private FirebaseFirestore db;
    private boolean isSpinnerInitialized = false;
    private static final int PERMISSION_REQUEST_CODE = 123;
    private String currentRole = "";
    private ViewModelBase viewModelBase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializar Firebase
        FirebaseApp.initializeApp(this);

        // Configurar App Check
        FirebaseAppCheck firebaseAppCheck = FirebaseAppCheck.getInstance();
        firebaseAppCheck.installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance());

        // Configurar Firestore
        db = FirebaseFirestore.getInstance();
        FirebaseFirestoreSettings settings = new FirebaseFirestoreSettings.Builder()
                .setPersistenceEnabled(true)
                .build();
        db.setFirestoreSettings(settings);

        // Inicializar componentes
        spinnerRol = findViewById(R.id.spinnerRol);
//        Button btnNorma = findViewById(R.id.btn_norma_completa);
        TextView txtLinkInformacion = findViewById(R.id.txtLinkInformacion);
        ImageButton btnLogin = findViewById(R.id.btnLogin);

        // Inicializar el ViewModel
        viewModelBase = new ViewModelProvider(this).get(ViewModelBase.class);

        // Configurar spinner
        // Datos para el Spinner
        String[] options = {"--Seleccione--", "Supervisor", "Operador"};
        ArrayAdapter<CharSequence> adapter = new ArrayAdapter<>(
                this,
                R.layout.spinner_item, // Layout para item seleccionado
                options
        );

        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item); // Layout para dropdown
        spinnerRol.setAdapter(adapter);

        spinnerRol.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentRole = "";
//                if (!isSpinnerInitialized) {
//                    isSpinnerInitialized = true;
//                    return;
//                }

                currentRole = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }

        });

        btnLogin.setOnClickListener(v -> {
            if (currentRole.equals("Supervisor")) {
                mostrarDialogoLogin();
            } else if (currentRole.equals("Operador")) {
                startActivity(new Intent(MainActivity.this, OperadorActivity.class));
            } else {
                Toast.makeText(this, "Seleccione un rol", Toast.LENGTH_SHORT).show();
            }
        });


        txtLinkInformacion.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, NormasActivity.class));
        });

        // Autenticación anónima
        FirebaseAuth.getInstance().signInAnonymously()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d("Auth", "Autenticación exitosa");
                    } else {
                        Log.e("Auth", "Error de autenticación", task.getException());
                    }
                });


    }

    @Override
    protected void onResume() {
        super.onResume();
        resetSpinner();
    }

    private void resetSpinner() {
        isSpinnerInitialized = false;
        spinnerRol.setSelection(0); // Vuelve a la posición inicial
    }

    private void mostrarDialogoLogin() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_login_supervisor, null);

        TextInputEditText etDni = dialogView.findViewById(R.id.etSupervisorId);
        TextInputEditText etPassword = dialogView.findViewById(R.id.etPassword);
        Button btnLogin = dialogView.findViewById(R.id.btnLogin);

        AlertDialog dialog = builder.setView(dialogView).create();
        dialog.show();

        btnLogin.setOnClickListener(v -> {
            // Forzar el cierre del teclado
            InputMethodManager imm = (InputMethodManager) getSystemService(Activity.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(btnLogin.getWindowToken(), 0);

            String dni = etDni.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (validarCampos(dni, password)) {
                autenticarSupervisor(dni, password, dialog);
            }
        });
    }

    private boolean validarCampos(String dni, String password) {
        if (dni.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (!dni.matches("\\d{8}")) { // Exactamente 8 dígitos
            Toast.makeText(this, "DNI inválido", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (!password.matches("\\d{6}")) { // Exactamente 6 dígitos
            Toast.makeText(this, "Contraseña inválida", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void autenticarSupervisor(String dni, String password, AlertDialog dialog) {
        DataRepository.getInstance().autenticarSupervisor(this, dni, password, new DataRepository.OnAuthListener() {
            @Override
            public void onAuthSuccess(String dni, String nombreSupervisor) {
                Intent intent = new Intent(MainActivity.this, SupervisorActivity.class);
                intent.putExtra("dniSupervisor", dni);
                intent.putExtra("nombreSupervisor", nombreSupervisor);
                startActivity(intent);
                dialog.dismiss();
            }

            @Override
            public void onAuthFailure(String errorMessage) {
                Toast.makeText(MainActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permisos concedidos", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Los permisos son necesarios para generar reportes", Toast.LENGTH_SHORT).show();
            }
        }
    }


}