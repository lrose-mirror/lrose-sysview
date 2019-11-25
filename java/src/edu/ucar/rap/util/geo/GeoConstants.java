// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:51:9 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.geo;

import java.util.logging.Logger;

/**
 * Constants and utilities used for geographic manipulations and computations
 * @author Aaron Braeckel
 *
 */

public class GeoConstants
{
  public static final Logger _log = Logger.getLogger( GeoConstants.class.getName() );

  public static final double DEGREES_TO_RADIANS = Math.PI / 180.0; // 0.0174533
  public static final double RADIANS_TO_DEGREES = 57.29577951308092;

  public static final double RADIANS_45_DEGREES = 45 * DEGREES_TO_RADIANS;
  /**
   * Measured at equator - note that we don't account for "bulging"
   * (through poles radius is about 3950)
   */
  public static final double EARTH_RADIUS_IN_MILES = 3963.19;

  public static final double DEGREES_PER_KM_AT_EQUATOR = 0.008992928;
  public static final double KM_PER_DEGREE_AT_EQUATOR = 111.198487;

  public static final double TINY_ANGLE = 1.e-4;
  public static final double TINY_DIST = 1.e-2;
  public static final double TINY_FLOAT = 1.e-10;

  public static final double EARTH_RADIUS =  6371.204;	/* kilometers */

  public static final double UTM_SCALE_FACTOR = 0.9996;

  public static final double KM_PER_NAUTICAL_MILE = 1.85196;
  /**
   * The "mile" terminology is most commonly used referring to the statute mile
   */
  public static final double KM_PER_STATUTE_MILE = 1.609344;

  /** Constants for the Northern and Southern Hemispheres */
  public static enum HEMISPHERE {

    NORTH, SOUTH;

    /**
     * Gets a HEMISPHERE object appropriate for the given latitude. May return null if not within
     * the bounds from -90 to 90.
     *
     * @param lat  a Number indicating the latitude
     * @return NORTH, SOUTH, or null, depending on the value
     */
    public static HEMISPHERE getHemisphereFromLat( Number lat ) {
      if( lat.doubleValue() >= 0 && lat.doubleValue() <= 90) {
        return NORTH;
      } else if( lat.doubleValue() < 0 && lat.doubleValue() >= -90){
        return SOUTH;
      } else {
        _log.warning( "Invalid latitude argument to HEMISPHERE.getHemisphereFromLat: " + lat );
        return null;
      }
    }
  }

  /**
   * This class has static methods and members, and should not be instantiated
   */
  private GeoConstants(){}

  /*********************************************************************
   *
   *  Input : lat1, lon1, lat2, lon2 in degrees (lat N+, lon E+)
   *  Output: r = the arc length from 1 to 2, in km
   *	    theta =  angle with True North IN DEGREES: positive if east of North,
   *          negative if west of North, 0 = North
   * Derived from libs/util118/src/pjg/pjg_flat.c
   *
   *********************************************************************/

  public static double[] latLonToRTheta(double lat1, double lon1,
      double lat2, double lon2)
  {
    double darc, coLat1, coLat2, delon, denom, therad;
    double xx;
    double r, theta;

    coLat1 = (90.0 - lat1) * DEGREES_TO_RADIANS;
    coLat2 = (90.0 - lat2) * DEGREES_TO_RADIANS;
    delon = (lon2 - lon1) * DEGREES_TO_RADIANS;

    if (delon < Math.PI) {
      delon += 2.0 * Math.PI;
    }

    if (delon > Math.PI) {
      delon -= 2.0 * Math.PI;
    }

    xx = Math.cos(coLat1) * Math.cos(coLat2) +
         Math.sin(coLat1) * Math.sin(coLat2) * Math.cos(delon);
    if (xx < -1.0) xx = -1.0;
    if (xx > 1.0) xx = 1.0;
    darc = Math.acos(xx);

    r = darc * EARTH_RADIUS;

    denom = Math.sin(coLat1) * Math.sin (darc);

    if ((Math.abs( coLat1 ) <= TINY_ANGLE) || ( Math.abs( denom ) <= TINY_FLOAT )) {
      therad = 0.0;
    } else {
      xx = (Math.cos(coLat2) - Math.cos(coLat1)*Math.cos(darc)) / denom;
      if (xx < -1.0) xx = -1.0;
      if (xx > 1.0) xx = 1.0;
      therad = Math.acos(xx);
    }

    if ((delon < 0.0) || (delon > Math.PI))
      therad *= -1.0;

    theta = therad * RADIANS_TO_DEGREES;

    return new double[]{ r, theta };
  }


  /**********************************************************************
   * latlon2RTheta() -
   *
   * Same as four-argument version but allows the passing of precalculated
   * coLats for efficiency.
   *
   * Input : lat1, lon1, lat2, lon2 in degrees (lat N+, lon E+)
   * Output: r = the arc length from 1 to 2, in km
   *         theta =  angle with True North IN RADIANS: positive if east of North,
   *         negative if west of North, 0 = North
   */

  public static double[] latLonToRTheta(
      double coLat1, double cosCoLat1, double sinCoLat1, double lon1,
      double lat2, double lon2 )
  {
    double darc, coLat2, delon, denom, therad;
    double cosCoLat2, sinCoLat2;
    double xx;

    coLat2 = (90.0 - lat2) * DEGREES_TO_RADIANS;

    cosCoLat2 = Math.cos(coLat2);
    sinCoLat2 = Math.sin(coLat2);

    delon = (lon2 - lon1) * DEGREES_TO_RADIANS;

    if (delon < -Math.PI)
      delon += 2.0 * Math.PI;

    if (delon > Math.PI)
      delon -= 2.0 * Math.PI;

    xx = cosCoLat1 * cosCoLat2 + sinCoLat1 * sinCoLat2 * Math.cos(delon);
    if (xx < -1.0) xx = -1.0;
    if (xx > 1.0) xx = 1.0;
    darc = Math.acos(xx);

    double r = darc* EARTH_RADIUS;

    denom = sinCoLat1 * Math.sin(darc);

    if ((Math.abs(coLat1) <= TINY_ANGLE) || (Math.abs(denom) <= TINY_FLOAT))
    {
      therad = 0.0;
    }
    else
    {
      xx = (cosCoLat2 - cosCoLat1 * Math.cos(darc)) / denom;
      if (xx < -1.0) xx = -1.0;
      if (xx > 1.0) xx = 1.0;
      therad = Math.acos(xx);
    }

    if ((delon < 0.0) || (delon > Math.PI))
      therad *= -1.0;

    double thetaRad = therad;
    return new double[]{ r, thetaRad };
  }

  /**********************************************************************
   * latlonPlusRTheta() - Starting from a given lat/lon, draw an arc
   *                      (part of a great circle) of length r which makes
   *                      an angle of theta from true North.  Theta is
   *                      positive if east of North, negative (or > PI) if
   *                      west of North, 0 = North
   *
   * Input:  Starting point lat1, lon1 in degrees (lat N+, lon E+)
   *         arclength r (km), angle theta (degrees)
   * Output: Ending point lat2, lon2 in degrees
   */
  public static double[] latLonPlusRTheta( double lat1, double lon1,
      double r, double theta )
  {

    double darc, coLat1, coLat2, denom, deltaLon, cost, therad;
    double xx;

    darc = r / EARTH_RADIUS;
    therad = theta * DEGREES_TO_RADIANS;
    cost = Math.cos(therad);

    coLat1 = (90.0 - lat1) * DEGREES_TO_RADIANS;

    xx = Math.cos( coLat1)*Math.cos( darc) + Math.sin(coLat1) * Math.sin(darc) * cost;
    if (xx < -1.0) xx = -1.0;
    if (xx > 1.0) xx = 1.0;
    coLat2 = Math.acos(xx);
    double lat2 = 90.0 - coLat2 * RADIANS_TO_DEGREES;

    denom = Math.sin (coLat1) * Math.sin(coLat2);
    if ( Math.abs(denom) <= TINY_FLOAT) {
      deltaLon = 0.0;
    } else {
      xx = (Math.cos(darc) - Math.cos(coLat1)*Math.cos(coLat2))/denom;
      if (xx < -1.0) xx = -1.0;
      if (xx > 1.0) xx = 1.0;
      deltaLon = Math.acos(xx);
    }

    // reverse sign if theta is west

    if (Math.sin(therad) < 0.0) {
      deltaLon *= -1.0;
    }

    double lon2 = lon1 + (deltaLon * RADIANS_TO_DEGREES);

    if (lon2 < -180.0)
      lon2 += 360.0;
    if (lon2 > 180.0)
      lon2 -= 360.0;

    return new double[]{ lat2, lon2 };
  }

  /**********************************************************************
   * latLonPlusRTheta() - Starting from a given lat, lon, draw an arc
   *                          (part of a great circle) of length r which
   *                          makes an angle of theta from true North.
   *                          Theta is positive if east of North, negative
   *                          (or > PI) if west of North, 0 = North
   *
   * Input : Starting point lat1, lon1 in degrees (lat N+, lon E+)
   *         arclength r (km), angle theta (degrees)
   * Output: lat2, lon2, the ending point (degrees)
   */
  public static double[] latLonPlusRTheta(double cosCoLat1,
      double sinCoLat1,double lon1Rad,double r,double thetaRad)
  {
    double darc, coLat2;
    double denom, deltaLon;
    double cosTheta;
    double cosCoLat2, sinCoLat2;
    double xx;

    darc = r / EARTH_RADIUS;
    cosTheta = Math.cos(thetaRad);

    xx = cosCoLat1 * Math.cos(darc) + sinCoLat1 * Math.sin(darc) * cosTheta;
    if (xx < -1.0) xx = -1.0;
    if (xx > 1.0) xx = 1.0;
    coLat2 = Math.acos(xx);
    cosCoLat2 = Math.cos(coLat2);
    sinCoLat2 = Math.sin(coLat2);
    double lat2 = 90.0 - coLat2 * RADIANS_TO_DEGREES;

    denom = sinCoLat1 * sinCoLat2;

    if ( Math.abs(denom) <= TINY_FLOAT)
    {
      deltaLon = 0.0;
    }
    else
    {
      xx = (Math.cos(darc) - cosCoLat1 * cosCoLat2) / denom;
      if (xx < -1.0) xx = -1.0;
      if (xx > 1.0) xx = 1.0;
      deltaLon = Math.acos(xx);
    }

  /*
    * reverse sign if theta is west
   */

    if (Math.sin(thetaRad) < 0.0)
      deltaLon *= -1.0;

    double lon2 = (lon1Rad + deltaLon) * RADIANS_TO_DEGREES;

    if (lon2 < -180.0)
      lon2 += 360.0;
    if (lon2 > 180.0)
      lon2 -= 360.0;

    return new double[] { lat2, lon2 };
  }

  public static void main( String [] args ){
    //test the accuracy of the various latLonToRTheta methods
    double lat1 = 39.786;
    double lon1 = -104.545;
    double lat2 = 16.2810;
    double lon2 = -126.1378;
    double[] rTheta = latLonToRTheta( lat1, lon1, lat2, lon2 );
    System.out.println("C short version: r="+ rTheta[0] + ", theta="+rTheta[1]  );
    double lat1Rad = lat1 * DEGREES_TO_RADIANS;
    double coLat1 = (90.0 - lat1) * DEGREES_TO_RADIANS;
    double cosCoLat1 = Math.cos( coLat1 );
    double sinCoLat1 = Math.sin( coLat1 );
    rTheta = latLonToRTheta( coLat1, cosCoLat1, sinCoLat1, lon1, lat2, lon2 );
    System.out.println("C++ long version: coLat="+coLat1+", cosCoLat1="+cosCoLat1+", sinCoLat1="+sinCoLat1+", r="+ rTheta[0] + ", theta="+rTheta[1] );
  }


}
