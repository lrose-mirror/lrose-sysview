// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:43:31 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.output;

import edu.ucar.rap.fido.data.IDataConst;
import edu.ucar.rap.fido.data.IDataSet;
import edu.ucar.rap.fido.data.Variable;
import edu.ucar.rap.fido.db.IDBDataConst;
import edu.ucar.rap.util.log.Log;
import edu.ucar.rap.util.time.CalendarWrapper;
import edu.ucar.rap.util.unit.StaticUnitConverter;

import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.text.DecimalFormat;

/**
 * <p>Title: </p>
 * <p>Description: </p>
 * <p>Company: NCAR/RAP</p>
 * @author unascribed
 * @version $Id: BallisticMetMessageWriter.java,v 1.12 2012/09/05 22:56:12 gaydos Exp $
 */

public abstract class BallisticMetMessageWriter extends MetMessageWriter
{
  public static final String BALLISTIC_MET_MESSAGE_TYPE2 = "2";
  public static final String BALLISTIC_MET_MESSAGE_TYPE3 = "3";

  public static final double[][] BALLISTIC_MET_MESSAGE_WEIGHTS_WIND_TYPE2 = new double[][] {
    new double[] { 1.00 },
    new double[] { 0.50, 0.50 },
    new double[] { 0.29, 0.33, 0.38 },
    new double[] { 0.18, 0.23, 0.39, 0.20 },
    new double[] { 0.13, 0.18, 0.31, 0.27, 0.11 },
    new double[] { 0.08, 0.12, 0.22, 0.20, 0.19, 0.19 },
    new double[] { 0.07, 0.08, 0.16, 0.15, 0.16, 0.27, 0.11 },
    new double[] { 0.04, 0.08, 0.13, 0.12, 0.13, 0.24, 0.18, 0.08 },
    new double[] { 0.04, 0.06, 0.11, 0.10, 0.10, 0.21, 0.20, 0.12, 0.06 },
    new double[] { 0.03, 0.04, 0.08, 0.08, 0.08, 0.16, 0.15, 0.14, 0.13, 0.11 },
    new double[] { 0.02, 0.04, 0.06, 0.07, 0.06, 0.13, 0.13, 0.12, 0.11, 0.18, 0.08 },
    new double[] { 0.03, 0.04, 0.07, 0.07, 0.07, 0.12, 0.11, 0.10, 0.08, 0.15, 0.10, 0.06 },
    new double[] { 0.02, 0.04, 0.05, 0.06, 0.06, 0.11, 0.10, 0.09, 0.08, 0.14, 0.11, 0.09, 0.05 },
    new double[] { 0.02, 0.04, 0.05, 0.06, 0.04, 0.09, 0.09, 0.09, 0.08, 0.13, 0.11, 0.09, 0.06, 0.05 },
    new double[] { 0.01, 0.03, 0.05, 0.04, 0.05, 0.09, 0.09, 0.08, 0.07, 0.12, 0.10, 0.09, 0.08, 0.06, 0.04 }
  };

  public static final double[][] BALLISTIC_MET_MESSAGE_WEIGHTS_TEMPERATURE_TYPE2 = new double[][] {
    new double[] { 1.00 },
    new double[] { 0.63, 0.37 },
    new double[] { 0.37, 0.37, 0.26 },
    new double[] { 0.25, 0.30, 0.35, 0.10 },
    new double[] { 0.20, 0.24, 0.30, 0.18, 0.08 },
    new double[] { 0.13, 0.19, 0.24, 0.18, 0.14, 0.12 },
    new double[] { 0.10, 0.14, 0.20, 0.16, 0.14, 0.19, 0.07 },
    new double[] { 0.09, 0.10, 0.17, 0.15, 0.13, 0.20, 0.12, 0.04 },
    new double[] { 0.07, 0.09, 0.14, 0.13, 0.12, 0.19, 0.15, 0.08, 0.03 },
    new double[] { 0.05, 0.08, 0.12, 0.10, 0.10, 0.17, 0.14, 0.10, 0.08, 0.06 },
    new double[] { 0.05, 0.06, 0.10, 0.09, 0.08, 0.15, 0.13, 0.12, 0.10, 0.12, 0.00 },
    new double[] { 0.04, 0.06, 0.10, 0.08, 0.08, 0.14, 0.13, 0.11, 0.10, 0.16, 0.00, 0.00 },
    new double[] { 0.05, 0.06, 0.10, 0.09, 0.08, 0.16, 0.12, 0.13, 0.11, 0.10, 0.00, 0.00, 0.00 },
    new double[] { 0.05, 0.06, 0.10, 0.09, 0.08, 0.16, 0.12, 0.13, 0.11, 0.10, 0.00, 0.00, 0.00, 0.00},
    new double[] { 0.05, 0.06, 0.10, 0.09, 0.08, 0.16, 0.12, 0.13, 0.11, 0.10, 0.00, 0.00, 0.00, 0.00, 0.00 }
  };

  public static final double[][] BALLISTIC_MET_MESSAGE_WEIGHTS_DENSITY_TYPE2 = new double[][] {
    new double[] { 1.00 },
    new double[] { 0.63, 0.37 },
    new double[] { 0.37, 0.37, 0.26 },
    new double[] { 0.25, 0.30, 0.35, 0.10 },
    new double[] { 0.20, 0.24, 0.30, 0.18, 0.08 },
    new double[] { 0.13, 0.19, 0.24, 0.18, 0.14, 0.12 },
    new double[] { 0.10, 0.14, 0.20, 0.16, 0.14, 0.19, 0.07 },
    new double[] { 0.09, 0.10, 0.17, 0.15, 0.13, 0.20, 0.12, 0.04 },
    new double[] { 0.07, 0.09, 0.14, 0.13, 0.12, 0.19, 0.15, 0.08, 0.03 },
    new double[] { 0.05, 0.08, 0.12, 0.10, 0.10, 0.17, 0.14, 0.10, 0.08, 0.06 },
    new double[] { 0.04, 0.06, 0.10, 0.08, 0.08, 0.15, 0.13, 0.10, 0.10, 0.12, 0.04 },
    new double[] { 0.04, 0.06, 0.09, 0.08, 0.08, 0.13, 0.12, 0.10, 0.08, 0.13, 0.07, 0.02 },
    new double[] { 0.03, 0.05, 0.08, 0.08, 0.06, 0.12, 0.11, 0.10, 0.08, 0.13, 0.09, 0.05, 0.02 },
    new double[] { 0.03, 0.05, 0.06, 0.07, 0.07, 0.11, 0.10, 0.09, 0.08, 0.13, 0.10, 0.06, 0.04, 0.01 },
    new double[] { 0.02, 0.06, 0.06, 0.07, 0.05, 0.11, 0.10, 0.08, 0.08, 0.13, 0.10, 0.07, 0.05, 0.03, 0.00 },
  };


  public static final double[][] BALLISTIC_MET_MESSAGE_WEIGHTS_WIND_TYPE3 = new double[][] {
    new double[] { 1.00 },
    new double[] { 0.20, 0.80 },
    new double[] { 0.09, 0.19, 0.72 },
    new double[] { 0.06, 0.12, 0.26, 0.56 },
    new double[] { 0.04, 0.08, 0.15, 0.20, 0.53 },
    new double[] { 0.03, 0.05, 0.08, 0.09, 0.12, 0.63 },
    new double[] { 0.02, 0.03, 0.07, 0.07, 0.08, 0.20, 0.53 },
    new double[] { 0.02, 0.02, 0.06, 0.06, 0.06, 0.14, 0.19, 0.45 },
    new double[] { 0.02, 0.02, 0.05, 0.05, 0.05, 0.12, 0.13, 0.20, 0.36 },
    new double[] { 0.01, 0.02, 0.02, 0.04, 0.03, 0.07, 0.08, 0.09, 0.09, 0.55 },
    new double[] { 0.00, 0.00, 0.01, 0.04, 0.03, 0.08, 0.08, 0.09, 0.09, 0.20, 0.38 },
    new double[] { 0.00, 0.01, 0.01, 0.02, 0.04, 0.07, 0.07, 0.07, 0.08, 0.17, 0.18, 0.30 },
    new double[] { 0.00, 0.01, 0.01, 0.01, 0.03, 0.07, 0.07, 0.07, 0.07, 0.15, 0.14, 0.13, 0.24 },
    new double[] { 0.00, 0.01, 0.01, 0.01, 0.02, 0.07, 0.07, 0.07, 0.07, 0.13, 0.13, 0.13, 0.10, 0.18 },
    new double[] { 0.00, 0.01, 0.01, 0.01, 0.02, 0.07, 0.07, 0.07, 0.07, 0.12, 0.12, 0.11, 0.10, 0.08, 0.14 }
  };


  public static final double[][] BALLISTIC_MET_MESSAGE_WEIGHTS_TEMPERATURE_TYPE3 = new double[][] {
    new double[] { 1.00 },
    new double[] { 0.27, 0.73 },
    new double[] { 0.13, 0.20, 0.67 },
    new double[] { 0.08, 0.12, 0.25, 0.55 },
    new double[] { 0.05, 0.10, 0.20, 0.21, 0.44 },
    new double[] { 0.04, 0.04, 0.09, 0.11, 0.13, 0.59 },
    new double[] { 0.02, 0.04, 0.07, 0.09, 0.11, 0.26, 0.41 },
    new double[] { 0.01, 0.03, 0.05, 0.04, 0.10, 0.19, 0.23, 0.35 },
    new double[] { 0.01, 0.01, 0.02, 0.03, 0.03, 0.09, 0.13, 0.24, 0.44 },
    new double[] { 0.01, 0.01, 0.02, 0.03, 0.03, 0.09, 0.13, 0.24, 0.44, 0.00 },
    new double[] { 0.01, 0.01, 0.02, 0.03, 0.03, 0.09, 0.13, 0.24, 0.44, 0.00, 0.00 },
    new double[] { 0.01, 0.01, 0.02, 0.03, 0.03, 0.09, 0.13, 0.24, 0.44, 0.00, 0.00, 0.00 },
    new double[] { 0.01, 0.01, 0.02, 0.03, 0.03, 0.09, 0.13, 0.24, 0.44, 0.00, 0.00, 0.00, 0.00 },
    new double[] { 0.01, 0.01, 0.02, 0.03, 0.03, 0.09, 0.13, 0.24, 0.44, 0.00, 0.00, 0.00, 0.00, 0.00 },
    new double[] { 0.01, 0.01, 0.02, 0.03, 0.03, 0.09, 0.13, 0.24, 0.44, 0.00, 0.00, 0.00, 0.00, 0.00, 0.00 }
  };


  public static final double[][] BALLISTIC_MET_MESSAGE_WEIGHTS_DENSITY_TYPE3 = new double[][] {
    new double[] { 1.00 },
    new double[] { 0.43, 0.57 },
    new double[] { 0.22, 0.31, 0.47 },
    new double[] { 0.15, 0.21, 0.32, 0.32 },
    new double[] { 0.11, 0.17, 0.25, 0.22, 0.25 },
    new double[] { 0.08, 0.11, 0.17, 0.17, 0.15, 0.32 },
    new double[] { 0.06, 0.08, 0.14, 0.13, 0.12, 0.22, 0.25 },
    new double[] { 0.05, 0.06, 0.11, 0.11, 0.10, 0.19, 0.17, 0.21 },
    new double[] { 0.04, 0.06, 0.09, 0.09, 0.08, 0.17, 0.15, 0.14, 0.18 },
    new double[] { 0.03, 0.04, 0.07, 0.07, 0.07, 0.13, 0.12, 0.11, 0.11, 0.25 },
    new double[] { 0.01, 0.03, 0.05, 0.05, 0.06, 0.12, 0.11, 0.09, 0.09, 0.16, 0.23 },
    new double[] { 0.02, 0.03, 0.05, 0.05, 0.05, 0.11, 0.10, 0.09, 0.08, 0.14, 0.12, 0.16 },
    new double[] { 0.02, 0.02, 0.04, 0.05, 0.05, 0.11, 0.09, 0.09, 0.08, 0.14, 0.10, 0.09, 0.12 },
    new double[] { 0.02, 0.03, 0.05, 0.05, 0.05, 0.10, 0.09, 0.08, 0.07, 0.13, 0.11, 0.08, 0.06, 0.08 },
    new double[] { 0.02, 0.04, 0.05, 0.05, 0.05, 0.10, 0.09, 0.08, 0.07, 0.12, 0.09, 0.08, 0.05, 0.05, 0.06 }
  };


  /**
   * Get the ballistic met message type
   *
   * @return 2 is surface to air, 3 is air to surface
   */
  public abstract String getMessageType();


  /**
   * Get the wind weights for the correct message type
   *
   * @return the wind weights for the correct message type
   */
  public abstract double[][] getWindWeights();


  /**
   * Get the temperature weights for the correct message type
   *
   * @return the temperature weights for the correct message type
   */
  public abstract double[][] getTemperatureWeights();


  /**
   * Get the density weights for the correct message type
   *
   * @return the density weights for the correct message type
   */
  public abstract double[][] getDensityWeights();


  /**
   * Write a data set to an output file in the ballistic met message format
   *
   * @param fileName
   * @param ids
   * @return
   */
  public boolean writeFile( String fileName, IDataSet ids )
  {
    try
    {
      file = new File( fileName );

      writeBallisticMetMessage( fileName, ids );
    }
    catch( Throwable t )
    {
      Log.error( "Unable to write BallisticMetMessage", t );
      return false;
    }

    return true;
  }

  /**
   * Write the ballistic met message for the height that are adjusted to be AGL
   *
   * @param filename
   * @param dataSet
   * @return
   */
  public boolean writeBallisticMetMessageAGL( String filename, IDataSet dataSet ){
    int[]           hght                         = (int[]) ( (int[][]) dataSet.findVariable( IDBDataConst.DB_HGHT ).getData() )[0].clone();
    return writeBallisticMetMessage(filename, dataSet, hght);
  }

  /**
   * Write the ballistic met message for the height not adjusted to be AGL
   *
   * @param filename
   * @param dataSet
   * @return
   */
  public boolean writeBallisticMetMessage( String filename, IDataSet dataSet ){
    int[]           hght                         = (int[]) ( (int[][]) dataSet.findVariable( IDBDataConst.DB_HGHT ).getData() )[0].clone();
    int             elevation                    = ( (int[]) dataSet.findVariable( IDBDataConst.DB_ELEVATION ).getData() )[0];
    /* adjust the hght field to be AGL */
    for( int i = 0; i < hght.length; i++ )
    {
      hght[i] -= elevation;
    }

    return writeBallisticMetMessage(filename, dataSet, hght);


  }


  /**
   * Write the ballistic met message
   *
   * @param filename
   * @param dataSet
   * @return
   */
  private boolean writeBallisticMetMessage( String filename, IDataSet dataSet,int[] hght)
  {
    try
    {
      File            bmmFile                      = new File( filename );
      PrintStream     out                          = new PrintStream( new FileOutputStream( bmmFile.getAbsolutePath() ) );
      DecimalFormat   oneDigitFormat               = new DecimalFormat( "0" );
      DecimalFormat   twoDigitFormat               = new DecimalFormat( "00" );
      DecimalFormat   threeDigitFormat             = new DecimalFormat( "000" );
      DecimalFormat   fourDigitFormat              = new DecimalFormat( "0000" );
      StaticUnitConverter   degreesToMils                = StaticUnitConverter.makeConverter( StaticUnitConverter.DEGREES, StaticUnitConverter.MILS );
      StaticUnitConverter   msToKnots                    = StaticUnitConverter.makeConverter( StaticUnitConverter.METERS_PER_SECOND, StaticUnitConverter.KNOTS );
      StaticUnitConverter   cToK                         = StaticUnitConverter.makeConverter( StaticUnitConverter.CELSIUS, StaticUnitConverter.KELVIN );
      StaticUnitConverter   kToC                         = StaticUnitConverter.makeConverter( StaticUnitConverter.KELVIN, StaticUnitConverter.CELSIUS );
      Variable        v                            = dataSet.findVariable( IDBDataConst.DB_TIMESTAMP );
      CalendarWrapper dt                           = new CalendarWrapper( ( (long[]) dataSet.findVariable( IDataConst.VAR_TIMESTAMP ).getData() )[0] );
      double          latitude                     = ( (double[]) dataSet.findVariable( IDBDataConst.DB_LATITUDE ).getData() )[0];
      double          longitude                    = ( (double[]) dataSet.findVariable( IDBDataConst.DB_LONGITUDE ).getData() )[0];
      int             elevation                    = ( (int[]) dataSet.findVariable( IDBDataConst.DB_ELEVATION ).getData() )[0];
      double          baseTemperature              = 15.0; //15.0 - (0.0065 * elevation);
      double[]        pres                         = ( (double[][]) dataSet.findVariable( IDBDataConst.DB_PRES ).getData() )[0];
      double[]        tmpc                         = ( (double[][]) dataSet.findVariable( IDBDataConst.DB_TMPC ).getData() )[0];
      double[]        dwpc                         = ( (double[][]) dataSet.findVariable( IDBDataConst.DB_DWPC ).getData() )[0];
      double[]        tmpcVirtual                  = computeVirtualTemperature( tmpc, pres, dwpc );
      double[]        drct                         = ( (double[][]) dataSet.findVariable( IDBDataConst.DB_DRCT ).getData() )[0];
      double[]        sped                         = ( (double[][]) dataSet.findVariable( IDBDataConst.DB_SPED ).getData() )[0];
      double[]        temperature                  = null;
      double[]        virtualTemperature           = null;
      double[]        pressure                     = null;
      double[]        windSpeed                    = null;
      double[]        direction                    = null;
      double[]        dewPoint                     = null;
      double[]        layerDensity                 = null;
      double[]        layerStandardDensity         = null;
      double[]        layerStandardTemperature     = null;
      double[]        layerStandardPressure        = null;
      int             roundedLat                   = (int) ( (Math.abs(latitude) + 0.05) * 10 );
      int             roundedLon                   = (int) ( (Math.abs(longitude) + 0.05) * 10 ) % 1000;
      int             roundedElev                  = (int) ( (elevation + 5) / 10 );
      int             globeOctant                  = 9;
      double          standardPressure             = 1013.25; // (CHANGED BY ~HAHND) SCOTT H CHANGE 2002-Jul-17 * Math.pow( 1 - ( ( 0.0065 * elevation ) / 288 ), ( 9.8 / ( 287 * 0.0065 ) ) );
      double          standardTemperature          = cToK.convert( elevation * 0.0065 );
      double          density                      = pres[0] * 100.0 / ( 287.0 * cToK.convert( tmpc[0] ) );
      double          standardDensity              = standardPressure * 100.0 / ( 287.0 * standardTemperature );
      double[]        percentOfStandardTemperature = null;
      double[]        percentOfStandardDensity     = null;
      double[]        percentOfStandardPressure    = null;
      double[]        ballisticWindSpeedSum        = null;
      double[]        ballisticTemperatureSum      = null;
      double[]        ballisticDensitySum          = null;
      double[]        ballisticLayerHeights        = new double[] { 0, 100, 350, 750, 1250, 1750, 2500, 3500, 4500, 5500, 7000, 9000, 11000, 13000, 15000, 17000 };
      double[]        layerHeights = new double[] {     0,   100,   350,   750,  1250,
                                                     1750,  2250,  2750,  3250,  3750,
                                                     4250,  4750,  5500,  6500,  7500,
                                                     8500,  9500, 10500, 11500, 12500,
                                                    13500, 14500, 15500, 16500, 17500,
                                                    18500, 19500, 20500, 21500, 22500,
                                                    23500, 24500, 25500, 26500, 27500,
                                                    28500, 29500, 30500 };


      /* calculate the coded values */
      temperature              = calculateLayerTemperature( hght, tmpc, ballisticLayerHeights );
      dewPoint                 = calculateLayerTemperature( hght, dwpc, ballisticLayerHeights );
      pressure                 = calculateLayerPressure( hght, pres, ballisticLayerHeights );
      virtualTemperature       = computeVirtualTemperature( temperature, pressure, dewPoint );
      layerDensity             = calculateLayerDensity( hght, tmpcVirtual, pres, ballisticLayerHeights );
      windSpeed                = calculateLayerWindSpeed( hght, sped, ballisticLayerHeights );
      direction                = calculateLayerWindDirection( hght, drct, ballisticLayerHeights );
//      temperature              = calculateLayerTemperature( hght, tmpc, layerHeights );
//      dewPoint                 = calculateLayerTemperature( hght, dwpc, layerHeights );
//      pressure                 = calculateLayerPressure( hght, pres, layerHeights );
//      virtualTemperature       = computeVirtualTemperature( temperature, pressure, dewPoint );
//      layerDensity             = calculateLayerDensity( hght, tmpcVirtual, pres, layerHeights );
//      windSpeed                = calculateLayerWindSpeed( hght, sped, layerHeights );
//      direction                = calculateLayerWindDirection( hght, drct, layerHeights );
      layerStandardTemperature = calculateLayerStandardTemperature( ballisticLayerHeights, baseTemperature, elevation );
      layerStandardDensity     = calculateLayerStandardDensity( standardPressure, layerStandardTemperature, ballisticLayerHeights, elevation );
      layerStandardPressure    = calculateLayerStandardPressure( standardPressure, layerStandardTemperature, ballisticLayerHeights, elevation );

      /* average the computer met message levels */
//      temperature  = computerToBallisticTemperature( temperature );
//      dewPoint     = computerToBallisticTemperature( dewPoint );
//      pressure     = computerToBallisticPressure( pressure );
//      layerDensity = computerToBallisticDensity( layerDensity );
//      windSpeed    = computerToBallisticWindSpeed( windSpeed );
//      direction    = computerToBallisticDirection( direction );

      /* calculate the percent of standard ... */
      percentOfStandardTemperature = calculatePercentOfStandard( virtualTemperature, layerStandardTemperature, cToK );
      percentOfStandardDensity     = calculatePercentOfStandard( layerDensity, layerStandardDensity );
      percentOfStandardPressure    = calculatePercentOfStandard( pressure, layerStandardPressure );

      /* load the correct weight coefficients through reflection */
      double[][] windWeights        = getWindWeights();
      double[][] temperatureWeights = getTemperatureWeights();
      double[][] densityWeights     = getDensityWeights();

      /* calculate the weighted sums ... */
      ballisticWindSpeedSum   = calculateBallisticWeightedSums( windWeights, windSpeed );
      ballisticTemperatureSum = calculateBallisticWeightedSums( temperatureWeights, percentOfStandardTemperature );
      ballisticDensitySum     = calculateBallisticWeightedSums( densityWeights, percentOfStandardDensity );

      /* calculate the globe octant */
      if( latitude >= 0 )                                                       // NORTH
      {
        if( longitude <= 0 && longitude >= -90 ) globeOctant = 0;                 // 0-90   WEST
        if( longitude <= -90 && longitude >= -180 ) globeOctant = 1;              // 90-180 WEST
        if( longitude <= 180 && longitude >= 90 ) globeOctant = 2;                // 180-90 EAST
        if( longitude <= 90 && longitude >= 0 ) globeOctant = 3;                  // 90-0   EAST
      }
      else if( latitude < 0 )                                                   // SOUTH
      {
        if( longitude <= 0 && longitude >= -90 ) globeOctant = 5;                 // 0-90   WEST
        if( longitude <= -90 && longitude >= -180 ) globeOctant = 6;              // 90-180 WEST
        if( longitude <= 180 && longitude >= 90 ) globeOctant = 7;                // 180-90 EAST
        if( longitude <= 90 && longitude >= 0 ) globeOctant = 8;                  // 90-0   EAST
      }
      else
      {
        globeOctant = 9;
      }

      int lineNumber = ( msToKnots.convert( sped[0] ) >= 100 ) ? 80 : 0;
      /* GROUP 1 */   out.print( "METB" + getMessageType() + "" + globeOctant );
      /* GROUP 2 */   out.println( threeDigitFormat.format( roundedLat ) + threeDigitFormat.format( roundedLon ) );
      /* GROUP 3 */   out.print( twoDigitFormat.format( dt.getDay() ) + twoDigitFormat.format( dt.getHour() ) + oneDigitFormat.format( dt.getMinute() / 6 ) + "0" );
      /* GROUP 4 */   out.println( threeDigitFormat.format( roundedElev ) + (pres[0] != MISSING_VALUE ? threeDigitFormat.format( ((int) percentOfStandardPressure[0] * 10) % 1000 ) : "///") );
//      /* GROUP 5 */   out.print( twoDigitFormat.format( lineNumber ) + (drct[0] != MISSING_VALUE ? twoDigitFormat.format( ( degreesToMils.convert( drct[0] ) / 100.0 ) ) : "//" ) + (sped[0] != MISSING_VALUE ? twoDigitFormat.format( msToKnots.convert( ((int) sped[0]) % 100 ) ) : "//" ) );
//      /* GROUP 6 */   out.println( ( tmpc[0] != MISSING_VALUE ? threeDigitFormat.format( ( (int) percentOfStandardTemperature[0] * 10) % 1000 ) : "///" )  + ( tmpc[0] != MISSING_VALUE && pres[0] != MISSING_VALUE ? threeDigitFormat.format( ( (int) percentOfStandardDensity[0] * 10) % 1000 ) : "///" ) );

      /* Loop for groups 7 & 8 */
      for( int i = 0; i < temperature.length; i++ )
      {
        /* print the line number */
        lineNumber = ( msToKnots.convert( windSpeed[i] ) >= 100) ? (i + 80) : (i + 0);
        out.print( twoDigitFormat.format( lineNumber ) );

        /* print the direction */
        if( Double.isNaN( direction[i] ) || direction[i] == MISSING_VALUE )
        {
          out.print( "//" );
        }
        else
        {
          out.print( twoDigitFormat.format( degreesToMils.convert( direction[i] ) / 100 ) );
        }

        /* print the wind speed */
        if( Double.isNaN( ballisticWindSpeedSum[i] ) || ballisticWindSpeedSum[i] == MISSING_VALUE )
        {
          out.print( "//" );
        }
        else
        {
          out.print( twoDigitFormat.format( ( (int) msToKnots.convert( ballisticWindSpeedSum[i] ) ) % 100 ) );
        }

        /* print the temperature */
        if( Double.isNaN( ballisticTemperatureSum[i] ) || ballisticTemperatureSum[i] == MISSING_VALUE )
        {
          out.print( "///" );
        }
        else
        {
          out.print( threeDigitFormat.format( ((int) (ballisticTemperatureSum[i] * 10) % 1000) ) );
        }

        /* print the density */
        if( Double.isNaN( ballisticDensitySum[i] ) || ballisticDensitySum[i] == MISSING_VALUE )
        {
          out.print( "///" );
        }
        else
        {
          out.print( threeDigitFormat.format( ((int) (ballisticDensitySum[i] * 10) % 1000 ) ) );
        }

        out.println();
      }
    }
    catch( Throwable t )
    {
      Log.warning( "Could not write ballistic met message.", t );
      return false;
    }
    return true;
  }
}


