// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:4:15 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util118;

import java.text.DateFormat;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

/********************************************************************
 * Class representing dates in the UNIX time_t format.
 *
 * @author Nancy Rehak
 */

public class UnixDate extends Date
{
  /************************************
   * Constructs a UnixDate object for the given UNIX time_t value.
   *
   * @param time      UNIX time_t time value.
   */

  public UnixDate(long time)
  {
    super(time * 1000);
  }

  public UnixDate(int year, int month, int day,
		  int hour, int min, int sec)
  {
    // Convert the given values to a time value using a Calendar
    // object

    Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("GMT"));
    calendar.set(year, month-1, day, hour, min, sec);

    // Get the Date object from the Calendar object

    Date new_date = calendar.getTime();
    
    // Correct the value for daylight saving time, since the Calendar
    // object doesn't seem to do that for us.

    if (calendar.getTimeZone().inDaylightTime(new_date))
      setTime(calendar.getTime().getTime() + 3600000L);
    else
      setTime(calendar.getTime().getTime());
  }

  public UnixDate(Calendar c)
  {
    //copied from above constructor
    Date new_date = c.getTime();

    // Correct the value for daylight saving time, since the Calendar
    // object doesn't seem to do that for us.

    if (c.getTimeZone().inDaylightTime(new_date))
      setTime(c.getTime().getTime() + 3600000L);
    else
      setTime(c.getTime().getTime());
  }
}  // end of class UnixDate
