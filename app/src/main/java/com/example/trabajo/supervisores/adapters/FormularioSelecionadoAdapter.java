package com.example.trabajo.supervisores.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trabajo.modelos.FormularioModelo;
import com.example.trabajo.R;
import com.example.trabajo.utils.CalendarUtils;

import java.util.List;


public class FormularioSelecionadoAdapter extends RecyclerView.Adapter<FormularioSelecionadoAdapter.ItemViewHolder> {
    private List<FormularioModelo> itemList;

    public FormularioSelecionadoAdapter(List<FormularioModelo> itemList) {
        this.itemList = itemList;
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_formulario_selected, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        FormularioModelo item = itemList.get(position);
        holder.tvNombreFirma.setText(item.getNombres() + " " + item.getApellidos());
        holder.tvDniFirma.setText("DNI: "+item.getDni());
        holder.tvFechaFirma.setText("Fecha: "+ CalendarUtils.datetimeToString(item.getFechaSeleccionada()));
        holder.tvLugarFirma.setText("Lugar: "+item.getLugar());
        holder.tvTensionFirma.setText("Tension: "+item.getTension());
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    class ItemViewHolder extends RecyclerView.ViewHolder {
        private TextView tvNombreFirma;
        private TextView tvDniFirma;
        private TextView tvFechaFirma;
        private TextView tvLugarFirma;
        private TextView tvTensionFirma;

        public ItemViewHolder(View itemView) {
            super(itemView);
            tvNombreFirma = itemView.findViewById(R.id.tvNombreFirma);
            tvDniFirma = itemView.findViewById(R.id.tvDniFirma);
            tvFechaFirma = itemView.findViewById(R.id.tvFechaFirma);
            tvLugarFirma = itemView.findViewById(R.id.tvLugarFirma);
            tvTensionFirma = itemView.findViewById(R.id.tvTensionFirma);
        }
    }

}
