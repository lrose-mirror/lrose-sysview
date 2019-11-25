// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:44:5 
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
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.text.DecimalFormat;

/**
 * <p>Title: </p>
 * <p>Description: </p>
 * <p>Company: NCAR/RAP</p>
 * @author David Hahn
 * @version $Id: ComputerMetMessageWriter.java,v 1.13 2012/09/05 22:56:12 gaydos Exp $
 */

public class ComputerMetMessageWriter extends MetMessageWriter
{
  /**
   * Write a data set to an output file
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

      writeComputerMetMessage( fileName, ids );
    }
    catch( Throwable t )
    {
      Log.error( "Unable to write ComputerMetMessage", t );
      return false;
    }

    return true;
  }


  /**
   *
   * @param filename
   * @param dataSet
   */
  public void writeRawData( String filename, IDataSet dataSet )
  {
    Variable   hghtVar  = dataSet.findVariable( "hght" );
    Variable   tmpcVar  = dataSet.findVariable( "tmpc" );
    Variable   spedVar  = dataSet.findVariable( "sped" );
    Variable   drctVar  = dataSet.findVariable( "drct" );
    Variable   presVar  = dataSet.findVariable( "pres" );
    int[][]    hghtData = (int[][]) hghtVar.getData();
    double[][] tmpcData = (double[][]) tmpcVar.getData();
    double[][] spedData = (double[][]) spedVar.getData();
    double[][] drctData = (double[][]) drctVar.getData();
    double[][] presData = (double[][]) presVar.getData();

    try
    {
      DecimalFormat format = new DecimalFormat( "0000.00" );
      PrintStream   out    = new PrintStream( new FileOutputStream( filename + "_raw_data.txt" ) );

      for( int i = 0; i < hghtData[0].length; i++ )
      {
        out.print( format.format( hghtData[0][i] ) + "     " );
        out.print( format.format( tmpcData[0][i] ) + "     " );
        out.print( format.format( spedData[0][i] ) + "     " );
        out.print( format.format( presData[0][i] ) + "     " );
        out.println( format.format( drctData[0][i] ) );
      }
    }
    catch (FileNotFoundException ex)
    {
      ex.printStackTrace();
    }
  }

  /**
   * Write the computer met message for the height that are adjusted to be AGL
   *
   * @param filename
   * @param dataSet
   * @return
   */
  public boolean writeComputerMetMessageAGL(String filename, IDataSet dataSet) {
    int[] hght = (int[]) ((int[][]) dataSet.findVariable(IDBDataConst.DB_HGHT).getData())[0].clone();
    return writeComputerMetMessage(filename, dataSet, hght);
  }

  /**
   * Write the computer met message for the height not adjusted to be AGL
   *
   * @param filename
   * @param dataSet
   * @return
   */
  public boolean writeComputerMetMessage(String filename, IDataSet dataSet) {
    int[] hght = (int[]) ((int[][]) dataSet.findVariable(IDBDataConst.DB_HGHT).getData())[0].clone();
    int elevation = ((int[]) dataSet.findVariable(IDBDataConst.DB_ELEVATION).getData())[0];
    /* adjust the hght field to be AGL */
    for (int i = 0; i < hght.length; i++) {
      hght[i] -= elevation;
    }
    return writeComputerMetMessage(filename, dataSet, hght);
  }


  /**
   * Write a computer met message
   *
   * A computer met message is an ASCII file that has 8 groups defined below:
   *
   * Group 1:
   * Example: METCM1
   * METCM0 - North Latitude, 0-90 West Longitude
   * METCM1 - North Latitude, 90-180 West Longitude
   * METCM2 - North Latitude, 180-90 East Longitude
   * METCM3 - North Latitude, 90-0 East Longitude
   * METCM4 - Not used
   * METCM5 - South Latitude, 0-90 West Longitude
   * METCM6 - South Latitude, 90-180 West Longitude
   * METCM7 - South Latitude, 180-90 East Longitude
   * METCM8 - South Latitude, 90-0 East Longitude
   * METCM9 - Used when the location of the meteorological station is not
   *          indicated by latitude and longitude
   *
   * Group 2:
   * Example: 347983
   * Center of the area of interest of the message (station location).  For the
   * example the location is 34 deg 42 minutes NORTH and 98 deg 18 minutes WEST.
   * Convert to decimal and include 0.1 degree accuracy.
   *
   * Group 3:
   * Example: 081450
   * 8th day of the month.  Valid time commences at 1430 hours GMT.  Period of
   * validity is not predicted by US units.
   *
   * Group 4:
   * Example: 123903
   * Met station is 1230 meters above MSL.  The MDP pressure is 903 millibars.
   * If pressure is over 1000 mb drop the first digit.
   *
   * Group 5 & 6:
   * Example: 00451025 29310903
   * At the surface (line 00), the wind direction is 4510 mils and the wind
   * speed is 25 knots.  The surface temperature is 293.1 Kelvin, and the
   * surface pressure is 903 millibars.
   *
   * Group 7 & 8:
   * Example: 01454027 29200892
   * For line 01 (0-200 meters), the zone wind direction is 4540 mils and wind
   * speed is 27 knots.  Zone temperature is 292.0 Kelvin and zone pressure is
   * 892 millibars.
   *
   */
  public boolean writeComputerMetMessage( String filename, IDataSet dataSet, int[] hght )
  {
    try
    {
      File cmmFile = new File( filename );
      PrintStream out = new PrintStream( new FileOutputStream( cmmFile.getAbsolutePath() ) );
      DecimalFormat oneDigitFormat = new DecimalFormat( "0" );
      DecimalFormat twoDigitFormat = new DecimalFormat( "00" );
      DecimalFormat threeDigitFormat = new DecimalFormat( "000" );
      DecimalFormat fourDigitFormat  = new DecimalFormat( "0000" );
      StaticUnitConverter degreesToMils = StaticUnitConverter.makeConverter( StaticUnitConverter.DEGREES, StaticUnitConverter.MILS );
      StaticUnitConverter msToKnots = StaticUnitConverter.makeConverter( StaticUnitConverter.METERS_PER_SECOND, StaticUnitConverter.KNOTS );
      StaticUnitConverter cToK = StaticUnitConverter.makeConverter( StaticUnitConverter.CELSIUS, StaticUnitConverter.KELVIN );
      StaticUnitConverter kToC = StaticUnitConverter.makeConverter( StaticUnitConverter.KELVIN, StaticUnitConverter.CELSIUS );

      Variable v = dataSet.findVariable( IDBDataConst.DB_TIMESTAMP );
      CalendarWrapper dt = new CalendarWrapper( ( (long[]) dataSet.findVariable( IDataConst.VAR_TIMESTAMP ).getData() )[0] );
      double   latitude  = ( (double[]) dataSet.findVariable( IDBDataConst.DB_LATITUDE ).getData() )[0];
      double   longitude = ( (double[]) dataSet.findVariable( IDBDataConst.DB_LONGITUDE ).getData() )[0];
      int      elevation = ( (int[]) dataSet.findVariable( IDBDataConst.DB_ELEVATION ).getData() )[0];
      double[] pres      = ( (double[][]) dataSet.findVariable( IDBDataConst.DB_PRES ).getData() )[0];
      double[] tmpc      = ( (double[][]) dataSet.findVariable( IDBDataConst.DB_TMPC ).getData() )[0];
      double[] dwpc      = ( (double[][]) dataSet.findVariable( IDBDataConst.DB_DWPC ).getData() )[0];
      double[] drct      = ( (double[][]) dataSet.findVariable( IDBDataConst.DB_DRCT ).getData() )[0];
      double[] sped      = ( (double[][]) dataSet.findVariable( IDBDataConst.DB_SPED ).getData() )[0];
      double[] temperature  = null;
      double[] pressure     = null;
      double[] windSpeed    = null;
      double[] direction    = null;
      double[] dewPoint     = null;
      double[] layerHeights = new double[] {     0,   100,   350,   750,  1250,
                                              1750,  2250,  2750,  3250,  3750,
                                              4250,  4750,  5500,  6500,  7500,
                                              8500,  9500, 10500, 11500, 12500,
                                             13500, 14500, 15500, 16500, 17500,
                                             18500, 19500, 20500, 21500, 22500,
                                             23500, 24500, 25500, 26500, 27500,
                                             28500, 29500, 30500 };



      /* calculate the coded values */
      int    roundedLat  = (int) ( (Math.abs(latitude) + 0.05) * 10 );
      int    roundedLon  = (int) ( (Math.abs(longitude) + 0.05) * 10 ) % 1000;
      int    roundedElev = (int) ( (elevation + 5) / 10 );
      int    globeOctant = 9;
      double standardPressure = 1013.25 * Math.pow( 1 - ( ( 0.0065 * elevation ) / 288 ), ( 9.8 / ( 287 * 0.0065 ) ) );

      temperature = calculateLayerTemperature( hght, tmpc, layerHeights );
      pressure    = calculateLayerPressure( hght, pres, layerHeights );
      windSpeed   = calculateLayerWindSpeed( hght, sped, layerHeights );
      direction   = calculateLayerWindDirection( hght, drct, layerHeights );
      dewPoint    = calculateLayerTemperature( hght, dwpc, layerHeights );




/****************/
//// Calculate the virtual temperature
/****************/

      double[] virtualTemperature = new double[ dewPoint.length ];

      for( int i = 0; i < dewPoint.length; i++ )
      {
        if( temperature[i] == MISSING_VALUE )
        {
          virtualTemperature[i] = MISSING_VALUE;
        }
        else if( dewPoint[i] == MISSING_VALUE || pressure[i] == MISSING_VALUE )
        {
          virtualTemperature[i] = temperature[i];
        }
        else
        {
          double vaporPressure    = 6.1121 * Math.exp ( ( 17.502 * dewPoint[i] / ( 240.97 + dewPoint[i] ) ) );
          double specificHumidity = (0.622 * vaporPressure ) / ( pressure[i] - ( 0.378 * vaporPressure ) );
          //virtualTemperature[i]   = (1 + 0.61 * specificHumidity) * temperature[i];
          virtualTemperature[i]   = cToK.convert( temperature[i] ) / (1.0 - 0.379 * ( vaporPressure / pressure[i] ) );
          virtualTemperature[i]   = kToC.convert( virtualTemperature[i] );
        }
      }

/****************/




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

      /* GROUP 1 */   out.print( "METCM" + globeOctant );
      /* GROUP 2 */   out.println( threeDigitFormat.format( roundedLat ) + threeDigitFormat.format( roundedLon ) );
      /* GROUP 3 */   out.print( twoDigitFormat.format( dt.getDay() ) + twoDigitFormat.format( dt.getHour() ) + oneDigitFormat.format( dt.getMinute() / 6 ) + "0" );
      /* GROUP 4 */   out.println( threeDigitFormat.format( roundedElev ) + (pres[0] != MISSING_VALUE ? threeDigitFormat.format( ((int) pres[0]) % 1000 ) : "///") );
      /* GROUP 5 */   out.print( "00" + (drct[0] != MISSING_VALUE ? threeDigitFormat.format( ( degreesToMils.convert( drct[0] ) / 10.0 ) ) : "///") + (sped[0] != MISSING_VALUE ? threeDigitFormat.format( msToKnots.convert( sped[0] ) ) : "///") );
      /* GROUP 6 */   out.println( (virtualTemperature[0] != MISSING_VALUE ? fourDigitFormat.format( cToK.convert( virtualTemperature[0] ) * 10 ) : "////") + (pres[0] != MISSING_VALUE ? fourDigitFormat.format( pres[0] ) : "////") );

      /* Loop for groups 7 & 8 */
      for( int i = 1; i < virtualTemperature.length; i++ )
      {
        /* print the line number */
        out.print( twoDigitFormat.format( i ) );

        /* print the direction */
        if( Double.isNaN( direction[i] ) || direction[i] == MISSING_VALUE )
        {
          out.print( "///" );
        }
        else
        {
          out.print( threeDigitFormat.format( degreesToMils.convert( direction[i] ) / 10 ) );
        }

        /* print the wind speed */
        if( Double.isNaN( windSpeed[i] ) || windSpeed[i] == MISSING_VALUE )
        {
          out.print( "///" );
        }
        else
        {
          out.print( threeDigitFormat.format( msToKnots.convert( windSpeed[i] ) ));
        }

        /* print the temperature */
        if( Double.isNaN( virtualTemperature[i] ) || virtualTemperature[i] == MISSING_VALUE )
        {
          out.print( "////" );
        }
        else
        {
          out.print( fourDigitFormat.format( cToK.convert( virtualTemperature[i] ) * 10 ) );
        }

        /* print the pressure */
        if( Double.isNaN( pressure[i] ) || pressure[i] == MISSING_VALUE )
        {
          out.print( "////" );
        }
        else
        {
          out.print( fourDigitFormat.format( pressure[i] ) );
        }

        out.println();
      }
    }
    catch( Throwable t )
    {
      Log.warning( "Could not write computer met message.", t );
      return false;
    }
    return true;
  }
}


