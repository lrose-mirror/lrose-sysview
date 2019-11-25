// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:56:59 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.time;

import java.util.*;
import edu.ucar.rap.util.log.Log;

/**
 * Subclass of CalendarWrapper that always returns now (current system time)
 * plus an offset.
 * Warning, not all CalendarWrapper methods may be consistantly overridden.
 */
public class NowCalendarWrapper extends CalendarWrapper
{
//ADD: make sure all CalendarWrapper methods are consistant, e.g. setTime?

  //============================================================== Fields ===//

  /**
   * Offset from now in seconds;
   */
    private int offset = 0;

  //======================================================== Constructors ===//

    public NowCalendarWrapper() {
        this( 0 );
    }

    /**
     * CalendarWrapper that returns now + offset (in seconds).
     * @param offset
     */
    public NowCalendarWrapper( int offset ) {
        this.offset = offset;
    }

  //============================================================= Methods ===//

    public long getTime() {
        CalendarWrapper now = new CalendarWrapper();
        long time = now.getTime() + offset;
        return time;
    }

    public boolean equals( Object o ) {
        boolean b = ( o instanceof NowCalendarWrapper && offset == ((NowCalendarWrapper) o).getOffset() );
        return b;
    }
    //ADD: impl hashCode?

    public Calendar getCalendar()
    {
        CalendarWrapper now = new CalendarWrapper();
        Calendar cal = now.getCalendar();
        cal.add( Calendar.SECOND, offset );
        return cal;
    }

    public void add( int field, int amount )
    {
        CalendarWrapper now = new CalendarWrapper();
        Calendar cal = now.getCalendar();
        long now_time = ((cal.getTime().getTime()) / 1000);
        cal.add( field, amount );
        long then_time = ((cal.getTime().getTime()) / 1000);
        offset = (int) (then_time - now_time);
    }

    public int getOffset() {
        return offset;
    }

    public boolean isNow()
    {
      return (offset == 0);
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
        NowCalendarWrapper now = new NowCalendarWrapper();
        System.out.println("now: " + now);
        NowCalendarWrapper then = new NowCalendarWrapper( -3600 );
        System.out.println("then: " + then);
        now.add( Calendar.HOUR, -1 );
        System.out.println("then again: " + now);

    }
}



