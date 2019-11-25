// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:53:0 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  PseudoProfilerRetriever
//
//  $Id: PseudoProfilerRetriever.java,v 1.16 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.retriever;

import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Iterator;

import edu.ucar.rap.fido.data.Constraints;
import edu.ucar.rap.fido.data.Dimension;
import edu.ucar.rap.fido.data.Variable;
import edu.ucar.rap.fido.data.constraint.DataConstraint;
import edu.ucar.rap.fido.data.constraint.OrderByConstraint;
import edu.ucar.rap.fido.data.constraint.ValueConstraint;
import edu.ucar.rap.fido.data.DataSet;
import edu.ucar.rap.fido.db.DBFields;
import edu.ucar.rap.fido.db.WxdbSetup;
import edu.ucar.rap.fido.db.constraint.DBConstraint;
import edu.ucar.rap.fido.db.constraint.DBConstraintFactory;
import edu.ucar.rap.fido.msg.FIDOMsgConst;
import edu.ucar.rap.fido.server.ServerLog;
import edu.ucar.rap.msg.Msg;
import edu.ucar.rap.util.db.JDBC_Connection;
import edu.ucar.rap.util.time.CalendarWrapper;

/**
 *  This class retrieves pseudo profiler data from the database.
 */
public class PseudoProfilerRetriever extends DBUpperAirRetriever
{
  private static final String DB_DATATYPE = null;
  private static final String DB_DATATABLE = "pseudo_profiler_meta";
  private static final String FIDO_DATATYPE = FIDOMsgConst.VALUE_DATA_TYPE_PSEUDO_PROFILER;
  /** The pseudo-profiler database tables. */
  private static final String [] DB_DATATABLES = { "pseudo_profiler_meta", "pseudo_temp_profiler_data", "pseudo_wind_profiler_data" };

  /** Unknown profiler data type. */
  private static final int TYPE_UNKNOWN = 0;
  /** Wind profiler data type. */
  private static final int TYPE_W = 1;
  /** Temperature profiler data type. */
  private static final int TYPE_T = 2;

  /** Create a new PseudoProfilerRetriever instance. */
  public PseudoProfilerRetriever()
  {
    super( DB_DATATYPE, DB_DATATABLE, FIDO_DATATYPE );
    getRequiredConstraints().put( DB_SITE_CODE, ValueConstraint.class );
    getRequiredConstraints().put( DB_PROFILER_TYPE, ValueConstraint.class );
    setDBDataTables( DB_DATATABLES );
  }

  /**
   *  Get the pseudo profiler data requested, and
   *  put it in the response.
   */
  public void retrieve( Msg request, Msg response )
  {
    Constraints constraints = getConstraints( request, response );
    boolean constraintsOk = verifyConstraints( constraints, response );
    JDBC_Connection connection  = null;
    ResultSet rs = null;

    try
    {
      if( constraintsOk )
      {
        StringBuffer sql = new StringBuffer( "SELECT * from " + getDBDataTable() );
        buildQuery( constraints, sql );
        WxdbSetup dbSetup = (WxdbSetup)getDBSetup( constraints );

        ValueConstraint stationId = (ValueConstraint)constraints.getConstraint( ValueConstraint.class, DB_SITE_CODE );

        String typeString = (String)((ValueConstraint)constraints.getConstraint( ValueConstraint.class, DB_PROFILER_TYPE )).getValue();
        int typeId = TYPE_UNKNOWN;
        if( typeString.equals( DB_PROFILER_TYPE_W ) )
        {
          typeId = TYPE_W;
        }
        else if( typeString.equals( DB_PROFILER_TYPE_T ) )
        {
          typeId = TYPE_T;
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

        long [] dt = new long[ rowCount ];
        String [] siteCode = new String[ rowCount ];
        int [] runtime = new int[ rowCount ];
        double [] latitude = new double[ rowCount ];
        double [] longitude = new double[ rowCount ];
        int [] elevation = new int[ rowCount ];
        int [] siteDatatypeId = new int[ rowCount ];
        String [] type = new String[ rowCount ];
        int [][] selv = new int[ rowCount ][];
        double [][] drct = null;
        double [][] sped = null;
        double [][] tmpc = null;
        double [][] wwnd = null;

        if( typeId == TYPE_T )
        {
          tmpc = new double[ rowCount ][];
          wwnd = new double[ rowCount ][];
        }
        else
        {
          drct = new double[ rowCount ][];
          sped = new double[ rowCount ][];
        }

        int i = 0;
        while( rs.next() )
        {
          CalendarWrapper cw = new CalendarWrapper( rs.getTimestamp( DB_TIMESTAMP ) );
          dt[ i ] = cw.getTime();
          siteCode[ i ] = rs.getString( DB_SITE_CODE );
          runtime[ i ] = rs.getInt( DB_RUNTIME );
          latitude[ i ] = dbFields.getFieldScaledDouble( DB_LATITUDE, rs );
          longitude[ i ] = dbFields.getFieldScaledDouble( DB_LONGITUDE, rs );
          elevation[ i ] = rs.getInt( DB_ELEVATION );
          siteDatatypeId[ i ] = rs.getInt( DB_SITE_DATATYPE_ID );
          type[ i ] = rs.getString( DB_PROFILER_TYPE );

          String table = null;
          if( typeId == TYPE_T )
          {
            table = "pseudo_temp_profiler_data";
          }
          else
          {
            table = "pseudo_wind_profiler_data";
          }

          StringBuffer sqlData = new StringBuffer( "SELECT * from " + table + " " );
          Constraints constraintsData = new Constraints();
          ValueConstraint dtConstraint = new ValueConstraint( DB_TIMESTAMP, cw );
          constraintsData.addConstraint( dtConstraint );
          ValueConstraint runtimeConstraint = new ValueConstraint( DB_RUNTIME, new Integer( runtime[ i ] ) );
          constraintsData.addConstraint( runtimeConstraint );
          OrderByConstraint selvConstraint = new OrderByConstraint( DB_SELV );
          constraintsData.addConstraint( selvConstraint );
          constraintsData.addConstraint( stationId );
          buildQuery( constraintsData, sqlData );

          int rowCountData = 0;
          ResultSet rsData = null;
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

          if( typeId == TYPE_T )
          {
            tmpcData = new double[ rowCountData ];
            wwndData = new double[ rowCountData ];
          }
          else
          {
            drctData = new double[ rowCountData ];
            spedData = new double[ rowCountData ];
          }

          int j = 0;
          while( rsData.next() )
          {
            selvData[ j ] = rsData.getInt( DB_SELV );

            if( typeId == TYPE_T )
            {
              tmpcData[ j ] = dbFields.getFieldScaledDouble( DB_TMPC, rsData );
              wwndData[ j ] = dbFields.getFieldScaledDouble( DB_WWND, rsData );
            }
            else
            {
              drctData[ j ] = dbFields.getFieldScaledDouble( DB_DRCT, rsData );
              spedData[ j ] = dbFields.getFieldScaledDouble( DB_SPED, rsData );
            }

            j++;
          }

          selv[ i ] = selvData;

          if( typeId == TYPE_T )
          {
            tmpc[ i ] = tmpcData;
            wwnd[ i ] = wwndData;
          }
          else
          {
            drct[ i ] = drctData;
            sped[ i ] = spedData;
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
        profilerData.setDataType( FIDOMsgConst.VALUE_DATA_TYPE_PSEUDO_PROFILER );
        profilerData.addDimension( dimTime );
        profilerData.addDimension( dimHght );

        Variable dtVar = new Variable( DB_TIMESTAMP, dimsMeta, dt );
        profilerData.addVariable( dtVar );
        Variable siteCodeVar = new Variable( DB_SITE_CODE, dimsMeta, siteCode );
        profilerData.addVariable( siteCodeVar );
        Variable runtimeVar = new Variable( DB_RUNTIME, dimsMeta, runtime );
        profilerData.addVariable( runtimeVar );
        Variable latitudeVar = new Variable( DB_LATITUDE, dimsMeta, latitude );
        dbFields.setAttributes( latitudeVar );
        profilerData.addVariable( latitudeVar );
        Variable longitudeVar = new Variable( DB_LONGITUDE, dimsMeta, longitude );
        dbFields.setAttributes( longitudeVar );
        profilerData.addVariable( longitudeVar );
        Variable elevationVar = new Variable( DB_ELEVATION, dimsMeta, elevation );
        dbFields.setAttributes( elevationVar );
        profilerData.addVariable( elevationVar );
        Variable siteDatatypeIdVar = new Variable( DB_SITE_DATATYPE_ID, dimsMeta,  siteDatatypeId );
        profilerData.addVariable( siteDatatypeIdVar );

        Variable selvVar = new Variable( DB_SELV, dimsData, selv );
        dbFields.setAttributes( selvVar );
        profilerData.addVariable( selvVar );

        if( typeId == TYPE_T )
        {
          Variable tmpcVar = new Variable( DB_TMPC, dimsData, tmpc );
          dbFields.setAttributes( tmpcVar );
          profilerData.addVariable( tmpcVar );
          Variable wwndVar = new Variable( DB_WWND, dimsData, wwnd );
          dbFields.setAttributes( wwndVar );
          profilerData.addVariable( wwndVar );
        }
        else
        {
          Variable drctVar = new Variable( DB_DRCT, dimsData, drct );
          dbFields.setAttributes( drctVar );
          profilerData.addVariable( drctVar );
          Variable spedVar = new Variable( DB_SPED, dimsData, sped );
          dbFields.setAttributes( spedVar );
          profilerData.addVariable( spedVar );
        }

        response.put( FIDOMsgConst.KEY_DATA, profilerData );
        response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );

      }
      else
      {
        response.error( "Could not retrieve data, missing required constraint(s).", null );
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


  /**
   *  Add appropriate where and order by clauses to the sql statement.
   */
  public static void buildQuery( Constraints constraints, StringBuffer sql )
  {
    if( constraints == null )
    {
      return;
    }
    boolean first = true;
    Iterator iter = constraints.getConstraints();
    String orderBy = "";
    sql.append( " " );

    while( iter.hasNext() )
    {
      DataConstraint dc = (DataConstraint) iter.next();
      //
      //  Ignore the profiler type constraint.
      //
      if( dc instanceof ValueConstraint && dc.getName().equals( DB_PROFILER_TYPE ) )
      {
        continue;
      }

      DBConstraint dbc = DBConstraintFactory.createDBConstraint( dc );

      if( first )
      {
        first = false;
        dbc.addWhere( sql );
      }
      else
      {
        dbc.addAnd( sql );
      }
      if( dc instanceof OrderByConstraint )
      {
        orderBy = " order by " + dc.getName();
      }
    }
    sql.append( orderBy );
  }
}


