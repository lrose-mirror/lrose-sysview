// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:57:0 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.time;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import edu.ucar.rap.util.log.Log;


/**
 * A convenient class for dates and times.
 * As the name suggests, it wraps a Calendar, providing more functionality,
 * some convenient methods, and a useful debuggableString.
 * Note: it will be easy to make this Comparable too...
 * See NowCalendarWrapper & edu.ucar.rap.util.propertyEditor.CalendarEditPanel
 */
public class DateFormatCalendarWrapper implements java.io.Serializable
{
  /**
   *  The Calendar object which holds the actual date/time.
   */
  protected Calendar cal = null;

  /**
   * The clock skew (in seconds) between the local clock and authoritative time
   */
  protected static int clockSkewSeconds = 0;

  /**
   * Very useful for debugging
   * else would only see a number, and not a human-readable time
   */
  protected String debuggableString = null;

  /**
   * CalendarWrapper that is always now.
   */
  public static DateFormatCalendarWrapper NOW = new NowDateFormatCalendarWrapper();

  /**
   *  Flag indicating whether the Time Zone ID, (e.g. "GMT") shall
   *  be included when converting to String.
   */
  protected boolean showTimeZone = false;

  private static String  pattern  = new String("HHmm z dd MMM yy");
  private  DateFormat dateFormat = new SimpleDateFormat( "HHmm z dd MMM yy" );

  /**
   *  Construct a new DateFormatCalendarWrapper instance, initialized to the current time,
   *  using the default "GMT" time zone.
   */
  public DateFormatCalendarWrapper()
  {
    this( "GMT" );
  }

  public DateFormatCalendarWrapper( long seconds )
  {
    this( "GMT" );
    setTime( seconds );

    // Weird Java thang!  WHen you call setTime or set(), java delays the recomputing
    // of the day/month etc fields until someone calls get(), or getTime()
    // #see java.util.Calendar
    // Therefore a recomputing of the fields by calling getTime()
    getTime();
  }

  /**
   *  Construct a new DateFormatCalendarWrapper instance, initialized to the current time,
   *  using a given time zone.
   *  To construct a DateFormatCalendarWrapper with a String, see DateFormatCalendarWrapper.valueOf( String ).
   *  @param tzString - The time zone (e.g. "GMT")
   */
  public DateFormatCalendarWrapper( String tzString )
  {
    TimeZone tz = TimeZone.getTimeZone( tzString );
    cal = Calendar.getInstance( tz );
    setDebuggableString();
  }

  /**
   *  Construct a DateFormatCalendarWrapper object, using the default "GMT" time zone.
   *  @param year   The year.
   *  @param month  The month (0..11).
   *  @param day    The day.
   *  @param hour   The hour (0..23).
   *  @param min    The minute (0..59).
   *  @param sec    The second (0..59).
   */
  public DateFormatCalendarWrapper( int year, int month, int day, int hour, int min, int sec )
  {
    this( year, month, day, hour, min, sec, "GMT" );
  }

  /**
   *  Constructs a DateFormatCalendarWrapper object, using the given time zone.
   *  @param year   The year.
   *  @param month  The month (0..11).
   *  @param day    The day.
   *  @param hour   The hour (0..23).
   *  @param min    The minute (0..59).
   *  @param sec    The second (0..59).
   *  @param tzString The time zone ID (e.q. "GMT").
   */
  public DateFormatCalendarWrapper( int year, int month, int day, int hour,
                          int min, int sec, String tzString )
  {
    TimeZone tz = TimeZone.getTimeZone( tzString );
    cal = Calendar.getInstance( tz );
    cal.set( year, month, day, hour, min, sec );
    setDebuggableString();
  }

  /**
   *  Constructs a new DateFormatCalendarWrapper instance from an existing instance.
   *  @param date The DateFormatCalendarWrapper object to copy
   */
  public DateFormatCalendarWrapper( DateFormatCalendarWrapper date )
  {
    this.cal = (Calendar)date.getCalendar().clone();
    this.showTimeZone = date.showTimeZone;
    clockSkewSeconds = date.clockSkewSeconds;
    setDebuggableString();
  }

  /**
   *  Constructs a new DateFormatCalendarWrapper instance from a java.util.Date and
   *  a given time zone.
   *  @param date The date
   *  @param tzString The time zone (e.g. "GMT")
   */
  public DateFormatCalendarWrapper( Date date, String tzString )
  {
    TimeZone tz = TimeZone.getTimeZone( tzString );
    Calendar tempCal = Calendar.getInstance(tz);
    tempCal.setTime( date );
    cal = Calendar.getInstance( tz );
    cal.set( tempCal.get( Calendar.YEAR ),
             tempCal.get( Calendar.MONTH ),
             tempCal.get( Calendar.DAY_OF_MONTH ),
             tempCal.get( Calendar.HOUR_OF_DAY ),
             tempCal.get( Calendar.MINUTE ),
             tempCal.get( Calendar.SECOND ) );
    cal.set( Calendar.MILLISECOND, 0 );
    setDebuggableString();
  }

  /**
   *  Constructs a new DateFormatCalendarWrapper instance from a java.util.Date, using
   *  the default "GMT" timezone.
   *  @param date The date
   */
  public DateFormatCalendarWrapper( Date date )
  {
    this( date, "GMT" );
    setDebuggableString();
// NOTE - BUG!!!  Here's a hint for the fix (get's the time zone right)...
//    SimpleDateFormat formatter = new SimpleDateFormat( "yyyy-MM-dd, HH:mm:ss z" );
//    String dateString = formatter.format( date );
//    DateFormatCalendarWrapper dateCal = DateFormatCalendarWrapper.valueOf( dateString );
  }

  /**
   *  Add the specified amount of time to the current date value.
   *  Use the java.util.Calendar fields
   *  (e.g. Calendar.YEAR, Calendar.MONTH, etc).
   *  @see java.util.Calendar
   *  @param field  The field to add time to.
   *  @param amount The signed amount add.
   */
  public void add( int field, int amount )
  {
    getCalendar().add( field, amount );
    setDebuggableString();
  }

  /**
   * Comparable interface method.
   * note: DateFormatCalendarWrapper does not "implement Comparable"
   * in order to remain JDK 1.1.8 compatible.
   */
  public int compareTo( Object o )
  {
    // o must be a DateFormatCalendarWrapper
    DateFormatCalendarWrapper cw = (DateFormatCalendarWrapper) o;
    long this_time = getTime();
    long that_time = cw.getTime();

    int i = Integer.MAX_VALUE;

    if ( that_time > this_time )
    {
      i = 1;
    }
    if ( that_time < this_time )
    {
      i = -1;
    }
    if ( that_time == this_time )
    {
      i = 0;
    }
    return i;
  }

  public boolean equals( Object o )
  {
    if( ! ( o instanceof DateFormatCalendarWrapper )) return false;
    if( ((DateFormatCalendarWrapper)o).getTime() == getTime())
    {
      return true;
    }
    return false;
  }

  /**
   *  Return a copy of the Calendar object.
   */
  public Calendar getCalendar()
  {
    return cal;
  }

  public DateFormat getDateFormat()
  {
    return dateFormat;
  }

  public void setDateFormat( DateFormat df )
  {
    dateFormat = df;
  }

  public void setDateStyle( String datePattern )
  {
    dateFormat = new SimpleDateFormat( datePattern );
    pattern = new String(datePattern);
  }

  /** Return a Date
   *
   */
  public Date getDate()
  {
    return new Date( getCalendar().getTime().getTime() );
  }

  /**
   *  Return the day.
   */
  public int getDay()
  {
    return getCalendar().get( Calendar.DAY_OF_MONTH );
  }

  /**
   *  Return the hour.
   */
  public int getHour()
  {
    return getCalendar().get( Calendar.HOUR_OF_DAY );
  }

  /**
   *  Return the minute.
   */
  public int getMinute()
  {
    return getCalendar().get( Calendar.MINUTE );
  }

  /**
   *  Return the month.
   */
  public int getMonth()
  {
    return getCalendar().get( Calendar.MONTH );
  }

  /**
   * Get the month abreviation (i.e. JAN, FEB, MAR, etc...)
   * @return The month abreviation
   */
  public String getMonthAbbreviation()
  {
    int      monthIndex = getCalendar().get(Calendar.MONTH);
    String[] monthNames = new String[] { "JAN", "FEB", "MAR",
      "APR", "MAY", "JUN",
      "JUL", "AUG", "SEP",
      "OCT", "NOV", "DEC" };
    return monthNames[ monthIndex ];
  }

  /**
   *  Return the second.
   */
  public int getSecond()
  {
    return getCalendar().get( Calendar.SECOND );
  }

  /**
   *  Return the current time zone ID display setting.
   */
  public boolean getShowTimeZone()
  {
    return showTimeZone;
  }

  /**
   *  Return the date/time as Unix time (number of *seconds* since
   *  1970-01-01, 00:00:00 GMT)
   */
  public long getTime()
  {
    //  Calendar getTime() returns date object.  date.getTime()
    //  returns milliseconds since 1970-01-01. Divide by
    //  1000 to get seconds since 1970-01-01.
    return ((getCalendar().getTime().getTime()) / 1000 );
  }

  /**
   *  Return the date/time as a java.sql.Timestamp.
   */
  public java.sql.Timestamp getTimestamp()
  {
    return new java.sql.Timestamp( this.getTime() * 1000 );
  }

  /**
   *  Return the time zone ID (e.g. "GMT").
   */
  public String getTimeZoneID()
  {
    Date date = getDate();
    StringBuffer style = new StringBuffer("z");

    DateFormat dateFormat = new SimpleDateFormat(style + "");
    dateFormat.setTimeZone(getCalendar().getTimeZone());
    return dateFormat.format(date);
  }

  /**
   *  Return the year.
   */
  public int getYear()
  {
    return getCalendar().get( Calendar.YEAR );
  }

  public boolean isNow()
  {
    return ( this instanceof NowDateFormatCalendarWrapper );
  }

  /**
   *  Return the current time in the default "GMT" time zone.
   */
  static public DateFormatCalendarWrapper now()
  {
    DateFormatCalendarWrapper now = new DateFormatCalendarWrapper();
    now.add( Calendar.SECOND, clockSkewSeconds );
    return now;
  }

  /**
   *  Return the current time in the given time zone.
   *  @param tzString The time zone (e.g. "GMT")
   */
  static public DateFormatCalendarWrapper now( String tzString )
  {
    return new DateFormatCalendarWrapper( tzString );
  }

  /**
   *  Set whether the time zone ID (e.g. "GMT") should be included
   *  when converting to a String.
   */
  public void setShowTimeZone( boolean showTimeZone )
  {
    String pattern = ((SimpleDateFormat)dateFormat).toPattern();
    if( !(pattern.indexOf( "z" ) >=0) &&  showTimeZone )
    {
      pattern = pattern.concat( " z" );
      dateFormat = new SimpleDateFormat( pattern );
    }
    else if( (pattern.indexOf("z") >=0) && ! showTimeZone )
    {
      pattern = pattern.replaceAll( " z", "" );
      dateFormat = new SimpleDateFormat( pattern );
    }
    this.showTimeZone = showTimeZone;
    setDebuggableString();
  }

  public void set( DateFormatCalendarWrapper date )
  {
    this.cal = (Calendar)date.getCalendar().clone();
    this.showTimeZone = date.showTimeZone;
    this.clockSkewSeconds = date.clockSkewSeconds;
    setDebuggableString();
  }

  /**
   *  Set a field.
   */
  public void set( int field, int value )
  {
    getCalendar().set( field, value );
    setDebuggableString();
  }

  private void setDebuggableString()
  {
    // Weird Java thang!  When you call setTime or set(),
    // java delays the recompting of the day/month etc fields until someone
    // calls get(), or getTime(). #see java.util.Calendar
    // Therefore, force a recomputing of the fields by calling getTime()
    // Do this HERE, because all other updates to "this" call setDebuggableString.
    getTime();

    debuggableString = this.toString();
    // Always show the timezone in the debugger
    if( ! getShowTimeZone() )
    {
      debuggableString += " " + getCalendar().getTimeZone().getID();
    }
  }

  public void setTime( long seconds )
  {
    Date date = new Date( seconds * 1000 ); //Date expects milliseconds
    getCalendar().setTime( date );
    setDebuggableString();
  }

  /**
   * Synchronizes the local clock with the given CalendarWrapper's time.
   *
   * @param serverTime  the CalendarWrapper to which this CalendarWrapper should sync
   */
  public static void synchronizeClock( CalendarWrapper serverTime )
  {
    if( serverTime == null ) {
      Log.warning( "Could not synchronize clock to null time!", null );
      return;
    }
    
    // Get the current CalendarWrapper's perspective on time
    CalendarWrapper localTime = CalendarWrapper.now();
    
    // compute the offset
    int outOfSyncSeconds = (int) ( serverTime.getTime() - localTime.getTime() );
    
    // update the skew seconds
    CalendarWrapper.clockSkewSeconds = outOfSyncSeconds;
  }

  public int hashCode()
  {
    return toString().hashCode();
  }

  /**
   *  Return the date/time as a String,
   *  in the pattern format
   */
  public String toFormattedString()
  {
    Date date = getDate();
    dateFormat.setTimeZone(getCalendar().getTimeZone());
    return dateFormat.format(date);
  }

  /**
   *  Return the date/time as a String,
   *  in the pattern format (default YYYY-MM-DD, HH24:MI:SS)
   */
  public String toString()
  {
    Date date = null;
    String dateString = null;
    try
    {
      date = getDate();
      dateFormat.setTimeZone(getCalendar().getTimeZone());
      dateString = dateFormat.format(date);
    }
    catch( Throwable t )
    {
      Log.warning( "Could not parse the date/time to string: ", t );
      return null;
    }
    return dateString;
  }


//  public String toYYYYMMDDString()
//  {
//    Date date = getDate();
//    StringBuffer style = new StringBuffer("yyyy-MM-dd");
//
//    if (showTimeZone) { style.append(" z");}
//    dateFormat = new SimpleDateFormat(style + "");
//    dateFormat.setTimeZone(getCalendar().getTimeZone());
//    return dateFormat.format(date);
//  }
//
//  public String toYYYYMMDDHHString()
//  {
//    Date date = getDate();
//    StringBuffer style = new StringBuffer("yyyyMMddHH");
//
//    if (showTimeZone) { style.append(" z");}
//    dateFormat = new SimpleDateFormat(style + "");
//    dateFormat.setTimeZone(getCalendar().getTimeZone());
//    return dateFormat.format(date);
//  }
//
//  public String toYYYYMMDDHHMMString()
//  {
//    Date date = getDate();
//    StringBuffer style = new StringBuffer("yyyy-MM-dd' 'HH:mm");
//
//    if (showTimeZone) { style.append(" z");}
//    dateFormat = new SimpleDateFormat(style + "");
//    dateFormat.setTimeZone(getCalendar().getTimeZone());
//    return dateFormat.format(date);
//  }
//
//  public String toYYYYMMDDHHMMSSString()
//  {
//    Date date = getDate();
//    StringBuffer style = new StringBuffer("yyyy-MM-dd' 'HH:mm:ss");
//
//    if (showTimeZone) { style.append(" z");}
//    dateFormat = new SimpleDateFormat(style + "");
//    dateFormat.setTimeZone(getCalendar().getTimeZone());
//    return dateFormat.format(date);
//  }

  /**
   *  Return a DateFormatCalendarWrapper object constructed from a DateFormatCalendarWrapper string.  The
   *  where tzString is the time zone ID (e.g. "GMT").  Only in the
   *  last format can time zone be set, otherwise the default "GMT"
   *  time zone is used.
   *
   *  @param dateString  The string containing the date/time.
   *
   */
  static public DateFormatCalendarWrapper valueOf( String dateString )
      throws IllegalArgumentException
  {

    DateFormatCalendarWrapper cw = null;
    DateFormat dateFormat = new SimpleDateFormat( pattern + "");

    try{
      Date date = dateFormat.parse( dateString );
      dateFormat.format( date );
      TimeZone tz = dateFormat.getTimeZone();
      cw = new DateFormatCalendarWrapper( date, tz.getID() );
//     cw = new DateFormatCalendarWrapper( date );
      cw.setShowTimeZone( true );
    }
    catch(  java.text.ParseException pe )
    {
      Log.error( "Bad date string " + dateString, pe );
      return null;
    }

    return cw;
  }

  /**
   *  Return a DateFormatCalendarWrapper object constructed from a DateFormatCalendarWrapper string.  The
   *  where tzString is the time zone ID (e.g. "GMT").  Only in the
   *  last format can time zone be set, otherwise the default "GMT"
   *  time zone is used.
   *
   *  @param dateString  The string containing the date/time.
   *
   */
  static public DateFormatCalendarWrapper valueOf( String dateString, String datepattern , String tz )
      throws IllegalArgumentException
  {

    DateFormatCalendarWrapper cw = null;
    DateFormat df = new SimpleDateFormat( datepattern + "");
//    df.setTimeZone(TimeZone.getTimeZone( tz ));

    try{
      Date date = df.parse( dateString );
      cw = new DateFormatCalendarWrapper( date, tz );
      cw.setDateStyle( datepattern );
    }
    catch(  java.text.ParseException pe )
    {
      Log.error( "Bad date string " + dateString, pe );
      return null;
    }

    return cw;
  }

  //-------------------------------------------------------------------------//

  /**
   *  Test the DateFormatCalendarWrapper class.
   *
   *  Usage: java edu.ucar.rap.util.DateFormatCalendarWrapper year month hour min sec
   *         java edu.ucar.rap.util.DateFormatCalendarWrapper dateString
   */
  static public void main(String [] args) {
    if (args.length == 6) {
      int year = (Integer.valueOf(args[0])).intValue();
      int month = (Integer.valueOf(args[1])).intValue()-1;
      int day = (Integer.valueOf(args[2])).intValue();
      int hour = (Integer.valueOf(args[3])).intValue();
      int min = (Integer.valueOf(args[4])).intValue();
      int sec = (Integer.valueOf(args[5])).intValue();

      DateFormatCalendarWrapper dateGMT = new DateFormatCalendarWrapper(year,month,day,hour,min,sec, "GMT");
      DateFormatCalendarWrapper dateMST = new DateFormatCalendarWrapper(year,month,day,hour,min,sec, "MST");

      System.out.println("GMT:");
      System.out.println("  Unix Time: " + dateGMT.getTime());
      System.out.println("  String: " + dateGMT);
      System.out.println("  Time Zone: " + dateGMT.getTimeZoneID());
      dateGMT.setShowTimeZone(true);
      System.out.println("  String (w/tz): " + dateGMT);
      System.out.println("Local");
      System.out.println("  Unix Time: " + dateMST.getTime());
      System.out.println("  String: " + dateMST);
      System.out.println("  Time Zone: " + dateMST.getTimeZoneID());
      dateMST.setShowTimeZone(true);
      System.out.println("  String (w/tz): " + dateMST);

    } else if (args.length == 3 ){

      String dateString = args[0];
      String datePattern = args[1];
      String timezone = args[2];

      DateFormatCalendarWrapper date = DateFormatCalendarWrapper.valueOf(dateString, datePattern, timezone);
      System.out.println("You introduced the string date: " + dateString );
      System.out.println("You introduced the pattern for this date: " + datePattern );
      System.out.println("You introduced the timezone for this date: " + timezone );
      System.out.println("The obtained DateFormatCalendarWrapper object toString() is: " + date);
      if( date.toString().equals( dateString ) )
      {
        System.out.println("The conversion from string to DateFormatCalendarWrapper was succesfull");
      }
      else
      {
        System.out.println("The conversion from string to DateFormatCalendarWrapper was wrong : " +
                         dateString + " is different to " + date.toString() );
      }
      System.out.println("Time Zone: " + date.getTimeZoneID());
//      System.out.println("Unix Time: " + date.getTime());

    } else {

      System.out.println("Usage: java edu.ucar.rap.util.DateFormatCalendarWrapper year month hour min sec");
      System.out.println("       java edu.ucar.rap.util.DateFormatCalendarWrapper dateString");
      System.out.println();
      DateFormatCalendarWrapper nowGMT     = DateFormatCalendarWrapper.now();
      DateFormatCalendarWrapper nowMST     = DateFormatCalendarWrapper.now("MST");
      DateFormatCalendarWrapper arizonaMST = new DateFormatCalendarWrapper(2003,06,01,00,00,00,"US/Arizona");
      nowGMT.setShowTimeZone(true);
      nowMST.setShowTimeZone(true);
      arizonaMST.setShowTimeZone(true);
      System.out.println("Current Time: " + nowGMT);
      System.out.println("              " + nowMST);
      System.out.println(" For arizona " + arizonaMST);
    }
  }
}


