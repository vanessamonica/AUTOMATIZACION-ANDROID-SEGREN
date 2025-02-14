package com.example.trabajo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.model.FieldIndex;

public class HistoricosActivity extends AppCompatActivity {

    private Button btnSocabaya, btnJesus, btnParqueIndustrial, btnChilina, btnSanLazaro, btnChallapampa, btnSanLuis, btnGoyeneche, btnConoNorte, btnPaucarpata, btnTiabaya, btnPorongoche, btnLambramani, btnRealPlaza, btnBaseIslay, btnMollendo, btnMatarani, btnAguaLima, btnLaCurva, btnCocachacra, btnChucarapi, btnReparticion, btnMajes, btnCorire, btnChuquibamba, btnCamana,  btnJahuay, btnLaHuerta, btnOconia, btnCaraveli, btnCallalli, btnBellaUnion, btnChala, btnCentralAtico ;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historicos);

        btnSocabaya = findViewById(R.id.btnSocabaya);
        btnJesus = findViewById(R.id.btnJesus);
        btnParqueIndustrial = findViewById(R.id.btnParqueIndustrial);
        btnChilina = findViewById(R.id.btnChilina);
        btnSanLazaro = findViewById(R.id.btnSanLazaro);
        btnChallapampa = findViewById(R.id.btnChallapampa);
        btnSanLuis = findViewById(R.id.btnSanLuis);
        btnGoyeneche = findViewById(R.id.btnGoyeneche);
        btnConoNorte = findViewById(R.id.btnConoNorte);
        btnPaucarpata = findViewById(R.id.btnPaucarpata);
        btnTiabaya = findViewById(R.id.btnTiabaya);
        btnPorongoche = findViewById(R.id.btnPorongoche);
        btnLambramani = findViewById(R.id.btnLambramani);
        btnRealPlaza=findViewById(R.id.btnRealPlaza);
        btnBaseIslay=findViewById(R.id.btnBaseIslay);
        btnMollendo = findViewById(R.id.btnMollendo);
        btnMatarani = findViewById(R.id.btnMatarani);
        btnAguaLima=findViewById(R.id.btnAguaLima);
        btnLaCurva = findViewById(R.id.btnLaCurva);
        btnCocachacra = findViewById(R.id.btnCocachacra);
        btnChucarapi = findViewById(R.id.btnChucarapi);
        btnReparticion = findViewById(R.id.btnReparticion);
        btnMajes = findViewById(R.id.btnMajes);
        btnCorire = findViewById(R.id.btnCorire);
        btnChuquibamba = findViewById(R.id.btnChuquibamba);
        btnCamana=findViewById(R.id.btnCamana);
        btnJahuay = findViewById(R.id.btnJahuay);
        btnLaHuerta=findViewById(R.id.btnLaHuerta);
        btnOconia = findViewById(R.id.btnOconia);
        btnCaraveli = findViewById(R.id.btnCaraveli);
        btnCallalli = findViewById(R.id.btnCallalli);
        btnBellaUnion = findViewById(R.id.btnBellaUnion);
        btnChala = findViewById(R.id.btnChala);
        btnCentralAtico = findViewById(R.id.btnCentralAtico);

        btnSocabaya.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Socabaya");
            }
        });

        btnParqueIndustrial.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Parque Industrial");
            }
        });

        btnJesus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Jesus");
            }
        });

        btnChilina.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Chilina");
            }
        });

        btnSanLazaro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("San Lazaro");
            }
        });

        btnChallapampa.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Challapampa");
            }
        });

        btnSanLuis.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("San Luis");
            }
        });

        btnGoyeneche.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Goyeneche");
            }
        });

        btnConoNorte.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Cono Norte");
            }
        });

        btnPaucarpata.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Paucarpata");
            }
        });

        btnTiabaya.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Tiabaya");
            }
        });

        btnPorongoche.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Porongoche");
            }
        });

        btnLambramani.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Lambramani");
            }
        });

        btnRealPlaza.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Real Plaza");
            }
        });

        btnBaseIslay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Base Islay");
            }
        });

        btnMollendo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Mollendo");
            }
        });

        btnMatarani.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Matarani");
            }
        });

        btnAguaLima.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Agua Lima");
            }
        });

        btnLaCurva.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("La curva");
            }
        });

        btnCocachacra.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Cocachacra");
            }
        });

        btnChucarapi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Chucarapi");
            }
        });

        btnReparticion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Reparticion");
            }
        });

        btnMajes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Majes");
            }
        });

        btnCorire.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Corire");
            }
        });

        btnChuquibamba.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Chuquibamba");
            }
        });

        btnCamana.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Camaná");
            }
        });

        btnJahuay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Jahuay");
            }
        });

        btnLaHuerta.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("La huerta");
            }
        });

        btnOconia.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Ocoña");
            }
        });

        btnCaraveli.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Caravelí");
            }
        });

        btnCallalli.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Callalli");
            }
        });

        btnBellaUnion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Bella Unión");
            }
        });

        btnChala.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Chala");
            }
        });

        btnCentralAtico.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistoricosSub("Central Atico");
            }
        });
    }

<<<<<<< HEAD
    private void openHistoricosSub(String subestacion) {
        Intent intent = new Intent(HistoricosActivity.this, HistoricosSubActivity.class);
        intent.putExtra("subestacion", subestacion);
        startActivity(intent);
=======
    private void cargarDatos() {
        db.collection("formularios")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Formulario form = document.toObject(Formulario.class);
                            form.setId(document.getId()); // Opcional: guardar el ID del documento
                            formularios.add(form);
                        }
                        adapter = new FormularioAdapter(formularios);
                        recyclerView.setAdapter(adapter);
                    } else {
                        Toast.makeText(this, "Error al cargar datos", Toast.LENGTH_SHORT).show();
                    }
                });
>>>>>>> f5f22d434c617be38942203b34a890ff4add4ab3
    }
}
