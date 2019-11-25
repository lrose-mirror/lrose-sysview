// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:18:23 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.euclid;

/******************************************************************
 * Abstract class containing constants used by the other Pjg classes.
 *
 * @author Nancy Rehak
 */

public abstract class PjgTypes
{
  //////////////////////
  // Projection types //
  //////////////////////

  /**
   * Invalid projection type.
   */

  public static final int PROJ_INVALID = -1;

  /**
   * Flat projection
   */

  public static final int PROJ_FLAT = 0;

  /**
   * Polar radar projection
   */

  public static final int PROJ_POLAR_RADAR = 1;

  /**
   * Lamber-Conformal projection using a single latitude
   */

  public static final int PROJ_LC1 = 2;

  /**
   * Lamber-Conformal projection using two latitudes
   */

  public static final int PROJ_LC2 = 3;

  /**
   * Lat/lon projection
   */

  public static final int PROJ_LATLON = 4;

  /**
   * Stereographic projection
   */

  public static final int PROJ_STEREOGRAPHIC = 5;

  /**
   * Mercator projection
   */

  public static final int PROJ_MERCATOR = 6;

  /**
   * Polar-stereographic projection
   */

  public static final int PROJ_POLAR_STEREO = 7;

  /**
   * Polar-stereographic elliptical projection
   */

  public static final int PROJ_POLAR_ST_ELLIP = 8;

  /**
   * Cylindrical equidistant projection
   */

  public static final int PROJ_CYL_EQUIDIST = 9;

  /**
   * Radial projection
   */

  public static final int PROJ_RADIAL = 10;

  /**
   * Unknown projection type.
   */

  public static final int PROJ_UNKNOWN = 99;

}
