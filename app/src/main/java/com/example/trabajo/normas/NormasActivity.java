package com.example.trabajo.normas;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trabajo.R;
import com.example.trabajo.dataset.DataRepository;
import com.example.trabajo.modelos.NormaModelo;
import com.example.trabajo.normas.adapters.NormaAdapter;

import java.util.List;

public class NormasActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private NormaAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_normas);

        recyclerView = findViewById(R.id.recyclerNormas);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        cargarInformacionNormas();
    }

    private void cargarInformacionNormas() {
        DataRepository.getInstance().cargarInformacionNormas(this, new DataRepository.OnInformacionNomasdListener() {
            @Override
            public void onSuccess(List<NormaModelo> resultInformacionNormas) {
                adapter = new NormaAdapter(NormasActivity.this, resultInformacionNormas);
                recyclerView.setAdapter(adapter);
            }

            @Override
            public void onError(String errorMessage) {
                Toast.makeText(NormasActivity.this, "Error al cargar: " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }


}
