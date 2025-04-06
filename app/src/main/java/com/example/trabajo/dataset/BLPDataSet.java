package com.example.trabajo.dataset;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.ViewModelStoreOwner;

import com.example.trabajo.ViewModelBase;
import com.example.trabajo.utils.ProgressDialogManager;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;

public class BLPDataSet {
    private Context context;
//    private ViewModelBase viewModelBase;

    public BLPDataSet(Context context) {
        this.context = context;
//        if (context instanceof ViewModelStoreOwner) {
//            ViewModelStoreOwner owner = (ViewModelStoreOwner) context;
//            viewModelBase = new ViewModelProvider(owner).get(ViewModelBase.class);
//        } else {
//            throw new IllegalArgumentException("El contexto debe implementar ViewModelStoreOwner");
//        }

    }

//    public void loadLugaresTension(FirebaseFirestore db, ViewModelBase viewModelBase) {
//        ProgressDialogManager.getInstance().showProgressDialog(context, "Cargando datos ...");
//        db.collection("lugares").get()
//                .addOnSuccessListener(querySnapshot -> {
//                    HashMap<String, List<String>> lugarTensiones = new HashMap<>();
//                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
//                        String lugar = doc.getId();
//                        List<String> tensiones = (List<String>) doc.get("voltajes");
//                        lugarTensiones.put(lugar, tensiones);
//                    }
//                    if (lugarTensiones.size() > 0) {
//                        viewModelBase.setLugarTensiones(lugarTensiones);
//                        Log.d("MainActivity", "Carga de datos lugares y tension ... OK");
//                    } else {
//                        Toast.makeText(context, "Error cargando datos iniciales", Toast.LENGTH_SHORT).show();
//                    }
//                    ProgressDialogManager.getInstance().dismissProgressDialog();
//                }).addOnFailureListener(error -> {
//                    Toast.makeText(context, "Error cargando datos iniciales:\n " + error.getMessage(), Toast.LENGTH_SHORT).show();
//                    ProgressDialogManager.getInstance().dismissProgressDialog();
//                });
//
//    }
}
