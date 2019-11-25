// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:52:44 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.decorator;

import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.db.*;
import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.util.unit.StaticUnitConverter;
import edu.ucar.rap.util.unit.DerivedFields;
import edu.ucar.rap.msg.*;
import java.util.*;

/**
 * Title: PseudoSoundingDecorator
 * Description:  This file decorates a RongRetriever data set and
 * creates pseudo soundings from that data.
 * Company:
 * @author  David Hahn + Hank Fisher
 * @version 1.0
 */
public class PseudoSoundingDecorator extends DataSetDecorator implements IDataConst
{
  private static final int SITE_DATA_TYPE = 716;
  private double latitude;
  private double longitude;

  /**
   * Constructor
   */
  public PseudoSoundingDecorator( IDataSet ids, HashMap params )
  {
    super(ids, params);

    Double dlat = (Double)params.get( PARAM_LATITUDE );
    if( dlat != null )
    {
      latitude = dlat.doubleValue();
    }
    Double dlon = (Double)params.get( PARAM_LONGITUDE );
    if( dlon != null )
    {
      longitude = dlon.doubleValue();
    }
  }


  /**
   * Decorate method
   */
  public void decorate( Msg response )
  {
    try
    {
      if( params.size() > 0 )
        doPseudoSoundingCreate( response );
    }
    catch( Throwable t)
    {
      response.error( "PseudoSoundingDecorator ", t );
    }
  }


  /**
   * Create a pseudo sounding
   */
  public void doPseudoSoundingCreate( Msg response )
  {
    try
    {
      DataSet        ds                  = getDataSet();
      DataSet        soundingDataSet     = new DataSet();
      StaticUnitConverter  pascalsToMillibars  = StaticUnitConverter.makeConverter( StaticUnitConverter.PASCALS, StaticUnitConverter.MILLIBARS );
      StaticUnitConverter  kelvinToCelsius     = StaticUnitConverter.makeConverter( StaticUnitConverter.KELVIN, StaticUnitConverter.CELSIUS );
      boolean        temperatureIsKelvin = true;
      int            timeSteps           = ds.findDimension( VAR_TIME ).getLength();
      int            numberOfHeights     = ds.findDimension( VAR_HALFLEVEL ).getLength();
      int            iDim                = ds.findDimension( VAR_LAT ).getLength();
      int            jDim                = ds.findDimension( VAR_LON ).getLength();
      double[]       latitude            = new double[timeSteps];
      double[]       longitude           = new double[timeSteps];
      int[]          elev                = new int[timeSteps];
      String[]       siteCode            = new String[timeSteps];
      int[]          siteDataTypeId      = new int[timeSteps];
      double[][]     pres                = new double[timeSteps][numberOfHeights];
      double[][]     tmpc                = new double[timeSteps][numberOfHeights];
      double[][]     dwpc                = new double[timeSteps][numberOfHeights];
      double[][]     drct                = new double[timeSteps][];
      double[][]     sped                = new double[timeSteps][];
      double[][]     uwnd                = new double[timeSteps][numberOfHeights];
      double[][]     vwnd                = new double[timeSteps][numberOfHeights];
      int[][]        hght                = new int[timeSteps][numberOfHeights];
      double[]       sigma               = (double[]) ds.findVariable( VAR_LEVEL_SIGMA ).getData();
      double[][]     pstar               = (double[][]) ds.findVariable( VAR_PSTAR ).getData();
      double[][]     elevation           = (double[][]) ds.findVariable( VAR_ELEVATION ).getData();
      double[][]     LATITCRS            = (double[][]) ds.findVariable( VAR_LATITUDE ).getData();
      double[][]     LONGICRS            = (double[][]) ds.findVariable( VAR_LONGITUDE ).getData();
      double[][][][] Q                   = (double[][][][]) ds.findVariable( VAR_Q ).getData();
      double[][][][] P                   = pascalsToMillibars.convert( (double[][][][]) ds.findVariable( "P" ).getData() );
      double[][][][] TK                  = (double[][][][]) ds.findVariable( "T" ).getData();
      double[][][][] TC                  = kelvinToCelsius.convert( TK );
      double[][][][] U                   = (double[][][][]) ds.findVariable( VAR_UWIND ).getData();
      double[][][][] V                   = (double[][][][]) ds.findVariable( VAR_VWIND ).getData();
      double[][][][] RH                  = (double[][][][]) ds.findVariable( VAR_RH ).getData();
      double[][][]   H                   = DerivedFields.calcHeight( elevation, sigma, pstar );
      double[][][][] DK                  = DerivedFields.calcDewPoint( TK, RH );
      double[][][][] DC                  = kelvinToCelsius.convert( DK );
      double         coneFactor          = ( (double[]) ( ds.findVariable( IDataConst.VAR_CONE_FACTOR ).getData() ) )[0];
      double         centerLongitude     = ( (double[]) ( ds.findVariable( IDataConst.VAR_CENTER_LON ).getData() ) )[0];

      for( int t = 0; t < timeSteps; t++ )
      {
        latitude[t]  = this.latitude;
        longitude[t] = this.longitude;
        elev[t]      = (int) interpolate( latitude[t], longitude[t], elevation, LATITCRS, LONGICRS, response );
        siteCode[t]  = "Virtual Sounding (" + latitude[0] + ", " + longitude[0] + ") " + elev[0] + " meters";
        siteDataTypeId[t] = SITE_DATA_TYPE;

        //Loop through the data for each sigma level (numberOfHeights)
        for( int h = 0; h < numberOfHeights; h++ )
        {
          pres[t][h] = interpolate( latitude[t], longitude[t], P[t][h], LATITCRS, LONGICRS, response );
          tmpc[t][h] = interpolate( latitude[t], longitude[t], TC[t][h], LATITCRS, LONGICRS, response );
          dwpc[t][h] = interpolate( latitude[t], longitude[t], DC[t][h], LATITCRS, LONGICRS, response );
          uwnd[t][h] = interpolate( latitude[t], longitude[t], U[t][h], LATITCRS, LONGICRS, response );
          vwnd[t][h] = interpolate( latitude[t], longitude[t], V[t][h], LATITCRS, LONGICRS, response );
          hght[t][h] = (int) interpolate( latitude[t], longitude[t], H[h], LATITCRS, LONGICRS, response );
        }

        double[] uRotated = DerivedFields.rotateUWind( uwnd[t], vwnd[t], longitude[t], centerLongitude, coneFactor );
        double[] vRotated = DerivedFields.rotateVWind( uwnd[t], vwnd[t], longitude[t], centerLongitude, coneFactor );
        drct[t] = DerivedFields.calcWindDirection( uRotated, vRotated );
        sped[t] = DerivedFields.calcWindSpeed( uRotated, vRotated );

        pres[t] = reverseArray( pres[t] );
        tmpc[t] = reverseArray( tmpc[t] );
        dwpc[t] = reverseArray( dwpc[t] );
        drct[t] = reverseArray( drct[t] );
        sped[t] = reverseArray( sped[t] );
        hght[t] = reverseArray( hght[t] );
      }

      /* create the new variables for the data set */
      Dimension timeDim           = new Dimension( DIM_TIME, timeSteps );
      Dimension hghtDim           = new Dimension( DIM_HGHT );
      Variable  dtVar             = ds.findVariable( IDataConst.VAR_TIME );
      Variable  pseudoDtVar       = new Variable( IDBDataConst.DB_TIMESTAMP, timeDim, (java.io.Serializable) dtVar.getData() );
      Variable  siteCodeVar       = new Variable( IDBDataConst.DB_SITE_CODE, timeDim, siteCode );
      Variable  latitudeVar       = new Variable( IDBDataConst.DB_LATITUDE, timeDim, latitude );
      Variable  longitudeVar      = new Variable( IDBDataConst.DB_LONGITUDE, timeDim, longitude );
      Variable  elevationVar      = new Variable( IDBDataConst.DB_ELEVATION, timeDim, elev );
      Variable  siteDataTypeIdVar = new Variable( IDBDataConst.DB_SITE_DATATYPE_ID, timeDim, siteDataTypeId );
      Variable  presVar           = new Variable( IDBDataConst.DB_PRES, new Dimension[] { timeDim, hghtDim }, pres );
      Variable  tmpcVar           = new Variable( IDBDataConst.DB_TMPC, new Dimension[] { timeDim, hghtDim }, tmpc );
      Variable  dwpcVar           = new Variable( IDBDataConst.DB_DWPC, new Dimension[] { timeDim, hghtDim }, dwpc );
      Variable  drctVar           = new Variable( IDBDataConst.DB_DRCT, new Dimension[] { timeDim, hghtDim }, drct );
      Variable  spedVar           = new Variable( IDBDataConst.DB_SPED, new Dimension[] { timeDim, hghtDim }, sped );
      Variable  hghtVar           = new Variable( IDBDataConst.DB_HGHT, new Dimension[] { timeDim, hghtDim }, hght );

      /* delete all the dimensions and variables in the data set */
      int dimensionCount = ds.getNumDimensions();
      for( int i = 0; i < dimensionCount; i++ )
      {
        ds.deleteDimension( ds.getDimension(0).getName() );
      }
      int variableCount = ds.getNumVariables();
      for( int i = 0; i < variableCount; i++ )
      {
        ds.deleteVariable( ds.getVariable(0).getName() );
      }

      /* add the new dimensions and variables */
      ds.setDataType( FIDOMsgConst.VALUE_DATA_TYPE_SOUNDING );
      ds.addDimension( timeDim );
      ds.addDimension( hghtDim );
      ds.addVariable( pseudoDtVar );
      ds.addVariable( siteCodeVar );
      ds.addVariable( latitudeVar );
      ds.addVariable( longitudeVar );
      ds.addVariable( elevationVar );
      ds.addVariable( siteDataTypeIdVar );
      ds.addVariable( presVar );
      ds.addVariable( tmpcVar );
      ds.addVariable( dwpcVar );
      ds.addVariable( drctVar );
      ds.addVariable( spedVar );
      ds.addVariable( hghtVar );
    }
    catch( Throwable t )
    {
      DataSet ds = getDataSet();
      response.error("PseudoSounding creation failed ", t );
      //Null out ds because of errors
      ds = null;
    }
  }


  private static double interpolate( double lat, double lon, double[][] data,
                                    double[][] latData, double[][] lonData, Msg response )
  {
    int latIndex = -9999;
    int lonIndex = -9999;

    for( int i = 0; i < latData.length - 2; i++ )
    {
      for( int j = 0; j < latData[ i ].length - 2; j++ )
      {
        boolean latitudeOK  = false;
        boolean longitudeOK = false;

        if( latData[ i ][ j ] <= lat && latData[ i + 1 ][ j ] >= lat )
        {
          latitudeOK = true;
        }

        if( lonData[ i ][ j ] <= lon && lonData[ i ][ j + 1 ] >= lon )
        {
          longitudeOK = true;
        }

        if( latitudeOK && longitudeOK )
        {
          latIndex = i;
          lonIndex = j;
          break;
        }
      }
    }

    if( latIndex < 0 )
    {
      response.error( "Requested Latitude/Longitude is outside of the domain: (" + lat + ", " + lon + ")", null );
      return Double.NaN;
    }

    double latN  = latData[ latIndex + 1 ][ lonIndex ];
    double latS  = latData[ latIndex ][ lonIndex ];
    double dataN = data[ latIndex + 1 ][ lonIndex ];
    double dataS = data[ latIndex ][ lonIndex ];
    double midWest = ( ( lat - latS ) / ( latN - latS ) ) * ( dataN - dataS ) + dataS;

    latN  = latData[ latIndex + 1 ][ lonIndex + 1 ];
    latS  = latData[ latIndex ][ lonIndex + 1 ];
    dataN = data[ latIndex + 1 ][ lonIndex + 1 ];
    dataS = data[ latIndex ][ lonIndex + 1 ];
    double midEast = ( ( lat - latS ) / ( latN - latS ) ) * ( dataN - dataS ) + dataS;

    double lonE = lonData[ latIndex ][ lonIndex + 1 ];
    double lonW = lonData[ latIndex ][ lonIndex ];
    double midMid = ( ( lon - lonW ) / ( lonE - lonW ) ) * ( midEast - midWest ) + midWest;

    return midMid;
  }


  /**
   * Read a MM5 File and do interpolations to given lat/lon coordinates on
   * 2-m Temperature (T2) field.
   */
  public static void main( String[] args ) throws Throwable
  {
//    if( args.length != 4 )
//    {
//      System.out.println( "Usage:\n  java edu.ucar.rap.fido.decorator.PseudoSoundingDecorator [MM5_File] [hour] [latitude] [longitude]" );
//      System.exit(0);
//    }
//
//    java.io.File latDataFile = new java.io.File( "/misc/raid/climo/config/LATCRS" );
//    java.io.File lonDataFile = new java.io.File( "/misc/raid/climo/config/LONCRS" );
//    java.io.File uDataFile   = new java.io.File( "/misc/raid/climo/mm5_raw/2003/1105/U" );
//    java.io.File vDataFile   = new java.io.File( "/misc/raid/climo/mm5_raw/2003/1105/V" );
//    java.io.File pDataFile   = new java.io.File( "/misc/raid/climo/mm5_raw/2003/1105/P" );
//    int          hour        = 12; //Integer.parseInt( args[1] );
//    double       latitude    = 40.7781; //Double.parseDouble( args[2] );
//    double       longitude   = -111.969; //Double.parseDouble( args[3] );
//
//    double[][]   latData = ReadRongFile.readConfig( latDataFile );
//    double[][]   lonData = ReadRongFile.readConfig( lonDataFile );
//    double[][][] uData   = ReadRongFile.readTime( uDataFile, hour );
//    double[][][] vData   = ReadRongFile.readTime( vDataFile, hour );
//    double[][][] pData   = ReadRongFile.readTime( pDataFile, hour );
//    double[][][] sData   = DerivedFields.calcWindSpeed( uData, vData );
//    double[][][] dData   = DerivedFields.calcWindDirection( uData, vData );
//
//    StaticUnitConverter pa_to_mb = StaticUnitConverter.makeConverter( StaticUnitConverter.PASCALS, StaticUnitConverter.MILLIBARS );
//    pData = pa_to_mb.convert( pData );
//
//    System.out.println( "Level,Pressure,UWind,VWind,Speed,Direction" );
//    for( int h = 0; h < uData.length; h++ )
//    {
//      if( h == 30 )
//      {
//        int theBreakStopsHere = 0;
//      }
//      double p = interpolate( latitude, longitude, pData[h], latData, lonData, (Msg) null );
//      double u = interpolate( latitude, longitude, uData[h], latData, lonData, (Msg) null );
//      double v = interpolate( latitude, longitude, vData[h], latData, lonData, (Msg) null );
//      double s = DerivedFields.calcWindSpeed( u, v );
//      double d = DerivedFields.calcWindDirection( u, v );
//      System.out.println(
//        h + "," +
//        p + "," +
//        u + "," +
//        v + "," +
//        s + "," +
//        d
//      );
//    }
  }

  public static double[][] floatToDouble( float[][] f )
  {
    double[][] d = new double[f.length][];

    for( int i = 0; i < f.length; i++ )
    {
      d[i] = new double[ f[i].length ];

      for( int j = 0; j < f[i].length; j++ )
      {
        d[i][j] = f[i][j];
      }
    }

    return d;
  }

  /**
   * Reverse a double array so that we can get the variables from bottom
   * to top instead of top to bottom (for creating skew T plots easily)
   * @param array
   * @return
   */
  public double[] reverseArray( double[] array )
  {
    double[] reversedArray = new double[ array.length ];

    for( int i = 0; i < array.length; i++ )
    {
      reversedArray[array.length - (i + 1)] = array[i];
    }

    return reversedArray;
  }

  /**
   * Reverse an int array so that we can get the variables from bottom
   * to top instead of top to bottom (for creating skew T plots easily)
   * @param array
   * @return
   */
  public int[] reverseArray( int[] array )
  {
    int[] reversedArray = new int[ array.length ];

    for( int i = 0; i < array.length; i++ )
    {
      reversedArray[array.length - (i + 1)] = array[i];
    }

    return reversedArray;
  }
}


