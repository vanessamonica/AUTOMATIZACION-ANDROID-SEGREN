package com.example.trabajo.utils;

import android.graphics.Bitmap;

import java.io.ByteArrayOutputStream;

public class ImageUtils {
    public static ByteArrayOutputStream compressImage(Bitmap compressedBitmap) {
        ByteArrayOutputStream photoStream = new ByteArrayOutputStream();
        int quality = 100; // Comenzar con la máxima calidad
        compressedBitmap.compress(Bitmap.CompressFormat.JPEG, quality, photoStream);

        while (photoStream.toByteArray().length / 1024 > 500 && quality > 0) {
            photoStream.reset(); // Limpiar el stream
            quality -= 5; // Reducir la calidad en 5%
            compressedBitmap.compress(Bitmap.CompressFormat.JPEG, quality, photoStream);
        }

        return photoStream;
    }
}
