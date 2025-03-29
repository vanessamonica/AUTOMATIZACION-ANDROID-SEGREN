package com.example.trabajo.normas.adapters;

import static androidx.core.content.ContextCompat.startActivity;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trabajo.R;
import com.example.trabajo.normas.NormasActivity;
import com.example.trabajo.normas.modelos.NormaModelo;

import java.util.List;

public class NormaAdapter extends RecyclerView.Adapter<NormaAdapter.ViewHolder> {

    private List<NormaModelo> normas;
    private Context context;

    public NormaAdapter(Context context, List<NormaModelo> normas) {
        this.context = context;
        this.normas = normas;
    }

    @NonNull
    @Override
    public NormaAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_norma, parent, false);
        return new NormaAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NormaAdapter.ViewHolder holder, int position) {
        NormaModelo norma = normas.get(position);

        holder.tvTitulo.setText(norma.getTitulo());
        holder.tvDescripcion.setText(norma.getDescripcion());

        holder.tvEnlace.setOnClickListener(v -> {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(norma.getUrl()));
            context.startActivity(browserIntent);
        });
    }

    @Override
    public int getItemCount() {
        return normas.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvDescripcion, tvEnlace;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitulo = itemView.findViewById(R.id.tvTitulo);
            tvDescripcion = itemView.findViewById(R.id.tvDescripcion);
            tvEnlace = itemView.findViewById(R.id.tvEnlace);
        }
    }

}
