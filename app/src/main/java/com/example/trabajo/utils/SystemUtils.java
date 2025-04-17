package com.example.trabajo.utils;

import android.app.Activity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;

public class SystemUtils {
    public static void ocultarTeclado(Activity activity) {
        // Obtén la vista actual enfocada
        View view = activity.getCurrentFocus();

        if (view != null) {
            // Obtén el InputMethodManager para manejar el teclado
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Activity.INPUT_METHOD_SERVICE);
            // Esconde el teclado
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }
}
