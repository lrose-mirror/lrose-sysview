// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:58:52 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * GreatCircle
 *
 * Version 1.0
 *
 * 21 Jan 2003
 *
 */

package edu.ucar.rap.util.greatCircle;

import edu.ucar.rap.util.geo.LonLatPoint;

/*
 * GreatCircle - utilities for great circle computations
 */

public class GreatCircle {

    public static final double EARTH_RADIUS  = 6371.204;
    private static final double _TINY_ANGLE = 1.e-4;
    private static final double _TINY_FLOAT = 1.e-10;
    private static final double _TINY_DIST = 1.e-2;

    ////////////////////////////////////////////////////////////////////
    // lonLat2RangeBearing
    //
    // Given 2 points, compute the range and bearing from the
    // first point to the second.
    //
    //  Input : lon1, lat1, lon2, lat2 in degrees (lat N+, lon E+)
    //  Returns: RangeBearing object
    //           range = the arc length from 1 to 2, in km
    //           bearing =  angle with True North
    //             positive if east of North,
    //             negative if west of North, 0 = North

    public static RangeBearing lonLat2RangeBearing(double lon1, double lat1,
              double lon2, double lat2)

    {

  double colat1 = Math.toRadians(90.0 - lat1);
  double colat2 = Math.toRadians(90.0 - lat2);
  double delon = Math.toRadians(lon2 - lon1);

  if (delon < -Math.PI) {
      delon += 2.0 * Math.PI;
  }
  if (delon > Math.PI) {
      delon -= 2.0 * Math.PI;
  }

  double tmp1 =
      ((Math.cos(colat1) * Math.cos(colat2)) +
       (Math.sin(colat1) * Math.sin(colat2) * Math.cos(delon)));
  tmp1 = Math.max(tmp1, -1.0);
  tmp1 = Math.min(tmp1, 1.0);
  double darc = Math.acos(tmp1);
  double range = darc * EARTH_RADIUS;

  double denom = Math.sin(colat1) * Math.sin(darc);
  double azRadians;
  if ((Math.abs(colat1) <= _TINY_ANGLE) ||
      (Math.abs(denom) <= _TINY_FLOAT)) {
      azRadians = 0.0;
  } else {
      double tmp2 = (Math.cos(colat2) - Math.cos(colat1) *
         Math.cos(darc)) / denom;
      if (tmp2 < -1.0) tmp2 = -1.0;
      if (tmp2 > 1.0) tmp2 = 1.0;
      azRadians = Math.acos(tmp2);
  }
  if ((delon < 0.0) || (delon > Math.PI)) {
      azRadians *= -1.0;
  }
  double bearing = Math.toDegrees(azRadians);

  return new RangeBearing(range, bearing);

    }

    ///////////////////////////////////////////////////////////////////
    // lonLatPlusRangeBearing
    //
    //  Starting from a given lat, lon, draw an arc (part of a great circle)
    //  of length range which makes an angle of bearing from true North.
    //  Theta is positive if east of North,
    //           negative (or > PI) if west of North,
    //           0 = North
    //
    //  Input : Starting point lat1, lon1 in degrees (lat N+, lon E+)
    //	        arclength range (km), angle bearing (degrees)
    //  Returns: LonLatPoint object.
    //

    public static LonLatPoint lonLatPlusRangeBearing(double lon1, double lat1,
                double range, double bearing)
    {
      if( range == 0 )
        return new LonLatPoint( lon1, lat1 );

      double darc = range / EARTH_RADIUS;
      double bearingRadians = Math.toRadians(bearing);
      double cost = Math.cos(bearingRadians);

      double colat1 = Math.toRadians(90.0 - lat1);
      double lon1Radians = Math.toRadians(lon1);

      double xx = ( (Math.cos(colat1) * Math.cos(darc)) +
                   (Math.sin(colat1) * Math.sin(darc) * cost));
      xx = Math.max(xx, -1.0);
      xx = Math.min(xx, 1.0);
      double colat2 = Math.acos(xx);
      double lat2 = 90.0 - Math.toDegrees(colat2);

      double delta_lon = 0.0;
      double denom = Math.sin(colat1) * Math.sin(colat2);
      if (Math.abs(denom) > _TINY_FLOAT)
      {
        double yy =
            (Math.cos(darc) - Math.cos(colat1) * Math.cos(colat2)) / denom;
        yy = Math.max(yy, -1.0);
        yy = Math.min(yy, 1.0);
        delta_lon = Math.acos(yy);
      }

      // reverse sign if theta is west

      if (Math.sin(bearingRadians) < 0.0)
      {
        delta_lon *= -1.0;
      }

      double lon2 = Math.toDegrees(lon1Radians + delta_lon);

      if (lon2 < -180.0)
      {
        lon2 += 360.0;
      }
      if (lon2 > 180.0)
      {
        lon2 -= 360.0;
      }

      return new LonLatPoint(lon2, lat2);

    }

}


