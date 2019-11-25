// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:0:18 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.math;


/*
This is a class to calculate the standard deviation and average of the wind
direction. The calculations are based on the following paper:

"A Comparison of Several "Single-Pass" Estimators of the Standard Deviation
of Wind Direction by RJ YAMARTINO."

Journal of Climate and Applied Meteorology Volumne 23.
*/

public class WindDirectionMean implements IMean
{
  /**
   * Running mean sine and mean cosine
   */
  private double sineMean;
  private double cosineMean;
  private double weightedSineMean;
  private double weightedCosineMean;
  private double min = Double.MAX_VALUE;
  private double max = Double.MIN_VALUE;


  private static final double B = (2/Math.sqrt(3)) - 1;

  /**
   * Size of this set
   */
  private double n;


  public WindDirectionMean()
  {
    sineMean             = 0;
    cosineMean           = 0;
    weightedSineMean     = 0;
    weightedCosineMean   = 0;
    n                    = 0;
  }

  /**
   * Add a speed and direction to the data set. True vector approach.
   *
   */
    public void add( double speed, double dir )
    {
      if ( Double.isNaN(speed)  || Double.isNaN(dir)  || speed == INVALID|| dir == INVALID)
      {
        return;
      }

      double oldSineMean           = sineMean;
      double oldCosineMean         = cosineMean;
      double weightedOldSineMean   = weightedSineMean;
      double weightedOldCosineMean = weightedCosineMean;

      double radians = Math.toRadians(dir);

      weightedSineMean    = (n * weightedOldSineMean   + speed*Math.sin(radians))/(n+1d);
      weightedCosineMean  = (n * weightedOldCosineMean + speed*Math.cos(radians))/(n+1d);

      sineMean           = (n * oldSineMean   + Math.sin(radians))/(n+1d);
      cosineMean         = (n * oldCosineMean + Math.cos(radians))/(n+1d);

      n++;

      if( max < dir ) max = dir;
      if( min > dir ) min = dir;
    }


    /**
     * Add direction to the data set. Unit vector approach.
     *
     */

    public void add (double dir)
    {
      this.add(1d,dir);
    }

  /**
   * Reset all
   *
   */
  public void reset()
  {
    sineMean             = 0;
    cosineMean           = 0;
    weightedSineMean     = 0;
    weightedCosineMean   = 0;
    n                    = 0;
  }

  /**
   * Get the mean wind direction of this set of numbers based on unit vector
   *
   *
   * */
//  public double getMean()
//  {
//    if (n > 0)
//      return Math.toDegrees(Math.atan2(sineMean,cosineMean));
//    else
//      return INVALID;
//  }

  /**
   * Get the mean wind direction of this set of numbers based on true vector.
   *
   *
   * */
  public double getMean()
  {
    if (n > 0)
    {
      double angle = Math.toDegrees(Math.atan2(weightedSineMean,weightedCosineMean));
      while( angle < 0 )
      {
        angle += 360;
      }
      return angle;
    }
    else
      return INVALID;
  }

  /**
   * Get the standard deviation wind direction of this set of numbers
   *
   *
   * */
  public double getStandardDeviation( )
  {
    if (n < 2)
    {
      return INVALID;
    }

    double tempVal = 1 - (Math.pow(sineMean,2)+Math.pow(cosineMean,2));

// To avoid ill conditioned numbers.
    if (tempVal < 0)
    {
      tempVal = 0;
    }
    double epsilon = Math.sqrt(tempVal);

    return Math.toDegrees(Math.asin(epsilon)*(1 + B * Math.pow(epsilon,3)));

  }

  public double getVariance( )
  {
    if (n < 2)
    {
      return INVALID;
    }
    return Math.pow(getStandardDeviation(),2);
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
    WindDirectionMean m = new WindDirectionMean( );

    m.add(100,0);
    m.add(1,10);
    m.add(1,20);
    m.add(1,30);
//    m.add(1,140);

    System.out.println( "Mean: " + m.getMean() );
    System.out.println( "Standard deviation: " + m.getStandardDeviation() );
  }
}


