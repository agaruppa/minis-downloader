package com.tachibana.downloader.core.utils;

import android.content.Context;
import android.os.SystemClock;
import androidx.room.RoomDatabase;
import com.tachibana.downloader.R;
import java.util.Calendar;
import java.util.Formatter;
import java.util.Locale;
import java.util.concurrent.locks.ReentrantLock;

/* loaded from: classes3.dex */
public class DateUtils {
    public static final long SECOND_IN_MILLIS = 1000;
    private static String elapsedFormatDHMM = null;
    private static String elapsedFormatHMMSS = null;
    private static String elapsedFormatMMSS = null;
    private static String elapsedFormatSS = null;
    private static final ReentrantLock lock = new ReentrantLock();
    private static final int secondsInDay = 86400;
    private static final int secondsInHour = 3600;
    private static final int secondsInMinute = 60;

    public static String formatElapsedTime(Context context, long elapsedSeconds) {
        return formatElapsedTime(context, null, elapsedSeconds);
    }

    public static String formatElapsedTime(Context context, StringBuilder recycle, long elapsedSeconds) {
        long j;
        long j2;
        long j3;
        if (elapsedSeconds >= 86400) {
            j = elapsedSeconds / 86400;
            elapsedSeconds -= 86400 * j;
        } else {
            j = 0;
        }
        if (elapsedSeconds >= 3600) {
            j2 = elapsedSeconds / 3600;
            elapsedSeconds -= 3600 * j2;
        } else {
            j2 = 0;
        }
        if (elapsedSeconds >= 60) {
            j3 = elapsedSeconds / 60;
            elapsedSeconds -= 60 * j3;
        } else {
            j3 = 0;
        }
        if (recycle == null) {
            recycle = new StringBuilder(8);
        } else {
            recycle.setLength(0);
        }
        Formatter formatter = new Formatter(recycle, Locale.getDefault());
        initFormatStrings(context);
        return j > 0 ? formatter.format(elapsedFormatDHMM, Long.valueOf(j), Long.valueOf(j2), Long.valueOf(j3)).toString() : j2 > 0 ? formatter.format(elapsedFormatHMMSS, Long.valueOf(j2), Long.valueOf(j3), Long.valueOf(elapsedSeconds)).toString() : j3 > 0 ? formatter.format(elapsedFormatMMSS, Long.valueOf(j3), Long.valueOf(elapsedSeconds)).toString() : formatter.format(elapsedFormatSS, Long.valueOf(elapsedSeconds)).toString();
    }

    private static void initFormatStrings(Context context) {
        ReentrantLock reentrantLock = lock;
        reentrantLock.lock();
        try {
            elapsedFormatSS = context.getString(R.string.elapsed_time_format_ss);
            elapsedFormatMMSS = context.getString(R.string.elapsed_time_format_mm_ss);
            elapsedFormatHMMSS = context.getString(R.string.elapsed_time_format_h_mm_ss);
            elapsedFormatDHMM = context.getString(R.string.elapsed_time_format_d_h_mm);
            reentrantLock.unlock();
        } catch (Throwable th) {
            lock.unlock();
            throw th;
        }
    }

    public static long endOfToday(long timeMillis) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timeMillis);
        calendar.set(11, 23);
        calendar.set(12, 59);
        calendar.set(13, 59);
        calendar.set(14, RoomDatabase.MAX_BIND_PARAMETER_CNT);
        return calendar.getTimeInMillis();
    }

    public static long startOfToday(long timeMillis) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timeMillis);
        calendar.set(11, 0);
        calendar.set(12, 0);
        calendar.set(13, 0);
        calendar.set(14, 0);
        return calendar.getTimeInMillis();
    }

    public static long endOfYesterday(long timeMillis) {
        return endOfToday(timeMillis) - 86400000;
    }

    public static long startOfYesterday(long timeMillis) {
        return startOfToday(timeMillis) - 86400000;
    }

    public static long endOfWeek(long timeMillis) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timeMillis);
        calendar.set(11, 23);
        calendar.set(12, 59);
        calendar.set(13, 59);
        calendar.set(14, RoomDatabase.MAX_BIND_PARAMETER_CNT);
        calendar.set(7, calendar.getFirstDayOfWeek());
        calendar.add(3, 1);
        return calendar.getTimeInMillis();
    }

    public static long startOfWeek(long timeMillis) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timeMillis);
        calendar.set(11, 24);
        calendar.set(12, 0);
        calendar.set(13, 0);
        calendar.set(14, 0);
        calendar.set(7, calendar.getFirstDayOfWeek());
        return calendar.getTimeInMillis();
    }

    public static long endOfMonth(long timeMillis) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timeMillis);
        calendar.set(11, 23);
        calendar.set(12, 59);
        calendar.set(13, 59);
        calendar.set(14, RoomDatabase.MAX_BIND_PARAMETER_CNT);
        calendar.set(5, calendar.getActualMaximum(5));
        return calendar.getTimeInMillis();
    }

    public static long startOfMonth(long timeMillis) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timeMillis);
        calendar.set(11, 0);
        calendar.set(12, 0);
        calendar.set(13, 0);
        calendar.set(14, 0);
        calendar.set(5, 1);
        return calendar.getTimeInMillis();
    }

    public static long endOfYear(long timeMillis) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timeMillis);
        calendar.set(11, 23);
        calendar.set(12, 59);
        calendar.set(13, 59);
        calendar.set(14, RoomDatabase.MAX_BIND_PARAMETER_CNT);
        calendar.set(6, calendar.getActualMaximum(6));
        return calendar.getTimeInMillis();
    }

    public static long startOfYear(long timeMillis) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timeMillis);
        calendar.set(11, 0);
        calendar.set(12, 0);
        calendar.set(13, 0);
        calendar.set(14, 0);
        calendar.set(6, 1);
        return calendar.getTimeInMillis();
    }

    public static long elapsedRealtime() {
        return SystemClock.elapsedRealtime();
    }
}
