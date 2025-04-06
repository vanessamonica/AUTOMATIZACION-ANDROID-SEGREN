package com.example.trabajo.supervisores;

import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.trabajo.FormularioModelo;

import java.util.ArrayList;
import java.util.List;

public class ViewModelSupervisor extends ViewModel {

    private List<FormularioModelo> _formularioModelos;
    private final MutableLiveData<List<FormularioModelo>> _formularios = new MutableLiveData<>();
//    private final MutableLiveData<String> _updateAprobForm = new MutableLiveData<>();

    public void setFormularioModelo(List<FormularioModelo> formularioModelo) {
        this._formularioModelos = formularioModelo;
    }

    public List<FormularioModelo> getFormularioModelo() {
        return _formularioModelos;
    }

    public void setRemoveFormularios(List<FormularioModelo> formularios){
        this._formularios.setValue(formularios);
    }

    public LiveData<List<FormularioModelo>> getRemoveFormularios() {
        return _formularios;
    }


}
