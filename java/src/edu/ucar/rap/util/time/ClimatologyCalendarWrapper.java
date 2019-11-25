// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:56:57 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.time;
import java.util.*;
import edu.ucar.rap.util.log.*;
/**
 * YEARLESS CalendarWrapper - Different String representation.
 */
public class ClimatologyCalendarWrapper extends CalendarWrapper
{
  public static String[] MONTHS = { "January", "February", "March", "April",
                                   "May", "June", "July", "August", "September",
                                   "October", "November", "December" };
  public ClimatologyCalendarWrapper()
  {
    super();
  }

  public ClimatologyCalendarWrapper( CalendarWrapper copy )
  {
    super( copy );
    this.set( Calendar.YEAR, ClimatologySpecification.FIXED_YEAR );
    this.set( Calendar.MINUTE, 0 );
    this.set( Calendar.SECOND, 0 );
  }

  /**
   *  Return the date/time as a YEARLESS String,
   *  in the format: Month DD HH24:MI:SS
   */
  public String toString()
  {
    int month = getMonth();
    int day = getDay();
    int hour = getHour();
    int min = getMinute();
    int sec = getSecond();
    String monthString = MONTHS[ month ];
    String dateString = monthString + " " +
                        (day < 10 ? "0" : "") + Integer.toString(day) + " " +
                        (hour < 10 ? "0" : "") + Integer.toString(hour) + ":" +
                        (min < 10 ? "0" : "") + Integer.toString(min) + ":" +
                        (sec < 10 ? "0" : "") + Integer.toString(sec);
    return dateString;
  }

  /**
   * Not allowed to call this method "valueOf()" - would break Java rule.
   */
  static public ClimatologyCalendarWrapper makeClimatologyCalendarWrapper( String dateString )
      throws IllegalArgumentException
  {
    int year = ClimatologySpecification.FIXED_YEAR;
    int month = 0;
    int day = 0;
    int hour = 0;
    int min = 0;
    int sec = 0;

    StringTokenizer tokenizer = new StringTokenizer(dateString, "-:, ");

    // parse out month, day, HMS
    try
    {
      String monthString = tokenizer.nextToken();
      for( int i = 0; i < MONTHS.length; i++ )
      {
        if( MONTHS[ i ].equals( monthString ) )
        {
          month = i;
          break;
        }
      }
    }
    catch( Throwable t )
    {
      Log.error( "Bad month string " + dateString, t );
    }

    if (!tokenizer.hasMoreTokens())
      throw new IllegalArgumentException("Illegal date string.");
    day = (Integer.valueOf(tokenizer.nextToken())).intValue();

    //  Next get the hour min sec
    if (tokenizer.hasMoreTokens())
      hour = (Integer.valueOf(tokenizer.nextToken())).intValue();
    if (tokenizer.hasMoreTokens())
      min = (Integer.valueOf(tokenizer.nextToken())).intValue();
    if (tokenizer.hasMoreTokens())
      sec = (Integer.valueOf(tokenizer.nextToken())).intValue();

    ClimatologyCalendarWrapper date = new ClimatologyCalendarWrapper( new CalendarWrapper(year,month,day,hour,min,sec));
    return date;
  }

//  protected void setDebuggableString() // make super's version protected!!!!!!!!!!!!!!!
//  {
//    // Weird Java thang!  WHen you call setTime or set(), java delays the recompting
//    // of the day/month etc fields until someone calls get(), or getTime()
//    // #see java.util.Calendar
//    // Therefore a recomputing of the fields by calling getTime()
//    getTime();
//    debuggableString = super.toString();
//    // Always show the timezone in the debugger
//    if( ! getShowTimeZone() )
//    {
//      debuggableString += " " + getCalendar().getTimeZone().getID();
//    }
//  }
}


