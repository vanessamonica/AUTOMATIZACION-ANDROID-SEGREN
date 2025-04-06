package com.example.trabajo.operarios.formulario;

import android.app.Dialog;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.Toast;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.trabajo.R;
import com.example.trabajo.dataset.DataRepository;
import com.example.trabajo.operarios.ViewModelOperador;
import com.example.trabajo.operarios.modelos.FormularioSmallModelo;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldPath;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class CheckboxFragment extends DialogFragment {

    private LinearLayout linearLayoutCheckboxes;
    private FirebaseFirestore db;
    private Button btnNext;
    private ArrayList<String> savedSelectedEPP = new ArrayList<>();
    //    private CheckboxViewModel viewModel;
    private ViewModelOperador viewModelOperador;

    private static final String KEY_SELECTED_EPP = "selectedEPP";

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(R.layout.fragment_checkbox);

        // Ajustar el tamaño del diálogo
        dialog.getWindow().setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        );

        db = FirebaseFirestore.getInstance();
        linearLayoutCheckboxes = dialog.findViewById(R.id.linearLayoutCheckboxes);
        btnNext = dialog.findViewById(R.id.btn_guardar);

//        viewModel = new ViewModelProvider(requireActivity()).get(CheckboxViewModel.class);
        viewModelOperador = new ViewModelProvider(requireActivity()).get(ViewModelOperador.class);

        //Bundle bundle = getArguments();
//        String lugar = bundle.getString("lugar").trim();
//        String tension = bundle.getString("tension").trim();

        FormularioSmallModelo formularioModelo = viewModelOperador.getFormularioEntity();
        String lugar = "";
        String tension = "";
//        Log.d("TAAAA",formularioEntity.getDni());
        if (formularioModelo != null) {
            lugar = formularioModelo.getLugar().trim();
            tension = formularioModelo.getTension().trim();
        }

        if (lugar.isEmpty() == false && tension.isEmpty() == false) {
            cargarEPP(lugar, tension);
        }

        btnNext.setOnClickListener(v -> {
            ArrayList<String> currentSelection = new ArrayList<>();
            for (int i = 0; i < linearLayoutCheckboxes.getChildCount(); i++) {
                View child = linearLayoutCheckboxes.getChildAt(i);
                if (child instanceof CheckBox) {
                    CheckBox cb = (CheckBox) child;
                    if (cb.isChecked()) {
                        currentSelection.add(cb.getText().toString());
                    }
                }
            }
            if (currentSelection.isEmpty()) {
                Toast.makeText(getActivity(), "Seleccione al menos un EPP", Toast.LENGTH_SHORT).show();
                return;
            }
            // Actualiza el ViewModel con la selección actual
//            viewModel.setSelectedEpp(currentSelection);
            //bundle.putStringArrayList("epp", currentSelection);
            viewModelOperador.setSelectedEpp(currentSelection);
            viewModelOperador.getFormularioEntity().setEpp(currentSelection);

            // Navegar al siguiente fragmento
//            PhotoSignatureFragment photoFragment = new PhotoSignatureFragment();
//            photoFragment.setArguments(bundle);
//            getActivity().getSupportFragmentManager().beginTransaction()
//                    .replace(R.id.fragment_container, photoFragment)
//                    .addToBackStack(null)
//                    .commit();
//            Toast.makeText(getActivity(), "Selección guardada (navega al siguiente fragmento)", Toast.LENGTH_SHORT).show();


            PhotoSignatureFragment popupFragment = new PhotoSignatureFragment();
            viewModelOperador.goFragment(popupFragment);


        });

        return dialog;
    }

    /*
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_checkbox, container, false);
        db = FirebaseFirestore.getInstance();
        linearLayoutCheckboxes = view.findViewById(R.id.linearLayoutCheckboxes);
        btnNext = view.findViewById(R.id.btn_guardar);

        viewModel = new ViewModelProvider(requireActivity()).get(CheckboxViewModel.class);

        Bundle bundle = getArguments();
        String lugar = bundle.getString("lugar").trim();
        String tension = bundle.getString("tension").trim();

        cargarEPP(lugar, tension);

        btnNext.setOnClickListener(v -> {
            ArrayList<String> currentSelection = new ArrayList<>();
            for (int i = 0; i < linearLayoutCheckboxes.getChildCount(); i++) {
                View child = linearLayoutCheckboxes.getChildAt(i);
                if (child instanceof CheckBox) {
                    CheckBox cb = (CheckBox) child;
                    if (cb.isChecked()) {
                        currentSelection.add(cb.getText().toString());
                    }
                }
            }
            if (currentSelection.isEmpty()) {
                Toast.makeText(getActivity(), "Seleccione al menos un EPP", Toast.LENGTH_SHORT).show();
                return;
            }
            // Actualiza el ViewModel con la selección actual
            viewModel.setSelectedEpp(currentSelection);
            bundle.putStringArrayList("epp", currentSelection);

            // Navegar al siguiente fragmento
            PhotoSignatureFragment photoFragment = new PhotoSignatureFragment();
            photoFragment.setArguments(bundle);
            getActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, photoFragment)
                    .addToBackStack(null)
                    .commit();
            Toast.makeText(getActivity(), "Selección guardada (navega al siguiente fragmento)", Toast.LENGTH_SHORT).show();
        });

        return view;
    }
    */

//    private void cargarEPP(String lugar, String tension) {
//        db.collection("voltajes").document(tension)
//                .get()
//                .addOnSuccessListener(documentSnapshot -> {
//                    List<String> eppIds = (List<String>) documentSnapshot.get("epp");
//                    if (eppIds != null && !eppIds.isEmpty()) {
//                        db.collection("epp")
//                                .whereIn(FieldPath.documentId(), eppIds)
//                                .get()
//                                .addOnSuccessListener(querySnapshot -> {
//                                    linearLayoutCheckboxes.removeAllViews();
//                                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
//                                        String nombreEPP = doc.getString("nombre");
//                                        agregarCheckbox(nombreEPP);
//                                    }
//                                    // Restaurar las selecciones guardadas en el ViewModel
//                                    restaurarSeleccion();
//                                })
//                                .addOnFailureListener(e -> {
//                                    Toast.makeText(getActivity(), "Error cargando EPP", Toast.LENGTH_SHORT).show();
//                                });
//                    } else {
//                        Toast.makeText(getActivity(), "No hay EPP configurados para este voltaje", Toast.LENGTH_SHORT).show();
//                    }
//                })
//                .addOnFailureListener(e -> {
//                    Toast.makeText(getActivity(), "Error obteniendo datos de voltajes", Toast.LENGTH_SHORT).show();
//                });
//    }

    private void cargarEPP(String lugar, String tension) {
        DataRepository.getInstance().cargarEPP(requireContext(), lugar, tension, new DataRepository.OnEppLoadedListener() {
            @Override
            public void onEppLoaded(List<String> eppList) {
                linearLayoutCheckboxes.removeAllViews();
                for (String nombreEPP : eppList) {
                    agregarCheckbox(nombreEPP);
                }
                // Restaurar las selecciones guardadas en el ViewModel
                restaurarSeleccion();
            }

            @Override
            public void onError(String errorMessage) {
                Toast.makeText(getActivity(), "Error cargando EPP: " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void agregarCheckbox(String texto) {
        CheckBox checkBox = new CheckBox(getActivity());
        checkBox.setText(texto);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 8, 0, 8);
        checkBox.setLayoutParams(params);
        linearLayoutCheckboxes.addView(checkBox);
    }

    private void restaurarSeleccion() {
        // Si hay selección guardada en el ViewModel, reactivarla
//        ArrayList<String> savedSelection = viewModel.getSelectedEpp().getValue();
        ArrayList<String> savedSelection = viewModelOperador.getSelectedEpp().getValue();
        if (savedSelection != null && !savedSelection.isEmpty()) {
            for (int i = 0; i < linearLayoutCheckboxes.getChildCount(); i++) {
                View child = linearLayoutCheckboxes.getChildAt(i);
                if (child instanceof CheckBox) {
                    CheckBox cb = (CheckBox) child;
                    if (savedSelection.contains(cb.getText().toString())) {
                        cb.setChecked(true);
                    }
                }
            }
        }
    }
}