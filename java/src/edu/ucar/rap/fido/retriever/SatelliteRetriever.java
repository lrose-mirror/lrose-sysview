// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:53:9 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  SatelliteRetriever
//
//  $Id: SatelliteRetriever.java,v 1.25 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.retriever;

import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.data.constraint.*;

import edu.ucar.rap.util.log.*;
import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.time.CalendarWrapper;
import java.io.*;
import java.util.*;
import ucar.nc2.*;
import ucar.ma2.*;

/**
 *  This class retrieves satellite data from data files.
 */
public class SatelliteRetriever extends FileRetriever implements ILatestAvailableDataRetriever
{
  private static final String FIDO_DATATYPE = FIDOMsgConst.VALUE_DATA_TYPE_SATELLITE;

  //  Filename prefixes for the different data types.
  protected static final String VIS_PREFIX = "vis";
  protected static final String IR_PREFIX = "ir";
  protected static final String WV_PREFIX = "wv";
  protected static final String BIG_PREFIX = "bg";

  //  Filename timestamp info for the different data types.
  protected static final int [][] tfVis = { { 3, 7 }, { 7, 9 }, { 9, 11 }, { 12, 14 }, { 14, 16 } };
  protected static final int [][] tfIr = { { 2, 6 }, { 6, 8 }, { 8, 10 }, { 11, 13 }, { 13, 15 } };
  protected static final int [][] tfWv = { { 2, 6 }, { 6, 8 }, { 8, 10 }, { 11, 13 }, { 13, 15 } };
  protected static final int [][] tfBig = { { 2, 6 }, { 6, 8 }, { 8, 10 }, { 11, 13 }, { 13, 15 } };

  //  Satellite data types.
  protected static final int TYPE_UNKNOWN = 0;
  protected static final int TYPE_VIS = 1;
  protected static final int TYPE_IR  = 2;
  protected static final int TYPE_WV  = 3;
  protected static final int TYPE_BIG = 4;

  //  Satellite data type strings.
  protected static final String STRING_VIS = "VIS";
  protected static final String STRING_IR  = "IR";
  protected static final String STRING_WV  = "WV";
  protected static final String STRING_BIG = "BIG";

  //  NetCDF dimension names.
  protected static final String NC_DIM_TIME        = "time";
  protected static final String NC_DIM_LATITUDE    = "latitude";
  protected static final String NC_DIM_LONGITUDE   = "longitude";

  //  NetCDF variable names.
  protected static final String NC_VAR_ALBEDO      = "albedo";
  protected static final String NC_VAR_TEMPERATURE = "temperature";
  protected static final String NC_VAR_WVTEMP      = "wvtemp";
  protected static final String NC_VAR_BASETIME    = "base_time";
  protected static final String NC_VAR_LATITUDE    = "latitude";
  protected static final String NC_VAR_LONGITUDE   = "longitude";

  // This filename filter looks for satellite data files.
  protected class SatelliteFilenameFilter implements FilenameFilter, Serializable
  {
    public boolean accept( File dir, String name )
    {
//      if( ( name.startsWith( VIS_PREFIX ) || name.startsWith( IR_PREFIX ) || name.startsWith( WV_PREFIX ) || name.startsWith( BIG_PREFIX ) ) &&
//          name.endsWith( ".cdf" ) )
      if( name.endsWith( ".cdf" ) )
      {
        return true;
      }
      return false;
    }
  };


  /**
   * Create a new SatelliteRetriever instance.
   */
  public SatelliteRetriever()
  {
    super( FIDO_DATATYPE );
    setFilenameFilter( new SatelliteFilenameFilter() );
  }

  /**
   *  Get the timestamp from a filename.
   *
   *  @param name The filename.
   */
  protected CalendarWrapper getTimestamp( String name )
  {
    if( name.startsWith( VIS_PREFIX ) )
    {
      setTimestampFormat( tfVis );
    }
    else if( name.startsWith( IR_PREFIX ) )
    {
      setTimestampFormat( tfIr );
    }
    else if( name.startsWith( WV_PREFIX ) )
    {
      setTimestampFormat( tfWv );
    }
    else if( name.startsWith( BIG_PREFIX ) )
    {
      setTimestampFormat( tfBig );
    }
    else
    {
      setTimestampFormat( tfBig );
    }
    return super.getTimestamp( name );
  }

  /**
   *  Get the requested satellite data from a file, and
   *  put it in the response.
   */
  public void retrieve( Msg request, Msg response )
  {
    Constraints constraints = Constraints.getMsgConstraints( request );
    ValueConstraint typeConstraint =
      (ValueConstraint)constraints.getConstraint( ValueConstraint.class, ConstraintType.TYPE );

    try
    {
      String dirString = getDirectory( constraints );
      CalendarWrapper minTimestamp = getMinTime( constraints );
      CalendarWrapper maxTimestamp = getMaxTime( constraints );

      if( dirString == null )
      {
        response.warning( "Message has no directory constraint. Data type: " + getFIDODataType(), null );
      }

      if( minTimestamp == null || maxTimestamp == null )
      {
        response.warning( "Message has no timestamp constraint. Data type: " + getFIDODataType(), null );
      }

      if( typeConstraint == null )
      {
        response.warning( "Message has no type constraint. Data type: " + getFIDODataType(), null );
      }

      int typeId = TYPE_UNKNOWN;
      String typeString = (String)typeConstraint.getValue();
      if( typeString.toUpperCase().equals( STRING_VIS ) )
      {
        typeId = TYPE_VIS;
      }
      else if( typeString.toUpperCase().equals( STRING_IR ) )
      {
        typeId = TYPE_IR;
      }
      else if( typeString.toUpperCase().equals( STRING_WV ) )
      {
        typeId = TYPE_WV;
      }
      else if( typeString.toUpperCase().equals( STRING_BIG ) )
      {
        typeId = TYPE_BIG;
      }
      else
      {
        response.warning( "Invalid satellite data type: " + typeString, null );
      }

      String [] fileList = getFileList( dirString );
      if( fileList != null )
      {
        long minTime = minTimestamp.getTime();
        long maxTime = maxTimestamp.getTime();
        ArrayList files = new ArrayList();
        for( int i = 0; i < fileList.length; i++ )
        {
          String filename = fileList[ i ];
          CalendarWrapper timestamp = getTimestamp( filename );
          long time = timestamp.getTime();
          if( time >= minTime && time <= maxTime )
          {
            files.add( new File( dirString, filename ) );
          }
        }

        int numFiles = files.size();

        //  Set up the data set.
        DataSet ds = new DataSet();
        ds.setDataType( FIDOMsgConst.VALUE_DATA_TYPE_SATELLITE );
        edu.ucar.rap.fido.data.Dimension dimTime =
            new edu.ucar.rap.fido.data.Dimension( DIM_TIME, numFiles );
        edu.ucar.rap.fido.data.Dimension dimLat =
            new edu.ucar.rap.fido.data.Dimension( DIM_LAT, edu.ucar.rap.fido.data.Dimension.DIM_LEN_VARIABLE );
        edu.ucar.rap.fido.data.Dimension dimLon =
            new edu.ucar.rap.fido.data.Dimension( DIM_LON, edu.ucar.rap.fido.data.Dimension.DIM_LEN_VARIABLE );
        edu.ucar.rap.fido.data.Dimension [] d1 = { dimTime };
        edu.ucar.rap.fido.data.Dimension [] d2 = { dimTime, dimLat };
        edu.ucar.rap.fido.data.Dimension [] d3 = { dimTime, dimLon };
        edu.ucar.rap.fido.data.Dimension [] d4 = { dimTime, dimLat, dimLon };

        ds.addDimension( dimTime );
        ds.addDimension( dimLat );
        ds.addDimension( dimLon );

        long [] time = new long[ numFiles ];
        double [][] latitude = new double[ numFiles ][];
        double [][] longitude = new double [ numFiles ][];

        edu.ucar.rap.fido.data.Variable timeVar =
            new edu.ucar.rap.fido.data.Variable( VAR_TIMESTAMP, d1, time );
        ds.addVariable( timeVar );
        edu.ucar.rap.fido.data.Variable latVar =
            new edu.ucar.rap.fido.data.Variable( VAR_LATITUDE, d2, latitude );
        ds.addVariable( latVar );
        edu.ucar.rap.fido.data.Variable lonVar =
            new edu.ucar.rap.fido.data.Variable( VAR_LONGITUDE, d3, longitude );
        ds.addVariable( lonVar );

        switch( typeId )
        {
          case TYPE_VIS:
          case TYPE_BIG:

            double [][][] albedo = new double[ numFiles ][][];
            edu.ucar.rap.fido.data.Variable albedoVar =
                new edu.ucar.rap.fido.data.Variable( FILE_ALBEDO, d4, albedo );
            ds.addVariable( albedoVar );
            break;

          case TYPE_IR:

            double [][][] temperature = new double[ numFiles ][][];
            edu.ucar.rap.fido.data.Variable temperatureVar =
                new edu.ucar.rap.fido.data.Variable( FILE_TEMPERATURE, d4, temperature );
            ds.addVariable( temperatureVar );
            break;

          case TYPE_WV:

            double [][][] wvtemp = new double[ numFiles ][][];
            edu.ucar.rap.fido.data.Variable wvtempVar =
                new edu.ucar.rap.fido.data.Variable( FILE_WVTEMP, d4, wvtemp );
            ds.addVariable( wvtempVar );
            break;
        }

        for( int i = 0; i < numFiles; i++ )
        {
          File dataFile = (File)files.get( i );
          readFile( dataFile, ds, typeId, i, response );
        }

        response.put( FIDOMsgConst.KEY_DATA, ds );
        response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );
      }
      else  // fileList == null
      {
        response.warning( "No satellite files found " , null);
      }
    }
    catch( Throwable t )
    {
      response.error( "Satellite failed ", t );
    }
  }

  /**
   *  Read a satellit NetCDF file and store the data into a data set at
   *  the given index.
   *
   *  @param dataFile The file.
   *  @param ds The data set.
   *  @param type The type of satellite data.
   *  @param index The index into ds to put the data.
   */
  protected void readFile( File dataFile, DataSet ds, int type, int index, Msg response )
  {
    try {
      NetcdfFile netcdfFile = new NetcdfFile( dataFile.getPath() );

      ucar.nc2.Dimension dimTime= netcdfFile.findDimension( NC_DIM_TIME );
      ucar.nc2.Dimension dimLat = netcdfFile.findDimension( NC_DIM_LATITUDE );
      ucar.nc2.Dimension dimLon = netcdfFile.findDimension( NC_DIM_LONGITUDE );

      ucar.nc2.Variable ncVarTime = netcdfFile.findVariable( NC_VAR_BASETIME );
      ucar.nc2.Variable ncVarLat = netcdfFile.findVariable( NC_VAR_LATITUDE );
      ucar.nc2.Variable ncVarLon = netcdfFile.findVariable( NC_VAR_LONGITUDE );
      ucar.nc2.Variable ncVarData = null;

      Array arrayTime = ncVarTime.read();
      Array arrayLat = ncVarLat.read();
      Array arrayLon = ncVarLon.read();

      edu.ucar.rap.fido.data.Variable varTime = ds.findVariable( VAR_TIMESTAMP );
      edu.ucar.rap.fido.data.Variable varLat = ds.findVariable( VAR_LATITUDE );
      edu.ucar.rap.fido.data.Variable varLon = ds.findVariable( VAR_LONGITUDE );

      //use file time stamp to be consistent with available data request.
      //Index ind = arrayTime.getIndex();
      //ind.set( 0 );
      //long dt = arrayTime.getLong( ind );
      CalendarWrapper cw = getTimestamp( dataFile.getName() );
      long dt = cw.getTime();
      long [] time = (long [])varTime.getData();
      time[ index ] = dt;

      Index ind = arrayLat.getIndex();
      int numLat = dimLat.getLength();
      double [] lats = new double[ numLat ];
      for( int i = 0; i < numLat; i++ )
      {
        ind.set( i );
        lats[ i ] = arrayLat.getDouble( ind );
      }
      double [][] latitude = (double [][])varLat.getData();
      latitude[ index ] = lats;

      ind = arrayLon.getIndex();
      int numLon = dimLon.getLength();
      double [] lons = new double[ numLon ];
      for( int i = 0; i < numLon; i++ )
      {
        ind.set( i );
        lons[ i ] = arrayLon.getDouble( ind );
      }
      double [][] longitude = (double [][])varLon.getData();
      longitude[ index ] = lons;

      edu.ucar.rap.fido.data.Variable varData = null;
      String ncVarName = null;
      String fidoVarName = null;
      switch( type )
      {
        case TYPE_VIS:
        case TYPE_BIG:
          ncVarName = NC_VAR_ALBEDO;
          fidoVarName = FILE_ALBEDO;
          break;
        case TYPE_IR:
          ncVarName = NC_VAR_TEMPERATURE;
          fidoVarName = FILE_TEMPERATURE;
          break;
        case TYPE_WV:
          ncVarName = NC_VAR_WVTEMP;
          fidoVarName = FILE_WVTEMP;
          break;
      }
      ncVarData = netcdfFile.findVariable( ncVarName );
      //  The following read statement has been failing on the server.
      //  So to try to fix this problem, instead of putting an error in the
      //  response, just make an array of bad data and hope the client
      //  correctly deals with it.
      Array arrData = null;
      try
      {
        arrData = ncVarData.read();
      }
      catch( ArrayIndexOutOfBoundsException exception )
      {
        //  Could not read the data from the netcdf file.
        //  Putting this error in the response causes the clients
        //  to not be able to use the other data in the data set,
        //  So just log it to the log file.
        arrData = null;
        Log.warning( "Error reading satellite file: " + dataFile.getName() + " (index out of bounds)", null );
      }
      catch( IOException ioe )
      {
        arrData = null;
        Log.warning( "Error reading satellite file: " + dataFile.getName(), ioe );
      }
      double[][] data2 = null;
      if( arrData != null )
      {
        data2 = new double[ numLat ][ numLon ];
        ind = arrData.getIndex();
        for( int i = 0; i < numLat; i++ )
        {
          for( int j = 0; j < numLon; j++ )
          {
            ind.set( 0, i, j );
            data2[ i ][ j ] = arrData.getDouble( ind );
          }
        }
      }
      varData = ds.findVariable( fidoVarName );
      double [][][] data3 =  (double[][][])varData.getData();
      //  Set the satellite data for the current file.  Note that this could
      //  be null if there was an error reading the data.
      data3[ index ] = data2;
    }
    catch( Throwable t )
    {
      response.error( "Exception caught. Data type: " + getFIDODataType(), t );
    }
  }

  /**
   *  Get the range of available data for the request and put it in
   *  the response.
   */
  public void queryAvailable( Msg request, Msg response )
  {
    Constraints constraints = getConstraints( request, response );
    DataSet ds = getAvailableData( constraints, response );
    if( ds != null )
    {
      response.put( FIDOMsgConst.KEY_VALIDTIMES, ds );
    }
  }

  /**
   *  Get a list of the valid times for data matching the constraints.
   *
   * @param constraints
   * @param response
   * @return
   */
  protected DataSet getAvailableData( Constraints constraints, Msg response )
  {
    DataSet ds = null;
    ValueConstraint typeConstraint = null;

    try
    {
      typeConstraint = (ValueConstraint)constraints.getConstraint( ValueConstraint.class, ConstraintType.TYPE );
      if( typeConstraint == null )
      {
        response.error( "Satellite request requires type constraint.", null );
        return null;
      }

      String dirString = getDirectory( constraints );
      if( dirString == null )
      {
        response.error( "Satellite has no directory configured for type: " + typeConstraint.getValue(), null );
        return null;
      }

      CalendarWrapper minTimestamp = getMinTime( constraints );
      CalendarWrapper maxTimestamp = getMaxTime( constraints );


      if( minTimestamp == null || maxTimestamp == null )
      {
        response.error( "Satellite request requires timestamp constraints.", null );
        return null;
      }

      int typeId = TYPE_UNKNOWN;
      String typeString = (String)typeConstraint.getValue();
      if( typeString.toUpperCase().equals( STRING_VIS ) )
      {
        typeId = TYPE_VIS;
      }
      else if( typeString.toUpperCase().equals( STRING_IR ) )
      {
        typeId = TYPE_IR;
      }
      else if( typeString.toUpperCase().equals( STRING_WV ) )
      {
        typeId = TYPE_WV;
      }
      else if( typeString.toUpperCase().equals( STRING_BIG ) )
      {
        typeId = TYPE_BIG;
      }
      else
      {
        response.error( "Satellite request received invalid satellite data type: " + typeString, null );
        return null;
      }

      //  Get a list of all the files in the directory.
      String [] fileList = getFileList( dirString );

      if( fileList == null )
      {
        response.error( "Could not get list of satellite files.", null );
        return null;
      }

      long minTime = minTimestamp.getTime();
      long maxTime = maxTimestamp.getTime();
      ArrayList times = new ArrayList();
      for( int i = 0; i < fileList.length; i++ )
      {
        String filename = fileList[ i ];
        CalendarWrapper timestamp = getTimestamp( filename );
        long time = timestamp.getTime();
        if( time >= minTime && time <= maxTime )
        {
          times.add( timestamp );
        }
      }
      int rowCount = times.size();
      long [] dt = new long[ rowCount ];
      for( int i = 0; i < dt.length; i++ )
      {
        CalendarWrapper cw = (CalendarWrapper)times.get( i );
        dt[ i ] = cw.getTime();
      }

      ds = new DataSet( getFIDODataType() );
      edu.ucar.rap.fido.data.Dimension index = new edu.ucar.rap.fido.data.Dimension( IDataConst.DIM_INDEX, rowCount );
      edu.ucar.rap.fido.data.Dimension[] dims = { index };
      ds.addDimension( index );
      edu.ucar.rap.fido.data.Variable dtVar = new edu.ucar.rap.fido.data.Variable( VAR_TIMESTAMP, dims, dt );
      ds.addVariable( dtVar );

      response.put( FIDOMsgConst.KEY_DATA, ds );
      response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );
    }
    catch( Throwable t )
    {
      response.warning( "Couldn't query available date range.", t );
      ds = null;
    }
    return ds;
  }

  public void getLatestAvailableData( Msg request, Msg response )
  {
    DataSet ds = null;
    ValueConstraint typeConstraint = null;

    try
    {
      Constraints constraints = Constraints.getMsgConstraints( request );
      typeConstraint = (ValueConstraint)constraints.getConstraint( ValueConstraint.class, ConstraintType.TYPE );
      if( typeConstraint == null )
      {
        response.error( "Satellite request requires type constraint.", null );
        return;
      }

      String dirString = getDirectory( constraints );
      if( dirString == null )
      {
        response.error( "Satellite has no directory configured for type: " + typeConstraint.getValue(), null );
        return;
      }

      CalendarWrapper minTimestamp = getMinTime( constraints );
      CalendarWrapper maxTimestamp = getMaxTime( constraints );


      if( minTimestamp == null || maxTimestamp == null )
      {
        response.error( "Satellite request requires timestamp constraints.", null );
        return;
      }

      int typeId = TYPE_UNKNOWN;
      String typeString = (String)typeConstraint.getValue();
      if( typeString.toUpperCase().equals( STRING_VIS ) )
      {
        typeId = TYPE_VIS;
      }
      else if( typeString.toUpperCase().equals( STRING_IR ) )
      {
        typeId = TYPE_IR;
      }
      else if( typeString.toUpperCase().equals( STRING_WV ) )
      {
        typeId = TYPE_WV;
      }
      else if( typeString.toUpperCase().equals( STRING_BIG ) )
      {
        typeId = TYPE_BIG;
      }
      else
      {
        response.error( "Satellite request received invalid satellite data type: " + typeString, null );
        return;
      }

      //  Get a list of all the files in the directory.
      String [] fileList = getFileList( dirString );

      if( fileList == null )
      {
        response.error( "Could not get list of satellite files.", null );
        return;
      }

      long minTime = minTimestamp.getTime();
      long maxTime = maxTimestamp.getTime();
      long biggestTime = 0;
      ArrayList times = new ArrayList();
      for( int i = 0; i < fileList.length; i++ )
      {
        String filename = fileList[ i ];
        CalendarWrapper timestamp = getTimestamp( filename );
        long time = timestamp.getTime();
        if( time >= minTime && time <= maxTime && time > biggestTime )
        {
          biggestTime = time;
        }
      }

      //
      //  Now that we have the desired time, just replace the datetime constraint
      //  with a value constraint, and call the existing retrieve method.
      //
      DataConstraint constraint = constraints.getConstraint( MinMaxConstraint.class, ConstraintType.DATETIME );
      if( constraint == null )
      {
        constraint = constraints.getConstraint( AgeConstraint.class, ConstraintType.DATETIME );
      }
      if( constraint != null )
      {
        constraints.removeConstraint( constraint );
      }

      CalendarWrapper cw = new CalendarWrapper( biggestTime );
      ValueConstraint newConstraint = new ValueConstraint( ConstraintType.DATETIME, cw );
      constraints.addConstraint( newConstraint );
      retrieve( request, response );
    }
    catch( Throwable t )
    {
      response.error( "Could not retrieve latest available satellite data.", t );
    }
  }
}


