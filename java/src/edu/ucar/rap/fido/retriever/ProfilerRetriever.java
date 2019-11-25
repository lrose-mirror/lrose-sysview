// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:53:13 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  ProfilerRetriever
//
//  $Id: ProfilerRetriever.java,v 1.21 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.retriever;

import java.sql.ResultSet;
import java.sql.Statement;

import edu.ucar.rap.fido.data.Constraints;
import edu.ucar.rap.fido.data.Dimension;
import edu.ucar.rap.fido.data.Variable;
import edu.ucar.rap.fido.data.constraint.OrderByConstraint;
import edu.ucar.rap.fido.data.constraint.ValueConstraint;
import edu.ucar.rap.fido.data.DataSet;
import edu.ucar.rap.fido.db.DBFields;
import edu.ucar.rap.fido.db.IDBDataConst;
import edu.ucar.rap.fido.db.WxdbSetup;
import edu.ucar.rap.fido.msg.FIDOMsgConst;
import edu.ucar.rap.fido.server.ServerLog;
import edu.ucar.rap.msg.Msg;
import edu.ucar.rap.util.db.JDBC_Connection;
import edu.ucar.rap.util.time.CalendarWrapper;

/**
 *  This class retrieves profiler data from the database.
 */
public class ProfilerRetriever extends DBUpperAirRetriever
{
  private static final String DB_DATATYPE = "profiler";
  private static final String DB_DATATABLE = "profiler_meta";
  private static final String FIDO_DATATYPE = FIDOMsgConst.VALUE_DATA_TYPE_PROFILER;
  /** The profiler database tables. */
  private static final String [] DB_DATATABLES = { "profiler_meta", "temp_profiler_data", "wind_profiler_data" , "temp_profiler_data_qc", "wind_profiler_data_qc"};

  /** Unknown profiler data type. */
  private static final int TYPE_UNKNOWN = 0;
  /** Wind profiler data type. */
  private static final int TYPE_W       = 1;
  /** Temperature profiler data type. */
  private static final int TYPE_T       = 2;
  /** Temperature profiler data type. */
  private static final int TYPE_W_NIMA  = 3;
  /** Wind profiler data type. */
  private static final int TYPE_T_NIMA  = 4;

  /** Create a new ProfilerRetriever instance. */
  public ProfilerRetriever()
  {
    super( DB_DATATYPE, DB_DATATABLE, FIDO_DATATYPE );
    getRequiredConstraints().put( DB_SITE_CODE, ValueConstraint.class );
    getRequiredConstraints().put( DB_PROFILER_TYPE, ValueConstraint.class );
    setDBDataTables( DB_DATATABLES );
  }

  /**
   *  Get the profiler data requested, and
   *  put it in the response.
   */
  public void retrieve( Msg request, Msg response )
  {
    Constraints constraints = getConstraints( request, response );
    boolean constraintsOk = verifyConstraints( constraints, response );
    JDBC_Connection connection = null;
    ResultSet rs = null;
    ResultSet rsData = null;

    try
    {
      if( constraintsOk )
      {
        StringBuffer sql = new StringBuffer( "SELECT * from " + getDBDataTable() );
        buildQuery( constraints, sql );
        WxdbSetup dbSetup = (WxdbSetup)getDBSetup( constraints );
        ServerLog.debug( ServerLog.MODULE_RETRIEVER, "DBSetup: [" + dbSetup + "] Query string: " + sql );

        ValueConstraint stationId = (ValueConstraint)constraints.getConstraint( ValueConstraint.class, DB_SITE_CODE );

        String typeString = (String)((ValueConstraint)constraints.getConstraint( ValueConstraint.class, DB_PROFILER_TYPE )).getValue();
        int typeId = TYPE_UNKNOWN;
        if( typeString.equals( IDBDataConst.DB_PROFILER_TYPE_W ) )
        {
          typeId = TYPE_W;
        }
        else if( typeString.equals( IDBDataConst.DB_PROFILER_TYPE_T ) )
        {
          typeId = TYPE_T;
        }
        else if( typeString.equals( IDBDataConst.DB_PROFILER_TYPE_W_NIMA ) )
        {
          typeId = TYPE_W_NIMA;
        }
        else if( typeString.equals( IDBDataConst.DB_PROFILER_TYPE_T_NIMA ) )
        {
          typeId = TYPE_T_NIMA;
        }
        else
        {
          ServerLog.warning( ServerLog.MODULE_RETRIEVER, "Invalid profiler data type: " + typeString, null );
        }

        DBFields dbFields = DBFields.getInstance();

        connection = new JDBC_Connection( dbSetup );
        rs = null;
        int rowCount = 0;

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

        long []     dt = new long[ rowCount ];
        String []   site_code = new String[ rowCount ];
        double []   latitude = new double[ rowCount ];
        double []   longitude = new double[ rowCount ];
        int []      elevation = new int[ rowCount ];
        int []      site_datatype_id = new int[ rowCount ];
        String []   type = new String[ rowCount ];
        int [][]    selv = new int[ rowCount ][];
        double [][] drct = null;
        double [][] sped = null;
        double [][] tmpc = null;
        double [][] wwnd = null;

  //NIMA variables.
        double [][] T_uncorr     = null;
  int [][]    T_uncorr_qc  = null;
  double [][] T_corr       = null;
  int [][]    T_corr_qc    = null;
  int [][]    wwnd_qc      = null;
  double [][] T_best       = null;
  int [][]    T_best_qc    = null;
  double [][] uwnd         = null;
  int [][]    uwnd_qc      = null;
  double [][] vwnd         = null;
  int [][]    vwnd_qc      = null;

  if ( typeId == TYPE_W )
  {
    drct = new double[ rowCount ][];
    sped = new double[ rowCount ][];
  }
        else if( typeId == TYPE_T )
        {
          tmpc = new double[ rowCount ][];
          wwnd = new double[ rowCount ][];
        }
  else if ( typeId == TYPE_W_NIMA )
  {
    wwnd        = new double[ rowCount ][];
    wwnd_qc     = new int[ rowCount ][];
    uwnd        = new double[ rowCount ][];
    uwnd_qc     = new int[ rowCount ][];
    vwnd        = new double[ rowCount ][];
    vwnd_qc     = new int[ rowCount ][];
  }
  else if( typeId == TYPE_T_NIMA )
  {
    T_uncorr    = new double[ rowCount ][];
    T_uncorr_qc = new int[ rowCount ][];
    T_corr      = new double[ rowCount ][];
    T_corr_qc   = new int[ rowCount ][];
    wwnd        = new double[ rowCount ][];
    wwnd_qc     = new int[ rowCount ][];
    T_best      = new double[ rowCount ][];
    T_best_qc   = new int[ rowCount ][];
  }

        int i = 0;
        while( rs.next() )
        {
          CalendarWrapper cw = new CalendarWrapper( rs.getTimestamp( DB_TIMESTAMP ) );
          dt[ i ] = cw.getTime();
          site_code[ i ] = rs.getString( DB_SITE_CODE );
          latitude[ i ] = dbFields.getFieldScaledDouble( DB_LATITUDE, rs );
          longitude[ i ] = dbFields.getFieldScaledDouble( DB_LONGITUDE, rs );
          elevation[ i ] = rs.getInt( DB_ELEVATION );
          site_datatype_id[ i ] = rs.getInt( DB_SITE_DATATYPE_ID );
          type[ i ] = rs.getString( DB_PROFILER_TYPE );

          String table = null;
          if ( typeId == TYPE_W )
          {
            table = "wind_profiler_data";
          }
          else if ( typeId == TYPE_T )
          {
            table = "temp_profiler_data";
          }
    else if ( typeId == TYPE_W_NIMA )
    {
      table = "wind_profiler_data_qc";
    }
    else if( typeId == TYPE_T_NIMA )
    {
      table = "temp_profiler_data_qc";
    }

          StringBuffer sqlData = new StringBuffer( "SELECT * from " + table + " " );
          Constraints constraintsData = new Constraints();
          ValueConstraint dtConstraint = new ValueConstraint( DB_TIMESTAMP, cw );
          constraintsData.addConstraint( dtConstraint );
          OrderByConstraint selvConstraint = new OrderByConstraint( DB_SELV );
          constraintsData.addConstraint( selvConstraint );
          constraintsData.addConstraint( stationId );
          buildQuery( constraintsData, sqlData );

          int rowCountData = 0;
          Statement statementData = connection.createStatement();
          if( statementData.execute( sqlData.toString() ) )
          {
            rsData = statementData.getResultSet(); // KLUDGE to hack around lack of getNumRows()
            rsData.last();
            rowCountData = rsData.getRow();
            rsData.beforeFirst();
            if (rowCountData == -1)
            {
              rowCountData = 0;
            }
          }

          int [] selvData = new int[ rowCountData ];
          double [] drctData = null;
          double [] spedData = null;
          double [] tmpcData = null;
          double [] wwndData = null;

    //NIMA stuff.
    int [] wwnd_qcData     = null;
    double [] uwndData     = null;
    int [] uwnd_qcData     = null;
    double [] vwndData     = null;
    int [] vwnd_qcData     = null;
    double [] T_uncorrData = null;
    int [] T_uncorr_qcData = null;
    double [] T_corrData   = null;
    int [] T_corr_qcData   = null;
    double [] T_bestData   = null;
    int [] T_best_qcData   = null;

    if ( typeId == TYPE_W )
    {
      drctData = new double[ rowCountData ];
      spedData = new double[ rowCountData ];
    }
          else if( typeId == TYPE_T )
          {
            tmpcData = new double[ rowCountData ];
            wwndData = new double[ rowCountData ];
          }
    else if ( typeId == TYPE_W_NIMA )
    {
      wwndData    = new double[ rowCountData ];
      wwnd_qcData = new int[ rowCountData ];
      uwndData    = new double[ rowCountData ];
      uwnd_qcData = new int[ rowCountData ];
      vwndData    = new double[ rowCountData ];
      vwnd_qcData = new int[ rowCountData ];
    }
    else if ( typeId == TYPE_T_NIMA )
    {
      T_uncorrData    = new double[ rowCountData ];
      T_uncorr_qcData = new int[ rowCountData ];
      T_corrData      = new double[ rowCountData ];
      T_corr_qcData   = new int[ rowCountData ];
      wwndData        = new double[ rowCountData ];
      wwnd_qcData     = new int[ rowCountData ];
      T_bestData      = new double[ rowCountData ];
      T_best_qcData   = new int[ rowCountData ];
    }

          int j = 0;
          while( rsData.next() )
          {
            selvData[ j ] = rsData.getInt( DB_SELV );

      if( typeId == TYPE_W )
      {
        drctData[ j ] = dbFields.getFieldScaledDouble( DB_DRCT, rsData );
        spedData[ j ] = dbFields.getFieldScaledDouble( DB_SPED, rsData );
      }
            else if( typeId == TYPE_T )
            {
              tmpcData[ j ] = dbFields.getFieldScaledDouble( DB_TMPC, rsData );
              wwndData[ j ] = dbFields.getFieldScaledDouble( DB_WWND, rsData );
            }
      else if( typeId == TYPE_W_NIMA )
      {
//	      ResultSetMetaData rsmd = rs.getMetaData();
//	      for (int ii = 1; ii <= rsmd.getColumnCount(); ii++)
//	      {
//		String s = rsmd.getColumnName(ii);
//	      }

        wwndData[ j ]    = dbFields.getFieldScaledDouble( DB_WWND, rsData );
        wwnd_qcData[ j ] = rsData.getInt(DB_WWND_QC);
        uwndData[ j ]    = dbFields.getFieldScaledDouble( DB_UWND, rsData );
        uwnd_qcData[ j ] = rsData.getInt(DB_UWND_QC);
        vwndData[ j ]    = dbFields.getFieldScaledDouble( DB_VWND, rsData );
        vwnd_qcData[ j ] = rsData.getInt(DB_VWND_QC);
      }
      else if( typeId == TYPE_T_NIMA )
      {
        T_uncorrData[ j ]    = dbFields.getFieldScaledDouble( DB_T_UNCORR, rsData );
        T_uncorr_qcData[ j ] = rsData.getInt(DB_T_UNCORR_QC);
        T_corrData[ j ]      = dbFields.getFieldScaledDouble( DB_T_CORR, rsData );
        T_corr_qcData[ j ]   = rsData.getInt(DB_T_CORR_QC);
        wwndData[ j ]        = dbFields.getFieldScaledDouble( DB_WWND, rsData );
        wwnd_qcData[ j ]     = rsData.getInt(DB_WWND_QC);
        T_bestData[ j ]      = dbFields.getFieldScaledDouble( DB_T_BEST, rsData );
        T_best_qcData[ j ]   = rsData.getInt(DB_T_BEST_QC);
      }
            j++;
          }

          selv[ i ] = selvData;

    if ( typeId == TYPE_W )
    {
      drct[ i ] = drctData;
      sped[ i ] = spedData;
    }
          else if ( typeId == TYPE_T )
          {
            tmpc[ i ] = tmpcData;
            wwnd[ i ] = wwndData;
          }
    else if( typeId == TYPE_W_NIMA )
    {
      wwnd[ i ]    = wwndData;
      wwnd_qc[ i ] = wwnd_qcData;
      uwnd[ i ]    = uwndData;
      uwnd_qc[ i ] = uwnd_qcData;
      vwnd[ i ]    = vwndData;
      vwnd_qc[ i ] = vwnd_qcData;
    }
    else if( typeId == TYPE_T_NIMA )
    {
      T_uncorr[ i ]    = T_uncorrData;
      T_uncorr_qc[ i ] = T_uncorr_qcData;
      T_corr[ i ]      = T_corrData;
      T_corr_qc[ i ]   = T_corr_qcData;
      wwnd[ i ]        = wwndData;
      wwnd_qc[ i ]     = wwnd_qcData;
      T_best[ i ]      = T_bestData;
      T_best_qc[ i ]   = T_best_qcData;
    }
          i++;
        }

        connection.close();
        connection = null;

        Dimension dimTime = new Dimension( DIM_TIME, rowCount );
        Dimension dimHght = new Dimension( DIM_HGHT, Dimension.DIM_LEN_VARIABLE );
        Dimension[] dimsMeta = { dimTime };
        Dimension[] dimsData = { dimTime, dimHght };

        DataSet profilerData = new DataSet();
        profilerData.setDataType( FIDOMsgConst.VALUE_DATA_TYPE_PROFILER );
        profilerData.addDimension( dimTime );
        profilerData.addDimension( dimHght );

        Variable dtVar = new Variable( DB_TIMESTAMP, dimsMeta, dt );
        profilerData.addVariable( dtVar );
        Variable site_codeVar = new Variable( DB_SITE_CODE, dimsMeta, site_code );
        profilerData.addVariable( site_codeVar );
        Variable latitudeVar = new Variable( DB_LATITUDE, dimsMeta, latitude );
        dbFields.setAttributes( latitudeVar );
        profilerData.addVariable( latitudeVar );
        Variable longitudeVar = new Variable( DB_LONGITUDE, dimsMeta, longitude );
        dbFields.setAttributes( longitudeVar );
        profilerData.addVariable( longitudeVar );
        Variable elevationVar = new Variable( DB_ELEVATION, dimsMeta, elevation );
        dbFields.setAttributes( elevationVar );
        profilerData.addVariable( elevationVar );
        Variable site_datatype_idVar = new Variable( DB_SITE_DATATYPE_ID, dimsMeta,  site_datatype_id );
        profilerData.addVariable( site_datatype_idVar );

        Variable selvVar = new Variable( DB_SELV, dimsData, selv );
        dbFields.setAttributes( selvVar );
        profilerData.addVariable( selvVar );

        if ( typeId == TYPE_W )
        {
          Variable drctVar = new Variable( DB_DRCT, dimsData, drct );
          dbFields.setAttributes( drctVar );
          profilerData.addVariable( drctVar );
          Variable spedVar = new Variable( DB_SPED, dimsData, sped );
          dbFields.setAttributes( spedVar );
          profilerData.addVariable( spedVar );
        }
  else if( typeId == TYPE_T )
  {
    Variable tmpcVar = new Variable( DB_TMPC, dimsData, tmpc );
    dbFields.setAttributes( tmpcVar );
    profilerData.addVariable( tmpcVar );
    Variable wwndVar = new Variable( DB_WWND, dimsData, wwnd );
    dbFields.setAttributes( wwndVar );
    profilerData.addVariable( wwndVar );
  }
  else if ( typeId == TYPE_W_NIMA )
  {
    Variable wwndVar = new Variable( DB_WWND, dimsData, wwnd );
    dbFields.setAttributes( wwndVar );
    profilerData.addVariable( wwndVar );

    Variable uwndVar = new Variable( DB_UWND, dimsData, uwnd );
    dbFields.setAttributes( uwndVar );
    profilerData.addVariable( uwndVar );

    Variable vwndVar = new Variable( DB_VWND, dimsData, vwnd );
    dbFields.setAttributes( vwndVar );
    profilerData.addVariable( vwndVar );

    Variable wwndqcVar = new Variable( DB_WWND_QC, dimsData, wwnd_qc );
    dbFields.setAttributes( wwndqcVar );
    profilerData.addVariable( wwndqcVar );

    Variable uwndqcVar = new Variable( DB_UWND_QC, dimsData, uwnd_qc );
    dbFields.setAttributes( uwndqcVar );
    profilerData.addVariable( uwndqcVar );

    Variable vwndqcVar = new Variable( DB_VWND_QC, dimsData, vwnd_qc );
    dbFields.setAttributes( vwndqcVar );
    profilerData.addVariable( vwndqcVar );
  }
  else if( typeId == TYPE_T_NIMA )
  {

    Variable T_uncorrVar = new Variable( DB_T_UNCORR, dimsData, T_uncorr );
    dbFields.setAttributes( T_uncorrVar );
    profilerData.addVariable( T_uncorrVar );

    Variable T_corrVar = new Variable( DB_T_CORR, dimsData, T_corr );
    dbFields.setAttributes( T_corrVar );
    profilerData.addVariable( T_corrVar );

    Variable wwndVar = new Variable( DB_WWND, dimsData, wwnd );
    dbFields.setAttributes( wwndVar );
    profilerData.addVariable( wwndVar );

    Variable T_bestVar = new Variable( DB_T_BEST, dimsData, T_best );
    dbFields.setAttributes( T_bestVar );
    profilerData.addVariable( T_bestVar );

    Variable T_uncorrqcVar = new Variable( DB_T_UNCORR_QC, dimsData, T_uncorr_qc );
    dbFields.setAttributes( T_uncorrqcVar );
    profilerData.addVariable( T_uncorrqcVar );

    Variable T_corrqcVar = new Variable( DB_T_CORR_QC, dimsData, T_corr_qc );
    dbFields.setAttributes( T_corrqcVar );
    profilerData.addVariable( T_corrqcVar );

    Variable wwndqcVar = new Variable( DB_WWND_QC, dimsData, wwnd_qc );
    dbFields.setAttributes( wwndqcVar );
    profilerData.addVariable( wwndqcVar );

    Variable T_bestqcVar = new Variable( DB_T_BEST_QC, dimsData, T_best_qc );
    dbFields.setAttributes( T_bestqcVar );
    profilerData.addVariable( T_bestqcVar );
  }

        response.put( FIDOMsgConst.KEY_DATA, profilerData );
        response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );

      }
      else
      {
        response.error( "Could not retrieve data, missing required constraints ", null );
      }
    }
    catch( Throwable t )
    {
      ServerLog.error( ServerLog.MODULE_RETRIEVER, "Error retrieving data: " + getFIDODataType(), t );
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


