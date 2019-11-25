// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:44:19 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.output;

import edu.ucar.rap.util.unit.StaticUnitConverter;
import edu.ucar.rap.fido.data.IDataConst;
import java.io.File;

/**
 * <p>Title: </p>
 * <p>Description: </p>
 * <p>Company: NCAR/RAP</p>
 * @author unascribed
 * @version $Id: MetMessageWriter.java,v 1.16 2012/09/05 22:56:12 gaydos Exp $
 */
public abstract class MetMessageWriter implements IFileWriter, IDataConst
{
  public static final double MISSING_VALUE = MISSING_DOUBLE;

  protected File file;


  /**
   * Interpolate the data to the requested heights
   *
   * @param hght The data heights
   * @param data The data
   * @param requestedHeights Interpolate the data to these heights
   * @return Interpolated data at the requested heights
   */
  protected static double[] interpolateData( int[] hght, double[] data, double[] requestedHeights )
  {
    double[] interpolatedData = new double[ requestedHeights.length ];

    int dataBelowIndex = 0;
    int dataAboveIndex = 0;
    for( int i = 0; i < interpolatedData.length; i++ )
    {
      double heightAbove = MISSING_VALUE;
      double heightBelow = MISSING_VALUE;
      double dataAbove   = MISSING_VALUE;
      double dataBelow   = MISSING_VALUE;

      dataBelowIndex = 0;
      for( ; dataBelowIndex < hght.length - 1; dataBelowIndex++ )
      {
        if( hght[ dataBelowIndex ] != MISSING_VALUE && data[ dataBelowIndex ] != MISSING_VALUE )
        {
          if( hght[ dataBelowIndex ] <= requestedHeights[ i ] && hght[ dataBelowIndex + 1 ] >= requestedHeights[ i ] )
          {
            heightBelow = hght[ dataBelowIndex ];
            dataBelow   = data[ dataBelowIndex ];
            break;
          }
        }
      }

      dataAboveIndex = dataBelowIndex + 1;
      for( ; dataAboveIndex < hght.length; dataAboveIndex++ )
      {
        if( hght[ dataAboveIndex ] != MISSING_VALUE && data[ dataAboveIndex ] != MISSING_VALUE )
        {
          if( requestedHeights[ i ] <= hght[ dataAboveIndex ] )
          {
            heightAbove = hght[ dataAboveIndex ];
            dataAbove   = data[ dataAboveIndex ];
            break;
          }
        }
      }

      if( heightAbove == MISSING_VALUE || heightBelow == MISSING_VALUE || dataAbove == MISSING_VALUE || dataBelow == MISSING_VALUE )
      {
        interpolatedData[ i ] = MISSING_VALUE;
      }
      else
      {
        interpolatedData[ i ] = ( ( requestedHeights[ i ] - heightBelow ) / ( heightAbove - heightBelow ) ) * ( dataAbove - dataBelow ) + dataBelow;
      }
    }

    return interpolatedData;
  }


  /**
   *
   * @param hght
   * @param pres
   * @param requestedHeights
   * @return
   */
  protected static double[] interpolatePressureData( int[] hght, double[] data, double[] requestedHeights )
  {
    double[] interpolatedData = new double[ requestedHeights.length ];

    int dataBelowIndex = 0;
    int dataAboveIndex = 0;
    for( int i = 0; i < interpolatedData.length; i++ )
    {
      double heightAbove = MISSING_VALUE;
      double heightBelow = MISSING_VALUE;
      double dataAbove   = MISSING_VALUE;
      double dataBelow   = MISSING_VALUE;

//      dataBelowIndex = dataAboveIndex;
      dataBelowIndex = 0;
      for( ; dataBelowIndex < hght.length - 1; dataBelowIndex++ )
      {
        if( hght[ dataBelowIndex ] != MISSING_VALUE && data[ dataBelowIndex ] != MISSING_VALUE )
        {
          if( hght[ dataBelowIndex ] <= requestedHeights[ i ] && hght[ dataBelowIndex + 1 ] >= requestedHeights[ i ] )
          {
            heightBelow = hght[ dataBelowIndex ];
            dataBelow   = data[ dataBelowIndex ];
            break;
          }
        }
      }

      dataAboveIndex = dataBelowIndex + 1;
      for( ; dataAboveIndex < hght.length; dataAboveIndex++ )
      {
        if( hght[ dataAboveIndex ] != MISSING_VALUE && data[ dataAboveIndex ] != MISSING_VALUE )
        {
          if( requestedHeights[ i ] <= hght[ dataAboveIndex ] )
          {
            heightAbove = hght[ dataAboveIndex ];
            dataAbove   = data[ dataAboveIndex ];
            break;
          }
        }
      }

      if( heightAbove == MISSING_VALUE || heightBelow == MISSING_VALUE || dataAbove == MISSING_VALUE || dataBelow == MISSING_VALUE )
      {
        interpolatedData[ i ] = MISSING_VALUE;
      }
      else
      {
        if( requestedHeights[ i ] == heightBelow )
        {
          interpolatedData[ i ] = dataBelow;
        }
        else if( requestedHeights[ i ] == heightAbove )
        {
          interpolatedData[ i ] = dataAbove;
        }
        else
        {
          interpolatedData[ i ] = Math.exp( Math.log( dataBelow ) + ( Math.log( dataAbove / dataBelow ) * ( ( requestedHeights[ i ] - heightBelow ) / ( heightAbove - heightBelow ) ) ) );
        }
      }
    }

    return interpolatedData;
  }


  /**
   * Met messages have pre-defined vertical layers in them.  Here the
   * temperatures are interpolated to these height levels.
   *
   * @param hght The height field from the sounding data
   * @param tmpc The temperature field from the sounding data
   * @param layerHeight Interpolate the temperature values to these heights
   * @return Temperatures interpolated to the pre-defined heights
   */
  protected static double[] calculateLayerTemperature( int[] hght, double[] tmpc, double[] layerHeight )
  {
    return interpolateData( hght, tmpc, layerHeight );
  }


  /**
   * Met messages have pre-defined vertical layers in them.  Here the density
   * is interpolated to these height levels
   *
   * @param hght The height field from the sounding data
   * @param tmpc The temperature field from the sounding data
   * @param pres The pressure field from the sounding data
   * @param layerHeight Interpolate the density values to these heights
   * @return Density values interpolated to the pre-defined heights
   */
  protected static double[] calculateLayerDensity( int[] hght, double[] tmpc, double[] pres, double[] layerHeight )
  {
    StaticUnitConverter cToK        = StaticUnitConverter.makeConverter( StaticUnitConverter.CELSIUS, StaticUnitConverter.KELVIN );
    double[]      density     = null;
    double[]      pressure    = interpolatePressureData( hght, pres, layerHeight );
    double[]      temperature = interpolateData( hght, tmpc, layerHeight );

    density = new double[ pressure.length ];

    for( int i = 0; i < density.length; i++ )
    {
      density[ i ] = ( pressure[ i ] * 100.0 ) / ( 287.0 * cToK.convert( temperature[ i ] ) );
    }

    return density;
  }


  /**
   * Met messages have pre-defined vertical layers in them.  Here the pressure
   * is interpolated to these height levels.
   *
   * @param hght The height field from the sounding data
   * @param pres The pressure field from the sounding data
   * @param layerHeight Interpolate the pressure values to these heights
   * @return Pressure values interpolated to the pre-defined heights
   */
  protected static double[] calculateLayerPressure( int[] hght, double[] pres, double[] layerHeight )
  {
    return interpolatePressureData( hght, pres, layerHeight );
  }


  /**
   * Met messages have pre-defined vertical layers in them.  Here the wind speed
   * is interpolated to these pre-defined levels.
   *
   * @param hght The height field from the sounding data
   * @param sped The wind speed field from the sounding data
   * @param layerHeight Interpolate the wind speed values to these heights
   * @return Wind speed values interpolated to the pre-defined heights
   */
  protected static double[] calculateLayerWindSpeed( int[] hght, double[] sped, double[] layerHeight )
  {
    return interpolateData( hght, sped, layerHeight );
  }


  /**
   * Met messages have pre-defined vertical layers in them.  Here the wind
   * direction is interpolated to these pre-defined levels.
   *
   * @param hght The height field from the sounding data
   * @param drct The wind direction field from the sounding data
   * @param layerHeight Interpolate the wind direction values to these heights
   * @return Wind direction values interpolated to the pre-defined heights
   */
  protected static double[] calculateLayerWindDirection( int[] hght, double[] drct, double[] layerHeight )
  {
    StaticUnitConverter degreesToRadians = StaticUnitConverter.makeConverter( StaticUnitConverter.DEGREES, StaticUnitConverter.RADIANS );
    StaticUnitConverter radiansToDegrees = StaticUnitConverter.makeConverter( StaticUnitConverter.RADIANS, StaticUnitConverter.DEGREES );
    double[] u                     = new double[ drct.length ];
    double[] v                     = new double[ drct.length ];
    double[] uInterpolated         = new double[ layerHeight.length ];
    double[] vInterpolated         = new double[ layerHeight.length ];
    double[] layerWindDirection    = new double[ layerHeight.length ];

    for( int i = 0; i < drct.length; i++ )
    {
      if( drct[ i ] != MISSING_VALUE )
      {
        u[ i ] = -1 * Math.sin( degreesToRadians.convert( drct[ i ] ) );
        v[ i ] = -1 * Math.cos( degreesToRadians.convert( drct[ i ] ) );
      }
      else
      {
        u[ i ] = MISSING_VALUE;
        v[ i ] = MISSING_VALUE;
      }
    }

    uInterpolated = interpolateData( hght, u, layerHeight );
    vInterpolated = interpolateData( hght, v, layerHeight );

    for( int i = 0; i < layerWindDirection.length; i++ )
    {
      layerWindDirection[i] = radiansToDegrees.convert( Math.atan2( -1 * uInterpolated[ i ], -1 * vInterpolated[ i ] ) );
      if( layerWindDirection[i] < 0 )
        layerWindDirection[i] += 360;

      if( uInterpolated[ i ] == MISSING_VALUE || vInterpolated[ i ] == MISSING_VALUE )
      {
        layerWindDirection[i] = MISSING_VALUE;
      }
    }

    return layerWindDirection;
  }


  /**
   * Ballistic met messages use the difference between the measured density and
   * the density of the standard atmosphere.  Here we computer the standard
   * density at the pre-defined levels.
   *
   * @param standardPressure The standard pressure
   * @param layerStandardTemperature The standard temperature on the same levels
   * @param layerHeight Calculate the standard density on these height levels
   * @return The standard density on the pre-defined height levels
   */
  protected static double[] calculateLayerStandardDensity( double standardPressure, double[] layerStandardTemperature, double[] layerHeight, double elevation )
  {
    double[] layerStandardDensity = new double[ layerHeight.length ];
    StaticUnitConverter cToK = StaticUnitConverter.makeConverter( StaticUnitConverter.CELSIUS, StaticUnitConverter.KELVIN );

    for( int layerIndex = 0; layerIndex < layerHeight.length; layerIndex++ )
    {
// 2003-Jan-20 - Scott H. said elevation should not be added in this equation
//      double standardLayerPressure = standardPressure * Math.pow( 1.0 - ( ( 0.0065 * (layerHeight[layerIndex] + elevation) ) / 288.0 ), ( 9.80655 / ( 287.0 * 0.0065 ) ) );
      double standardLayerPressure = standardPressure * Math.pow( 1.0 - ( ( 0.0065 * layerHeight[layerIndex] ) / 288.0 ), ( 9.80655 / ( 287.0 * 0.0065 ) ) );

      if( layerHeight[ layerIndex ] > 11000 )
      {
        standardLayerPressure = 226.3 * Math.exp( ( 11000 - layerHeight[ layerIndex ] ) / 6340 );
      }

      layerStandardDensity[layerIndex] = standardLayerPressure * 100.0 / ( 287.0 * cToK.convert( layerStandardTemperature[ layerIndex ] ) );
    }

    return layerStandardDensity;
  }


  /**
   * Ballistic met messages use the difference between the measured density and
   * the density of the standard atmosphere.  Here we computer the standard
   * density at the pre-defined levels.
   *
   * @param standardPressure The standard pressure
   * @param layerStandardTemperature The standard temperature on the same levels
   * @param layerHeight Calculate the standard density on these height levels
   * @return The standard density on the pre-defined height levels
   */
  protected static double[] calculateLayerStandardPressure( double standardPressure, double[] layerStandardTemperature, double[] layerHeight, double elevation )
  {
    double[] layerStandardPressure = new double[ layerHeight.length ];
    StaticUnitConverter cToK = StaticUnitConverter.makeConverter( StaticUnitConverter.CELSIUS, StaticUnitConverter.KELVIN );

    for( int layerIndex = 0; layerIndex < layerHeight.length; layerIndex++ )
    {
// 2003-Jan-20 - Scott H. said elevation should not be added in this equation
//      double standardLayerPressure = standardPressure * Math.pow( 1.0 - ( ( 0.0065 * (layerHeight[layerIndex] + elevation) ) / 288.0 ), ( 9.8 / ( 287.0 * 0.0065 ) ) );
      double standardLayerPressure = standardPressure * Math.pow( 1.0 - ( ( 0.0065 * layerHeight[layerIndex] ) / 288.0 ), ( 9.8 / ( 287.0 * 0.0065 ) ) );

      if( layerHeight[ layerIndex ] > 11000 )
      {
        standardLayerPressure = 226.3 * Math.exp( ( 11000 - layerHeight[ layerIndex ] ) / 6340 );
      }

      layerStandardPressure[layerIndex] = standardLayerPressure;
    }

    return layerStandardPressure;
  }


  /**
   * Ballistic met messages use the difference between the measured temperature
   * and the temperature of the standard atmosphere.  Here we compute the
   * standard temperature at the pre-defined levels.
   *
   * @param layerHeight The pre-defined height levels
   * @return The standard temperature at the pre-defined levels
   */
  protected static double[] calculateLayerStandardTemperature( double[] layerHeight, double baseTemperature, int elevation )
  {
    double[] layerStandardTemperature = new double[ layerHeight.length ];

    for( int layerIndex = 0; layerIndex < layerHeight.length; layerIndex++ )
    {
// 2003-Jan-20 - Scott H. said elevation should not be added in this equation
//      double standardTemperature = baseTemperature + ( layerHeight[ layerIndex ] + elevation ) * -0.0065;
      double standardTemperature = baseTemperature + ( layerHeight[ layerIndex ] * -0.0065 );

      if( layerHeight[ layerIndex ] > 11000 )
      {
        standardTemperature = -56.5;
      }

      layerStandardTemperature[ layerIndex ] = standardTemperature;
    }

    return layerStandardTemperature;
  }


  /**
   * Calculate the percent of the standard for these data
   *
   * @param obs The observational data
   * @param std The standard atmosphere values
   * @return The percent of the standard (obs / std * 100)
   */
  protected static double[] calculatePercentOfStandard( double[] obs, double[] std )
  {
    double[] percent = new double[ obs.length ];

    for( int i = 0; i < obs.length; i++ )
    {
      if( obs[i] == MISSING_VALUE )
      {
        percent[i] = MISSING_VALUE;
      }
      else
      {
        percent[i] = obs[i] / std[i] * 100.0;
      }

    }

    return percent;
  }


  /**
   * Calculate the percent of the standard for these data with a unit converter
   *
   * @param obs The observational data
   * @param std The standard atmosphere values
   * @param uc The unit converter for both obs and std values
   * @return The percent of the standard (obs / std * 100)
   */
  protected static double[] calculatePercentOfStandard( double[] obs, double[] std, StaticUnitConverter uc )
  {
    double[] percent = new double[ obs.length ];

    for( int i = 0; i < obs.length; i++ )
    {
      if( obs[i] == MISSING_VALUE )
      {
        percent[i] = MISSING_VALUE;
      }
      else
      {
        percent[i] = uc.convert( obs[i] ) / uc.convert( std[i] ) * 100.0;
//        percent[i] += 0.05; // round to the nearest 1/10th percent
      }

    }

    return percent;
  }


  /**
   * Calculate the weighted sums for the ballistic met messages
   *
   * @param weights The matrix of weights
   * @param data The data
   * @return The weighted sums
   */
  protected static double[] calculateBallisticWeightedSums( double[][] weights, double[] data )
  {
    double[] weightedSumData = new double[ data.length ];

    weightedSumData[0] = data[0];

    for( int i = 0; i < weights.length; i++ )
    {
      for( int j = 0; j < weights[i].length; j++ )
      {
        if( data[j + 1] == MISSING_VALUE )
        {
          weightedSumData[i + 1] = MISSING_VALUE;
          break;
        }

        weightedSumData[i + 1] += weights[i][j] * data[j + 1];
      }

      if( weightedSumData[i + 1] != MISSING_VALUE )
      {
        weightedSumData[i + 1] += 0.05; // round to the nearest 1/10th percent
      }
    }

    return weightedSumData;
  }


  /**
   * Get the temperature levels for the ballistic met message
   *
   * @param direction The levels from the computer met message
   * @return The levels for the ballistic met message
   */
  protected static double[] computerToBallisticTemperature( double[] temperature )
  {
    return computerToBallisticAverage( temperature );
  }


  /**
   * Get the pressure levels for the ballistic met message
   *
   * @param direction The levels from the computer met message
   * @return The levels for the ballistic met message
   */
  protected static double[] computerToBallisticPressure( double[] pressure )
  {
    return computerToBallisticAveragePressure( pressure );
  }


  /**
   * Get the density levels for the ballistic met message
   *
   * @param direction The levels from the computer met message
   * @return The levels for the ballistic met message
   */
  protected static double[] computerToBallisticDensity( double[] density )
  {
    return computerToBallisticAverage( density );
  }


  /**
   * Get the wind direction levels for the ballistic met message
   *
   * @param direction The levels from the computer met message
   * @return The levels for the ballistic met message
   */
  protected static double[] computerToBallisticWindSpeed( double[] windSpeed )
  {
    return computerToBallisticAverage( windSpeed );
  }


  /**
   * Get the wind direction for the ballistic met message
   *
   * @param direction The levels from the computer met message
   * @return The levels for the ballistic met message
   */
  protected static double[] computerToBallisticDirection( double[] direction )
  {
    StaticUnitConverter degToRad = StaticUnitConverter.makeConverter( StaticUnitConverter.DEGREES, StaticUnitConverter.RADIANS );
    StaticUnitConverter radToDeg = StaticUnitConverter.makeConverter( StaticUnitConverter.RADIANS, StaticUnitConverter.DEGREES );
    double[] u             = new double[ direction.length ];
    double[] v             = new double[ direction.length ];
    double[] uAveraged     = null;
    double[] vAveraged     = null;
    double[] windDirection = null;

    /* compute U & V from the interpolated data */
    for( int i = 0; i < direction.length; i++ )
    {
      if( direction[ i ] != MISSING_VALUE )
      {
        u[ i ] = -1 * Math.sin( degToRad.convert( direction[ i ] ) );
        v[ i ] = -1 * Math.cos( degToRad.convert( direction[ i ] ) );
      }
      else
      {
        u[ i ] = MISSING_VALUE;
        v[ i ] = MISSING_VALUE;
      }
    }

    /* get the average U & V components */
    uAveraged     = computerToBallisticAverage( u );
    vAveraged     = computerToBallisticAverage( v );
    windDirection = new double[ uAveraged.length ];

    for( int i = 0; i < windDirection.length; i++ )
    {
      /* calculate the wind direction from U & V */
      windDirection[i] = radToDeg.convert( Math.atan2( -1 * uAveraged[ i ], -1 * vAveraged[ i ] ) );

      /* adjust the wind direction to range from 0-360 degrees */
      if( windDirection[i] < 0 )
      {
        windDirection[i] += 360;
      }

      /* check for the missing value */
      if( uAveraged[ i ] == MISSING_VALUE || vAveraged[ i ] == MISSING_VALUE )
      {
        windDirection[i] = MISSING_VALUE;
      }
    }

    return windDirection;
  }


  /**
   * Ballistic messages levels are averages of levels from the computer message
   *
   * @param data The levels from the computer met message
   * @return The levels for the ballistic met message
   */
  protected static double[] computerToBallisticAverage( double[] data )
  {
    int[][] averageLevels = new int[][] {
      new int[] { 0 },
      new int[] { 1 },
      new int[] { 2 },
      new int[] { 3 },
      new int[] { 4 },
      new int[] { 5 },
      new int[] { 6, 7 },
      new int[] { 8, 9 },
      new int[] { 10, 11 },
      new int[] { 12, 13 },
      new int[] { 14, 15 },
      new int[] { 15, 16 },
      new int[] { 17, 18 },
      new int[] { 19, 20 },
      new int[] { 21, 22 },
      new int[] { 23, 24 } };
    double[] averaged = new double[ averageLevels.length ];

    /* for each of the ballistic message levels */
    for( int i = 0; i < averageLevels.length; i++ )
    {
      int size = 0;

      /* sum the required levels and keep the count (throw out missing values) */
      for( int j = 0; j < averageLevels[i].length; j++ )
      {
        if( data[ averageLevels[i][j] ] != MISSING_VALUE )
        {
          averaged[i] += data[ averageLevels[i][j] ];
          size++;
        }
      }

      /* compute the average from the sum and count */
      if( size == 0 )
      {
        averaged[i] = MISSING_VALUE;
      }
      else
      {
        averaged[i] /= size;
      }

    }

    return averaged;
  }


  /**
   * Ballistic messages levels are averages of levels from the computer message
   *
   * @param data The levels from the computer met message
   * @return The levels for the ballistic met message
   */
  protected static double[] computerToBallisticAveragePressure( double[] data )
  {
    int[][] averageLevels = new int[][] {
      new int[] { 0 },
      new int[] { 1 },
      new int[] { 2 },
      new int[] { 3 },
      new int[] { 4 },
      new int[] { 5 },
      new int[] { 6, 7 },
      new int[] { 8, 9 },
      new int[] { 10, 11 },
      new int[] { 12, 13 },
      new int[] { 14, 15 },
      new int[] { 15, 16 },
      new int[] { 17, 18 },
      new int[] { 19, 20 },
      new int[] { 21, 22 },
      new int[] { 23, 24 } };
    double[] averaged = new double[ averageLevels.length ];

    /* for each of the ballistic message levels */
    for( int i = 0; i < averageLevels.length; i++ )
    {
      int size = 0;

      /* sum the required levels and keep the count (throw out missing values) */
      for( int j = 0; j < averageLevels[i].length; j++ )
      {
        if( data[ averageLevels[i][j] ] != MISSING_VALUE )
        {
          averaged[i] += Math.log( data[ averageLevels[i][j] ] );
          size++;
        }
      }

      /* compute the average from the sum and count */
      if( size == 0 )
      {
        averaged[i] = MISSING_VALUE;
      }
      else
      {
        averaged[i] /= size;
        averaged[i] = Math.exp( averaged[i] );
      }

    }

    return averaged;
  }



  /**
   * Compute the virtual temperature
   *
   * @param tmpc The temperature values
   * @param pres The pressure values
   * @param dwpc The dew point values
   * @return The virtual temperature
   */
  protected double[] computeVirtualTemperature( double[] tmpc, double[] pres, double[] dwpc )
  {
    StaticUnitConverter cToK        = StaticUnitConverter.makeConverter( StaticUnitConverter.CELSIUS, StaticUnitConverter.KELVIN );
    StaticUnitConverter kToC        = StaticUnitConverter.makeConverter( StaticUnitConverter.KELVIN, StaticUnitConverter.CELSIUS );
    double[]      tmpcVirtual = new double[ dwpc.length ];

    for( int i = 0; i < dwpc.length; i++ )
    {
      if( tmpc[i] == MISSING_VALUE )
      {
        tmpcVirtual[i] = MISSING_VALUE;
      }
      else if( dwpc[i] == MISSING_VALUE || pres[i] == MISSING_VALUE )
      {
        tmpcVirtual[i] = tmpc[i];
      }
      else
      {
        double vaporPres    = 6.1121 * Math.exp ( ( 17.502 * dwpc[i] / ( 240.97 + dwpc[i] ) ) );
        double specificHumidity = (0.622 * vaporPres ) / ( pres[i] - ( 0.378 * vaporPres ) );
        //tmpcVirtual[i]   = (1 + 0.61 * specificHumidity) * tmpc[i];
        tmpcVirtual[i]   = cToK.convert( tmpc[i] ) / (1.0 - 0.379 * ( vaporPres / pres[i] ) );
        tmpcVirtual[i]   = kToC.convert( tmpcVirtual[i] );
      }
    }

    return tmpcVirtual;
  }
}


