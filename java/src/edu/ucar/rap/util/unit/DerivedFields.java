// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:46:11 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.unit;

import java.util.ArrayList;

/**
 *
 *
 * @author David Hahn
 * @date Wed Dec 5 16:16:34 MST 2001
 * @version $Id: DerivedFields.java,v 1.3 2012/09/25 16:51:55 gaydos Exp $
 */
public class DerivedFields
{
  /**
   * Derive the relative humidity field from pressure, temperature, and mixingRatio
   *
   * @param pressure Pressure in hPa
   * @param temperature Temperature in deg C
   * @param mixingRatio Mixing ratio in kg/kg
   * @return relative humidity value as %
   */

  private static final double BAD_VALUE = -9999;

  /**
   *  Calculate the wind chill, given the temperature and wind speed.
   *
   *  @param tempF The temperature in Fahrenheit.
   *  @param velMPH The wind speed in miles per hour.
   *
   * @return
   */
  public static double calcWindChill( double tempF, double velMPH )
  {
    //  New Formula:
    //double windChill = 35.74 + ( 0.6215 * tempF ) - 35.75 * ( 0.16 * velMPH )
    //  + ( 0.4275 * tempF ) * ( 0.16 * velMPH );
    // Old Formula:
    double windChill = 0.0817 * ( 3.71 * Math.sqrt( velMPH ) + 5.81 - 0.25 * velMPH ) * ( tempF - 91.4 ) + 91.4;
    return windChill;
  }

  public static double[] calcWindChill( double [] tempF, double [] velMPH )
  {
    int size = tempF.length;
    double[] returnVal = new double[ size ];
    for (int i = 0; i < size; i++ )
    {
      returnVal[ i ] = calcWindChill( tempF[ i ], velMPH[ i ] );
    }
    return returnVal;
  }

  public static double[][] calcWindChill( double [][] tempF, double [][] velMPH )
  {
    int iSize = tempF.length;
    double[][] returnVal = new double[ iSize ][];
    for (int i = 0; i < iSize; i++ )
    {
      int jSize = tempF[ i ].length;
      returnVal[ i ] = new double[ jSize ];
      for( int j = 0; j < jSize; j++ )
      {
        returnVal[ i ][ j ] = calcWindChill( tempF[ i ][ j ], velMPH[ i ][ j ] );
      }
    }
    return returnVal;
  }

  public static double[][][] calcWindChill( double [][][] tempF, double [][][] velMPH )
  {
    int iSize = tempF.length;
    double [][][] returnVal = new double[ iSize ][][];
    for( int i = 0; i < iSize; i++ )
    {
      int jSize = tempF[ i ].length;
      returnVal[ i ] = new double[ jSize ][];
      for( int j = 0; j < jSize; j++ )
      {
        int kSize= tempF[ i ][ j ].length;
        returnVal[ i ][ j ] = new double[ kSize ];
        for( int k = 0; k < kSize; k++ )
        {
          returnVal[ i ][ j ][ k ] = calcWindChill( tempF[ i ][ j ][ k ], velMPH[ i ][ j ][ k ] );
        }
      }
    }

    return returnVal;
  }

  /**
   *  Calculate the wind chill, given the temperature and wind speed.
   *
   *  @param tempF The temperature in Fahrenheit.
   *  @param velMPH The wind speed in miles per hour.
   *
   * @return
   */
  public static double calcNewWindChill( double tempF, double velMPH )
  {
    //  New Formula:
    double windChill = 35.74 + ( 0.6215 * tempF ) - 35.75 * Math.pow( velMPH, 0.16 )
      + ( 0.4275 * tempF ) * Math.pow( velMPH, 0.16 );
    return windChill;
  }

  public static double[] calcNewWindChill( double [] tempF, double [] velMPH )
  {
    int size = tempF.length;
    double[] returnVal = new double[ size ];
    for (int i = 0; i < size; i++ )
    {
      returnVal[ i ] = calcNewWindChill( tempF[ i ], velMPH[ i ] );
    }
    return returnVal;
  }

  public static double[][] calcNewWindChill( double [][] tempF, double [][] velMPH )
  {
    int iSize = tempF.length;
    double[][] returnVal = new double[ iSize ][];
    for (int i = 0; i < iSize; i++ )
    {
      int jSize = tempF[ i ].length;
      returnVal[ i ] = new double[ jSize ];
      for( int j = 0; j < jSize; j++ )
      {
        returnVal[ i ][ j ] = calcNewWindChill( tempF[ i ][ j ], velMPH[ i ][ j ] );
      }
    }
    return returnVal;
  }

  public static double[][][] calcNewWindChill( double [][][] tempF, double [][][] velMPH )
  {
    int iSize = tempF.length;
    double [][][] returnVal = new double[ iSize ][][];
    for( int i = 0; i < iSize; i++ )
    {
      int jSize = tempF[ i ].length;
      returnVal[ i ] = new double[ jSize ][];
      for( int j = 0; j < jSize; j++ )
      {
        int kSize= tempF[ i ][ j ].length;
        returnVal[ i ][ j ] = new double[ kSize ];
        for( int k = 0; k < kSize; k++ )
        {
          returnVal[ i ][ j ][ k ] = calcNewWindChill( tempF[ i ][ j ][ k ], velMPH[ i ][ j ][ k ] );
        }
      }
    }

    return returnVal;
  }

  public static double calcRelativeHumidity( double pressure, double temperature, double mixingRatio )
  {
    if (pressure == BAD_VALUE || temperature == BAD_VALUE || mixingRatio == BAD_VALUE)
      return BAD_VALUE;

    double e_s    = ( 6.11 * Math.exp( ( 17.67 * temperature ) / ( 243.5 + temperature ) ) );
    double q_v_s  = ( ( 0.622 * e_s ) / ( pressure - e_s ) );
    double relHum = (mixingRatio / q_v_s) * 100;

    return relHum;
  }


  /**
   * Derive the relative humidity field from pressure, temperature, and mixingRatio
   *
   * @param pressure Pressure in hPa
   * @param temperature Temperature in deg C
   * @param mixingRatio Mixing ratio in kg/kg
   * @return relative humidity value as %
   */
  public static double[] calcRelativeHumidity( double[] pressure, double[] temperature, double[] mixingRatio )
  {
    double[] returnVal = new double[ pressure.length ];

    for (int i = 0; i < pressure.length; i++ )
    {
//      double e_s    = ( 6.11 * Math.exp( ( 17.67 * temperature[i] ) / ( 243.5 + temperature[i] ) ) );
//      double q_v_s  = ( ( 0.622 * e_s ) / ( pressure[i] - e_s ) );
//      double relHum = (mixingRatio[i] / q_v_s) * 100;
//      returnVal[i] = relHum;

      returnVal[i] = calcRelativeHumidity(pressure[i],temperature[i],mixingRatio[i]);
    }

    return returnVal;
  }


  /**
   * Derive the relative humidity field from pressure, temperature, and mixingRatio
   *
   * @param pressure Pressure in hPa
   * @param temperature Temperature in deg C
   * @param mixingRatio Mixing ratio in kg/kg
   * @return relative humidity value as %
   */
  public static double[][] calcRelativeHumidity( double[][] pressure, double[][] temperature, double[][] mixingRatio )
  {
    double[][] returnVal = new double[ pressure.length ][ ];

    for ( int i = 0; i < pressure.length; i++ )
    {
      returnVal[i] = new double[ pressure[i].length ];
      for ( int j = 0; j < pressure[i].length; j++ )
      {
//        double e_s    = ( 6.11 * Math.exp( ( 17.67 * temperature[i][j] ) / ( 243.5 + temperature[i][j] ) ) );
//        double q_v_s  = ( ( 0.622 * e_s ) / ( pressure[i][j] - e_s ) );
//        double relHum = (mixingRatio[i][j] / q_v_s) * 100;
//	returnVal[i][j] = relHum;
        returnVal[i][j] = calcRelativeHumidity(pressure[i][j],temperature[i][j],mixingRatio[i][j]);
      }
    }

    return returnVal;

  }


  /**
   * Derive the relative humidity field from pressure, temperature, and mixingRatio
   *
   * @param pressure Pressure in hPa
   * @param temperature Temperature in deg K
   * @param mixingRatio Mixing ratio in kg/kg
   * @return relative humidity value as %
   */
  public static double[][][] calcRelativeHumidity( double[][][] pressure, double[][][] temperature, double[][][] mixingRatio )
  {
    double[][][] returnVal = new double[ pressure.length ][][];

    for ( int i = 0; i < pressure.length; i++ )
    {
      returnVal[i] = new double[ pressure[i].length ][];
      for ( int j = 0; j < pressure[i].length; j++ )
      {
        returnVal[i][j] = new double[ pressure[i][j].length ];
        for( int k = 0; k < pressure[i][j].length; k++ )
        {
          double e_s    = ( 6.11 * Math.exp( ( 17.67 * (temperature[i][j][k] - 273.15 ) ) / ( 243.5 + ( temperature[i][j][k] - 273.15 ) ) ) );
          double q_v_s  = ( ( 0.622 * e_s ) / ( pressure[i][j][k]/100.0 - e_s ) );
          double relHum = (mixingRatio[i][j][k] / q_v_s) * 100;
          returnVal[i][j][k] = relHum;
//	    returnVal[i][j][k] = calcRelativeHumidity(pressure[i][j][k],temperature[i][j][k],mixingRatio[i][j][k]);
        }
      }
    }

    return returnVal;
  }

  /**
   * Derive the relative humidity field from pressure, temperature, and mixingRatio
   *
   * @param pressure Pressure in hPa
   * @param temperature Temperature in deg K
   * @param mixingRatio Mixing ratio in kg/kg
   * @return relative humidity value as %
   */
  public static float[][][] calcRelativeHumidity( float[][][] pressure, float[][][] temperature, float[][][] mixingRatio )
  {
    float[][][] returnVal = new float[ pressure.length ][][];

    for ( int i = 0; i < pressure.length; i++ )
    {
      returnVal[i] = new float[ pressure[i].length ][];
      for ( int j = 0; j < pressure[i].length; j++ )
      {
        returnVal[i][j] = new float[ pressure[i][j].length ];
        for( int k = 0; k < pressure[i][j].length; k++ )
        {
//            float e_s    = (float)( 6.11 * Math.exp( ( 17.67 * (temperature[i][j][k] - 273.15 ) ) / ( 243.5 + ( temperature[i][j][k] - 273.15 ) ) ) );
//            float q_v_s  = (float)( ( 0.622 * e_s ) / ( pressure[i][j][k]/100.0 - e_s ) );
//            float relHum = (mixingRatio[i][j][k] / q_v_s) * 100;
//	    returnVal[i][j][k] = relHum;
          double pressure_ = new Float(pressure[i][j][k]).doubleValue();
          double temperature_ = new Float(temperature[i][j][k]).doubleValue();
          double mixingRatio_ = new Float(mixingRatio[i][j][k]).doubleValue();
          double answer = calcRelativeHumidity(pressure_,temperature_,mixingRatio_);
          returnVal[i][j][k] = new Double(answer).floatValue();
        }
      }
    }

    return returnVal;
  }
  /**
   * Derive the relative humidity field from pressure, temperature, and mixingRatio
   *
   * @param pressure Pressure in hPa
   * @param temperature Temperature in deg K
   * @param mixingRatio Mixing ratio in kg/kg
   * @return relative humidity value as %
   */
  public static double[][][][] calcRelativeHumidity( double[][][][] pressure, double[][][][] temperature, double[][][][] mixingRatio )
  {
    double[][][][] returnVal = new double[ pressure.length ][][][];

    for ( int t = 0; t < pressure.length; t++ )
    {
      returnVal[t] = new double[ pressure[t].length ][][];
      for ( int i = 0; i < pressure.length; i++ )
      {
        returnVal[t][i] = new double[ pressure[t][i].length ][];
        for ( int j = 0; j < pressure[t][i].length; j++ )
        {
          returnVal[t][i][j] = new double[ pressure[t][i][j].length ];
          for( int k = 0; k < pressure[t][i][j].length; k++ )
          {
            double e_s    = ( 6.11 * Math.exp( ( 17.67 * (temperature[t][i][j][k] - 273.15 ) ) / ( 243.5 + ( temperature[t][i][j][k] - 273.15 ) ) ) );
            double q_v_s  = ( ( 0.622 * e_s ) / ( pressure[t][i][j][k]/100.0 - e_s ) );
            double relHum = (mixingRatio[t][i][j][k] / q_v_s) * 100;
            returnVal[t][i][j][k] = relHum;
//	      returnVal[t][i][j][k] = calcRelativeHumidity(pressure[t][i][j][k],temperature[t][i][j][k],mixingRatio[t][i][j][k]);
          }
        }
      }
    }

    return returnVal;
  }

  /**
   * Derive the relative humidity field from temperature, and dew point
   * http://www.usatoday.com/weather/whumcalc.htm
   *
   * @param tmpc Temperature in Celsius
   * @param dwpt Dew point in Celsius
   * @return relative humidity value as %
   */

  public static double calcRelativeHumidity( double tmpc, double dwpt)
  {
    if ( tmpc == BAD_VALUE || dwpt == BAD_VALUE )
      return BAD_VALUE;

    double Es= 6.11*(Math.pow(10, (7.5*tmpc/(237.7+tmpc) ) ) );
    double E = 6.11*(Math.pow(10, (7.5*dwpt/(237.7+dwpt)))   );

    return (E/Es)*100;
  }

  /**
   * Derive the relative humidity field from temperature, and dew point
   * http://www.usatoday.com/weather/whumcalc.htm
   *
   * @param tmpc Temperature in Celsius
   * @param dwpt Dew point in Celsius
   * @return relative humidity value as %
   */

  public static double[] calcRelativeHumidity( double tmpc[], double dwpt[])
  {
    double [] rh = new double[tmpc.length];

    for (int i =0; i < tmpc.length; i++)
    {
      rh[i] = calcRelativeHumidity(tmpc[i],dwpt[i]);
    }
    return rh;
  }
    
    /**
     * Derive the relative humidity field from temperature, and dew point
     * http://www.usatoday.com/weather/whumcalc.htm
     *
     * @param tmpc Temperature in Celsius
     * @param dwpt Dew point in Celsius
     * @return relative humidity value as %
     */

    public static float calcRelativeHumidity( float tmpc, float dwpt)
    {
      if ( tmpc == BAD_VALUE || dwpt == BAD_VALUE )
        return (float)BAD_VALUE;

      float Es= 6.11f*(float)(Math.pow(10, (7.5*tmpc/(237.7+tmpc) ) ) );
      float E = 6.11f*(float)(Math.pow(10, (7.5*dwpt/(237.7+dwpt)))   );

      return (E/Es)*100;
    }

    /**
     * Derive the relative humidity field from temperature, and dew point
     * http://www.usatoday.com/weather/whumcalc.htm
     *
     * @param tmpc Temperature in Celsius
     * @param dwpt Dew point in Celsius
     * @return relative humidity value as %
     */

    public static float[] calcRelativeHumidity( float tmpc[], float dwpt[])
    {
      float [] rh = new float[tmpc.length];

      for (int i =0; i < tmpc.length; i++)
      {
        rh[i] = calcRelativeHumidity(tmpc[i],dwpt[i]);
      }
    return rh;
  }

  /**
   * Derive the dew point field from temperature and relative humidity
   *
   * @param temperature Temperature in deg C
   * @param relHum Relative humidity as %
   * @return Dew point value in deg C
   */
  public static double calcDewPoint( double temperature, double relHum )
  {
    if ( temperature == BAD_VALUE || relHum == BAD_VALUE )
      return BAD_VALUE;

    temperature += 273.15;

    double a = 273.15 / temperature;

    double r1 = Math.exp( 5.0065 * Math.log( a ) );
    double r2 = Math.exp( (5.0065 + 19.83923) * (1 - 273.15/temperature) );
    double r3 = r1 * r2;
    double e = (relHum / 100) * r3;
    double u = Math.log( e );
    double result1 = u / (17.264 - u);
    double result2 = 237.3 * result1 + 273.15;
    double dewPt = result2 - 273.15;

    return dewPt;
  }


  /**
   * Derive the dew point field from temperature and relative humidity
   *
   * @param temperature Temperature in deg K
   * @param relHum Relative humidity as %
   * @return Dew point value in deg K
   */
  public static double[][][][] calcDewPoint( double[][][][] temperature, double[][][][] relHum )
  {
    double[][][][] dewPt = new double[ temperature.length ][][][];

    for( int t = 0; t < temperature.length; t++ )
    {
      dewPt[t] = new double[ temperature[t].length ][][];
      for( int i = 0; i < temperature[t].length; i++ )
      {
        dewPt[t][i] = new double[ temperature[t][i].length ][];
        for( int j = 0; j < temperature[t][i].length; j++ )
        {
          dewPt[t][i][j] = new double[ temperature[t][i][j].length ];
          for( int k = 0; k < temperature[t][i][j].length; k++ )
          {
            double tempKelvin = temperature[t][i][j][k];

            double a = 273.15 / tempKelvin;

            double r1 = Math.exp( 5.0065 * Math.log( a ) );
            double r2 = Math.exp( (5.0065 + 19.83923) * (1 - 273.15 / tempKelvin) );
            double r3 = r1 * r2;

            double e = (relHum[t][i][j][k] / 100) * r3;

            double u = Math.log( e );
            double result1 = u / (17.264 - u);
            double result2 = 237.3 * result1 + 273.15;

            dewPt[t][i][j][k] = result2;

            //**** can't do this because my temperatures are in Kelvin ****//
//	      dewPt[t][i][j][k] = calcDewPoint(temperature[t][i][j][k],relHum[t][i][j][k]);
          }
        }
      }
    }

    return dewPt;
  }


  /**
   * Derive the dew point field from temperature and relative humidity
   *
   * @param temperature Temperature in deg K
   * @param relHum Relative humidity as %
   * @return Dew point value in deg K
   */
  public static double[][][][] calcDewPoint( ArrayList temperature, ArrayList relHum )
  {
    double[][][][] dewPt = new double[ temperature.size() ][][][];
    double[][][]   hourTemperature;

    for( int t = 0; t < temperature.size(); t++ )
    {
      hourTemperature = (double[][][])temperature.get(t);
      dewPt[t] = new double[ hourTemperature.length ][][];
      for( int i = 0; i < hourTemperature.length; i++ )
      {
        dewPt[t][i] = new double[ hourTemperature[i].length ][];
        for( int j = 0; j < hourTemperature[i].length; j++ )
        {
          dewPt[t][i][j] = new double[ hourTemperature[i][j].length ];
          for( int k = 0; k < hourTemperature[i][j].length; k++ )
          {
            double tempKelvin = hourTemperature[i][j][k];

            double a = 273.15 / tempKelvin;

            double r1 = Math.exp( 5.0065 * Math.log( a ) );
            double r2 = Math.exp( (5.0065 + 19.83923) * (1 - 273.15 / tempKelvin) );
            double r3 = r1 * r2;

            double[][][] hourRelHum = (double[][][])relHum.get(t);
            double e = ( hourRelHum[i][j][k] / 100 ) * r3;

            double u = Math.log( e );
            double result1 = u / (17.264 - u);
            double result2 = 237.3 * result1 + 273.15;

            dewPt[t][i][j][k] = result2;

            //**** Can't do this because my temperatures are in Kelvin ****//
//	      dewPt[t][i][j][k] = calcDewPoint(hourTemperature[i][j][k],  hourRelHum[i][j][k]);

          }
        }
      }
    }

    return dewPt;
  }

  /**
   *
   * Derive the U (positive to the east - negative to the west) component of the wind
   *
   * @param dir The wind direction in degrees (0 deg is N, 90 deg is E, 180 deg is S, 270 is W)
   * @param spd The wind speed in meters per second
   */
  public static double[][] calcUWind( double[][] dir, double[][] spd )
  {
    double[][] uWind = new double[dir.length][];

    for( int i = 0; i < uWind.length; i++ )
    {
      uWind[i] = calcUWind( dir[i], spd[i] );
    }

    return uWind;
  }


  /**
   * Derive the U (positive to the east - negative to the west) component of the wind
   *
   * @param dir The wind direction in degrees (0 deg is N, 90 deg is E, 180 deg is S, 270 is W)
   * @param spd The wind speed in meters per second
   */
  public static double[] calcUWind( double[] dir, double[] spd )
  {
    double[] uWind = new double[dir.length];

    for( int i = 0; i < uWind.length; i++ )
    {
      uWind[i] = calcUWind( dir[i], spd[i] );
    }

    return uWind;
  }


  /**
   * Rotate the U wind from the model coordinates to earth based coordinates
   *
   */
  public static double[] rotateUWind( double[] u, double[] v, double longitude, double centerLongitude, double coneFactor )
  {
    double[] uRotated = new double[ u.length ];

    for( int i = 0; i < u.length; i++ )
    {
      uRotated[i] = rotateUWind( u[i], v[i], longitude, centerLongitude, coneFactor );
    }

    return uRotated;
  }


  /**
   * Rotate the U wind from the model coordinates to earth based coordinates
   *
   */
  public static double rotateUWind( double u, double v, double longitude, double centerLongitude, double coneFactor )
  {
    if (u == BAD_VALUE || v == BAD_VALUE || longitude == BAD_VALUE)
      return BAD_VALUE;

    StaticUnitConverter degToRad           = StaticUnitConverter.makeConverter( StaticUnitConverter.DEGREES, StaticUnitConverter.RADIANS );
    double        theta              = (longitude - centerLongitude) * coneFactor;
    double        uRotated           = u * Math.cos( degToRad.convert( theta ) ) + v * Math.sin( degToRad.convert( theta ) );

    return uRotated;
  }


  /**
   * Rotate the V wind from the model coordinates to earth based coordinates
   *
   */
  public static double[] rotateVWind( double[] u, double[] v, double longitude, double centerLongitude, double coneFactor )
  {
    double[] vRotated = new double[ v.length ];

    for( int i = 0; i < v.length; i++ )
    {
      vRotated[i] = rotateVWind( u[i], v[i], longitude, centerLongitude, coneFactor );
    }

    return vRotated;
  }


  /**
   * Rotate the V wind from the model coordinates to earth based coordinates
   *
   */
  public static double rotateVWind( double u, double v, double longitude, double centerLongitude, double coneFactor )
  {
    if (u == BAD_VALUE || v == BAD_VALUE || longitude == BAD_VALUE)
      return BAD_VALUE;

    StaticUnitConverter degToRad = StaticUnitConverter.makeConverter( StaticUnitConverter.DEGREES, StaticUnitConverter.RADIANS );
    double        theta    = (longitude - centerLongitude) * coneFactor;
    double        vRotated = -u * Math.sin( degToRad.convert( theta ) ) + v * Math.cos( degToRad.convert( theta ) );

    return vRotated;
  }


  /**
   * Derive the U (positive to the east - negative to the west) component of the wind
   *
   * @param dir The wind direction in degrees (0 deg is N, 90 deg is E, 180 deg is S, 270 is W)
   * @param spd The wind speed in meters per second
   */
  public static double calcUWind( double dir, double spd )
  {
    if (dir == BAD_VALUE || spd == BAD_VALUE)
      return BAD_VALUE;

    StaticUnitConverter degToRad = StaticUnitConverter.makeConverter(StaticUnitConverter.DEGREES, StaticUnitConverter.RADIANS);

    return -1*Math.sin(degToRad.convert(dir)) * spd;
  }


  /**
   * Derive the V (positive to the north - negative to the south) component of the wind
   *
   * @param dir The wind direction in degrees (0 deg is N, 90 deg is E, 180 deg is S, 270 is W)
   * @param spd The wind speed in meters per second
   */
  public static double[][] calcVWind( double[][] dir, double[][] spd )
  {
    double[][] vWind = new double[dir.length][];

    for( int i = 0; i < vWind.length; i++ )
    {
      vWind[i] = calcVWind( dir[i], spd[i] );
    }

    return vWind;
  }


  /**
   * Derive the V (positive to the north - negative to the south) component of the wind
   *
   * @param dir The wind direction in degrees (0 deg is N, 90 deg is E, 180 deg is S, 270 is W)
   * @param spd The wind speed in meters per second
   */
  public static double[] calcVWind( double[] dir, double[] spd )
  {
    double[] vWind = new double[dir.length];

    for( int i = 0; i < vWind.length; i++ )
    {
      vWind[i] = calcVWind( dir[i], spd[i] );
    }

    return vWind;
  }


  /**
   * Derive the V (positive to the north - negative to the south) component of the wind
   *
   * @param dir The wind direction in degrees (0 deg is N, 90 deg is E, 180 deg is S, 270 is W)
   * @param spd The wind speed in meters per second
   */
  public static double calcVWind( double dir, double spd )
  {
    if (dir == BAD_VALUE || spd == BAD_VALUE)
      return BAD_VALUE;

    StaticUnitConverter degToRad = StaticUnitConverter.makeConverter(StaticUnitConverter.DEGREES, StaticUnitConverter.RADIANS);

    return -1*Math.cos(degToRad.convert(dir)) * spd;
  }


  /**
   * Derive the wind speed from the u and v components
   *
   * @param u The east-west component of the wind (east is positive, west is negative)
   * @param v The north-south component of the wind (north is positive, south is negative)
   * @return The wind speed
   */
  public static double[][][][] calcWindSpeed( double[][][][] u, double[][][][] v )
  {
    double[][][][] speed = new double[ u.length ][][][];

    for( int t = 0; t < u.length; t++ )
    {
      speed[t] = calcWindSpeed( u[t], v[t] );
    }

    return speed;
  }


  /**
   * Derive the wind speed from the u and v components
   *
   * @param u The east-west component of the wind (east is positive, west is negative)
   * @param v The north-south component of the wind (north is positive, south is negative)
   * @return The wind speed
   */
  public static double[][][] calcWindSpeed( double[][][] u, double[][][] v )
  {
    double[][][] speed = new double[ u.length ][][];

    for( int t = 0; t < u.length; t++ )
    {
      speed[t] = calcWindSpeed( u[t], v[t] );
    }

    return speed;
  }


  /**
   * Derive the wind speed from the u and v components
   *
   * @param u The east-west component of the wind (east is positive, west is negative)
   * @param v The north-south component of the wind (north is positive, south is negative)
   * @return The wind speed
   */
  public static double[][] calcWindSpeed( double[][] u, double[][] v )
  {
    double[][] speed = new double[ u.length ][];

    for( int t = 0; t < u.length; t++ )
    {
      speed[t] = calcWindSpeed( u[t], v[t] );
    }

    return speed;
  }


  /**
   * Derive the wind speed from the u and v components
   *
   * @param u The east-west component of the wind (east is positive, west is negative)
   * @param v The north-south component of the wind (north is positive, south is negative)
   * @return The wind speed
   */
  public static double[] calcWindSpeed( double[] u, double[] v )
  {
    double[] speed = new double[ u.length ];

    for( int t = 0; t < u.length; t++ )
    {
      speed[t] = calcWindSpeed( u[t], v[t] );
    }

    return speed;
  }


  /**
   * Derive the wind speed from the u and v components
   *
   * @param u The east-west component of the wind (east is positive, west is negative)
   * @param v The north-south component of the wind (north is positive, south is negative)
   * @return The wind speed
   */
  public static double calcWindSpeed( double u, double v )
  {
    if (u == BAD_VALUE || v == BAD_VALUE)
      return BAD_VALUE;

    return Math.sqrt( (u*u) + (v*v) );
  }


  /**
   * Derive the wind direction from the u and v components
   *
   * @param v The east-west component of the wind (east is positive, west is negative)
   * @param v The north-south component of the wind (north is positive, south is negative)
   * @return The wind direction
   */
  public static double[][][][] calcWindDirection( double[][][][] u, double[][][][] v )
  {
    double[][][][] direction = new double[ u.length ][][][];

    for( int t = 0; t < u.length; t++ )
    {
      direction[t] = calcWindDirection( u[t], v[t] );
    }

    return direction;
  }


  /**
   * Derive the wind direction from the u and v components
   *
   * @param v The east-west component of the wind (east is positive, west is negative)
   * @param v The north-south component of the wind (north is positive, south is negative)
   * @return The wind direction
   */
  public static double[][][] calcWindDirection( double[][][] u, double[][][] v )
  {
    double[][][] direction = new double[ u.length ][][];

    for( int t = 0; t < u.length; t++ )
    {
      direction[t] = calcWindDirection( u[t], v[t] );
    }

    return direction;
  }


  /**
   * Derive the wind direction from the u and v components
   *
   * @param v The east-west component of the wind (east is positive, west is negative)
   * @param v The north-south component of the wind (north is positive, south is negative)
   * @return The wind direction
   */
  public static double[][] calcWindDirection( double[][] u, double[][] v )
  {
    double[][] direction = new double[ u.length ][];

    for( int t = 0; t < u.length; t++ )
    {
      direction[t] = calcWindDirection( u[t], v[t] );
    }

    return direction;
  }


  /**
   * Derive the wind direction from the u and v components
   *
   * @param v The east-west component of the wind (east is positive, west is negative)
   * @param v The north-south component of the wind (north is positive, south is negative)
   * @return The wind direction
   */
  public static double[] calcWindDirection( double[] u, double[] v )
  {
    double[] direction = new double[ u.length ];

    for( int t = 0; t < u.length; t++ )
    {
      direction[t] = calcWindDirection( u[t], v[t] );
    }

    return direction;
  }


  /**
   * Derive the wind direction from the u and v components
   *
   * @param v The east-west component of the wind (east is positive, west is negative)
   * @param v The north-south component of the wind (north is positive, south is negative)
   * @return The wind direction
   */
  public static double calcWindDirection( double u, double v )
  {
    if( u == BAD_VALUE || v == BAD_VALUE )
    {
      return BAD_VALUE;
    }

    /* Java's Math.atan2 does not handle this case correctly */
    if( u == 0 && v == 0 )
    {
      return Double.NaN;
    }

    StaticUnitConverter radToDeg = StaticUnitConverter.makeConverter( StaticUnitConverter.RADIANS, StaticUnitConverter.DEGREES );
    double        dir      = radToDeg.convert( Math.atan2( -1 * u, -1 * v ) );

    if( dir < 0 )
    {
      dir += 360.0;
    }

    return dir;
  }


  /**
   * Calculate Geopotential height non hydrostatically.
   * @param terrain elevation
   * @param sigma
   * @param pstar
   * @param temperature
   * @return
   */
  public static double[][][] calcNonHydroGeoPotential( double[][] pstar, double[] sigma, int levels )
  {
    double[][][] geop = null;
    int fullLevels = levels+1;
    double[] sigmaFullValues = new double[ fullLevels ];
    double R = 287.04;
    double G = 9.81;
    double ptop = 50.0;
    double lapseRate = 50.0;
    //double standardLapseRate = .0065;
    double refSeaLevelPressure = 100000.0;
    double refSeaLevelTemperature = 290.0;
    double refStratt = .1;
    int yDim = pstar.length;
    int xDim = pstar[0].length;
    int i,j,k;


    double tempVal1 = (R/G) * (-.5)*lapseRate;
    double tempVal2 = (R/G) * ( lapseRate*Math.log(.01*refSeaLevelPressure) - refSeaLevelTemperature );
    double tempVal3 = (R/G) * ( refSeaLevelTemperature-( .5*lapseRate )*Math.log( .01*refSeaLevelPressure) )*
      Math.log( .01*refSeaLevelPressure);

    double alnpreftpause=( refStratt-refSeaLevelTemperature )/lapseRate+Math.log(.01*refSeaLevelPressure);
    double ztpause = ( tempVal1 * alnpreftpause * alnpreftpause )+( tempVal2 * alnpreftpause )+tempVal3;

    geop = new double[ levels ][][];
    for( i = 0; i < levels; i++ )
    {
      geop[i] = new double[ yDim ][];
      for( j = 0; j < yDim; j++ )
      {
        geop[i][j] = new double[ xDim ];
        for( k = 0; k < xDim; k++ )
        {
          if( pstar[j][k] == BAD_VALUE )
          {
          geop[i][j][k] = BAD_VALUE;
        }
        else
        {
          double alnpref=Math.log( sigma[i] * ( pstar[j][k]/100.0 ) + ptop );
          if( alnpref > alnpreftpause )
          {
            geop[i][j][k] = ( tempVal1 * alnpref * alnpref ) + ( tempVal2 * alnpref ) + tempVal3;
          }
          else
          {
            geop[i][j][k] = ztpause+R*(refStratt/G) * ( alnpreftpause-alnpref );
          }
        }
        }
      }
    }


    return geop;

  }

  /**
   * Calculate Geopotential height non hydrostatically.
   * @param terrain elevation
   * @param sigma
   * @param pstar
   * @param temperature
   * @return
   */
  public static double[][][] calcHydroGeoPotential( double[][] pstar, double[][] terrain,
      double[][][] temperature, double[] sigma )
  {
    double[][][] heightFullValues;
    double[][] pressDiff = null;
    double[][][] virtTemperature;
    double[][][] geop = null;
    int levels = temperature.length;
    int fullLevels = levels+1;
    double[] sigmaFullValues = new double[ fullLevels ];
    double R = 287.04;
    double G = 9.81;
    double ptop = 50.0;
    int yDim = temperature[0].length;
    int xDim = temperature[0][0].length;
    int i,j,k;

    sigmaFullValues[ 0 ] = 0.0;
    heightFullValues = new double[ fullLevels ][][];

    /** Only do this calculation for the bottom level */
    heightFullValues[levels] = new double[ yDim ][];
    for( j = 0; j < yDim; j++ )
    {
      heightFullValues[levels][j] = new double[ xDim ];
      for( k = 0; k < xDim; k++ )
      {
        heightFullValues[levels][j][k] = terrain[j][k] * G;
      }
    }

    sigmaFullValues[ 0 ] = 0.0;
    for( i = 0; i < levels; i++ )
    {
      sigmaFullValues[ i+1 ] = 2.0*sigma[i] - sigmaFullValues[ i ];
    }

    for( i = levels-1; i >= 0 ; i-- )
    {
      pressDiff = new double[ yDim ][];
      heightFullValues[i] = new double[yDim][];
      for( j = 0; j < yDim; j++ )
      {
        pressDiff[j] = new double[ xDim ];
        heightFullValues[i][j] = new double[xDim];
        for( k = 0; k < xDim; k++ )
        {
          pressDiff[j][k] = Math.log( (sigmaFullValues[ i+1 ] * pstar[j][k]/100.0 + ptop ) /
          (sigmaFullValues[ i ] * pstar[j][k]/100.0 + ptop ) )* R;
          heightFullValues[i][j][k] = heightFullValues[i+1][j][k] + ( temperature[i][j][k] * pressDiff[j][k]);
        }
      }
    }

    geop = new double[ heightFullValues.length-1 ][][];
    for( i = 0; i < heightFullValues.length-1; i++ )
    {
      geop[i] = new double[ yDim ][];
      for( j = 0; j < yDim; j++ )
      {
        geop[i][j] = new double[ xDim ];
        for( k = 0; k < xDim; k++ )
        {
          if( temperature[i][j][k] == BAD_VALUE )
          {
          geop[i][j][k] = BAD_VALUE;
        }
        else
        {

          pressDiff[j][k] = Math.log( ( sigma[i]*pstar[j][k]/100.0+ptop ) /
                                      ( sigmaFullValues[ i+1 ] * pstar[j][k]/100.0 + ptop ) ) /
                            Math.log( (sigmaFullValues[ i ] * pstar[j][k]/100.0 + ptop ) /
                            ( sigmaFullValues[i+1] * pstar[j][k]/100.0+ptop ) );
          geop[i][j][k] = ( heightFullValues[i+1][j][k] + heightFullValues[i][j][k]*pressDiff[j][k] -
                            heightFullValues[i+1][j][k]*pressDiff[j][k] ) / G;
        }
        }
      }
    }
    return geop;

  }
  /**
   * Calculate the height AGL from the sigma levels and the terrain elevation
   *
   * @param terrainElevation The terrain elevation in meters
   * @param sigma The sigma values
   * @param The height above ground level for each sigma level
   */
  public static double[][][] calcHeight( double[][] terrainElevation, double[] sigma, double[][] pstar )
  {
    HeightInterpolate crazyHeightInterpolate = new HeightInterpolate();

    crazyHeightInterpolate.setPstarValues( pstar );
    crazyHeightInterpolate.setSigmaValues( sigma );
    crazyHeightInterpolate.setTerrainValues( terrainElevation );

    return crazyHeightInterpolate.calculateReferenceHeight();
  }

  /**
   * Test the functionality of this class.
   *
   * @param args
   */
  public static void main( String[] args )
  {
    if( args.length != 2 )
    {
      System.out.println( "Usage:\n  java edu.ucar.rap.util.DerivedFields [u_wind] [v_wind]" );
      System.exit(0);
    }

    double u = Double.parseDouble(args[0]);
    double v = Double.parseDouble(args[1]);

    double d = DerivedFields.calcWindDirection(u, v);
    double s = DerivedFields.calcWindSpeed(u, v);

    System.out.println( s + " m/s at " + d + " degrees." );

    System.out.println("Now calculating back to U and V wind. Should get the same result as entered on command line.");

    u = DerivedFields.calcUWind(d,s);
    v = DerivedFields.calcVWind(d,s);

    System.out.println("U wind: " + u + " V wind: " + v);
  }
}


