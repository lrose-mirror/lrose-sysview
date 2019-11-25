// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/20 16:1:51 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.rapmath;


/******************************************************************
 * Abstract class containing constants used by the other RAP
 * classes.
 *
 * @author Nancy Rehak
 */

public final class MathMacros
{
  ///////////////////////
  // Logical constants //
  ///////////////////////

  /**
   * Small value used as range for equality comparisons on floats.
   */

  public static final float EPSILON  = 0.0001F;


  ////////////////////////
  // Physical constants //
  ////////////////////////

  /**
   * The radius of the earth in kilometers.
   */

  public static final double EARTH_RADIUS  = 6371.204;


  //////////////////////
  // Angle conversions//
  //////////////////////

  /**
   * Factor for converting radians to degrees.
   *   degrees = radians * RAD_TO_DEG
   */

  public static final double RAD_TO_DEG = 57.29577951308092;

  /**
   * Factor for converting radians to degrees.
   *   degrees = radians * DEG_PER_RAD.
   */

  public static final double DEG_PER_RAD = RAD_TO_DEG;

  /**
   * Factor for converting degrees to radians.
   *   radians = degrees * DEG_TO_RAD
   */

  public static final double DEG_TO_RAD = 0.01745329251994372;

  /**
   * Factor for converting degrees to radians.
   *   radians = degrees * RAD_PER_DEG.
   */

  public static final double RAD_PER_DEG = DEG_TO_RAD;


  ////////////////////////
  // Length conversions //
  ////////////////////////

  /**
   * Factor for converting nautical miles to kilometers.
   *   km = nm * KM_PER_NM
   */

  public static final double KM_PER_NM = 1.85196;

  /**
   * Factor for converting degrees to kilometers at the equator.
   *   km = deg * KM_PER_DEG_AT_EQ
   */

  public static final double KM_PER_DEG_AT_EQ = 111.198487;

  /**
   * Factor for converting kilometers to degrees at the equator.
   *   deg = km * DEG_PER_KM_AT_EQ
   */

  public static final double DEG_PER_KM_AT_EQ = 0.008992928;

  /**
   * Factor for converting miles to kilmeters.
   *   km = mi * KM_PER_MI
   */

  public static final double KM_PER_MI = 1.609344;

  /**
   * Factor for converting miles to feet.
   *   ft = mi * FT_PER_MI
   */

  public static final double FT_PER_MI = 5280.0;


  ///////////////////////
  // Speed conversions //
  ///////////////////////

  /**
   * Factor for converting meters/second to kilometers/hour.
   *   km/ht = m/sec * MPERSEC_TO_KMPERHOUR
   */

  public static final double MPERSEC_TO_KMPERHOUR = 3.6;

  /**
   * Factor for converting meters/second to nautical miles/hour.
   *   nm/hr = m/sec * NMH_PER_MS
   */

  public static final double NMH_PER_MS = 1.9438445;

}  // end of class MathMacros
