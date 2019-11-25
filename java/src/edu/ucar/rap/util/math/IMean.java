// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:0:20 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.math;


public interface IMean
{
  public static final int INVALID       = -9999;
  public static final int MISSING_VALUE = INVALID;

  /**
   * Add a value to include in the running mean
   *
   * @param scalar A new values
   */
  public void add( double scalar );

  /**
   * Add a wind speed and direction pair to include in the running mean
   *
   * @param speed The wind speed
   * @param direction The wind direction
   */
  public void add( double speed, double direction );

  /**
   * Reset all the values.  The running mean will not include any values previously added.
   */
  public void reset();

  /**
   * Get the running mean of the values added so far.
   *
   * @return The running mean
   */
  public double getMean();

  /**
   * Get the variance of the values added so far.
   *
   * @return The variance
   */
  public double getVariance();

  /**
   * Get the standard deviation of the values added so far.
   *
   * @return The standard deviation
   */
  public double getStandardDeviation();

  /**
   * Get the number of values included in the running mean
   *
   * @return The number of values included
   */
  public int getSampleSize();

  /**
   * Get the maximum value included in the running mean
   *
   * @return The maximum value included
   */
  public double getMaxValue();

  /**
   * Get the minimum value included in the running mean
   *
   * @return The minimum value included
   */
  public double getMinValue();
}


