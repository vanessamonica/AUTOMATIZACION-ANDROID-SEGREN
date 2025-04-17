package com.example.trabajo.supervisores.formulario;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.compose.ui.platform.ComposeView;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.trabajo.R;
import com.example.trabajo.jcompose.InfoSupervisorActivityKt;
import com.example.trabajo.jcompose.puente.ComposeViewManager;


public class InfoSupervisorFragment extends Fragment {

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public InfoSupervisorFragment() {
        // Required empty public constructor
    }

    public static InfoSupervisorFragment newInstance(String param1, String param2) {
        InfoSupervisorFragment fragment = new InfoSupervisorFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_info_supervisor, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ComposeView composeView = (ComposeView) view.findViewById(R.id.composevisor);
        ComposeViewManager.INSTANCE.setComposableContent(
                composeView,
                InfoSupervisorActivityKt::InformacionSupervisor,
                ""

        );
    }
}