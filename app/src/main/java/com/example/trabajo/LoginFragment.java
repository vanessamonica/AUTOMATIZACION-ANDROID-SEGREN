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
import com.google.firebase.firestore.DocumentSnapshot;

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
        // Aquí el supervisor ingresa su DNI (que es el ID del documento) y su contraseña.
        String supervisorDni = etSupervisorId.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (supervisorDni.isEmpty() || password.isEmpty()) {
            Toast.makeText(getActivity(), "Complete todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (supervisorDni.length() != 8 || !supervisorDni.matches("\\d+")) {
            Toast.makeText(getActivity(), "DNI debe ser 8 dígitos numéricos", Toast.LENGTH_SHORT).show();
            return;
        }

        // Obtenemos directamente el documento cuyo ID es el DNI ingresado
        db.collection("supervisores").document(supervisorDni)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult().exists()) {
                        DocumentSnapshot supervisorDoc = task.getResult();
                        // Aquí, por ejemplo, asumimos que el password ingresado debe ser igual al DNI (o ajusta tu lógica)
                        String dniRegistrado = supervisorDoc.getId();
                        if (password.equals(dniRegistrado)) {
                            navegarAHomeSupervisor(supervisorDoc);
                        } else {
                            Toast.makeText(getActivity(), "Contraseña incorrecta", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(getActivity(), "Supervisor no registrado", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void navegarAHomeSupervisor(DocumentSnapshot supervisorDoc) {
        // Creamos el fragmento de home del supervisor (por ejemplo, SupervisorHomeFragment)
        SupervisorHomeFragment fragment = new SupervisorHomeFragment();
        // Preparamos un Bundle con los datos del supervisor
        Bundle args = new Bundle();
        args.putString("dniSupervisor", supervisorDoc.getId());
        args.putString("nombreSupervisor", supervisorDoc.getString("nombre"));
        fragment.setArguments(args);

        FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.commit();
    }
}
