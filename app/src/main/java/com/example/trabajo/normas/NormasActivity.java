package com.example.trabajo.normas;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trabajo.R;
import com.example.trabajo.normas.adapters.NormaAdapter;
import com.example.trabajo.normas.modelos.NormaModelo;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class NormasActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private NormaAdapter adapter;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_normas);

        recyclerView = findViewById(R.id.recyclerNormas);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        db = FirebaseFirestore.getInstance();
        cargarNormas();
    }

    private void cargarNormas() {
        db.collection("normas")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<NormaModelo> normas = new ArrayList<>();
                    for (QueryDocumentSnapshot document : querySnapshot) {
                        NormaModelo norma = document.toObject(NormaModelo.class);
                        normas.add(norma);
                    }
                    adapter = new NormaAdapter(this, normas);
                    recyclerView.setAdapter(adapter);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error al cargar normas", Toast.LENGTH_SHORT).show();
                });
    }

//    public static class Norma {
//        private String titulo;
//        private String descripcion;
//        private String url;
//
//        // Constructor vacío necesario para Firestore
//        public Norma() {}
//
//        // Getters y setters
//        public String getTitulo() { return titulo; }
//        public void setTitulo(String titulo) { this.titulo = titulo; }
//        public String getDescripcion() { return descripcion; }
//        public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
//        public String getUrl() { return url; }
//        public void setUrl(String url) { this.url = url; }
//    }

//    public class NormaAdapter extends RecyclerView.Adapter<NormaAdapter.ViewHolder> {
//
//        private List<NormaModelo> normas;
//
//        public NormaAdapter(List<NormaModelo> normas) {
//            this.normas = normas;
//        }
//
//        @NonNull
//        @Override
//        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
//            View view = LayoutInflater.from(parent.getContext())
//                    .inflate(R.layout.item_norma, parent, false);
//            return new ViewHolder(view);
//        }
//
//        @Override
//        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
//            NormaModelo norma = normas.get(position);
//
//            holder.tvTitulo.setText(norma.getTitulo());
//            holder.tvDescripcion.setText(norma.getDescripcion());
//
//            holder.tvEnlace.setOnClickListener(v -> {
//                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(norma.getUrl()));
//                startActivity(browserIntent);
//            });
//        }
//
//        @Override
//        public int getItemCount() {
//            return normas.size();
//        }
//
//        public class ViewHolder extends RecyclerView.ViewHolder {
//            TextView tvTitulo, tvDescripcion, tvEnlace;
//
//            public ViewHolder(@NonNull View itemView) {
//                super(itemView);
//                tvTitulo = itemView.findViewById(R.id.tvTitulo);
//                tvDescripcion = itemView.findViewById(R.id.tvDescripcion);
//                tvEnlace = itemView.findViewById(R.id.tvEnlace);
//            }
//        }
//    }
}
