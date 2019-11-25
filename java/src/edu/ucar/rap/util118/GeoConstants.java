// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:4:10 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util118;

/**
 * Constants and utilities used for geographic manipulations and computations
 * @author Aaron Braeckel
 *
 */

public class GeoConstants
{
  public static final double DEGREES_TO_RADIANS = Math.PI / 180.0;
  public static final double RADIANS_TO_DEGREES = 57.29577951308092;
  public static final double RADIANS_45_DEGREES = 45 * DEGREES_TO_RADIANS;
  public static final double EARTH_RADIUS_IN_MILES = 3963.19; //Measured at equator - note that we don't account for "bulging" (through poles radius is about 3950)
}
