package com.example.trabajo;

import androidx.lifecycle.ViewModel;

import com.example.trabajo.modelos.LugarModel;

import java.util.HashMap;
import java.util.List;

public class ViewModelBase extends ViewModel {
    private HashMap<String,List<String>> lugarTensiones;
//    private List<LugarModel> lugarTensiones;

    public HashMap<String, List<String>> getLugarTensiones() {
        return lugarTensiones;
    }

    public void setLugarTensiones(HashMap<String, List<String>> lugarTensiones) {
        this.lugarTensiones = lugarTensiones;
    }

//
//    public List<LugarModel> getLugarTensiones() {
//        return lugarTensiones;
//    }
//
//    public void setLugarTensiones(List<LugarModel> lugarTensiones) {
//        this.lugarTensiones = lugarTensiones;
//    }
}
