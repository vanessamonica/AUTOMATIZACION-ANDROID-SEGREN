package com.example.trabajo;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import java.text.Normalizer;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.Toast;
import android.widget.Button;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.github.gcacace.signaturepad.views.SignaturePad;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CheckboxFragment extends Fragment {

    private LinearLayout linearLayoutCheckboxes;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;


    // Definimos las opciones base para cada categoría
    private final List<String> cat1 = Arrays.asList(
            "Traje completo ignífugo categoría 1 (25 cal/cm²)",
            "Botas dieléctricas",
            "Guantes dieléctricos (clase 2)",
            "Capucha contra arco eléctrico",
            "Pértiga y detector de tensión"
    );
    private final List<String> cat3 = Arrays.asList(
            "Traje completo ignífugo categoría 3 (25 cal/cm²)",
            "Botas dieléctricas",
            "Guantes dieléctricos (clase 3)",
            "Capucha contra arco eléctrico",
            "Pértiga y detector de tensión"
    );
    private final List<String> cat4 = Arrays.asList(
            "Traje completo ignífugo categoría 4 (> 40 cal/cm²)",
            "Botas dieléctricas",
            "Guantes dieléctricos (clase 4)",
            "Capucha completa con visor contra arco",
            "Pértiga y detector de tensión"
    );

    // Mapa anidado: clave (lugar normalizado) -> (clave tensión normalizada -> lista de opciones)
    private Map<String, Map<String, List<String>>> eppMapping;

    public CheckboxFragment() {
        // Constructor vacío requerido
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_checkbox, container, false);
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initEppMapping();

        // Obtener datos del Bundle (provenientes de FormularioFragment)
        Bundle bundle = getArguments();
        if (bundle == null) {
            Toast.makeText(getActivity(), "No se han recibido datos", Toast.LENGTH_SHORT).show();
            return view;
        }
        String dni = bundle.getString("dni");
        String nombres = bundle.getString("nombres");
        String apellidos = bundle.getString("apellidos");
        String lugar = bundle.getString("lugar");
        String tension = bundle.getString("tension");
        long fechaMillis = bundle.getLong("fecha", 0);
        Date fecha = new Date(fechaMillis);

        linearLayoutCheckboxes = view.findViewById(R.id.linearLayoutCheckboxes);
        Button btnSiguiente = view.findViewById(R.id.btn_guardar); // Botón "Siguiente"

        configurarCheckboxes(lugar, tension);

        btnSiguiente.setOnClickListener(v -> navegarAPhotoFragment(dni, nombres, apellidos, lugar, tension, fecha));

        return view;
    }

    private void navegarAPhotoFragment(String dni, String nombres, String apellidos, String lugar, String tension, Date fecha) {
        ArrayList<String> eppSeleccionados = new ArrayList<>();
        int count = linearLayoutCheckboxes.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = linearLayoutCheckboxes.getChildAt(i);
            if (child instanceof CheckBox) {
                CheckBox cb = (CheckBox) child;
                if (cb.isChecked()) {
                    eppSeleccionados.add(cb.getText().toString());
                }
            }
        }
        if (eppSeleccionados.isEmpty()) {
            Toast.makeText(getActivity(), "Seleccione al menos un EPP", Toast.LENGTH_SHORT).show();
            return;
        }
        Bundle bundle = new Bundle();
        bundle.putString("dni", dni);
        bundle.putString("nombres", nombres);
        bundle.putString("apellidos", apellidos);
        bundle.putString("lugar", lugar);
        bundle.putString("tension", tension);
        bundle.putLong("fecha", fecha.getTime());
        bundle.putStringArrayList("epp", eppSeleccionados);

        PhotoSignatureFragment photoFragment = new PhotoSignatureFragment();
        photoFragment.setArguments(bundle);
        FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, photoFragment);
        transaction.addToBackStack(null);
        transaction.commit();

    }


    /**
     * Inicializa el mapa de EPP para cada lugar y tensión.
     * Las claves se almacenan en minúsculas y sin acentos.
     */
    private void initEppMapping() {
        eppMapping = new HashMap<>();

        // Socabaya
        Map<String, List<String>> socabayaMap = new HashMap<>();
        socabayaMap.put("10kv", cat1);
        socabayaMap.put("33kv", cat4);
        socabayaMap.put("138kv", cat4);
        socabayaMap.put("220kv", cat4);
        eppMapping.put("socabaya", socabayaMap);

        // Parque Industrial
        Map<String, List<String>> parqueMap = new HashMap<>();
        parqueMap.put("10kv", cat1);
        parqueMap.put("33kv", cat4);
        parqueMap.put("138kv", cat4);
        eppMapping.put("parque industrial", parqueMap);

        // Jesus
        Map<String, List<String>> jesusMap = new HashMap<>();
        jesusMap.put("10kv", cat1);
        jesusMap.put("22.9kv", cat3);
        jesusMap.put("33kv", cat4);
        jesusMap.put("138kv", cat4);
        eppMapping.put("jesus", jesusMap);

        // Chilina
        Map<String, List<String>> chilinaMap = new HashMap<>();
        chilinaMap.put("10kv", cat1);
        chilinaMap.put("33kv", cat4);
        eppMapping.put("chilina", chilinaMap);

        // San Lázaro (clave: "san lazaro")
        Map<String, List<String>> sanLazaroMap = new HashMap<>();
        sanLazaroMap.put("10kv", cat1);
        sanLazaroMap.put("33kv", cat4);
        eppMapping.put("san lazaro", sanLazaroMap);

        // Challapampa
        Map<String, List<String>> challapampaMap = new HashMap<>();
        challapampaMap.put("10kv", cat1);
        challapampaMap.put("33kv", cat4);
        eppMapping.put("challapampa", challapampaMap);

        // San Luis
        Map<String, List<String>> sanLuisMap = new HashMap<>();
        sanLuisMap.put("10kv", cat1);
        sanLuisMap.put("33kv", cat4);
        eppMapping.put("san luis", sanLuisMap);

        // Goyeneche
        Map<String, List<String>> goyenecheMap = new HashMap<>();
        goyenecheMap.put("10kv", cat1);
        goyenecheMap.put("33kv", cat4);
        eppMapping.put("goyeneche", goyenecheMap);

        // Cono Norte
        Map<String, List<String>> conoNorteMap = new HashMap<>();
        conoNorteMap.put("10kv", cat1);
        conoNorteMap.put("22.9kv", cat3);
        conoNorteMap.put("33kv", cat4);
        eppMapping.put("cono norte", conoNorteMap);

        // Paucarpata
        Map<String, List<String>> paucarpataMap = new HashMap<>();
        paucarpataMap.put("10kv", cat1);
        paucarpataMap.put("33kv", cat4);
        eppMapping.put("paucarpata", paucarpataMap);

        // Tiabaya
        Map<String, List<String>> tiabayaMap = new HashMap<>();
        tiabayaMap.put("10kv", cat1);
        tiabayaMap.put("33kv", cat4);
        eppMapping.put("tiabaya", tiabayaMap);

        // Porongoche
        Map<String, List<String>> porongocheMap = new HashMap<>();
        porongocheMap.put("10kv", cat1);
        porongocheMap.put("33kv", cat4);
        eppMapping.put("porongoche", porongocheMap);

        // Lambramani
        Map<String, List<String>> lambramaniMap = new HashMap<>();
        lambramaniMap.put("10kv", cat1);
        lambramaniMap.put("33kv", cat4);
        eppMapping.put("lambramani", lambramaniMap);

        // Real Plaza
        Map<String, List<String>> realPlazaMap = new HashMap<>();
        realPlazaMap.put("10kv", cat1);
        realPlazaMap.put("33kv", cat4);
        eppMapping.put("real plaza", realPlazaMap);

        // Base Islay
        Map<String, List<String>> baseIslayMap = new HashMap<>();
        baseIslayMap.put("10kv", cat1);
        baseIslayMap.put("33kv", cat4);
        baseIslayMap.put("138kv", cat4);
        eppMapping.put("base islay", baseIslayMap);

        // Mollendo
        Map<String, List<String>> mollendoMap = new HashMap<>();
        mollendoMap.put("10kv", cat1);
        mollendoMap.put("33kv", cat4);
        eppMapping.put("mollendo", mollendoMap);

        // Matarani
        Map<String, List<String>> mataraniMap = new HashMap<>();
        mataraniMap.put("10kv", cat1);
        mataraniMap.put("33kv", cat4);
        eppMapping.put("matarani", mataraniMap);

        // Agua Lima
        Map<String, List<String>> aguaLimaMap = new HashMap<>();
        aguaLimaMap.put("10kv", cat1);
        aguaLimaMap.put("33kv", cat4);
        eppMapping.put("agua lima", aguaLimaMap);

        // Cocachacra
        Map<String, List<String>> cocachacraMap = new HashMap<>();
        cocachacraMap.put("10kv", cat1);
        cocachacraMap.put("33kv", cat4);
        eppMapping.put("cocachacra", cocachacraMap);

        // Chucarapi
        Map<String, List<String>> chucarapiMap = new HashMap<>();
        chucarapiMap.put("10kv", cat1);
        chucarapiMap.put("33kv", cat4);
        eppMapping.put("chucarapi", chucarapiMap);

        // Reparticion
        Map<String, List<String>> reparticionMap = new HashMap<>();
        reparticionMap.put("10kv", cat1);
        reparticionMap.put("22.9kv", cat3);
        reparticionMap.put("138kv", cat4);
        eppMapping.put("reparticion", reparticionMap);

        // Majes
        Map<String, List<String>> majesMap = new HashMap<>();
        majesMap.put("10kv", cat1);
        majesMap.put("22.9kv", cat3);
        majesMap.put("60kv", cat4);
        majesMap.put("138kv", cat4);
        eppMapping.put("majes", majesMap);

        // Corire
        Map<String, List<String>> corireMap = new HashMap<>();
        corireMap.put("22.9kv", cat3);
        corireMap.put("60kv", cat4);
        eppMapping.put("corire", corireMap);

        // Chuquibamba
        Map<String, List<String>> chuquibambaMap = new HashMap<>();
        chuquibambaMap.put("22.9kv", cat3);
        chuquibambaMap.put("60kv", cat3);  // según tu ejemplo, ambas opciones dan categoría 3
        eppMapping.put("chuquibamba", chuquibambaMap);

        // Camaná (nota: normalizamos "Camaná" a "camana")
        Map<String, List<String>> camanaMap = new HashMap<>();
        camanaMap.put("10kv", cat1);
        camanaMap.put("22.9kv", cat3);
        camanaMap.put("138kv", cat4);
        eppMapping.put("camana", camanaMap);

        // Jahuay
        Map<String, List<String>> jahuayMap = new HashMap<>();
        jahuayMap.put("22.9kv", cat3);
        jahuayMap.put("33kv", cat4);
        eppMapping.put("jahuay", jahuayMap);

        // La huerta
        Map<String, List<String>> laHuertaMap = new HashMap<>();
        laHuertaMap.put("22.9kv", cat3);
        laHuertaMap.put("33kv", cat4);
        laHuertaMap.put("60kv", cat4);
        laHuertaMap.put("138kv", cat4);
        eppMapping.put("la huerta", laHuertaMap);

        // Ocoña
        Map<String, List<String>> oconaMap = new HashMap<>();
        oconaMap.put("10kv", cat1);
        oconaMap.put("33kv", cat4);
        eppMapping.put("ocona", oconaMap);

        // Caravelí (nota: "Caravelí" se normaliza a "caraveli")
        Map<String, List<String>> caraveliMap = new HashMap<>();
        caraveliMap.put("10kv", cat1);
        caraveliMap.put("33kv", cat4);
        eppMapping.put("caraveli", caraveliMap);

        // Callalli
        Map<String, List<String>> callalliMap = new HashMap<>();
        callalliMap.put("22.9kv", cat3);
        callalliMap.put("60kv", cat4);
        callalliMap.put("138kv", cat4);
        eppMapping.put("callalli", callalliMap);

        // Bella Unión (nota: se normaliza a "bella union")
        Map<String, List<String>> bellaUnionMap = new HashMap<>();
        bellaUnionMap.put("22.9kv", cat3);
        bellaUnionMap.put("60kv", cat4);
        eppMapping.put("bella union", bellaUnionMap);

        // Chala
        Map<String, List<String>> chalaMap = new HashMap<>();
        chalaMap.put("22.9kv", cat3);
        chalaMap.put("60kv", cat4);
        eppMapping.put("chala", chalaMap);

        // Central Atico
        Map<String, List<String>> centralAticoMap = new HashMap<>();
        centralAticoMap.put("10kv", cat1);
        centralAticoMap.put("0.6kv", cat3);
        eppMapping.put("central atico", centralAticoMap);
    }

    /**
     * Normaliza una cadena eliminando espacios, acentos y convirtiéndola a minúsculas.
     */
    private String normalizeString(String s) {
        if (s == null) return "";
        return Normalizer.normalize(s.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    }

    /**
     * Configura los CheckBoxes de EPP según el lugar y la tensión seleccionados.
     */
    private void configurarCheckboxes(String lugar, String tension) {
        linearLayoutCheckboxes.removeAllViews();
        List<String> eppItems = new ArrayList<>();

        String lugarNorm = normalizeString(lugar).toLowerCase(Locale.getDefault());
        String tensionNorm = tension.trim().toLowerCase(Locale.getDefault());

        Log.d("CheckboxFragment", "Lugar recibido: '" + lugar + "', normalizado: '" + lugarNorm +
                "', Tensión: '" + tensionNorm + "'");

        Map<String, List<String>> tensionMap = eppMapping.get(lugarNorm);
        if (tensionMap != null) {
            eppItems = tensionMap.get(tensionNorm);
            if (eppItems == null) {
                eppItems = new ArrayList<>();
            }
        }
        for (String item : eppItems) {
            CheckBox checkBox = new CheckBox(getActivity());
            checkBox.setText(item);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 8, 0, 8);
            checkBox.setLayoutParams(params);
            linearLayoutCheckboxes.addView(checkBox);
        }
    }

//    private void guardarFormulario(String dni, String nombres, String apellidos, String lugar, String tension, Date fechaSeleccionada) {
//        if (dni == null || nombres == null || apellidos == null ||
//                dni.isEmpty() || nombres.isEmpty() || apellidos.isEmpty()) {
//            Toast.makeText(getActivity(), "Complete todos los campos", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        Bitmap firmaBitmap = signaturePad.getSignatureBitmap();
//        String firmaBase64 = "";
//        if (firmaBitmap != null) {
//            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
//            firmaBitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream);
//            firmaBase64 = Base64.encodeToString(byteArrayOutputStream.toByteArray(), Base64.DEFAULT);
//        }
//
//        ArrayList<String> checkboxesSeleccionados = new ArrayList<>();
//        int childCount = linearLayoutCheckboxes.getChildCount();
//        for (int i = 0; i < childCount; i++) {
//            View child = linearLayoutCheckboxes.getChildAt(i);
//            if (child instanceof CheckBox) {
//                CheckBox checkBox = (CheckBox) child;
//                if (checkBox.isChecked()) {
//                    checkboxesSeleccionados.add(checkBox.getText().toString());
//                }
//            }
//        }
//
//        String deviceId = Settings.Secure.getString(getActivity().getContentResolver(), Settings.Secure.ANDROID_ID);
//
//        Map<String, Object> formulario = new HashMap<>();
//        formulario.put("dni", dni);
//        formulario.put("nombres", nombres);
//        formulario.put("apellidos", apellidos);
//        formulario.put("lugar", lugar);
//        formulario.put("tension", tension);
//        formulario.put("fecha", fechaSeleccionada);
//        formulario.put("firma", firmaBase64);
//        formulario.put("checkboxes", checkboxesSeleccionados);
//        formulario.put("deviceId", deviceId);
//
//        db.collection("subestaciones")
//                .document(normalizeString(lugar).toUpperCase())
//                .collection("formularios")
//                .add(formulario)
//                .addOnSuccessListener(documentReference -> {
//                    Toast.makeText(getActivity(), "Datos guardados correctamente ✅", Toast.LENGTH_SHORT).show();
//                    Intent intent = new Intent(getActivity(), OperariosActivity.class);
//                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                    startActivity(intent);
//                })
//                .addOnFailureListener(e -> {
//                    Toast.makeText(getActivity(), "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
//                });
//    }
}
