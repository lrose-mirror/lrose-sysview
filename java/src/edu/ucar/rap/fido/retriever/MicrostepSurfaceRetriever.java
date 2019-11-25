// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:53:5 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  MicrostepSurfaceRetriever
//
//
package edu.ucar.rap.fido.retriever;

import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import edu.ucar.rap.fido.data.Constraints;
import edu.ucar.rap.fido.data.Dimension;
import edu.ucar.rap.fido.data.Variable;
import edu.ucar.rap.fido.data.constraint.ConstraintType;
import edu.ucar.rap.fido.data.constraint.DataConstraint;
import edu.ucar.rap.fido.data.constraint.ValueConstraint;
import edu.ucar.rap.fido.data.DataSet;
import edu.ucar.rap.fido.db.DBFields;
import edu.ucar.rap.fido.db.IDBDataConst;
import edu.ucar.rap.fido.db.WxdbSetup;
import edu.ucar.rap.fido.msg.FIDOMsgConst;
import edu.ucar.rap.fido.server.ServerLog;
import edu.ucar.rap.msg.Msg;
import edu.ucar.rap.util.db.JDBC_Connection;
import edu.ucar.rap.util.log.Log;
import edu.ucar.rap.util.time.CalendarWrapper;

public class MicrostepSurfaceRetriever extends DBSiteRetriever implements ILatestDataRetriever, ILatestAvailableDataRetriever
{
  private static final String DB_DATATYPE = "microstep"; //Need to put this into wxdb_datatype - table
  private static final String DB_DATATABLE = "mis_surface_data";
  private static final String DB_SITELOCATIONTABLE = "site_location";
  private static final String FIDO_DATATYPE = FIDOMsgConst.VALUE_DATA_TYPE_MICROSTEPSURFACE;

  private Map locations = new HashMap();

  public static final String DB_TMPC = "mis_tmpc";

  /**
   *  Create a new MicrostepSurfaceRetriever instance.
   */
  public MicrostepSurfaceRetriever()
  {
    super( DB_DATATYPE, DB_DATATABLE, FIDO_DATATYPE );
    getRequiredConstraints().put( DB_SITE_CODE, ValueConstraint.class );
    getSiteDesc();
  }


  protected DataSet makeDataSet( long [] dt,
                                 String [] siteCode,
                                 //String [] siteDesc,
                                 double[] latitude,
                                 double[] longitude,
                                 int[] elevation,
                                 int[] siteDatatypeId,
                                 double[] sped,
                                 double[] drct,
                                 double[] tmpc,
                                 double[] relh,
                                 double[] p15m,
                                 double[] srad,
                                 double[] pres,
                                 double[] smo1, //need to define in wxdb_fields
                                 double[] smo2, //need to define in wxdb_fields
                                 double[] smo3, //need to define in wxdb_fields
                                 double[] smo4, //need to define in wxdb_fields
                                 double[] stmc, //need to define in wxdb_fields
                                 double[] p24m )
  {
    DBFields dbFields = DBFields.getInstance();
    int rowCount = dt.length;

    Dimension index = new Dimension( DIM_INDEX, rowCount );
    Dimension[] dims = { index };
    DataSet surfaceData = new DataSet();

    surfaceData.setDataType( FIDOMsgConst.VALUE_DATA_TYPE_MICROSTEPSURFACE );
    surfaceData.addDimension( index );

    Variable dtVar = new Variable( DB_TIMESTAMP, dims, dt );
    surfaceData.addVariable( dtVar );

    Variable site_codeVar = new Variable( DB_SITE_CODE, dims, siteCode );
    surfaceData.addVariable( site_codeVar );

    if ( locations!=null )
    {
      String[] siteDesc = getSiteDescArray (siteCode);
      Variable site_descVar = new Variable( DB_SITE_DESC, dims, siteDesc );
      surfaceData.addVariable( site_descVar );
    }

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

    Variable spedVar = new Variable( DB_SPED, dims, sped );
    dbFields.setAttributes( spedVar );
    surfaceData.addVariable( spedVar );

    Variable drctVar = new Variable( DB_DRCT, dims, drct );
    dbFields.setAttributes( drctVar );
    surfaceData.addVariable( drctVar );

    Variable tmpcVar = new Variable( DB_TMPC, dims, tmpc );
    dbFields.setAttributes( tmpcVar );
    surfaceData.addVariable( tmpcVar );

    Variable relhVar = new Variable( DB_RELH, dims, relh );
    dbFields.setAttributes( relhVar );
    surfaceData.addVariable( relhVar );

    Variable p15mVar = new Variable( DB_P15M, dims, p15m );
    dbFields.setAttributes( p15mVar );
    surfaceData.addVariable( p15mVar );

    Variable sradVar = new Variable( DB_SRAD, dims, srad );
    dbFields.setAttributes( sradVar );
    surfaceData.addVariable( sradVar );

    Variable presVar = new Variable( DB_PRES, dims, pres );
    dbFields.setAttributes( presVar );
    surfaceData.addVariable( presVar );

    Variable smo1Var = new Variable( DB_SMO1, dims, smo1 );
    dbFields.setAttributes( smo1Var );
    surfaceData.addVariable( smo1Var );

    Variable smo2Var = new Variable( DB_SMO2, dims, smo2 );
    dbFields.setAttributes( smo2Var );
    surfaceData.addVariable( smo2Var );

    Variable smo3Var = new Variable( DB_SMO3, dims, smo3 );
    dbFields.setAttributes( smo3Var );
    surfaceData.addVariable( smo3Var );

    Variable smo4Var = new Variable( DB_SMO4, dims, smo4 );
    dbFields.setAttributes( smo4Var );
    surfaceData.addVariable( smo4Var );

    Variable stmcVar = new Variable( DB_STMC, dims, stmc );
    dbFields.setAttributes( stmcVar );
    surfaceData.addVariable( stmcVar );

    Variable p24mVar = new Variable( DB_P24M, dims, p24m );
    dbFields.setAttributes( p24mVar );
    surfaceData.addVariable( p24mVar );

    return surfaceData;
  }

  /**
   *  Get the microstep surface data requested, and
   *  put it in the response.
   */
  public void retrieve( Msg request, Msg response )
  {
    //System.out.println ("RETRIEVE");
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
        double[] sped = new double[ rowCount ];
        double[] drct = new double[ rowCount ];
        double[] tmpc = new double[ rowCount ];
        double[] relh = new double[ rowCount ];
        double[] p15m = new double[ rowCount ];
        double[] srad = new double[ rowCount ];
        double[] pres = new double[ rowCount ];
        double[] smo1 = new double[ rowCount ];
        double[] smo2 = new double[ rowCount ];
        double[] smo3 = new double[ rowCount ];
        double[] smo4 = new double[ rowCount ];
        double[] stmc = new double[ rowCount ];
        double[] p24m = new double[ rowCount ];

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
          sped[ i ] = dbFields.getFieldScaledDouble( DB_SPED, rs );
          drct[ i ] = dbFields.getFieldScaledDouble( DB_DRCT, rs );
          tmpc[ i ] = dbFields.getFieldScaledDouble( DB_TMPC, rs );
          relh[ i ] = dbFields.getFieldScaledDouble( DB_RELH, rs );
          p15m[ i ] = dbFields.getFieldScaledDouble( DB_P15M, rs );
          srad[ i ] = dbFields.getFieldScaledDouble( DB_SRAD, rs );
          pres[ i ] = dbFields.getFieldScaledDouble( DB_PRES, rs );
          smo1[ i ] = dbFields.getFieldScaledDouble( DB_SMO1, rs );
          smo2[ i ] = dbFields.getFieldScaledDouble( DB_SMO2, rs );
          smo3[ i ] = dbFields.getFieldScaledDouble( DB_SMO3, rs );
          smo4[ i ] = dbFields.getFieldScaledDouble( DB_SMO4, rs );
          stmc[ i ] = dbFields.getFieldScaledDouble( DB_STMC, rs );
          p24m[ i ] = dbFields.getFieldScaledDouble( DB_P24M, rs );

          i++;
        }

        //connection.commitTransaction();
        connection.close();
        connection = null;

        DataSet surfaceData = makeDataSet( dt, site_code, latitude, longitude, elevation, site_datatype_id,
                                           sped,
                                           drct,
                                           tmpc,
                                           relh,
                                           p15m,
                                           srad,
                                           pres,
                                           smo1,
                                           smo2,
                                           smo3,
                                           smo4,
                                           stmc,
                                           p24m);

        response.put( FIDOMsgConst.KEY_DATA, surfaceData );
        response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );
        //System.out.println ("RETRIEVE RETURNING");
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


  public void retrieveForTesting( Msg request, Msg response, String whereClause )
  {

    boolean constraintsOk =  true; //verifyConstraints( constraints, response );
    JDBC_Connection connection = null;
    ResultSet rs = null;

    try
    {
      if( constraintsOk )
      {
        StringBuffer sql = new StringBuffer( "SELECT * from " + getDBDataTable() );
        sql.append(" ").append(whereClause);

        WxdbSetup dbSetup = new WxdbSetup();
        connection = new JDBC_Connection( dbSetup );
        rs = null;
        int rowCount = 0;
        DBFields dbFields = DBFields.getInstance();

        Statement statement = connection.createStatement();

        System.out.println("EXECUTING: " + sql.toString());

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
        double[] sped = new double[ rowCount ];
        double[] drct = new double[ rowCount ];
        double[] tmpc = new double[ rowCount ];
        double[] relh = new double[ rowCount ];
        double[] p15m = new double[ rowCount ];
        double[] srad = new double[ rowCount ];
        double[] pres = new double[ rowCount ];
        double[] smo1 = new double[ rowCount ];
        double[] smo2 = new double[ rowCount ];
        double[] smo3 = new double[ rowCount ];
        double[] smo4 = new double[ rowCount ];
        double[] stmc = new double[ rowCount ];
        double[] p24m = new double[ rowCount ];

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
          sped[ i ] = dbFields.getFieldScaledDouble( DB_SPED, rs );
          drct[ i ] = dbFields.getFieldScaledDouble( DB_DRCT, rs );
          tmpc[ i ] = dbFields.getFieldScaledDouble( DB_TMPC, rs );
          relh[ i ] = dbFields.getFieldScaledDouble( DB_RELH, rs );
          p15m[ i ] = dbFields.getFieldScaledDouble( DB_P15M, rs );
          srad[ i ] = dbFields.getFieldScaledDouble( DB_SRAD, rs );
          pres[ i ] = dbFields.getFieldScaledDouble( DB_PRES, rs );
          smo1[ i ] = dbFields.getFieldScaledDouble( DB_SMO1, rs );
          smo2[ i ] = dbFields.getFieldScaledDouble( DB_SMO2, rs );
          smo3[ i ] = dbFields.getFieldScaledDouble( DB_SMO3, rs );
          smo4[ i ] = dbFields.getFieldScaledDouble( DB_SMO4, rs );
          stmc[ i ] = dbFields.getFieldScaledDouble( DB_STMC, rs );
          p24m[ i ] = dbFields.getFieldScaledDouble( DB_P24M, rs );

          i++;
        }

        //connection.commitTransaction();
        connection.close();
        connection = null;

        DataSet surfaceData = makeDataSet( dt, site_code, latitude, longitude, elevation, site_datatype_id,
                                           sped,
                                           drct,
                                           tmpc,
                                           relh,
                                           p15m,
                                           srad,
                                           pres,
                                           smo1,
                                           smo2,
                                           smo3,
                                           smo4,
                                           stmc,
                                           p24m);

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
    //System.out.println ("GETLATESTDATA");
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
        double[] sped = new double[ rowCount ];
        double[] drct = new double[ rowCount ];
        double[] tmpc = new double[ rowCount ];
        double[] relh = new double[ rowCount ];
        double[] p15m = new double[ rowCount ];
        double[] srad = new double[ rowCount ];
        double[] pres = new double[ rowCount ];
        double[] smo1 = new double[ rowCount ];
        double[] smo2 = new double[ rowCount ];
        double[] smo3 = new double[ rowCount ];
        double[] smo4 = new double[ rowCount ];
        double[] stmc = new double[ rowCount ];
        double[] p24m = new double[ rowCount ];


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
          sped[ i ] = dbFields.getFieldScaledDouble( DB_SPED, rs );
          drct[ i ] = dbFields.getFieldScaledDouble( DB_DRCT, rs );
          tmpc[ i ] = dbFields.getFieldScaledDouble( DB_TMPC, rs );
          relh[ i ] = dbFields.getFieldScaledDouble( DB_RELH, rs );
          p15m[ i ] = dbFields.getFieldScaledDouble( DB_P15M, rs );
          srad[ i ] = dbFields.getFieldScaledDouble( DB_SRAD, rs );
          pres[ i ] = dbFields.getFieldScaledDouble( DB_PRES, rs );
          smo1[ i ] = dbFields.getFieldScaledDouble( DB_SMO1, rs );
          smo2[ i ] = dbFields.getFieldScaledDouble( DB_SMO2, rs );
          smo3[ i ] = dbFields.getFieldScaledDouble( DB_SMO3, rs );
          smo4[ i ] = dbFields.getFieldScaledDouble( DB_SMO4, rs );
          stmc[ i ] = dbFields.getFieldScaledDouble( DB_STMC, rs );
          p24m[ i ] = dbFields.getFieldScaledDouble( DB_P24M, rs );

          i++;
        }

        //connection.commitTransaction();
        connection.close();
        connection = null;

        DataSet surfaceData = makeDataSet( dt, site_code, latitude, longitude, elevation, site_datatype_id,
                                           sped,
                                           drct,
                                           tmpc,
                                           relh,
                                           p15m,
                                           srad,
                                           pres,
                                           smo1,
                                           smo2,
                                           smo3,
                                           smo4,
                                           stmc,
                                           p24m);

        response.put( FIDOMsgConst.KEY_DATA, surfaceData );
        response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );
        //System.out.println ("GETLATESTDATA RETURNING");
      }
      else
      {
        response.warning( "No data MicrostepSurfaceRetriever.getLatestData ", null);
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

  class MicrostepSurfaceDataRecord
  {
    long dt;
    String site_code;
    //String   siteDesc;
    double  latitude;
    double  longitude;
    int  elevation;
    int  site_datatype_id;
    double  sped;
    double  drct;
    double  tmpc;
    double  relh;
    double  p15m;
    double  srad;
    double  pres;
    double  smo1; //need to define in wxdb_fields
    double  smo2; //need to define in wxdb_fields
    double  smo3; //need to define in wxdb_fields
    double  smo4; //need to define in wxdb_fields
    double  stmc; //need to define in wxdb_fields
    double  p24m;

    public MicrostepSurfaceDataRecord( ResultSet rs )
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
        sped = dbFields.getFieldScaledDouble( DB_SPED, rs );
        drct = dbFields.getFieldScaledDouble( DB_DRCT, rs );
        tmpc = dbFields.getFieldScaledDouble( DB_TMPC, rs );
        relh = dbFields.getFieldScaledDouble( DB_RELH, rs );
        p15m = dbFields.getFieldScaledDouble( DB_P15M, rs );
        srad = dbFields.getFieldScaledDouble( DB_SRAD, rs );
        pres = dbFields.getFieldScaledDouble( DB_PRES, rs );
        smo1 = dbFields.getFieldScaledDouble( DB_SMO1, rs );
        smo2 = dbFields.getFieldScaledDouble( DB_SMO2, rs );
        smo3 = dbFields.getFieldScaledDouble( DB_SMO3, rs );
        smo4 = dbFields.getFieldScaledDouble( DB_SMO4, rs );
        stmc = dbFields.getFieldScaledDouble( DB_STMC, rs );
        p24m = dbFields.getFieldScaledDouble( DB_P24M, rs );

      }
      catch( Throwable t )
      {
        Log.error( "Couldn't fill new MicrostepSurfaceDataRecord.", t );
      }
    }
  }


  /**
   *  Get the latest surface data.
   */
  public void getLatestAvailableData( Msg request, Msg response )
  {
    //System.out.println ("GETLATESTAVAILABLEDATA");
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
        MicrostepSurfaceDataRecord surfaceRecord = new MicrostepSurfaceDataRecord( rs );
        MicrostepSurfaceDataRecord oldSurfaceRecord = (MicrostepSurfaceDataRecord)latestAvailable.get( surfaceRecord.site_code );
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
      double[] sped = new double[ rowCount ];
      double[] drct = new double[ rowCount ];
      double[] tmpc = new double[ rowCount ];
      double[] relh = new double[ rowCount ];
      double[] p15m = new double[ rowCount ];
      double[] srad = new double[ rowCount ];
      double[] pres = new double[ rowCount ];
      double[] smo1 = new double[ rowCount ];
      double[] smo2 = new double[ rowCount ];
      double[] smo3 = new double[ rowCount ];
      double[] smo4 = new double[ rowCount ];
      double[] stmc = new double[ rowCount ];
      double[] p24m = new double[ rowCount ];

      Iterator iter = latestAvailable.keySet().iterator();
      int i = 0;

      while( iter.hasNext() )
      {
        String key = (String)iter.next();
        MicrostepSurfaceDataRecord surfaceRecord = (MicrostepSurfaceDataRecord)latestAvailable.get( key );
        dt[ i ] = surfaceRecord.dt;
        site_code[ i ] = surfaceRecord.site_code;
        latitude[ i ] = surfaceRecord.latitude;
        longitude[ i ] = surfaceRecord.longitude;
        elevation[ i ] = surfaceRecord.elevation;
        site_datatype_id[ i ] = surfaceRecord.site_datatype_id;

        sped[ i ] = surfaceRecord.sped;
        drct[ i ] = surfaceRecord.drct;
        tmpc[ i ] = surfaceRecord.tmpc;
        relh[ i ] = surfaceRecord.relh;
        p15m[ i ] = surfaceRecord.p15m;
        srad[ i ] = surfaceRecord.srad;
        pres[ i ] = surfaceRecord.pres;
        smo1[ i ] = surfaceRecord.smo1;
        smo2[ i ] = surfaceRecord.smo2;
        smo3[ i ] = surfaceRecord.smo3;
        smo4[ i ] = surfaceRecord.smo4;
        stmc[ i ] = surfaceRecord.stmc;
        p24m[ i ] = surfaceRecord.p24m;
        i++;
      }

      DataSet surfaceData = makeDataSet( dt, site_code, latitude, longitude, elevation, site_datatype_id,
                                         sped,
                                         drct,
                                         tmpc,
                                         relh,
                                         p15m,
                                         srad,
                                         pres,
                                         smo1,
                                         smo2,
                                         smo3,
                                         smo4,
                                         stmc,
                                         p24m);


      response.put( FIDOMsgConst.KEY_DATA, surfaceData );
      response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );
      double[] ret = (double[])surfaceData.findVariable( IDBDataConst.DB_LATITUDE ).getData();
      //System.out.println ("GETLATESTAVAILABLEDATA returning: "+ret[0]);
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

  private void getSiteDesc()
  {
    JDBC_Connection connection = null;
    ResultSet rs = null;
    Statement statement = null;
    try
    {
      DBFields dbFields = DBFields.getInstance();

      StringBuffer sql = new StringBuffer( "SELECT * from " + DB_SITELOCATIONTABLE );
      sql.append(" where ").append(MicrostepSurfaceRetriever.DB_SITE_TYPE).append(" = '").append(DB_DATATYPE).append("'");

      WxdbSetup dbSetup = new WxdbSetup();
      connection = new JDBC_Connection( dbSetup );
      rs = null;
      int rowCount = 0;

      statement = connection.createStatement();

      SiteLocation locData = null;
      if( statement.execute( sql.toString() ) )
      {
        rs = statement.getResultSet();

        Integer temp = null;
        String site_code = null;
        double current_latitude = 0;
        double current_longitude = 0;
        int current_elevation = 0;
        int wmo_code = 0;
        String site_desc = null;
        String site_state = null;
        String site_cntry = null;
        while (rs.next())
        {
          site_code = rs.getString(DB_SITE_CODE); //1
          //current_latitude =dbFields.getFieldScaledDouble( "current_latitude", rs ); //2
          //current_longitude = dbFields.getFieldScaledDouble("current_longitude" , rs ); //3
          //current_elevation = rs.getInt(4); //4
          wmo_code = rs.getInt(DB_WMO_CODE);
          site_desc = rs.getString(DB_SITE_DESC);
          site_state = rs.getString(DB_SITE_STATE);
          site_cntry = rs.getString(DB_SITE_CNTRY);

          locations.put(site_code, new SiteLocation(site_code,wmo_code,site_desc,site_state,site_cntry));
        }
     }

    }
    catch( Throwable t )
    {
      ServerLog.error( ServerLog.MODULE_RETRIEVER,"Error retrieving site descriptions", t);
    }
    finally
    {
      try
      {
        if( rs != null ) rs.close();
      }
      catch( Throwable t )
      {
        ServerLog.error( ServerLog.MODULE_RETRIEVER,"Error when closing resultset", t);
      }
      try
      {
        if( statement != null ) statement.close();
      }
      catch( Throwable t )
      {
        ServerLog.error( ServerLog.MODULE_RETRIEVER,"Error when closing statement", t);
      }
      try
      {
        if( connection != null ) connection.close();
      }
      catch( Throwable t )
      {
        ServerLog.error( ServerLog.MODULE_RETRIEVER,"Error when closing connection", t);
      }
    }
  }

  private String[] getSiteDescArray (String[] siteCode)
  {
    if (siteCode == null || siteCode.length == 0)
      return null;

    if (locations == null || locations.size() == 0)
      return null;

    String[] ret = new String [siteCode.length];

    for (int i=0; i < siteCode.length; i++)
    {
      if (locations.get(siteCode[i]) != null)
        ret[i] = ( (SiteLocation) locations.get(siteCode[i])).site_desc;
      else
        ret[i]="";
    }

    return ret;
  }

  class SiteLocation
  {
    String site_code;
    int wmo_code;
    String site_desc;
    String site_state;
    String site_cntry;

    SiteLocation (String site_code,
                  int wmo_code,
                  String site_desc,
                  String site_state,
                  String site_cntry)
    {
      this.site_code = site_code;
      this.wmo_code = wmo_code;
      this.site_desc = site_desc;
      this.site_state = site_state;
      this.site_cntry = site_cntry;
    }
  }

}


