// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:56:13 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.time;

import java.util.*;
import edu.ucar.rap.util.log.Log;

/**
 * Subclass of DateFormatCalendarWrapper that always returns now (current system time)
 * plus an offset.
 * Warning, not all DateFormatCalendarWrapper methods may be consistantly overridden.
 */
public class NowDateFormatCalendarWrapper extends DateFormatCalendarWrapper
{
//ADD: make sure all DateFormatCalendarWrapper methods are consistant, e.g. setTime?

  //============================================================== Fields ===//

  /**
   * Offset from now in seconds;
   */
    private int offset = 0;

  //======================================================== Constructors ===//

    public NowDateFormatCalendarWrapper() {
        this( 0 );
    }

    /**
     * DateFormatCalendarWrapper that returns now + offset (in seconds).
     * @param offset
     */
    public NowDateFormatCalendarWrapper( int offset ) {
        this.offset = offset;
    }

  //============================================================= Methods ===//

    public long getTime() {
        DateFormatCalendarWrapper now = new DateFormatCalendarWrapper();
        long time = now.getTime() + offset;
        return time;
    }

    public boolean equals( Object o ) {
        boolean b = ( o instanceof NowDateFormatCalendarWrapper && offset == ((NowDateFormatCalendarWrapper) o).getOffset() );
        return b;
    }
    //ADD: impl hashCode?

    public Calendar getCalendar()
    {
        DateFormatCalendarWrapper now = new DateFormatCalendarWrapper();
        Calendar cal = now.getCalendar();
        cal.add( Calendar.SECOND, offset );
        return cal;
    }

    public void add( int field, int amount )
    {
        DateFormatCalendarWrapper now = new DateFormatCalendarWrapper();
        Calendar cal = now.getCalendar();
        long now_time = ((cal.getTime().getTime()) / 1000);
        cal.add( field, amount );
        long then_time = ((cal.getTime().getTime()) / 1000);
        offset = (int) (then_time - now_time);
    }

    public int getOffset() {
        return offset;
    }

    public String toString()
    {

        Calendar cal = getCalendar();
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH) + 1;
        int day = cal.get(Calendar.DAY_OF_MONTH);
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        int min = cal.get(Calendar.MINUTE);
        int sec = cal.get(Calendar.SECOND);

        String dateString = Integer.toString(year) + "-" +
            (month < 10 ? "0" : "") + Integer.toString(month) + "-" +
            (day < 10 ? "0" : "") + Integer.toString(day) + " " +
            (hour < 10 ? "0" : "") + Integer.toString(hour) + ":" +
            (min < 10 ? "0" : "") + Integer.toString(min) + ":" +
            (sec < 10 ? "0" : "") + Integer.toString(sec);

        if (showTimeZone) {
            dateString += " " + getCalendar().getTimeZone().getID();
        }

        debuggableString = dateString;

        return dateString;
    }


    public static void main( String[] args ) {
        NowDateFormatCalendarWrapper now = new NowDateFormatCalendarWrapper();
        System.out.println("now: " + now);
        NowDateFormatCalendarWrapper then = new NowDateFormatCalendarWrapper( -3600 );
        System.out.println("then: " + then);
        now.add( Calendar.HOUR, -1 );
        System.out.println("then again: " + now);

    }
}



