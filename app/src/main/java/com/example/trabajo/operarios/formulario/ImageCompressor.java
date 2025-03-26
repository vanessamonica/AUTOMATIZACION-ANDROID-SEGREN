package com.example.trabajo.operarios.formulario;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class ImageCompressor {

    public static File compress(Context context, String filePath) throws IOException {
        File file = new File(filePath);
        long fileSizeInBytes = file.length();
        double fileSizeInMB = fileSizeInBytes / (1024.0 * 1024.0);

        if (fileSizeInMB > 0.5) {
            return compressImage(context, filePath, 0.5);
        }
        return file;
    }

    private static File compressImage(Context context, String filePath, double targetMB) throws IOException {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = false;

        Bitmap bitmap = BitmapFactory.decodeFile(filePath, options);
        ExifInterface exif = new ExifInterface(filePath);
        int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
        bitmap = rotateBitmap(bitmap, orientation);

        File outputFile = new File(context.getCacheDir(), new File(filePath).getName());
        FileOutputStream fos = new FileOutputStream(outputFile);

        int quality = calculateQuality(filePath, targetMB);
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, fos);
        fos.close();

        return outputFile;
    }

    private static int calculateQuality(String filePath, double targetMB) {
        double fileSizeInMB = getFileSizeInMB(filePath);
        return (int) ((targetMB / fileSizeInMB) * 85); // 85 como calidad máxima
    }

    private static double getFileSizeInMB(String filePath) {
        File file = new File(filePath);
        return file.length() / (1024.0 * 1024.0);
    }

    private static Bitmap rotateBitmap(Bitmap bitmap, int orientation) {
        Matrix matrix = new Matrix();
        switch (orientation) {
            case ExifInterface.ORIENTATION_ROTATE_90:
                matrix.postRotate(90);
                break;
            case ExifInterface.ORIENTATION_ROTATE_180:
                matrix.postRotate(180);
                break;
            case ExifInterface.ORIENTATION_ROTATE_270:
                matrix.postRotate(270);
                break;
            default:
                return bitmap;
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
    }
}