// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:52:59 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  RangeSurfaceRetriever
//
//  $Id: RangeSurfaceRetriever.java,v 1.22 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.retriever;

import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Iterator;

import edu.ucar.rap.fido.data.Constraints;
import edu.ucar.rap.fido.data.Dimension;
import edu.ucar.rap.fido.data.Variable;
import edu.ucar.rap.fido.data.constraint.ConstraintType;
import edu.ucar.rap.fido.data.constraint.DataConstraint;
import edu.ucar.rap.fido.data.constraint.ValueConstraint;
import edu.ucar.rap.fido.data.DataSet;
import edu.ucar.rap.fido.db.DBFields;
import edu.ucar.rap.fido.db.WxdbSetup;
import edu.ucar.rap.fido.msg.FIDOMsgConst;
import edu.ucar.rap.fido.server.ServerLog;
import edu.ucar.rap.msg.Msg;
import edu.ucar.rap.util.db.JDBC_Connection;
import edu.ucar.rap.util.log.Log;
import edu.ucar.rap.util.time.CalendarWrapper;

/**
 *  This class retrieves range surface data from the database.
 */
public class RangeSurfaceRetriever extends DBSiteRetriever implements ILatestDataRetriever, ILatestAvailableDataRetriever
{
  private static final String DB_DATATYPE = "sams";
  private static final String DB_DATATABLE = "range_surface_data";
  private static final String FIDO_DATATYPE = FIDOMsgConst.VALUE_DATA_TYPE_RANGESURFACE;

  /**
   *  Create a new RangeSurfaceRetriever instance.
   */
  public RangeSurfaceRetriever()
  {
    super( DB_DATATYPE, DB_DATATABLE, FIDO_DATATYPE );
    getRequiredConstraints().put( DB_SITE_CODE, ValueConstraint.class );
  }

  protected DataSet makeDataSet( long [] dt, String [] siteCode,  double[] latitude, double[] longitude,
                                 int[] elevation, int[] siteDatatypeId, double [] pres,
                                 double[] tmpc, double[] dwpc, double[] drct, double[] sped,
                                 double[] gums, double [] wstd, double srad [], double[] p15m, double[] p24m )
  {
    DBFields dbFields = DBFields.getInstance();
    int rowCount = dt.length;

    Dimension index = new Dimension( DIM_INDEX, rowCount );
    Dimension[] dims = { index };
    DataSet surfaceData = new DataSet();
    surfaceData.setDataType( FIDOMsgConst.VALUE_DATA_TYPE_RANGESURFACE );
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

    Variable site_datatype_idVar = new Variable( DB_SITE_DATATYPE_ID, dims,  siteDatatypeId );
    surfaceData.addVariable( site_datatype_idVar );

    Variable presVar = new Variable( DB_PRES, dims, pres );
    dbFields.setAttributes( presVar );
    surfaceData.addVariable( presVar );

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

    Variable wstdVar = new Variable( DB_WSTD, dims, wstd );
    dbFields.setAttributes( wstdVar );
    surfaceData.addVariable( wstdVar );

    Variable sradVar = new Variable( DB_SRAD, dims, srad );
    dbFields.setAttributes( sradVar );
    surfaceData.addVariable( sradVar );

    Variable p15mVar = new Variable( DB_P15M, dims, p15m );
    dbFields.setAttributes( p15mVar );
    surfaceData.addVariable( p15mVar );

    Variable p24mVar = new Variable( DB_P24M, dims, p24m );
    dbFields.setAttributes( p24mVar );
    surfaceData.addVariable( p24mVar );

    return surfaceData;
  }

  /**
   *  Get the range surface data requested, and
   *  put it in the response.
   */
  public void retrieve( Msg request, Msg response )
  {

    Constraints constraints = Constraints.getMsgConstraints( request );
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
        ServerLog.debug( ServerLog.MODULE_RETRIEVER, "DBSetup: [" + dbSetup + "] Query string: " + sql );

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
        double[] pres = new double[ rowCount ];  //visibility in km
        double[] tmpc = new double[ rowCount ];  //temperature in Celsius
        double[] dwpc = new double[ rowCount ];  //Dew point in Celsius
        double[] drct = new double[ rowCount ];  //Wind Direction in degrees
        double[] sped = new double[ rowCount ];  //Wind Speed in m/s
        double[] gums = new double[ rowCount ];  //Wind gusts in m/s
        double[] wstd = new double[ rowCount ];  //Wind direction standard deviation in degrees
        double[] srad = new double[ rowCount ];  //Solar radiation W/m^2
        double[] p15m = new double[ rowCount ];  //15 minute precip in mm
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
          pres[ i ] = dbFields.getFieldScaledDouble( DB_PRES, rs );
          tmpc[ i ] = dbFields.getFieldScaledDouble( DB_TMPC, rs );
          dwpc[ i ] = dbFields.getFieldScaledDouble( DB_DWPC, rs );
          drct[ i ] = dbFields.getFieldScaledDouble( DB_DRCT, rs );
          sped[ i ] = dbFields.getFieldScaledDouble( DB_SPED, rs );
          gums[ i ] = dbFields.getFieldScaledDouble( DB_GUMS, rs );
          wstd[ i ] = dbFields.getFieldScaledDouble( DB_WSTD, rs );
          srad[ i ] = dbFields.getFieldScaledDouble( DB_SRAD, rs );
          p15m[ i ] = dbFields.getFieldScaledDouble( DB_P15M, rs );
          p24m[ i ] = dbFields.getFieldScaledDouble( DB_P24M, rs );

          i++;
        }

        //connection.commitTransaction();
        connection.close();
        connection = null;

        DataSet surfaceData = makeDataSet( dt, site_code, latitude, longitude, elevation, site_datatype_id, pres,
            tmpc, dwpc, drct, sped, gums, wstd, srad, p15m, p24m );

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
   *  Get the latest range surface data.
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
        double[] pres = new double[ rowCount ];  //visibility in km
        double[] tmpc = new double[ rowCount ];  //temperature in Celsius
        double[] dwpc = new double[ rowCount ];  //Dew point in Celsius
        double[] drct = new double[ rowCount ];  //Wind Direction in degrees
        double[] sped = new double[ rowCount ];  //Wind Speed in m/s
        double[] gums = new double[ rowCount ];  //Wind gusts in m/s
        double[] wstd = new double[ rowCount ];  //Wind direction standard deviation in degrees
        double[] srad = new double[ rowCount ];  //Solar radiation W/m^2
        double[] p15m = new double[ rowCount ];  //15 minute precip in mm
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
          pres[ i ] = dbFields.getFieldScaledDouble( DB_PRES, rs );
          tmpc[ i ] = dbFields.getFieldScaledDouble( DB_TMPC, rs );
          dwpc[ i ] = dbFields.getFieldScaledDouble( DB_DWPC, rs );
          drct[ i ] = dbFields.getFieldScaledDouble( DB_DRCT, rs );
          sped[ i ] = dbFields.getFieldScaledDouble( DB_SPED, rs );
          gums[ i ] = dbFields.getFieldScaledDouble( DB_GUMS, rs );
          wstd[ i ] = dbFields.getFieldScaledDouble( DB_WSTD, rs );
          srad[ i ] = dbFields.getFieldScaledDouble( DB_SRAD, rs );
          p15m[ i ] = dbFields.getFieldScaledDouble( DB_P15M, rs );
          p24m[ i ] = dbFields.getFieldScaledDouble( DB_P24M, rs );

          i++;
        }

        //connection.commitTransaction();
        connection.close();
        connection = null;

        Dimension index = new Dimension( DIM_INDEX, rowCount );
        Dimension[] dims = { index };
        DataSet surfaceData = new DataSet();
        surfaceData.setDataType( FIDOMsgConst.VALUE_DATA_TYPE_RANGESURFACE );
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

        Variable presVar = new Variable( DB_PRES, dims, pres );
        dbFields.setAttributes( presVar );
        surfaceData.addVariable( presVar );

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

        Variable wstdVar = new Variable( DB_WSTD, dims, wstd );
        dbFields.setAttributes( wstdVar );
        surfaceData.addVariable( wstdVar );

        Variable sradVar = new Variable( DB_SRAD, dims, srad );
        dbFields.setAttributes( sradVar );
        surfaceData.addVariable( sradVar );

        Variable p15mVar = new Variable( DB_P15M, dims, p15m );
        dbFields.setAttributes( p15mVar );
        surfaceData.addVariable( p15mVar );

        Variable p24mVar = new Variable( DB_P24M, dims, p24m );
        dbFields.setAttributes( p24mVar );
        surfaceData.addVariable( p24mVar );

        response.put( FIDOMsgConst.KEY_DATA, surfaceData );
        response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );
      }
      else
      {
        response.warning( "No data RangeSurfaceRetriever.getLatestData ", null);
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

  class RangeSurfaceDataRecord
  {
    long dt;
    String site_code;
    double latitude;
    double longitude;
    int elevation;
    int site_datatype_id;
    double pres;
    double tmpc;
    double dwpc;
    double drct;
    double sped;
    double gums;
    double wstd;
    double srad;
    double p15m;
    double p24m;

    public RangeSurfaceDataRecord( ResultSet rs )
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
        pres = dbFields.getFieldScaledDouble( DB_PRES, rs );
        tmpc = dbFields.getFieldScaledDouble( DB_TMPC, rs );
        dwpc = dbFields.getFieldScaledDouble( DB_DWPC, rs );
        drct = dbFields.getFieldScaledDouble( DB_DRCT, rs );
        sped = dbFields.getFieldScaledDouble( DB_SPED, rs );
        gums = dbFields.getFieldScaledDouble( DB_GUMS, rs );
        wstd = dbFields.getFieldScaledDouble( DB_WSTD, rs );
        srad = dbFields.getFieldScaledDouble( DB_SRAD, rs );
        p15m = dbFields.getFieldScaledDouble( DB_P15M, rs );
        p24m = dbFields.getFieldScaledDouble( DB_P24M, rs );
      }
      catch( Throwable t )
      {
        Log.error( "Couldn't fill new RangeSurfaceDataRecord.", t );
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
        RangeSurfaceDataRecord surfaceRecord = new RangeSurfaceDataRecord( rs );
        RangeSurfaceDataRecord oldSurfaceRecord = (RangeSurfaceDataRecord)latestAvailable.get( surfaceRecord.site_code );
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
      double[] pres = new double[ rowCount ];  //
      double[] tmpc = new double[ rowCount ];  //temperature in Celsius
      double[] dwpc = new double[ rowCount ];  //Dew point in Celsius
      double[] drct = new double[ rowCount ];  //Wind Direction in degrees
      double[] sped = new double[ rowCount ];  //Wind Speed in m/s
      double[] gums = new double[ rowCount ];  //Wind gusts in m/s
      double[] wstd = new double[ rowCount ];
      double[] srad = new double[ rowCount ];
      double[] p15m = new double[ rowCount ];  //15 minute precip in mm
      double[] p24m = new double[ rowCount ];  //24 hour precip in mm

      Iterator iter = latestAvailable.keySet().iterator();
      int i = 0;
      while( iter.hasNext() )
      {
        //RangeSurfaceDataRecord surfaceRecord = (RangeSurfaceDataRecord)iter.next();
        String key = (String)iter.next();
        RangeSurfaceDataRecord surfaceRecord = (RangeSurfaceDataRecord)latestAvailable.get( key );
        dt[ i ] = surfaceRecord.dt;
        site_code[ i ] = surfaceRecord.site_code;
        latitude[ i ] = surfaceRecord.latitude;
        longitude[ i ] = surfaceRecord.longitude;
        elevation[ i ] = surfaceRecord.elevation;
        site_datatype_id[ i ] = surfaceRecord.site_datatype_id;
        pres[ i ] = surfaceRecord.pres;
        wstd[ i ] = surfaceRecord.wstd;
        srad[ i ] = surfaceRecord.srad;
        tmpc[ i ] = surfaceRecord.tmpc;
        dwpc[ i ] = surfaceRecord.dwpc;
        drct[ i ] = surfaceRecord.drct;
        sped[ i ] = surfaceRecord.sped;
        gums[ i ] = surfaceRecord.gums;
        p15m[ i ] = surfaceRecord.p15m;
        p24m[ i ] = surfaceRecord.p24m;

        i++;
      }

      DataSet surfaceData = makeDataSet( dt, site_code, latitude, longitude, elevation, site_datatype_id,
          pres, tmpc, dwpc, drct, sped, gums, wstd, srad, p15m, p24m );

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



