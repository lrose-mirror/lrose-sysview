// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:4:36 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util118;

import java.text.DateFormat;
import java.text.FieldPosition;
import java.text.ParsePosition;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;


/********************************************************************
 * Class for formatting GMT date strings.
 *
 * @author Nancy Rehak
 */

public class GMTDateFormat extends DateFormat
{
  ///////////////
  // Constants //
  ///////////////

  /**
   * The number of milliseconds in an hour.
   */

  private static final long MILLISECONDS_IN_HOUR = 60L * 60L * 1000L;
  

  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * Constructor.
   */

  public GMTDateFormat()
  {
    super();

    calendar = Calendar.getInstance(TimeZone.getTimeZone("GMT"));
    
//    setTimeZone(TimeZone.getTimeZone("GMT"));
  }
  

  /////////////////////
  // Parsing methods //
  /////////////////////

  /************************************
   * Parse the given date string.
   *
   * @param text    the text to parse for the date.
   * @param pos     the position to start parsing.
   */

  public Date parse(String text, ParsePosition pos)
  {
    // Parse the date using the regular formatter

    DateFormat formatter = DateFormat.getDateTimeInstance();
    
    Date return_date = formatter.parse(text, pos);
    
    return return_date;
  }
  

  ////////////////////////
  // Formatting methods //
  ////////////////////////

  /************************************
   * Format the given date into a GMT date string.
   *
   * @param date           date to format.
   * @param to_append_to   the buffer to which to append the formatted field.
   * @param pos            the field position to format.
   */

  public StringBuffer format(Date date,
			     StringBuffer to_append_to,
			     FieldPosition pos)
  {
    // Set the internal calendar time.  Correct for the Java daylight
    // savings time error, if necessary.  There's probably a more correct
    // way to do this, but I can't seem to figure it out.

    if (calendar.getTimeZone().inDaylightTime(date))
      calendar.setTime(new Date(date.getTime() - MILLISECONDS_IN_HOUR));
    else
      calendar.setTime(date);
    
    /*
     * Construct the date string
     */

    // Add the day of the month

    to_append_to.append("" + calendar.get(Calendar.DAY_OF_MONTH));
    
    // Add the month

    to_append_to.append(" " + _monthToString(calendar.get(Calendar.MONTH)));
    
    // Add the year

    to_append_to.append(" " + calendar.get(Calendar.YEAR));
    
    // Add the hour.  Correct for daylight savings time.

    int hour = calendar.get(Calendar.HOUR_OF_DAY);
    
    if (hour < 10)
      to_append_to.append(" 0" + hour);
    else
      to_append_to.append(" " + hour);

    // Add the minute

    int minute = calendar.get(Calendar.MINUTE);
    
    if (minute < 10)
      to_append_to.append(":0" + minute);
    else
      to_append_to.append(":" + minute);
    
    // Add the second

    int second = calendar.get(Calendar.SECOND);
    
    if (second < 10)
      to_append_to.append(":0" + second + " GMT");
    else
      to_append_to.append(":" + second + " GMT");
    
    return to_append_to;
  }
  
  /////////////////////
  // Utility methods //
  /////////////////////

  /************************************
   * Convert the integer representing the month to a string.
   *
   * @param month   the integral month value.
   */

  private String _monthToString(int month)
  {
    switch (month)
    {
    case Calendar.JANUARY :
      return "Jan";
      
    case Calendar.FEBRUARY :
      return "Feb";
      
    case Calendar.MARCH :
      return "Mar";
      
    case Calendar.APRIL :
      return "Apr";
      
    case Calendar.MAY :
      return "May";
      
    case Calendar.JUNE :
      return "Jun";
      
    case Calendar.JULY :
      return "Jul";
      
    case Calendar.AUGUST :
      return "Aug";
      
    case Calendar.SEPTEMBER :
      return "Sep";
      
    case Calendar.OCTOBER :
      return "Oct";
      
    case Calendar.NOVEMBER :
      return "Nov";
      
    case Calendar.DECEMBER :
      return "Dec";
      
    }
    
    return "** UNKNOWN MONTH **";
    
  }
  
}  // end of class GMTDateFormat
