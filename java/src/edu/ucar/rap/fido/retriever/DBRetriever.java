// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:53:16 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  DBRetriever
//
//  $Id: DBRetriever.java,v 1.31 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.retriever;

import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Iterator;

import edu.ucar.rap.fido.data.Constraints;
import edu.ucar.rap.fido.data.Dimension;
import edu.ucar.rap.fido.data.IDataConst;
import edu.ucar.rap.fido.data.IMetaDataConst;
import edu.ucar.rap.fido.data.Variable;
import edu.ucar.rap.fido.data.DataSet;
import edu.ucar.rap.fido.data.constraint.AgeConstraint;
import edu.ucar.rap.fido.data.constraint.DataConstraint;
import edu.ucar.rap.fido.data.constraint.MinMaxConstraint;
import edu.ucar.rap.fido.data.constraint.OrderByConstraint;
import edu.ucar.rap.fido.data.constraint.ValueConstraint;
import edu.ucar.rap.fido.db.DBSiteDatatype;
import edu.ucar.rap.fido.db.DBTableFields;
import edu.ucar.rap.fido.db.IDBDataConst;
import edu.ucar.rap.fido.db.WxdbSetup;
import edu.ucar.rap.fido.db.WxdbSetupFactory;
import edu.ucar.rap.fido.db.constraint.DBConstraint;
import edu.ucar.rap.fido.db.constraint.DBConstraintFactory;
import edu.ucar.rap.fido.msg.FIDOMsgConst;
import edu.ucar.rap.fido.server.ServerLog;
import edu.ucar.rap.msg.Msg;
import edu.ucar.rap.util.db.DBSetup;
import edu.ucar.rap.util.db.JDBC_Connection;
import edu.ucar.rap.util.log.Log;
import edu.ucar.rap.util.time.CalendarWrapper;

/**
 *   This class handles data retrieval from a
 *   relational database.  Subclasses should be
 *   created for each data type.
 */
abstract public class DBRetriever extends DataRetriever implements IDBDataConst, IMetaDataConst
{

  /** The number of hours data is archived for */
  private static final int ARCHIVE_HOURS = -24;

  /** The database table where the data is located. */
  private String dbDataTable = null;

  /** The database data type. */
  private String dbDataType = null;

  /** List of constraints that are required.  This is checked by verifyConstraints(). */
  private HashMap requiredConstraints = new HashMap();

  /**
   *  Create a new DBRetriever instance.
   *
   *  @param dbDataType The data type corresponding to the 'wxdb_site_datatype' database table.
   *  @param dbDataTable The data table in the database.
   *  @param fidoDataType The FIDO data type.
   */
  public DBRetriever( String dbDataType, String dbDataTable, String fidoDataType )
  {
    super( fidoDataType );
    setDBDataType( dbDataType );
    setDBDataTable( dbDataTable );
  }

  /**
   *  Get the DBSetup for the database.
   */
  protected DBSetup getDBSetup()
  {
    return WxdbSetupFactory.getWxdbSetup( WxdbSetupFactory.WXDB_DATABASE_REAL_TIME );
  }

  /**
   *  Get the DBSetup for the database.
   */
  protected DBSetup getDBSetup( boolean archive )
  {
    WxdbSetup dbSetup = null;
    try
    {
      if( archive )
      {
        dbSetup = WxdbSetupFactory.getWxdbSetup( WxdbSetupFactory.WXDB_DATABASE_ARCHIVE );
      }
      else
      {
        dbSetup = WxdbSetupFactory.getWxdbSetup( WxdbSetupFactory.WXDB_DATABASE_REAL_TIME );
      }
    }
    catch( Throwable t )
    {
      Log.error( "getWxdbSetup failed "+archive, t );
      ServerLog.debug( ServerLog.MODULE_RETRIEVER, " no dbSetup available "+t.getMessage() );
      dbSetup = null;
    }

    return dbSetup;
  }

  /**
   *  Get the DBSetup for the database.  Looks for a timestamp in the constraints to
   *  determine if the DBSetup should be for the current data database
   *  or for the archive database.
   */
  protected DBSetup getDBSetup( Constraints constraints )
  {
    WxdbSetup dbSetup = null;
    CalendarWrapper timestamp = null;
    // See if the constraints contain a timestamp constraint
    MinMaxConstraint mm = (MinMaxConstraint)constraints.getConstraint( MinMaxConstraint.class, DB_TIMESTAMP );
    if( mm != null )
    {
      //  there is a min max timestamp constraint
      timestamp = (CalendarWrapper)mm.getMin();
    }
    else
    {
      //  No min max timestamp, see if there is an age timestamp constraint
      AgeConstraint age = (AgeConstraint)constraints.getConstraint( AgeConstraint.class, DB_TIMESTAMP );
      if( age != null )
      {
        timestamp = (CalendarWrapper)age.getMin();
      }
      else
      {
        ValueConstraint dt = (ValueConstraint)constraints.getConstraint( ValueConstraint.class, DB_TIMESTAMP );
        if( dt != null )
        {
          timestamp = (CalendarWrapper)dt.getValue();
        }
      }
    }

    boolean archive = false;
    if( timestamp != null )
    {
      //  See if the archive database needs to be used.
      //  This is determined by checking to see if the oldest
      //  timestamp requested is more than 24 hours ago.
      CalendarWrapper cw = new CalendarWrapper();
      cw.add( Calendar.HOUR, ARCHIVE_HOURS );
      if( timestamp.getTime() < cw.getTime() )
      {
        archive = true;
        ServerLog.debug( ServerLog.MODULE_RETRIEVER, "Using archive database." );
      }
    }
    return getDBSetup( archive );
  }

  /**
   *  Get the meta data requested, and put it in the response.
   */
  public void retrieveMeta( Msg request, Msg response )
  {

    DataSet metaData = new DataSet();
    try
    {
      metaData.setDataType( getFIDODataType() );
      metaData.setMetaData( true );

      // Get the data fields...
      String [] dbFields = getDataFields();
      if( dbFields != null )
      {
        Dimension dimFields = new Dimension( IDataConst.DIM_FIELD, dbFields.length );
        Dimension [] dims = { dimFields };
        Variable varFields = new Variable( META_DATA_FIELDS, dims, dbFields );
        metaData.addVariable( varFields );
      }
    }
    catch( Throwable t )
    {
      response.error( "Meta Data bad "+getFIDODataType(), t );
      metaData = null;
    }

    response.put( FIDOMsgConst.KEY_DATA, metaData );
    response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );
  }

  /**
   *  Get the range of available data from the database, and put
   *  it in the response.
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
   *  Set the database data type.
   */
  protected void setDBDataType( String dbDataType )
  {
    this.dbDataType = dbDataType;
  }

  /**
   *  Get the database data type.
   */
  protected String getDBDataType()
  {
    return dbDataType;
  }

  /**
   *  Set the database table name.
   */
  protected void setDBDataTable( String dbDataTable )
  {
    this.dbDataTable = dbDataTable;
  }

  /**
   *  Get the database table.
   */
  protected String getDBDataTable()
  {
    return dbDataTable;
  }

  /**
   *  Set the required constraints.
   */
  protected void setRequiredConstraints( HashMap requiredConstraints )
  {
    this.requiredConstraints = requiredConstraints;
  }

  /**
   *  Get the required constraints.
   */
  protected HashMap getRequiredConstraints()
  {
    return requiredConstraints;
  }

  /**
   *  Add appropriate where and order by clauses to the sql statement.
   */
  public static void buildQuery( Constraints constraints, StringBuffer sql )
  {
    if( constraints == null ) return;
    boolean first = true;
    Iterator iter = constraints.getConstraints();
    String orderBy = "";
    sql.append( " " );

    while( iter.hasNext() )
    {
      DataConstraint dc = (DataConstraint) iter.next();
      DBConstraint dbc = DBConstraintFactory.createDBConstraint( dc );

      if( dc instanceof OrderByConstraint )
      {
        orderBy = " order by " + dbc.getName();
      }
      else if( first )
      {
        first = false;
        dbc.addWhere( sql );
      }
      else
      {
        dbc.addAnd( sql );
      }
    }
    sql.append( orderBy );
  }

  /**
   *  Get the data constraints from a message.
   *
   *  @param m The request message.
   *  @return Returns the constraints.
   */
  protected Constraints getConstraints( Msg m, Msg response )
  {
    //  Get the constraints from the message, then do any
    //  required modifications to the constraints below.
    Constraints constraints = Constraints.getMsgConstraints( m );

    //
    //  Check to see if the message constains a key for the site_type.
    //  If it does, then get the appropriate site_datatype_id and
    //  add it to the constraints.
    //
    String siteType = (String) m.get( FIDOMsgConst.KEY_SITE_TYPE );
    if( siteType != null )
    {
      //  Get the database datatype, either from the message if it contains
      //  one, or from the default associated with this retriever.
      dbDataType = (String)m.get( FIDOMsgConst.KEY_DB_DATATYPE );
      if( dbDataType == null )
      {
        dbDataType = getDBDataType();
        if( dbDataType == null )
        {
          response.warning( "This retriever has no default database datatype.", null );
        }
      }
      DBSiteDatatype dbSiteDatatype = DBSiteDatatype.getInstance();
      int id = dbSiteDatatype.getSiteDatatypeId( siteType, dbDataType );

      ValueConstraint siteDatatypeId = new ValueConstraint( DB_SITE_DATATYPE_ID, new Integer( id ) );
      if( constraints == null )
      {
        constraints = new Constraints();
      }
      constraints.addConstraint( siteDatatypeId );
    }

    return constraints;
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
    JDBC_Connection connection = null;
    ResultSet rs = null;

    try
    {
      StringBuffer sql = new StringBuffer( "SELECT distinct " + DB_TIMESTAMP +
          " from " + getDBDataTable() );
      buildQuery( constraints, sql );
      WxdbSetup dbSetup = (WxdbSetup)getDBSetup( true );
      ServerLog.debug( ServerLog.MODULE_RETRIEVER, "DBSetup: [" + dbSetup + "] Query string: " + sql );
      connection = new JDBC_Connection( dbSetup );
      int rowCount = 0;

      Statement statement = connection.createStatement();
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

      long [] dt = new long[ rowCount ];
      int i = 0;
      while( rs.next() )
      {
        CalendarWrapper cw = new CalendarWrapper( rs.getTimestamp( DB_TIMESTAMP ) );
        dt[ i ] = cw.getTime();
        i++;
      }
      Dimension index = new Dimension( IDataConst.DIM_INDEX, rowCount );
      Dimension[] dims = { index };
      ds = new DataSet();
      ds.setDataType( getFIDODataType() );
      ds.addDimension( index );
      Variable dtVar = new Variable( DB_TIMESTAMP, dims, dt );
      ds.addVariable( dtVar );

      response.put( FIDOMsgConst.KEY_DATA, ds );
      response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );

    }
    catch( Throwable t )
    {
      response.warning( "Couldn't query available date range.", t );
      ds = null;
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

    return ds;
  }

  /**
   *  Get a list of data fields.
   */
  protected String [] getDataFields()
  {
    DBTableFields dbTableFields = DBTableFields.getInstance();
    String [] dbFields = dbTableFields.getFields( getDBDataTable() );
    return dbFields;
  }

  /**
   *  Check to see if all required constraints are present.
   */
  protected boolean verifyConstraints( Constraints constraints, Msg response )
  {
    boolean ok = true;
    if( requiredConstraints.size() > 0 )
    {
      if( constraints != null )
      {
        Iterator iter = requiredConstraints.keySet().iterator();
        while( iter.hasNext() )
        {
          String column = (String)iter.next();
          Class type = (Class)requiredConstraints.get( column );

          DataConstraint dc = constraints.getConstraint( type, column );
          if( dc == null )
          {
            response.warning( "This retriever needs constraint for '" + column
                               + "'. Data type: " + getFIDODataType(), null );
            ok = false;
          }
        }
      }
      else
      {
        ServerLog.warning( ServerLog.MODULE_RETRIEVER, "This retriever needs constraints. Data type: " + getFIDODataType() );
        ok = false;
      }
    }
    return ok;
  }

}


