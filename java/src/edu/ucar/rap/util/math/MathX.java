// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:0:16 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.math;

/*
 * Math extension -- implements some methods that should be part of the
 * Math class.
 *
 * @author      Nancy Rehak
 * @version     %I%, %G%
 */

public final class MathX
{
  /**
   * Calculate the hyperbolic arctangent.  Taken from the formula found
   * at http://math2.org/math/trig/hyperbolics.htm.
   */
  public static double atanh(double z)
  {
    return 0.5 * Math.log((1.0 + z) / (1.0 - z));
  }
  
  /**
   * compute sin and cos together for efficiency
   */

  public static double[] sincos(double radians)
  {
    // Compute cosine

    double cos_val = Math.cos(radians);

    // Compute sine magnitude

    double sin_val = Math.sqrt(1.0 - (cos_val * cos_val));

    // Set sine sign from location relative to PI

    double interval = Math.floor(radians / Math.PI);
    if (interval % 2.0 != 0)
      sin_val *= -1.0;

    return new double[] { sin_val, cos_val };
  }
}


