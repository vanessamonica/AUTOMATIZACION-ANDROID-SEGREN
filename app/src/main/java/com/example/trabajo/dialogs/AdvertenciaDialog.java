package com.example.trabajo.dialogs;

import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.example.trabajo.R;

public class AdvertenciaDialog extends AlertDialog {
    public interface AdvertenciaDialogListener {
        void onAdvertenciaOnClick(String resultado);

    }
    private Context context;
    private  AdvertenciaDialogListener listener;


    public AdvertenciaDialog(@NonNull Context context) {
        super(context);
        this.context = context;
    }
    public void showAdvertencia(AdvertenciaDialogListener listener) {
        this.listener = listener;
        AlertDialog.Builder builder = new AlertDialog.Builder(context);

        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_advertencia_electrica, null);
        Button btnAdvAceptar= dialogView.findViewById(R.id.btnAdvAceptar);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        btnAdvAceptar.setOnClickListener(v -> {
            listener.onAdvertenciaOnClick("OK");
            dialog.dismiss();
        });
    }
}
