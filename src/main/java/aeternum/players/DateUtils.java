package aeternum.players;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;


public class DateUtils {

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
    private static final int RESET_HOUR = 6;

    static {
        DATE_FORMAT.setTimeZone(TimeZone.getTimeZone("Europe/Moscow"));
    }

    public static String getGameDay() {
        Calendar cal = Calendar.getInstance();
        cal.setTimeZone(TimeZone.getTimeZone("Europe/Moscow"));

        if (cal.get(Calendar.HOUR_OF_DAY) < RESET_HOUR) {
            cal.add(Calendar.DATE, -1);
        }

        return DATE_FORMAT.format(cal.getTime());
    }


    public static boolean isConsecutiveDay(String date1, String date2) {
        try {
            Date d1 = DATE_FORMAT.parse(date1);
            Date d2 = DATE_FORMAT.parse(date2);

            long diff = d2.getTime() - d1.getTime();
            long days = diff / (24 * 60 * 60 * 1000);

            return days == 1;
        } catch (Exception e) {
            return false;
        }
    }


    public static int getDaysBetween(String date1, String date2) {
        try {
            Date d1 = DATE_FORMAT.parse(date1);
            Date d2 = DATE_FORMAT.parse(date2);

            long diff = Math.abs(d2.getTime() - d1.getTime());
            return (int) (diff / (24 * 60 * 60 * 1000));
        } catch (Exception e) {
            return Integer.MAX_VALUE;
        }
    }


    public static String getTimeUntilReset() {
        Calendar cal = Calendar.getInstance();
        cal.setTimeZone(TimeZone.getTimeZone("Europe/Moscow"));

        Calendar reset = Calendar.getInstance();
        reset.setTimeZone(TimeZone.getTimeZone("Europe/Moscow"));
        reset.set(Calendar.HOUR_OF_DAY, RESET_HOUR);
        reset.set(Calendar.MINUTE, 0);
        reset.set(Calendar.SECOND, 0);
        reset.set(Calendar.MILLISECOND, 0);

        if (cal.after(reset)) {
            reset.add(Calendar.DATE, 1);
        }

        long diff = reset.getTimeInMillis() - cal.getTimeInMillis();
        long hours = diff / (60 * 60 * 1000);
        long minutes = (diff % (60 * 60 * 1000)) / (60 * 1000);

        return String.format("%02d:%02d", hours, minutes);
    }
}