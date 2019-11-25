// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:53:34 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  SurfaceRetriever
//
//  $Id: SurfaceRetriever.java,v 1.20 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.retriever;

import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Iterator;

import edu.ucar.rap.fido.data.Constraints;
import edu.ucar.rap.fido.data.Dimension;
import edu.ucar.rap.fido.data.IDataConst;
import edu.ucar.rap.fido.data.Variable;
import edu.ucar.rap.fido.data.constraint.ConstraintType;
import edu.ucar.rap.fido.data.constraint.DataConstraint;
import edu.ucar.rap.fido.data.constraint.ValueConstraint;
import edu.ucar.rap.fido.data.DataSet;
import edu.ucar.rap.fido.db.DBFields;
import edu.ucar.rap.fido.db.WxdbSetup;
import edu.ucar.rap.fido.msg.FIDOMsgConst;
import edu.ucar.rap.msg.Msg;
import edu.ucar.rap.util.db.JDBC_Connection;
import edu.ucar.rap.util.log.Log;
import edu.ucar.rap.util.time.CalendarWrapper;

/**
 *  This class retrieves surface data from the database.
 */
public class SurfaceRetriever extends DBSiteRetriever implements ILatestDataRetriever, ILatestAvailableDataRetriever
{
  private static final String DB_DATATYPE = "surface";
  private static final String DB_DATATABLE = "surface_data";
  private static final String FIDO_DATATYPE = FIDOMsgConst.VALUE_DATA_TYPE_SURFACE;

  /**
   *  Create a SurfaceRetriever instance.
   */
  public SurfaceRetriever()
  {
    super( DB_DATATYPE, DB_DATATABLE, FIDO_DATATYPE );
    getRequiredConstraints().put( DB_SITE_CODE, ValueConstraint.class );
  }

  protected DataSet makeDataSet( long [] dt, String [] siteCode,  double[] latitude, double[] longitude,
                                 int[] elevation, int[] site_datatype_id, double[] vsbk, double[] pmsl,
                                 double[] altm, double[] tmpc, double[] dwpc, double[] drct, double[] sped,
                                 double[] gums, double[] p01m, double[] p24m )
  {
    int rowCount = dt.length;
    DBFields dbFields = DBFields.getInstance();

    Dimension index = new Dimension( IDataConst.DIM_INDEX, rowCount );
    Dimension[] dims = { index };
    DataSet surfaceData = new DataSet();
    surfaceData.setDataType( getFIDODataType() );
    surfaceData.addDimension( index );

    Variable dtVar = new Variable( DB_TIMESTAMP, dims, dt );
    surfaceData.addVariable( dtVar );
    Variable site_codeVar = new Variable( DB_SITE_CODE, dims, siteCode );
    surfaceData.addVariable( site_codeVar );
    Variable latitudeVar = new Variable( DB_LATITUDE, dims, latitude );
    dbFields.setAttributes( latitudeVar );
    surfaceData.addVariable( latitudeVar );
    Variable longitudeVar = new Variable( DB_LONGITUDE, dims, longitude );
    dbFields.setAttributes( longitudeVar );
    surfaceData.addVariable( longitudeVar );
    Variable elevationVar = new Variable( DB_ELEVATION, dims, elevation );
    dbFields.setAttributes( elevationVar );
    surfaceData.addVariable( elevationVar );
    Variable site_datatype_idVar = new Variable( DB_SITE_DATATYPE_ID, dims,  site_datatype_id );
    surfaceData.addVariable( site_datatype_idVar );

    Variable vsbkVar = new Variable( DB_VSBK, dims, vsbk );
    dbFields.setAttributes( vsbkVar );
    surfaceData.addVariable( vsbkVar );

    Variable pmslVar = new Variable( DB_PMSL, dims, pmsl );
    dbFields.setAttributes( pmslVar );
    surfaceData.addVariable( pmslVar );

    Variable altmVar = new Variable( DB_ALTM, dims, altm );
    dbFields.setAttributes( altmVar );
    surfaceData.addVariable( altmVar );

    Variable tmpcVar = new Variable( DB_TMPC, dims, tmpc );
    dbFields.setAttributes( tmpcVar );
    surfaceData.addVariable( tmpcVar );

    Variable dwpcVar = new Variable( DB_DWPC, dims, dwpc );
    dbFields.setAttributes( dwpcVar );
    surfaceData.addVariable( dwpcVar );

    Variable drctVar = new Variable( DB_DRCT, dims, drct );
    dbFields.setAttributes( drctVar );
    surfaceData.addVariable( drctVar );

    Variable spedVar = new Variable( DB_SPED, dims, sped );
    dbFields.setAttributes( spedVar );
    surfaceData.addVariable( spedVar );

    Variable gumsVar = new Variable( DB_GUMS, dims, gums );
    dbFields.setAttributes( gumsVar );
    surfaceData.addVariable( gumsVar );

    Variable p01mVar = new Variable( DB_P01M, dims, p01m );
    dbFields.setAttributes( p01mVar );
    surfaceData.addVariable( p01mVar );

    Variable p24mVar = new Variable( DB_P24M, dims, p24m );
    dbFields.setAttributes( p24mVar );
    surfaceData.addVariable( p24mVar );

    return surfaceData;
  }

  /**
   *  Get the surface data requested, and
   *  put it in the response.
   */
  public void retrieve( Msg request, Msg response )
  {
    Constraints constraints = getConstraints( request, response );
    boolean constraintsOk = verifyConstraints( constraints, response );
    JDBC_Connection connection = null;
    ResultSet rs = null;

    try
    {
      if( constraintsOk )
      {
        StringBuffer sql = new StringBuffer( "SELECT * from " + getDBDataTable() );
        buildQuery( constraints, sql );
        WxdbSetup dbSetup = (WxdbSetup)getDBSetup( constraints );

        //  Get the start time for the query
        connection = new JDBC_Connection( dbSetup );
        rs = null;
        int rowCount = 0;
        DBFields dbFields = DBFields.getInstance();

        Statement statement = connection.createStatement();
        if( statement.execute( sql.toString() ) )
        {
          rs = statement.getResultSet(); // KLUDGE to hack around lack of getNumRows()
          rs.last();
          rowCount = rs.getRow();
          rs.beforeFirst();
          if (rowCount == -1)
          {
            rowCount = 0;
          }
        }

        long[] dt = new long[ rowCount ];
        String[] site_code = new String[ rowCount ];
        double[] latitude = new double[ rowCount ];
        double[] longitude = new double[ rowCount ];
        int[] elevation = new int[ rowCount ];
        int[] site_datatype_id = new int[ rowCount ];
        double[] vsbk = new double[ rowCount ];  //visibility in km
        double[] pmsl = new double[ rowCount ];  //sea level pressure in hecto Pascals
        double[] altm = new double[ rowCount ];  //altitude in meters
        double[] tmpc = new double[ rowCount ];  //temperature in Celsius
        double[] dwpc = new double[ rowCount ];  //Dew point in Celsius
        double[] drct = new double[ rowCount ];  //Wind Direction in degrees
        double[] sped = new double[ rowCount ];  //Wind Speed in m/s
        double[] gums = new double[ rowCount ];  //Wind gusts in m/s
        double[] p01m = new double[ rowCount ];  //1 hour precip in mm
        double[] p24m = new double[ rowCount ];  //24 hour precip in mm

        int i = 0;
        while( rs.next() )
        {
          CalendarWrapper cw = new CalendarWrapper( rs.getTimestamp( DB_TIMESTAMP ) );
          dt[ i ] = cw.getTime();
          site_code[ i ] = rs.getString( DB_SITE_CODE );
          latitude[ i ] = dbFields.getFieldScaledDouble( DB_LATITUDE , rs );
          longitude[ i ] = dbFields.getFieldScaledDouble( DB_LONGITUDE , rs );
          elevation[ i ] = rs.getInt( DB_ELEVATION );
          site_datatype_id[ i ] = rs.getInt( DB_SITE_DATATYPE_ID );
          vsbk[ i ] = dbFields.getFieldScaledDouble( DB_VSBK, rs );
          pmsl[ i ] = dbFields.getFieldScaledDouble( DB_PMSL, rs );
          altm[ i ] = dbFields.getFieldScaledDouble( DB_ALTM, rs );
          tmpc[ i ] = dbFields.getFieldScaledDouble( DB_TMPC, rs );
          dwpc[ i ] = dbFields.getFieldScaledDouble( DB_DWPC, rs );
          drct[ i ] = dbFields.getFieldScaledDouble( DB_DRCT, rs );
          sped[ i ] = dbFields.getFieldScaledDouble( DB_SPED, rs );
          gums[ i ] = dbFields.getFieldScaledDouble( DB_GUMS, rs );
          p01m[ i ] = dbFields.getFieldScaledDouble( DB_P01M, rs );
          p24m[ i ] = dbFields.getFieldScaledDouble( DB_P24M, rs );

          i++;
        }

        //connection.commitTransaction();
        connection.close();
        connection = null;

        DataSet surfaceData = makeDataSet( dt, site_code, latitude, longitude, elevation, site_datatype_id,
            vsbk, pmsl, altm, tmpc, dwpc, drct, sped, gums, p01m, p24m );
        response.put( FIDOMsgConst.KEY_DATA, surfaceData );
        response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );
      }
      else
      {
        response.error( "Could not retrieve data, missing required constraint(s).", null );
      }
    }
    catch( Throwable t )
    {
      response.error( "Error retrieving data.",  t  );
    }
    finally
    {
      try
      {
        if( rs != null ) rs.close();
      }
      catch( Throwable t )
      {
        response.warning(" Can't close ResultSet ", t );
      }
      try
      {
        if( connection != null ) connection.close();
      }
      catch( Throwable t )
      {
        response.warning( "Can't close connection ", t );
      }
    }
  }

  /**
   *  Get the latest surface data.
   */
  public void getLatestData( Msg request, Msg response )
  {
    Constraints constraints = Constraints.getMsgConstraints( request );
    JDBC_Connection connection = null;
    ResultSet rs = null;

    try
    {
      StringBuffer sql = new StringBuffer( "SELECT max( dt ) 'max_dt' from " + getDBDataTable() );
      buildQuery( constraints, sql );
      //  This method always uses the real-time database.
      WxdbSetup dbSetup = (WxdbSetup)getDBSetup( false );
      connection = new JDBC_Connection( dbSetup );
      Statement statement = connection.createStatement();
      rs = statement.executeQuery( sql.toString() );
      if( rs.next() )
      {
        CalendarWrapper maxDt = new CalendarWrapper( rs.getTimestamp( "max_dt" ) );

        //  Make a new set of constraints, remove any 'dt' constraint and add one
        //  for the max dt.
        Constraints newConstraints = new Constraints();
        Iterator iter = constraints.getConstraints();
        while( iter.hasNext() )
        {
          DataConstraint dc = (DataConstraint)iter.next();
          if( ! dc.getName().equals( ConstraintType.DATETIME.toString() ) )
          {
            newConstraints.addConstraint( dc );
          }
        }
        newConstraints.addConstraint( new ValueConstraint( ConstraintType.DATETIME, maxDt ) );

        //  Create the SQL statement.
        sql = new StringBuffer( "SELECT * from " + getDBDataTable() );
        buildQuery( newConstraints, sql );
        statement = connection.createStatement();

        //  Run the query.
        int rowCount = 0;
        DBFields dbFields = DBFields.getInstance();
        if( statement.execute( sql.toString() ) )
        {
          rs = statement.getResultSet();
          rs.last();
          rowCount = rs.getRow();
          rs.beforeFirst();
          if (rowCount == -1)
          {
            rowCount = 0;
          }
        }

        long[] dt = new long[ rowCount ];
        String[] site_code = new String[ rowCount ];
        double[] latitude = new double[ rowCount ];
        double[] longitude = new double[ rowCount ];
        int[] elevation = new int[ rowCount ];
        int[] site_datatype_id = new int[ rowCount ];
        double[] vsbk = new double[ rowCount ];  //visibility in km
        double[] pmsl = new double[ rowCount ];  //sea level pressure in hecto Pascals
        double[] altm = new double[ rowCount ];  //altitude in meters
        double[] tmpc = new double[ rowCount ];  //temperature in Celsius
        double[] dwpc = new double[ rowCount ];  //Dew point in Celsius
        double[] drct = new double[ rowCount ];  //Wind Direction in degrees
        double[] sped = new double[ rowCount ];  //Wind Speed in m/s
        double[] gums = new double[ rowCount ];  //Wind gusts in m/s
        double[] p01m = new double[ rowCount ];  //1 hour precip in mm
        double[] p24m = new double[ rowCount ];  //24 hour precip in mm

        int i = 0;
        while( rs.next() )
        {
          CalendarWrapper cw = new CalendarWrapper( rs.getTimestamp( DB_TIMESTAMP ) );
          dt[ i ] = cw.getTime();
          site_code[ i ] = rs.getString( DB_SITE_CODE );
          latitude[ i ] = dbFields.getFieldScaledDouble( DB_LATITUDE , rs );
          longitude[ i ] = dbFields.getFieldScaledDouble( DB_LONGITUDE , rs );
          elevation[ i ] = rs.getInt( DB_ELEVATION );
          site_datatype_id[ i ] = rs.getInt( DB_SITE_DATATYPE_ID );
          vsbk[ i ] = dbFields.getFieldScaledDouble( DB_VSBK, rs );
          pmsl[ i ] = dbFields.getFieldScaledDouble( DB_PMSL, rs );
          altm[ i ] = dbFields.getFieldScaledDouble( DB_ALTM, rs );
          tmpc[ i ] = dbFields.getFieldScaledDouble( DB_TMPC, rs );
          dwpc[ i ] = dbFields.getFieldScaledDouble( DB_DWPC, rs );
          drct[ i ] = dbFields.getFieldScaledDouble( DB_DRCT, rs );
          sped[ i ] = dbFields.getFieldScaledDouble( DB_SPED, rs );
          gums[ i ] = dbFields.getFieldScaledDouble( DB_GUMS, rs );
          p01m[ i ] = dbFields.getFieldScaledDouble( DB_P01M, rs );
          p24m[ i ] = dbFields.getFieldScaledDouble( DB_P24M, rs );

          i++;
        }

        //connection.commitTransaction();
        connection.close();
        connection = null;

        Dimension index = new Dimension( IDataConst.DIM_INDEX, rowCount );
        Dimension[] dims = { index };
        DataSet surfaceData = new DataSet();
        surfaceData.setDataType( getFIDODataType() );
        surfaceData.addDimension( index );

        Variable dtVar = new Variable( DB_TIMESTAMP, dims, dt );
        surfaceData.addVariable( dtVar );
        Variable site_codeVar = new Variable( DB_SITE_CODE, dims, site_code );
        surfaceData.addVariable( site_codeVar );
        Variable latitudeVar = new Variable( DB_LATITUDE, dims, latitude );
        dbFields.setAttributes( latitudeVar );
        surfaceData.addVariable( latitudeVar );
        Variable longitudeVar = new Variable( DB_LONGITUDE, dims, longitude );
        dbFields.setAttributes( longitudeVar );
        surfaceData.addVariable( longitudeVar );
        Variable elevationVar = new Variable( DB_ELEVATION, dims, elevation );
        dbFields.setAttributes( elevationVar );
        surfaceData.addVariable( elevationVar );
        Variable site_datatype_idVar = new Variable( DB_SITE_DATATYPE_ID, dims,  site_datatype_id );
        surfaceData.addVariable( site_datatype_idVar );

        Variable vsbkVar = new Variable( DB_VSBK, dims, vsbk );
        dbFields.setAttributes( vsbkVar );
        surfaceData.addVariable( vsbkVar );

        Variable pmslVar = new Variable( DB_PMSL, dims, pmsl );
        dbFields.setAttributes( pmslVar );
        surfaceData.addVariable( pmslVar );

        Variable altmVar = new Variable( DB_ALTM, dims, altm );
        dbFields.setAttributes( altmVar );
        surfaceData.addVariable( altmVar );

        Variable tmpcVar = new Variable( DB_TMPC, dims, tmpc );
        dbFields.setAttributes( tmpcVar );
        surfaceData.addVariable( tmpcVar );

        Variable dwpcVar = new Variable( DB_DWPC, dims, dwpc );
        dbFields.setAttributes( dwpcVar );
        surfaceData.addVariable( dwpcVar );

        Variable drctVar = new Variable( DB_DRCT, dims, drct );
        dbFields.setAttributes( drctVar );
        surfaceData.addVariable( drctVar );

        Variable spedVar = new Variable( DB_SPED, dims, sped );
        dbFields.setAttributes( spedVar );
        surfaceData.addVariable( spedVar );

        Variable gumsVar = new Variable( DB_GUMS, dims, gums );
        dbFields.setAttributes( gumsVar );
        surfaceData.addVariable( gumsVar );

        Variable p01mVar = new Variable( DB_P01M, dims, p01m );
        dbFields.setAttributes( p01mVar );
        surfaceData.addVariable( p01mVar );

        Variable p24mVar = new Variable( DB_P24M, dims, p24m );
        dbFields.setAttributes( p24mVar );
        surfaceData.addVariable( p24mVar );

        response.put( FIDOMsgConst.KEY_DATA, surfaceData );
        response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );
      }
      else
      {
        response.error( "No data at all.",  null  );
      }
    }
    catch( Throwable t )
    {
      response.error( "Error retrieving data.",  t  );
    }
    finally
    {
      try
      {
        if( rs != null ) rs.close();
      }
      catch( Throwable t )
      {
        response.warning(" Can't close ResultSet ", t );
      }
      try
      {
        if( connection != null ) connection.close();
      }
      catch( Throwable t )
      {
        response.warning( "Can't close connection ", t );
      }
    }
  }

  class SurfaceDataRecord
  {
    long dt;
    String site_code;
    double latitude;
    double longitude;
    int elevation;
    int site_datatype_id;
    double vsbk;
    double pmsl;
    double altm;
    double tmpc;
    double dwpc;
    double drct;
    double sped;
    double gums;
    double p01m;
    double p24m;

    public SurfaceDataRecord( ResultSet rs )
    {
      try
      {
        DBFields dbFields = DBFields.getInstance();
        CalendarWrapper cw = new CalendarWrapper( rs.getTimestamp( DB_TIMESTAMP ) );
        dt = cw.getTime();
        site_code = rs.getString( DB_SITE_CODE );
        latitude = dbFields.getFieldScaledDouble( DB_LATITUDE , rs );
        longitude = dbFields.getFieldScaledDouble( DB_LONGITUDE , rs );
        elevation = rs.getInt( DB_ELEVATION );
        site_datatype_id = rs.getInt( DB_SITE_DATATYPE_ID );
        vsbk = dbFields.getFieldScaledDouble( DB_VSBK, rs );
        pmsl = dbFields.getFieldScaledDouble( DB_PMSL, rs );
        altm = dbFields.getFieldScaledDouble( DB_ALTM, rs );
        tmpc = dbFields.getFieldScaledDouble( DB_TMPC, rs );
        dwpc = dbFields.getFieldScaledDouble( DB_DWPC, rs );
        drct = dbFields.getFieldScaledDouble( DB_DRCT, rs );
        sped = dbFields.getFieldScaledDouble( DB_SPED, rs );
        gums = dbFields.getFieldScaledDouble( DB_GUMS, rs );
        p01m = dbFields.getFieldScaledDouble( DB_P01M, rs );
        p24m = dbFields.getFieldScaledDouble( DB_P24M, rs );
      }
      catch( Throwable t )
      {
        Log.error( "Couldn't fill new SurfaceDataRecord.", t );
      }
    }
  }


  /**
   *  Get the latest surface data.
   */
  public void getLatestAvailableData( Msg request, Msg response )
  {
    Constraints constraints = Constraints.getMsgConstraints( request );
    JDBC_Connection connection = null;
    ResultSet rs = null;

    try
    {
      HashMap latestAvailable = new HashMap();
      StringBuffer sql = new StringBuffer( "SELECT * FROM " + getDBDataTable() );
      buildQuery( constraints, sql );
      WxdbSetup dbSetup = (WxdbSetup)getDBSetup( constraints );
      connection = new JDBC_Connection( dbSetup );
      Statement statement = connection.createStatement();
      rs = statement.executeQuery( sql.toString() );
      while( rs.next() )
      {
        SurfaceDataRecord surfaceRecord = new SurfaceDataRecord( rs );
        SurfaceDataRecord oldSurfaceRecord = (SurfaceDataRecord)latestAvailable.get( surfaceRecord.site_code );
        if( oldSurfaceRecord == null ||
            ( surfaceRecord.dt > oldSurfaceRecord.dt ) )
        {
            latestAvailable.put( surfaceRecord.site_code, surfaceRecord );
        }
      }
      int rowCount = latestAvailable.keySet().size();

      long[] dt = new long[ rowCount ];
      String[] site_code = new String[ rowCount ];
      double[] latitude = new double[ rowCount ];
      double[] longitude = new double[ rowCount ];
      int[] elevation = new int[ rowCount ];
      int[] site_datatype_id = new int[ rowCount ];
      double[] vsbk = new double[ rowCount ];  //visibility in km
      double[] pmsl = new double[ rowCount ];  //sea level pressure in hecto Pascals
      double[] altm = new double[ rowCount ];  //altitude in meters
      double[] tmpc = new double[ rowCount ];  //temperature in Celsius
      double[] dwpc = new double[ rowCount ];  //Dew point in Celsius
      double[] drct = new double[ rowCount ];  //Wind Direction in degrees
      double[] sped = new double[ rowCount ];  //Wind Speed in m/s
      double[] gums = new double[ rowCount ];  //Wind gusts in m/s
      double[] p01m = new double[ rowCount ];  //1 hour precip in mm
      double[] p24m = new double[ rowCount ];  //24 hour precip in mm

      Iterator iter = latestAvailable.keySet().iterator();
      int i = 0;
      while( iter.hasNext() )
      {
        String key = (String)iter.next();
        SurfaceDataRecord surfaceRecord = (SurfaceDataRecord)latestAvailable.get( key );
        dt[ i ] = surfaceRecord.dt;
        site_code[ i ] = surfaceRecord.site_code;
        latitude[ i ] = surfaceRecord.latitude;
        longitude[ i ] = surfaceRecord.longitude;
        elevation[ i ] = surfaceRecord.elevation;
        site_datatype_id[ i ] = surfaceRecord.site_datatype_id;
        vsbk[ i ] = surfaceRecord.vsbk;
        pmsl[ i ] = surfaceRecord.pmsl;
        altm[ i ] = surfaceRecord.altm;
        tmpc[ i ] = surfaceRecord.tmpc;
        dwpc[ i ] = surfaceRecord.dwpc;
        drct[ i ] = surfaceRecord.drct;
        sped[ i ] = surfaceRecord.sped;
        gums[ i ] = surfaceRecord.gums;
        p01m[ i ] = surfaceRecord.p01m;
        p24m[ i ] = surfaceRecord.p24m;

        i++;
      }

      DataSet surfaceData = makeDataSet( dt, site_code, latitude, longitude, elevation, site_datatype_id,
          vsbk, pmsl, altm, tmpc, dwpc, drct, sped, gums, p01m, p24m );

      response.put( FIDOMsgConst.KEY_DATA, surfaceData );
      response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );
    }
    catch( Throwable t )
    {
      response.error( "Error retrieving data.",  t  );
    }
    finally
    {
      try
      {
        if( rs != null ) rs.close();
      }
      catch( Throwable t )
      {
        response.warning(" Can't close ResultSet ", t );
      }
      try
      {
        if( connection != null ) connection.close();
      }
      catch( Throwable t )
      {
        response.warning( "Can't close connection ", t );
      }
    }
  }
}



