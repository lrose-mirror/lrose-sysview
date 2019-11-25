// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:57:44 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.almanac;

import java.util.*;

/**
 * <p>Title: </p>
 *
 * <p>Description: <BR>
 *
 * </p>
 *
 * <p>Company: National Center for Atmospheric Research</p>
 *
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: Almanac.java,v 1.2 2012/09/25 16:51:55 gaydos Exp $
 */
public class Almanac
{
  /**
   * Make a Calendar object from a given time (in degrees)
   *
   * @param degrees double A time in degrees
   * @return Calendar A time in UTC
   */
  private static Calendar makeCalendar( double degrees )
  {
    double hour = degrees / 360.0 * 24.0;
    while( hour < 0 ) hour += 360.0;
    while( hour >= 360 ) hour -= 360;
    double min  = ( hour - (int) hour ) * 60;
    double sec  = ( min - (int) min ) * 60;

    Calendar cal = Calendar.getInstance( TimeZone.getTimeZone( "UTC" ) );
    cal.set( Calendar.HOUR_OF_DAY, (int) hour );
    cal.set( Calendar.MINUTE, (int) min );
    cal.set( Calendar.SECOND, (int) sec );

    return cal;
  }


  /**
   * Convenience method to compute the sin in degrees
   *
   * @param degrees double
   * @return double
   */
  private static double sin( double degrees )
  {
    return Math.sin( degrees * ( Math.PI / 180.0 ) );
  }


  /**
   * Convenience method to compute the cos in degrees
   *
   * @param degrees double
   * @return double
   */
  private static double cos( double degrees )
  {
    return Math.cos( degrees * ( Math.PI / 180.0 ) );
  }


  /**
   * Convenience method to compute the tan in degrees
   *
   * @param degrees double
   * @return double
   */
  private static double tan( double degrees )
  {
    return Math.tan( degrees * ( Math.PI / 180.0 ) );
  }


  /**
   * Convenience method to return the atan in degrees
   *
   * @param oa double
   * @return double
   */
  private static double atan( double oa )
  {
    return( 180.0 / Math.PI ) * Math.atan( oa );
  }


  /**
   * Convenience method to return the atan in degrees
   *
   * @param oa double
   * @return double
   */
  private static double atan2( double o, double a )
  {
    return( 180.0 / Math.PI ) * Math.atan2( o, a );
  }


  /**
   * Convenience method to return the asin in degrees
   *
   * @param oh double
   * @return double
   */
  private static double asin( double oh )
  {
    return( 180.0 / Math.PI ) * Math.asin( oh );
  }


  /**
   * Convenience method to return the acos in degrees
   *
   * @param oa double
   * @return double
   */
  private static double acos( double ah )
  {
    return( 180.0 / Math.PI ) * Math.acos( ah );
  }
}


