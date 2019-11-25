// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:0:22 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.math;

import java.util.ArrayList;
import java.util.Iterator;

/**
 * Calculates a mean of a data set.
 *
 * @author David Hahn
 * @date Wed Dec 20 15:21:29 MST 2000
 * @version $Id: Mean.java,v 1.4 2012/09/25 16:51:55 gaydos Exp $
 */
public class Mean implements IMean
{
  /**
   * Running mean
   */
  protected double mean;

  /**
   * Running variance
   */
  protected double variance;

  /**
   * Size of this set
   */
  protected double n;

  /**
   * The sum of squares.
   */
  private double sumOfSquares;

  /**
   * The min value added.
   */
  private double min = Double.MAX_VALUE;

  /**
   * The max value added.
   */
  private double max = Double.MIN_VALUE;

  public Mean()
  {
    mean         = 0;
    variance     = 0;
    n            = 0;
    sumOfSquares = 0;
  }

  /**
   * Add a number to the set
   *
   * @param f The number to be added to the set
   */
  public void add( double f )
  {
    if( Double.isNaN(f)  || f == INVALID )
    {
      return;
    }

    double oldMean         = mean;
    double oldSumOfSquares = sumOfSquares;

    mean          = (n * oldMean  + f)/(n+1d);
    sumOfSquares  = oldSumOfSquares + Math.pow(f,2d);

    if (n >=1)
    {
      variance = ((1d/n) * sumOfSquares) - ((n+1d)/n)*(Math.pow(mean,2));
    }

    n++;

    if( max < f ) max = f;
    if( min > f ) min = f;
  }

  public void add (double foo, double bar)
  {
    //do not implement this.
  }

  /**
   * Reset all
   *
   */
  public void reset()
  {
    mean         = 0d;
    n            = 0d;
    variance     = 0d;
    sumOfSquares = 0d;
  }

  /**
   * Get the mean of this set of numbers
   *
   * @return The mean of this set of numbers
   */
  public double getMean( )
  {
    if (n == 0)
    {
      return Double.NaN;
    }

    return mean;
  }


  /**
   * Get the variance of this set of numbers
   *
   * @return The variance of this set of numbers
   */
  public double getVariance( )
  {
    if (n < 2)
    {
      return Double.NaN;
    }

    return variance;
  }


  /**
   * Get the standard deviation of this set of numbers
   *
   * @return The standard deviation of this set of numbers
   */
  public double getStandardDeviation( )
  {
    if (n < 2)
    {
      return Double.NaN;
    }

    return (double) Math.sqrt(getVariance());
  }


  /**
   * Get the sample size of this set of numbers
   *
   * @return The sample size of this set of numbers
   */
  public int getSampleSize( )
  {
      return (int)n;
  }

  /**
   * Get the maximum value included in the running mean
   *
   * @return The maximum value included
   */
  public double getMaxValue()
  {
    return max;
  }

  /**
   * Get the minimum value included in the running mean
   *
   * @return The minimum value included
   */
  public double getMinValue()
  {
    return min;
  }

  /**
   * Test this class with some numbers
   */
  public static void main( String[] args )
  {
    Mean m = new Mean( );

    m.add((double)87.1);
    m.add((double)42.3);
    m.add((double)0.0095);
    m.add((double)353.34);
    m.add((double)31.3);

    System.out.println( "Mean: " + m.getMean() );
    System.out.println( "Vari: " + m.getVariance() );
    System.out.println( "StdD: " + m.getStandardDeviation() );
    System.out.println( "MinV: " + m.getMinValue() );
    System.out.println( "MaxV: " + m.getMaxValue() );
  }
}


