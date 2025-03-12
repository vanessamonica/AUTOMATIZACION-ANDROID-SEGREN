package com.example.trabajo;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginSupervisoresActivity extends AppCompatActivity {
    private EditText etSupervisorId, etPassword;
    private Button btnLogin;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_supervisores);

        db = FirebaseFirestore.getInstance();
        etSupervisorId = findViewById(R.id.etSupervisorId);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> validarCredenciales());
    }

    private void validarCredenciales() {
        String supervisorId = etSupervisorId.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Validaciones iniciales
        if (supervisorId.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }
        if (supervisorId.length() != 8 || !supervisorId.matches("\\d+")) {
            Toast.makeText(this, "El DNI debe ser de 8 dígitos", Toast.LENGTH_SHORT).show();
            return;
        }
        if (password.length() != 6 || !password.matches("\\d+")) {
            Toast.makeText(this, "La contraseña debe ser de 6 dígitos", Toast.LENGTH_SHORT).show();
            return;
        }

        // Consultar Firestore para obtener el supervisor
        db.collection("supervisores").document(supervisorId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();
                        if (document.exists()) {
                            // Convertir el valor de codigo_acceso a String
                            String codigoAccesoRegistrado = String.valueOf(document.get("codigo_acceso"));
                            if (codigoAccesoRegistrado != null && codigoAccesoRegistrado.equals(password)) {
                                // Obtener los datos del supervisor
                                String dni = document.getId();
                                String nombre = document.getString("nombre");

                                // Pasar datos a SupervisorHomeActivity
                                Intent intent = new Intent(this, SupervisorHomeActivity.class);
                                // Usar claves consistentes: "dniSupervisor" y "nombreSupervisor"
                                intent.putExtra("dniSupervisor", dni);
                                intent.putExtra("nombreSupervisor", nombre);
                                startActivity(intent);
                                finish();
                            } else {
                                Toast.makeText(this, "Contraseña incorrecta", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(this, "Supervisor no registrado", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "Error de conexión", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
