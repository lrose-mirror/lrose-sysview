// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:4:14 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util118;

import java.text.SimpleDateFormat; 
import java.text.DateFormat; 
import java.util.Date;
import java.util.TimeZone;

public class DateFormater
{
  static public String format(Date date)
  {
    if (date == null) {
      return null;
    }

    String fmtStr = System.getProperty("rap.util118.date_format_str");

    return format(date, fmtStr);
  }

  static public String format(Date date, String fmtStr)
  {
    if (date == null) {
      return null;
    }

    if (fmtStr != null)
    {
      try {
        DateFormat newFormat = new SimpleDateFormat(fmtStr);
        return newFormat.format(date);
      }
      catch (IllegalArgumentException e) {
        System.err.println("DateFormater - Invalid Format String " + fmtStr  + ", " + e);
        return date.toString();
      }
    }
    else
    {
      return date.toString();
    }
  }

  // Note: This doesn't work!
  // 
  //   Calling this method yields:
  //      With format():    2000/06/15 18:00:00
  //      With formatUTC(): 2000/06/16 24:00:00
  //      --> Should Be:    2000/06/16 00:00:00
  // 
  static public String formatUTC(Date date)
  {
    if (date == null) {
      return null;
    }

    String fmtStr = System.getProperty("rap.util118.date_format_str");

    return formatUTC(date, fmtStr);
  }

  // Note: This doesn't work!
  // 
  //   Calling this method yields:
  //      With format():    2000/06/15 18:00:00
  //      With formatUTC(): 2000/06/16 24:00:00
  //      --> Should Be:    2000/06/16 00:00:00
  // 
  static public String formatUTC(Date date, String fmtStr)
  {
    if (date == null) {
      return null;
    }

    if (fmtStr != null) {
      try {
        DateFormat newFormat = new SimpleDateFormat(fmtStr);
        newFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
        return newFormat.format(date);
      }
      catch (IllegalArgumentException e) {
        System.err.println("DateFormater - Invalid Format String " + fmtStr  + ", " + e);
        DateFormat newFormat = new SimpleDateFormat();
        newFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
        return newFormat.format(date);
      }
    }
    else {
      DateFormat newFormat = new SimpleDateFormat();
      newFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
      return newFormat.format(date);
    }
  }
}
