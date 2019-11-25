// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:53:27 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  LightningRetriever
//
//  $Id: LightningRetriever.java,v 1.17 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.retriever;

import java.sql.ResultSet;
import java.sql.Statement;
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
import edu.ucar.rap.util.time.CalendarWrapper;

/**
 *  This class retrieves lightning data from the database.
 */
public class LightningRetriever extends DBRetriever implements ILatestDataRetriever
{
  private static final String DB_DATATYPE = "lightning";
  private static final String DB_DATATABLE = "lightning_data";
  private static final String FIDO_DATATYPE = FIDOMsgConst.VALUE_DATA_TYPE_LIGHTNING;

  public LightningRetriever()
  {
    super( DB_DATATYPE, DB_DATATABLE, FIDO_DATATYPE );
  }

  /**
   *  Get the lightning data requested, and put
   *  it in the response.
   */
  public void retrieve( Msg request, Msg response )
  {
    JDBC_Connection connection = null;
    ResultSet rs = null;

    try
    {
      Constraints constraints = getConstraints( request, response );
      StringBuffer sql = new StringBuffer( "SELECT * from " + getDBDataTable() );
      WxdbSetup dbSetup = (WxdbSetup)getDBSetup( constraints );
      buildQuery( constraints, sql );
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

      long[] time = new long[ rowCount ];
      double[] lat = new double[ rowCount ];
      double[] lon = new double[ rowCount ];
      int[] amp = new int[ rowCount ];

      int i = 0;
      while( rs.next() )
      {
        CalendarWrapper cw = new CalendarWrapper( rs.getTimestamp( DB_TIMESTAMP ) );
        time[ i ] = cw.getTime();
        lat[ i ] = dbFields.getFieldScaledDouble( DB_LATITUDE, rs );
        lon[ i ] = dbFields.getFieldScaledDouble( DB_LONGITUDE, rs );
        amp[ i ] = rs.getInt( DB_AMPLITUDE );

        i++;
      }

      //connection.commitTransaction();
      connection.close();
      connection = null;

      Dimension index = new Dimension( DIM_INDEX, rowCount );
      Dimension[] dims = { index };

      DataSet lightningData = new DataSet();
      lightningData.setDataType( FIDOMsgConst.VALUE_DATA_TYPE_LIGHTNING );
      lightningData.addDimension( index );

      Variable timeVar = new Variable( DB_TIMESTAMP, dims, time );
      lightningData.addVariable( timeVar );
      Variable latVar = new Variable( DB_LATITUDE, dims, lat );
      dbFields.setAttributes( latVar );
      lightningData.addVariable( latVar );
      Variable lonVar = new Variable( DB_LONGITUDE, dims, lon );
      dbFields.setAttributes( lonVar );
      lightningData.addVariable( lonVar );
      Variable ampVar = new Variable( DB_AMPLITUDE, dims, amp );
      dbFields.setAttributes( ampVar );
      lightningData.addVariable( ampVar );

      response.put( FIDOMsgConst.KEY_DATA, lightningData );
      response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );

    }
    catch( Throwable t )
    {
      response.error( "Error retrieving data: " + getFIDODataType(), t );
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
   *  Get the latest lightning data.
   */
  public void getLatestData( Msg request, Msg response )
  {
  JDBC_Connection connection = null;
    ResultSet rs = null;
    Constraints constraints = Constraints.getMsgConstraints( request );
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

        long[] time = new long[ rowCount ];
        double[] lat = new double[ rowCount ];
        double[] lon = new double[ rowCount ];
        int[] amp = new int[ rowCount ];

        int i = 0;
        while( rs.next() )
        {
          CalendarWrapper cw = new CalendarWrapper( rs.getTimestamp( DB_TIMESTAMP ) );
          time[ i ] = cw.getTime();
          lat[ i ] = dbFields.getFieldScaledDouble( DB_LATITUDE, rs );
          lon[ i ] = dbFields.getFieldScaledDouble( DB_LONGITUDE, rs );
          amp[ i ] = rs.getInt( DB_AMPLITUDE );

          i++;
        }

        //connection.commitTransaction();
        connection.close();
        connection = null;

        Dimension index = new Dimension( DIM_INDEX, rowCount );
        Dimension[] dims = { index };

        DataSet lightningData = new DataSet();
        lightningData.setDataType( FIDOMsgConst.VALUE_DATA_TYPE_LIGHTNING );
        lightningData.addDimension( index );

        Variable timeVar = new Variable( DB_TIMESTAMP, dims, time );
        lightningData.addVariable( timeVar );
        Variable latVar = new Variable( DB_LATITUDE, dims, lat );
        dbFields.setAttributes( latVar );
        lightningData.addVariable( latVar );
        Variable lonVar = new Variable( DB_LONGITUDE, dims, lon );
        dbFields.setAttributes( lonVar );
        lightningData.addVariable( lonVar );
        Variable ampVar = new Variable( DB_AMPLITUDE, dims, amp );
        dbFields.setAttributes( ampVar );
        lightningData.addVariable( ampVar );

        response.put( FIDOMsgConst.KEY_DATA, lightningData );
        response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );
      }
      else
      {
        //  No data at all.
      }
    }
    catch( Throwable t )
    {
      response.error( "retrieve didn't work ", t);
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


