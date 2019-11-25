// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:4 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.db;

import java.sql.*;
import java.util.*;
import edu.ucar.rap.util.db.*;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.fido.data.*;

/**
 *  This class gets information about the table fields from the database.  This class uses the
 *  real-time database.
 */
public class DBTableFields
{
  /** The one and only instance. */
  private static DBTableFields dbTableFields;

  /** The DBSetup for the wxdb database. */
  private DBSetup dbSetup = WxdbSetupFactory.getWxdbSetup( WxdbSetupFactory.WXDB_DATABASE_REAL_TIME );

  /** The available fields for each table. */
  private HashMap tableFields = new HashMap();

  /** This class holds the databse column types. */
  private class ColumnInfo
  {
    String name;
    int type;
  }

  /** Get the DBTableFields instance. */
  public static DBTableFields getInstance()
  {
    if( dbTableFields == null )
    {
      dbTableFields = new DBTableFields();
      dbTableFields.init();
    }
    return dbTableFields;
  }

  /**
   *  DBTableFields is a singleton class.  Use getInstance to
   *  get a reference to the instance.
   */
  private DBTableFields()
  {

  }

  /**
   *  Initialize the instance.
   */
  private void init()
  {
    JDBC_Connection connection = null;
    ResultSet rs               = null;

    try
    {
      connection = new JDBC_Connection( dbSetup );
      DatabaseMetaData meta = connection.getMetaData();
      //ResultSet rs = meta.getColumns( "'%'", "'%'", "'%'", "'%'" );
      rs = meta.getColumns( null, null, "%", "%" );
      while( rs.next() )
      {
        String tableName = rs.getString( "TABLE_NAME" );
        String columnName = rs.getString( "COLUMN_NAME" );
        int dataType = rs.getInt( "DATA_TYPE" );
        //System.out.println( "Table: " + tableName + " Column: " + columnName + " Datatype: " + dataType );
        addColumnInfo( tableName, columnName, dataType );
      }
    }
    catch( Throwable t )
    {
      Log.warning( "DBTableFields.init() - Couldn't get meta data.", t);
    }
    finally
    {
      try
      {
	if( connection != null )
	{
	  connection.close();
	  connection = null;
	}
      }
      catch (Throwable t)
      {
	Log.error("Could not close database connection.",t);
      }

      try
      {
	if( rs != null )
	{
	  rs.close();
	  rs = null;
	}
      }
      catch (Throwable t)
      {
	Log.error("Could not close result set.",t);
      }
    }
  }

  /**
   *  Add column information for a database table.
   */
  private void addColumnInfo( String tableName, String columnName, int dataType )
  {
    ArrayList tableList = (ArrayList)tableFields.get( tableName );
    if( tableList == null )
    {
      tableList = new ArrayList();
      tableFields.put( tableName, tableList );
    }
    ColumnInfo info = new ColumnInfo();
    info.name = columnName;
    info.type = dataType;
    tableList.add( info );
  }

  /**
   *  Get the fields for the given table.
   */
  public String [] getFields( String tableName )
  {
    ArrayList tableList = (ArrayList)tableFields.get( tableName );
    String [] fields = null;
    if( tableList == null )
    {
      Log.warning( "DBTableFields.getFields() - Couldn't get fields for table: " + tableName, null );
    }
    else
    {
      int numFields = tableList.size();
      fields = new String[ numFields ];
      for( int i = 0; i < numFields; i++ )
      {
        fields[ i ] = ((ColumnInfo)tableList.get( i )).name;
      }
    }

    return fields;
  }

}


