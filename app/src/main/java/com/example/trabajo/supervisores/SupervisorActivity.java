package com.example.trabajo.supervisores;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import com.example.trabajo.R;
import com.example.trabajo.ViewModelBase;
import com.example.trabajo.dataset.BLPDataSet;
import com.example.trabajo.dataset.DataRepository;
import com.example.trabajo.supervisores.formulario.AprobadoFragment;
import com.example.trabajo.supervisores.formulario.PendienteFragment;
import com.google.firebase.firestore.FirebaseFirestore;

public class SupervisorActivity extends AppCompatActivity {
    private String dniSupervisor;
    private String nombreSupervisor;
    private ViewModelBase viewModelBase;
    private FirebaseFirestore db;

    @Override
    public void onBackPressed() {
        if (getSupportFragmentManager().getBackStackEntryCount() > 1) {
            getSupportFragmentManager().popBackStack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_completar_formulario);

        // Inicializar el ViewModel
        viewModelBase = new ViewModelProvider(this).get(ViewModelBase.class);

        if (getIntent().hasExtra("dniSupervisor") && getIntent().hasExtra("nombreSupervisor")) {
            dniSupervisor = getIntent().getStringExtra("dniSupervisor");
            nombreSupervisor = getIntent().getStringExtra("nombreSupervisor");
            Log.d("CompletarFormulario", "DNI: " + dniSupervisor + ", Nombre: " + nombreSupervisor);
        } else {
            Log.e("CompletarFormulario", "No se recibieron datos del supervisor");
            finish();
        }

        Button btnPendientes = findViewById(R.id.btnPendientes);
        Button btnAprobados = findViewById(R.id.btnAprobados);

        db = FirebaseFirestore.getInstance();
//        BLPDataSet blpDataSet = new BLPDataSet(this);
//        blpDataSet.loadLugaresTension(db, viewModelBase);
        // Cargar datos iniciales
        DataRepository.getInstance().loadLugaresTension(this, viewModelBase);

        cargarFragmentoInicial();

        btnPendientes.setOnClickListener(v -> cambiarFragmento(new PendienteFragment()));
        btnAprobados.setOnClickListener(v -> cambiarFragmento(new AprobadoFragment()));

    }

    private void cargarFragmentoInicial() {
        cambiarFragmento(new PendienteFragment());
    }

    private void cambiarFragmento(Fragment fragment) {
        Bundle args = new Bundle();
        args.putString("dniSupervisor", dniSupervisor);
        args.putString("nombreSupervisor", nombreSupervisor);
        fragment.setArguments(args);

        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment).commit();
    }

//    private void loadInitialData() {
//        FirebaseFirestore.getInstance().collection("lugares").get()
//                .addOnSuccessListener(querySnapshot -> {
//                    HashMap<String, List<String>> lugarTensiones = new HashMap<>();
////                    lugarTensiones.put("Todos", new ArrayList<>(List.of("Todos")));
////                    TreeMap<String, List<String>> lugarTensionesSorted = new TreeMap<>();
//
////                    List<LugarModel> lugarModels= new ArrayList<>();
//
//                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
//                        String lugar = doc.getId();
//                        List<String> tensiones = (List<String>) doc.get("voltajes");
//                        lugarTensiones.put(lugar,tensiones);
//
//                    }
//                    if (lugarTensiones.size() > 0) {
////                        lugarModels.sort((d1,d2)->{
////                            String valor1 = d1.getNombre(); // Ajustar clave
////                            String valor2 = d2.getNombre();
////                            return valor1 != null && valor2 != null ? valor1.compareTo(valor2) : 0;
////                        });
////
////                        lugarModels.add(0,new LugarModel("Todos", new ArrayList<>(List.of("Todos"))));
//                        viewModelBase.setLugarTensiones(lugarTensiones);
//                        Log.d("MainActivity", "Carga de datos lugares y tension ... OK");
//                    } else {
//                        Toast.makeText(this, "Error cargando datos iniciales", Toast.LENGTH_SHORT).show();
//                    }
//
//                }).addOnFailureListener(error -> {
//                    Toast.makeText(this, "Error cargando datos iniciales:\n " + error.getMessage(), Toast.LENGTH_SHORT).show();
//                });
//    }
}
