package com.example.trabajo.utils;

import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class CalendarUtils {

    public static String getCurrentDatetime() {
        Calendar calendario = Calendar.getInstance();
        //calendario.set(year, month, dayOfMonth);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", new Locale("es", "PE"));
        return sdf.format(calendario.getTime());
    }

    public static Long getTimeInMillis() {
        Calendar calendario = Calendar.getInstance();
        return calendario.getTimeInMillis();
    }

    public static int getYear() {
        Calendar calendario = Calendar.getInstance();
        return calendario.get(Calendar.YEAR);
    }

    public static int getMonth() {
        Calendar calendario = Calendar.getInstance();
        return calendario.get(Calendar.MONTH);
    }

    public static int getDayOfMonth() {
        Calendar calendario = Calendar.getInstance();
        return calendario.get(Calendar.DAY_OF_MONTH);
    }

    public static String getDatetimeText(int year, int month, int day) {
        Calendar calendario = Calendar.getInstance();
        calendario.set(year, month, day);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", new Locale("es", "PE"));
        return sdf.format(calendario.getTime());

    }

    public static String getDateText(int year, int month, int day) {
        Calendar calendario = Calendar.getInstance();
        calendario.set(year, month, day);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", new Locale("es", "PE"));
        return sdf.format(calendario.getTime());

    }

    public static Date getDatetime() {
        return new Date();
    }

    public static String getShortDatetime(Timestamp timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", new Locale("es", "PE"));
        return sdf.format(timestamp.toDate());
    }

    public static String getShortDatetime(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", new Locale("es", "PE"));
        return sdf.format(date);
    }

    public static String getShortDate(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", new Locale("es", "PE"));
        return sdf.format(date);
    }

    public static Date startDate(String fecha) {
        try {
            return getDatetimeFull(fecha, 0, 0, 0);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static Date endDate(String fecha) {
        try {
            return getDatetimeFull(fecha, 23, 59, 59);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Date getDatetimeFull(String fecha, int hour, int minute, int second) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", new Locale("es", "PE"));
            Date fechaFiltro = sdf.parse(fecha);
            Calendar cal = Calendar.getInstance();
            cal.setTime(fechaFiltro);
            cal.set(Calendar.HOUR_OF_DAY, hour);
            cal.set(Calendar.MINUTE, minute);
            cal.set(Calendar.SECOND, second);
            return cal.getTime();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static Long StringToDate(String fecha) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", new Locale("es", "PE"));
            Date fechaFiltro = sdf.parse(fecha);
            Calendar cal = Calendar.getInstance();
            cal.setTime(fechaFiltro);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            return cal.getTimeInMillis();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
