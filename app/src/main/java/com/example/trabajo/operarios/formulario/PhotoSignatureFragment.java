package com.example.trabajo.operarios.formulario;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;

import java.text.Normalizer;

import android.provider.Settings;
import android.util.Base64;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.trabajo.operarios.OperadorActivity;
import com.example.trabajo.R;
import com.example.trabajo.operarios.ViewModelOperador;
import com.example.trabajo.operarios.modelos.FormularioModelo;
import com.github.gcacace.signaturepad.views.SignaturePad;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import com.google.firebase.firestore.FieldValue;

public class PhotoSignatureFragment extends DialogFragment {

    private ImageView imageViewPhoto;
    private SignaturePad signaturePad;
    private ImageButton btnTakePhoto, btnClearSignature;
    private Button btnGuardar;
    private Bitmap photoBitmap;
    private String currentPhotoPath;

    // Datos recibidos del fragmento anterior
    private String dni, nombres, apellidos, lugar, tension;
    private Date fecha;
    private java.util.ArrayList<String> eppSeleccionados;

    private FirebaseFirestore db;

    // Launcher para tomar foto
    private ActivityResultLauncher<Intent> takePictureLauncher;
    // Launcher para solicitar permiso de cámara
    private ActivityResultLauncher<String> requestCameraPermissionLauncher;

    private ViewModelOperador viewModelOperador;

    public PhotoSignatureFragment() {
    }


    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(R.layout.fragment_photo_signature);

        // Ajustar el tamaño del diálogo
        dialog.getWindow().setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        );

        viewModelOperador = new ViewModelProvider(requireActivity()).get(ViewModelOperador.class);

        db = FirebaseFirestore.getInstance();

        // Recuperar datos del Bundle
//        Bundle bundle = getArguments();
//        if (bundle != null) {
//            dni = bundle.getString("dni");
//            nombres = bundle.getString("nombres");
//            apellidos = bundle.getString("apellidos");
//            lugar = bundle.getString("lugar");
//            tension = bundle.getString("tension");
//            long fechaMillis = bundle.getLong("fecha", 0);
//            fecha = new Date(fechaMillis);
//            eppSeleccionados = bundle.getStringArrayList("epp");
//        }

        FormularioModelo formularioModelo = viewModelOperador.getFormularioEntity();
        if (formularioModelo != null) {
            dni = formularioModelo.getDni();
            nombres = formularioModelo.getNombres();
            apellidos = formularioModelo.getApellidos();
            lugar = formularioModelo.getLugar();
            tension = formularioModelo.getTension();
            long fechaMillis = formularioModelo.getFecha();
            fecha = new Date(fechaMillis);
            eppSeleccionados = formularioModelo.getEpp();
        }

        imageViewPhoto = dialog.findViewById(R.id.imageViewPhoto);
        signaturePad = dialog.findViewById(R.id.signaturePad);
        btnTakePhoto = dialog.findViewById(R.id.btnTakePhoto);
        btnClearSignature = dialog.findViewById(R.id.btnClearSignature);
        btnGuardar = dialog.findViewById(R.id.btnGuardar);

        // Botón para borrar la firma
        btnClearSignature.setOnClickListener(v -> signaturePad.clear());

        // Evitar guardar el estado de estas vistas para no serializar el Bitmap
        imageViewPhoto.setSaveEnabled(false);
        signaturePad.setSaveEnabled(false);

        // Configurar SignaturePad con fondo distintivo
        signaturePad.setPenColor(Color.BLACK);
        signaturePad.setBackgroundColor(Color.parseColor("#FFF3E0")); // Fondo naranja claro

        // Registrar launcher para tomar foto
        takePictureLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                (ActivityResult result) -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        // Intentamos obtener el thumbnail si está presente
                        if (result.getData() != null && result.getData().getExtras() != null &&
                                result.getData().getExtras().containsKey("data")) {
                            photoBitmap = (Bitmap) result.getData().getExtras().get("data");
                        }
                        // Si no se obtuvo el thumbnail (usando EXTRA_OUTPUT), cargar desde el archivo
                        if (photoBitmap == null && currentPhotoPath != null) {
                            try {
                                Uri photoURI = FileProvider.getUriForFile(requireContext(),
                                        "com.example.trabajo.fileprovider", new File(currentPhotoPath));
                                photoBitmap = MediaStore.Images.Media.getBitmap(requireActivity().getContentResolver(), photoURI);
                                // Corregir la orientación para que se muestre tal como fue tomada
                                photoBitmap = fixOrientation(photoBitmap, currentPhotoPath);
                            } catch (IOException e) {
                                e.printStackTrace();
                                Toast.makeText(getActivity(), "Error al cargar la imagen", Toast.LENGTH_SHORT).show();
                            }
                        }
                        if (photoBitmap != null) {
                            imageViewPhoto.setImageBitmap(photoBitmap);
                            imageViewPhoto.setVisibility(View.VISIBLE);
                            imageViewPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        } else {
                            Toast.makeText(getActivity(), "No se pudo obtener la foto", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        // Registrar launcher para solicitar permiso de cámara
        requestCameraPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                granted -> {
                    if (granted) {
                        launchCamera();
                    } else {
                        Toast.makeText(getActivity(), "El permiso de cámara es obligatorio para tomar foto", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        btnTakePhoto.setOnClickListener(v -> checkCameraPermissionAndTakePhoto());
        btnGuardar.setOnClickListener(v -> guardarFormularioCompleto());

        return dialog;

    }

    /*
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_photo_signature, container, false);
        db = FirebaseFirestore.getInstance();

        // Recuperar datos del Bundle
        Bundle bundle = getArguments();
        if (bundle != null) {
            dni = bundle.getString("dni");
            nombres = bundle.getString("nombres");
            apellidos = bundle.getString("apellidos");
            lugar = bundle.getString("lugar");
            tension = bundle.getString("tension");
            long fechaMillis = bundle.getLong("fecha", 0);
            fecha = new Date(fechaMillis);
            eppSeleccionados = bundle.getStringArrayList("epp");
        }

        imageViewPhoto = view.findViewById(R.id.imageViewPhoto);
        signaturePad = view.findViewById(R.id.signaturePad);
        btnTakePhoto = view.findViewById(R.id.btnTakePhoto);
        btnClearSignature = view.findViewById(R.id.btnClearSignature);
        btnGuardar = view.findViewById(R.id.btnGuardar);

        // Botón para borrar la firma
        btnClearSignature.setOnClickListener(v -> signaturePad.clear());

        // Evitar guardar el estado de estas vistas para no serializar el Bitmap
        imageViewPhoto.setSaveEnabled(false);
        signaturePad.setSaveEnabled(false);

        // Configurar SignaturePad con fondo distintivo
        signaturePad.setPenColor(Color.BLACK);
        signaturePad.setBackgroundColor(Color.parseColor("#FFF3E0")); // Fondo naranja claro

        // Registrar launcher para tomar foto
        takePictureLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                (ActivityResult result) -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        // Intentamos obtener el thumbnail si está presente
                        if (result.getData() != null && result.getData().getExtras() != null &&
                                result.getData().getExtras().containsKey("data")) {
                            photoBitmap = (Bitmap) result.getData().getExtras().get("data");
                        }
                        // Si no se obtuvo el thumbnail (usando EXTRA_OUTPUT), cargar desde el archivo
                        if (photoBitmap == null && currentPhotoPath != null) {
                            try {
                                Uri photoURI = FileProvider.getUriForFile(requireContext(),
                                        "com.example.trabajo.fileprovider", new File(currentPhotoPath));
                                photoBitmap = MediaStore.Images.Media.getBitmap(requireActivity().getContentResolver(), photoURI);
                                // Corregir la orientación para que se muestre tal como fue tomada
                                photoBitmap = fixOrientation(photoBitmap, currentPhotoPath);
                            } catch (IOException e) {
                                e.printStackTrace();
                                Toast.makeText(getActivity(), "Error al cargar la imagen", Toast.LENGTH_SHORT).show();
                            }
                        }
                        if (photoBitmap != null) {
                            imageViewPhoto.setImageBitmap(photoBitmap);
                            imageViewPhoto.setVisibility(View.VISIBLE);
                            imageViewPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        } else {
                            Toast.makeText(getActivity(), "No se pudo obtener la foto", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        // Registrar launcher para solicitar permiso de cámara
        requestCameraPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                granted -> {
                    if (granted) {
                        launchCamera();
                    } else {
                        Toast.makeText(getActivity(), "El permiso de cámara es obligatorio para tomar foto", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        btnTakePhoto.setOnClickListener(v -> checkCameraPermissionAndTakePhoto());
        btnGuardar.setOnClickListener(v -> guardarFormularioCompleto());

        return view;
    }
*/
    private Bitmap fixOrientation(Bitmap bitmap, String photoPath) throws IOException {
        ExifInterface exif = new ExifInterface(photoPath);
        int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
        int rotationDegrees = 0;
        switch (orientation) {
            case ExifInterface.ORIENTATION_ROTATE_90:
                rotationDegrees = 90;
                break;
            case ExifInterface.ORIENTATION_ROTATE_180:
                rotationDegrees = 180;
                break;
            case ExifInterface.ORIENTATION_ROTATE_270:
                rotationDegrees = 270;
                break;
            default:
                rotationDegrees = 0;
        }
        if (rotationDegrees != 0) {
            Matrix matrix = new Matrix();
            matrix.postRotate(rotationDegrees);
            return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
        }
        return bitmap;
    }

    private void checkCameraPermissionAndTakePhoto() {
        if (ContextCompat.checkSelfPermission(requireContext(), android.Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            launchCamera();
        } else {
            requestCameraPermissionLauncher.launch(android.Manifest.permission.CAMERA);
        }
    }

    private void launchCamera() {
        // Limpiar la foto anterior para forzar que se reemplace
        photoBitmap = null;
        imageViewPhoto.setImageBitmap(null);

        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
            File photoFile = null;
            try {
                photoFile = createImageFile();
            } catch (IOException ex) {
                Toast.makeText(getActivity(), "Error creando archivo", Toast.LENGTH_SHORT).show();
            }
            if (photoFile != null) {
                Uri photoURI = FileProvider.getUriForFile(requireContext(),
                        "com.example.trabajo.fileprovider", photoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                takePictureLauncher.launch(takePictureIntent);
            }
        } else {
            Toast.makeText(getActivity(), "No se encontró una aplicación de cámara", Toast.LENGTH_SHORT).show();
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = requireActivity().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(imageFileName, ".jpg", storageDir);
        currentPhotoPath = image.getAbsolutePath();
        return image;
    }

    private void guardarFormularioCompleto() {
        if (photoBitmap == null || signaturePad.isEmpty()) {
            Toast.makeText(getActivity(), "Debe tomar una foto y firmar", Toast.LENGTH_SHORT).show();
            return;
        }


        try {
            // 1. Comprimir la imagen
            File compressedImageFile = ImageCompressor.compress(requireContext(), currentPhotoPath);

            // 2. Convertir a Bitmap desde el archivo comprimido
            Bitmap compressedBitmap = BitmapFactory.decodeFile(compressedImageFile.getAbsolutePath());

            // 3. Convertir a Base64
            ByteArrayOutputStream photoStream = new ByteArrayOutputStream();
            compressedBitmap.compress(Bitmap.CompressFormat.JPEG, 80, photoStream);
            String photoBase64 = Base64.encodeToString(photoStream.toByteArray(), Base64.DEFAULT);


            // Convertir firma a Base64
            Bitmap firmaBitmap = signaturePad.getSignatureBitmap();
            ByteArrayOutputStream firmaStream = new ByteArrayOutputStream();
            firmaBitmap.compress(Bitmap.CompressFormat.JPEG, 70, firmaStream); // 70% calidad
            String firmaBase64 = Base64.encodeToString(firmaStream.toByteArray(), Base64.DEFAULT);

            String deviceId = Settings.Secure.getString(getActivity().getContentResolver(), Settings.Secure.ANDROID_ID);

            Map<String, Object> formulario = new HashMap<>();
            formulario.put("dni", dni);
            formulario.put("nombres", nombres);
            formulario.put("apellidos", apellidos);
            formulario.put("lugar", lugar);
            formulario.put("tension", tension);
            formulario.put("fechaSeleccionada", fecha);
// Agregar campo de timestamp para ordenación
            formulario.put("fechaCreacion", FieldValue.serverTimestamp());
            formulario.put("checkboxes", eppSeleccionados);
            // Guarda la imagen como Base64
            formulario.put("foto", photoBase64);
            formulario.put("firma", firmaBase64);
            formulario.put("deviceId", deviceId);
            formulario.put("aprobado", false);

            db.collection("formularios")
                    .add(formulario)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(getActivity(), "Datos guardados correctamente ✅", Toast.LENGTH_SHORT).show();
//                    Intent intent = new Intent(getActivity(), OperariosActivity.class);
//                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                    startActivity(intent);
                        Intent intent = new Intent(getActivity(), OperadorActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(intent);
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(getActivity(), "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();

                    });

        /*
            db.collection("subestaciones")
                    .document(normalizeString(lugar).toUpperCase())
                    .collection("formularios")
                    .add(formulario)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(getActivity(), "Datos guardados correctamente ✅", Toast.LENGTH_SHORT).show();
//                    Intent intent = new Intent(getActivity(), OperariosActivity.class);
//                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                    startActivity(intent);
                        Intent intent = new Intent(getActivity(), OperadorActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(intent);
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(getActivity(), "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
            */

        } catch (IOException e) {
            Toast.makeText(getActivity(), "Error comprimiendo imagen: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private String normalizeString(String s) {
        if (s == null) return "";
        return Normalizer.normalize(s.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    }
}
