// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:56:55 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.time;

import java.text.*;

import java.util.*;
import java.util.regex.Pattern;

import edu.ucar.rap.util.unit.Unit;

/**
 * @author margolis@ucar.edu
 */
public class DateUtil
{
  public static final String STD_DAY_PATTERN = "yyyy-MM-dd";
  public static final String STD_HOUR_PATTERN = "HH:mm:ss";

  /* Time zone */
  public static final String UTC_TIME_ZONE = "UTC";

  /**
   * January 1, 1900
   */
  public static final Date DATE_1900 = new Date( -2208988800000L );

  /**
   * [STD_DAY_PATTERN] [STD_HOUR_PATTERN] - UTC TimeZone
   */
  public static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat( STD_DAY_PATTERN +" "+ STD_HOUR_PATTERN );
  static
  {
    DATE_FORMAT.setTimeZone( TimeZone.getTimeZone( UTC_TIME_ZONE ) );
  }

  /**
   * [STD_DAY_PATTERN] - UTC TimeZone
   */
  public static final SimpleDateFormat DAY_DISPLAY_FORMAT = new SimpleDateFormat( STD_DAY_PATTERN );
  static
  {
    DAY_DISPLAY_FORMAT.setTimeZone( TimeZone.getTimeZone( UTC_TIME_ZONE ) );
  }

  /**
   * yyyy - UTC TimeZone
   */
  public static final SimpleDateFormat YEAR_DISPLAY_FORMAT = new SimpleDateFormat( "yyyy" );
  static
  {
    YEAR_DISPLAY_FORMAT.setTimeZone( TimeZone.getTimeZone( UTC_TIME_ZONE ) );
  }

  /**
   * [STD_DAY_PATTERN]_HH-mm-ss - UTC TimeZone
   */
  public static final SimpleDateFormat FILE_NAME_DISPLAY_FORMAT = new SimpleDateFormat( STD_DAY_PATTERN+"_"+"HH-mm-ss" );
  static
  {
    FILE_NAME_DISPLAY_FORMAT.setTimeZone( TimeZone.getTimeZone( UTC_TIME_ZONE ) );
  }

  public static Date parseDate( String dateString, SimpleDateFormat dateFormat )
  throws Exception
  {
    synchronized( dateFormat )
    {
      String s = dateString.substring( 0, dateFormat.toPattern().length() );
      return dateFormat.parse( s );
    }
  }

  public static Date parseDate( String dateString )
  throws Exception
  {
    return parseDate( dateString, DATE_FORMAT );
  }

  public static String formatDate( long timeInMs )
  {
    return formatDate( new Date(timeInMs) );
  }

  public static String formatDate( Date date )
  {
    return formatDate( date, DATE_FORMAT );
  }

  public static String formatDate( long timeInMs, SimpleDateFormat dateFormat )
  {
    return formatDate( new Date(timeInMs), dateFormat );
  }

  /**
   * Returns a Date String formatted with the submitted SimpleDateFormat; the submitted
   * dateFormat has its TimeZone temporarily set to UTC_TIME_ZONE to
   * generate the return String.
   *
   * @param date Date
   * @param dateFormat SimpleDateFormat
   * @return String
   */
  public static String formatDate( Date date, SimpleDateFormat dateFormat )
  {
    synchronized( dateFormat )
    {
      TimeZone origTimeZone = dateFormat.getTimeZone();
      dateFormat.setTimeZone( TimeZone.getTimeZone( UTC_TIME_ZONE ) );

      String ret = dateFormat.format( date );

      dateFormat.setTimeZone( origTimeZone );
      return ret;

    }
  }
}


