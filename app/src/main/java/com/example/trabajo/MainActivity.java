package com.example.trabajo;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.trabajo.normas.NormasActivity;
import com.example.trabajo.operarios.OperadorActivity;
import com.example.trabajo.operarios.OperariosActivity;
import com.example.trabajo.supervisores.formulario.CompletarFormularioActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.FirebaseApp;
import com.google.firebase.appcheck.FirebaseAppCheck;
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;

import android.Manifest;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerRol;
    private FirebaseFirestore db;
    private boolean isSpinnerInitialized = false;

    private static final int PERMISSION_REQUEST_CODE = 123;
    private String currentRole = "";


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
        Button btnNorma = findViewById(R.id.btn_norma_completa);
        ImageButton btnLogin = findViewById(R.id.btnLogin);

        // Configurar spinner
        // Datos para el Spinner
        String[] options = {"--Seleccione--", "Supervisor", "Operador"};
        ArrayAdapter<CharSequence> adapter = new ArrayAdapter<>(
                this,
                R.layout.spinner_item, // Layout para item seleccionado
                options
        );
//        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
//                this,
//                R.array.roles_array,
//                R.layout.spinner_item // Layout para item seleccionado
//        );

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

//                String selectedRole = parent.getItemAtPosition(position).toString();
//
//                if (selectedRole.equals("Supervisores")) {
//                    mostrarDialogoLogin();
//                } else if (selectedRole.equals("Operarios")) {
////                    startActivity(new Intent(MainActivity.this, OperariosActivity.class));
//                    startActivity(new Intent(MainActivity.this, OperadorActivity.class));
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
            }
            else{
                Toast.makeText(this,"Seleccione un rol",Toast.LENGTH_SHORT).show();
            }
        });

        btnNorma.setOnClickListener(v -> {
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
        db.collection("supervisores").document(dni)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult().exists()) {
                        DocumentSnapshot document = task.getResult();
                        // Obtener el valor como Object y convertirlo a String
                        Object codigoAccesoObj = document.get("codigo_acceso");
                        String codigoAcceso = codigoAccesoObj != null ? codigoAccesoObj.toString() : null;

                        if (codigoAcceso != null && codigoAcceso.equals(password)) {
                            Intent intent = new Intent(MainActivity.this, CompletarFormularioActivity.class);
                            intent.putExtra("dniSupervisor", dni);
                            intent.putExtra("nombreSupervisor", document.getString("nombre"));
                            startActivity(intent);
                            dialog.dismiss();
                        } else {
                            Toast.makeText(this, "Credenciales incorrectas", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "Supervisor no registrado", Toast.LENGTH_SHORT).show();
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