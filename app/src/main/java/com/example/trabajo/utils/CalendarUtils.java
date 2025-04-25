package com.example.trabajo.utils;

import com.example.trabajo.modelos.DateNumberModel;
import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class CalendarUtils {

    public static String getCurrentDatetimeStr() {
        Calendar calendario = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", new Locale("es", "PE"));
        return sdf.format(calendario.getTime());
    }


    public static Long getCurrentTimestamp() {
        Calendar calendario = Calendar.getInstance();
        return calendario.getTimeInMillis();
    }

    public static Date getCurrentTime() {
        Calendar calendario = Calendar.getInstance();
        return calendario.getTime();
    }

    public static DateNumberModel getDateNumber() {
        Calendar calendario = Calendar.getInstance();
        DateNumberModel dateNumber = new DateNumberModel();
        dateNumber.setYear(calendario.get(Calendar.YEAR));
        dateNumber.setMonth(calendario.get(Calendar.MONTH));
        dateNumber.setDayOfMonth(calendario.get(Calendar.DAY_OF_MONTH));
        return dateNumber;
    }

    public static String dateToString(int year, int month, int day) {
        Calendar calendario = Calendar.getInstance();
        calendario.set(year, month, day);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", new Locale("es", "PE"));
        return sdf.format(calendario.getTime());

    }

//    public static Date getDatetime() {
//        return new Date();
//    }

    public static String timestampToString(Timestamp timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", new Locale("es", "PE"));
        return sdf.format(timestamp.toDate());
    }

    public static String datetimeToString(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", new Locale("es", "PE"));
        return sdf.format(date);
    }

//    public static String getShortDate(Date date) {
//        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", new Locale("es", "PE"));
//        return sdf.format(date);
//    }

    public static Date startDate(String fecha) {
        try {
            return getDatetimeCustom(fecha, 0, 0, 0);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static Date endDate(String fecha) {
        try {
            return getDatetimeCustom(fecha, 23, 59, 59);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Date getDatetimeCustom(String fecha, int hour, int minute, int second) {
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

    public static Long datetimeStringToTimestamp(String fechaHora) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", new Locale("es", "PE"));
            Date fechaFiltro = sdf.parse(fechaHora);
            Calendar cal = Calendar.getInstance();
            cal.setTime(fechaFiltro);
//            cal.set(Calendar.HOUR_OF_DAY, 0);
//            cal.set(Calendar.MINUTE, 0);
//            cal.set(Calendar.SECOND, 0);
            return cal.getTimeInMillis();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
