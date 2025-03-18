package com.example.trabajo;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trabajo.R;

import java.util.List;

public class FormularioPathAdapter extends RecyclerView.Adapter<FormularioPathAdapter.ViewHolder> {

    private List<String> formulariosPaths;

    public FormularioPathAdapter(List<String> formulariosPaths) {
        this.formulariosPaths = formulariosPaths;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_formulario_path, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String path = formulariosPaths.get(position);
        String[] partes = path.split("/");

        if(partes.length >= 2) {
            String tipo = partes[0];
            String nombre = partes[1];
            holder.tvTipo.setText(tipo);
            holder.tvNombre.setText(nombre);
        }
    }

    @Override
    public int getItemCount() {
        return formulariosPaths.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTipo, tvNombre;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTipo = itemView.findViewById(R.id.tvTipo);
            tvNombre = itemView.findViewById(R.id.tvNombre);
        }
    }
}