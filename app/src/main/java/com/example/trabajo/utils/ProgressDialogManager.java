package com.example.trabajo.utils;

import android.app.ProgressDialog;
import android.content.Context;

public class ProgressDialogManager {
    private static ProgressDialogManager instance;
    private ProgressDialog progressDialog;

    private ProgressDialogManager() {
        // Private constructor to prevent instantiation
    }

    public static synchronized ProgressDialogManager getInstance() {
        if (instance == null) {
            instance = new ProgressDialogManager();
        }
        return instance;
    }

    public void showProgressDialog(Context context, String message) {
        if (progressDialog == null) {
            progressDialog = new ProgressDialog(context);
            progressDialog.setMessage(message);
            progressDialog.setCancelable(false);
            progressDialog.show();
        }
    }

    public void dismissProgressDialog() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
            progressDialog = null;
        }
    }
}