package com.example.trabajo;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.firebase.firestore.FirebaseFirestore;

public class LoginFragment extends Fragment {

    private EditText etSupervisorId, etPassword;
    private Button btnLogin;
    private FirebaseFirestore db;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_login_supervisor, container, false);

        db = FirebaseFirestore.getInstance();
        etSupervisorId = view.findViewById(R.id.etSupervisorId);
        etPassword = view.findViewById(R.id.etPassword);
        btnLogin = view.findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> validarCredenciales());

        return view;
    }

    private void validarCredenciales() {
        String supervisorId = etSupervisorId.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (supervisorId.isEmpty() || password.isEmpty()) {
            Toast.makeText(getActivity(), "Complete todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (supervisorId.length() != 6 || !supervisorId.matches("\\d+")) {
            Toast.makeText(getActivity(), "ID debe ser 6 dígitos numéricos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() != 8 || !password.matches("\\d+")) {
            Toast.makeText(getActivity(), "DNI debe ser 8 dígitos numéricos", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("supervisores").document(supervisorId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult().exists()) {
                        String dniRegistrado = task.getResult().getString("dni");
                        if (password.equals(dniRegistrado)) {
                            navegarAHomeSupervisor();
                        } else {
                            Toast.makeText(getActivity(), "DNI incorrecto", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(getActivity(), "Supervisor no registrado", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void navegarAHomeSupervisor() {
        FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, new SupervisorHomeFragment());
        transaction.commit();
    }
}