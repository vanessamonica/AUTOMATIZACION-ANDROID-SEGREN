package com.example.trabajo.operarios;

import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.trabajo.modelos.FormularioSmallModelo;

import java.util.ArrayList;

public class ViewModelOperador extends ViewModel {
    private final MutableLiveData<DialogFragment> _nextFragment = new MutableLiveData<>();
    private FormularioSmallModelo _formularioModelo;

    // Método para disparar un evento
    public void goFragment(DialogFragment dialogFragment) {
        _nextFragment.setValue(dialogFragment);
    }

    public LiveData<DialogFragment> getFragment() {
        return _nextFragment;
    }

    public void setFormularioEntity(FormularioSmallModelo formularioModelo) {
        this._formularioModelo = formularioModelo;
    }

    public FormularioSmallModelo getFormularioEntity() {
        return _formularioModelo;
    }

    private final MutableLiveData<ArrayList<String>> selectedEpp = new MutableLiveData<>(new ArrayList<>());

    public LiveData<ArrayList<String>> getSelectedEpp() {
        return selectedEpp;
    }

    public void setSelectedEpp(ArrayList<String> selection) {
        selectedEpp.setValue(selection);
    }

}
