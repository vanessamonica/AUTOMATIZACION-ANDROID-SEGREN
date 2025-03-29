package com.example.trabajo.operarios;

import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.trabajo.operarios.modelos.FormularioModelo;

public class ViewModelOperador extends ViewModel {

    // LiveData para observar cambios
    private final MutableLiveData<DialogFragment> _nextFragment = new MutableLiveData<>();
//    private final MutableLiveData<FormularioEntity> _formularioEntity = new MutableLiveData<>();
    private FormularioModelo _formularioModelo;

    // Método para disparar un evento
    public void goFragment(DialogFragment dialogFragment) {
        _nextFragment.setValue(dialogFragment);
        //formChecks.setValue("El botón fue presionado");
    }

    public LiveData<DialogFragment> getFragment() {
        return _nextFragment;
    }

    public void setFormularioEntity(FormularioModelo formularioModelo) {
        this._formularioModelo = formularioModelo;
    }

    public FormularioModelo getFormularioEntity() {
        return _formularioModelo;
    }

}
