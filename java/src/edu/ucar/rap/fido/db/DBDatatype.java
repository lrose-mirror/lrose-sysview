// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:9 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.db;

import java.sql.*;
import java.util.*;
import edu.ucar.rap.util.db.*;
import edu.ucar.rap.util.log.*;

public class DBDatatype implements IDBDataConst
{
  /** Database table for datatype information. */
  private static final String DB_DATATABLE = "wxdb_datatype";

  private static DBDatatype dbDatatype;

  /** The DBSetup for the wxdb database. */
  private WxdbSetup dbSetup;

  private ArrayList datatypeInfo = new ArrayList();

  private class DatatypeInfo
  {
    String datatype;
    int datatype_id;
    String data_table;
    String datatype_desc;
  }

  /**
   *  Get the DBDataType instance.
   */
  public static synchronized DBDatatype getInstance()
  {
    if( dbDatatype == null )
    {
      dbDatatype = new DBDatatype();
      dbDatatype.init();
    }
    return dbDatatype;
  }

  /**
   *  Create the singleton instance.
   */
  private DBDatatype()
  {

  }

  /** Initialize the datatypeInfo list. */
  protected void init()
  {
//    dbSetup = WxdbSetupFactory.getWxdbSetup( WxdbSetupFactory.WXDB_DATABASE_ARCHIVE );
    dbSetup = WxdbSetupFactory.getWxdbSetup( WxdbSetupFactory.WXDB_DATABASE_REAL_TIME );
    String sql = null;
    JDBC_Connection connection = null;
    Statement statement        = null;
    ResultSet rs               = null;

    try
    {
      connection = new JDBC_Connection( dbSetup );
      sql = "select * from " + DB_DATATABLE;
      statement = connection.createStatement();
      if( statement.execute( sql ) )
      {
        rs = statement.getResultSet();

// datatype          | datatype_id | data_table           | datatype_desc

        while( rs.next() )
        {
	  String dataType      = rs.getString( DB_DATATYPE );
	  int    dataType_id   = rs.getInt(DB_DATATYPE_ID);
	  String data_table    = rs.getString(DB_DATA_TABLE);
	  String datatype_desc = rs.getString(DB_DATATYPE_DESC);
          addDatatype( dataType, dataType_id, data_table, datatype_desc );
        }
      }
      else
      {
        Log.warning( "DBDatatype.init() - Couldn't execute statement: " + sql, null );
      }
    }
    catch( Throwable t )
    {
      Log.warning( "DBDatatype.init() - Query Failed: " + sql, t);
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
	if( statement != null )
	{
	  statement.close();
	  statement = null;
	}
      }
      catch (Throwable t)
      {
	Log.error("Could not close database statement.",t);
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
   *  Add a datatype to the list.
   */
  private void addDatatype( String dtype, int dtype_id, String dtable, String dtype_desc)
  {
    DatatypeInfo newInfo  = new DatatypeInfo();
    newInfo.datatype      = dtype;
    newInfo.datatype_id   = dtype_id;
    newInfo.data_table    = dtable;
    newInfo.datatype_desc = dtype_desc;
    datatypeInfo.add( newInfo );
  }

  /**
   *  Returns the datatype id for the data type.
   *  Returns -1 if no datatype id is found.
   */
  public int getDatatypeId( String dType )
  {
    Iterator iter = datatypeInfo.iterator();
    int id = -1;
    while( iter.hasNext() )
    {
      DatatypeInfo info = (DatatypeInfo)iter.next();
      if( info.datatype.equals( dType ))
      {
        id = info.datatype_id;
        break;
      }
    }
    return id;
  }

  /**
   *  Returns the datatype table for the data type.
   *  Returns null if no datatype table is found.
   */
  public String getDatatypeTable( String dType )
  {
    Iterator iter = datatypeInfo.iterator();
    String table = null;

    while( iter.hasNext() )
    {
      DatatypeInfo info = (DatatypeInfo)iter.next();
      if( info.datatype.equalsIgnoreCase( dType ))
      {
	table = info.data_table;
	break;
      }
    }
    return table;
  }

  /**
   *  Returns the datatype table from the site data type id.
   *  Returns null if no datatype table is found.
   */
  public String getDatatypeTable( int sdi )
  {
    Iterator iter = datatypeInfo.iterator();
    String table = null;

    int dType_id = sdi%100;

    while( iter.hasNext() )
    {
      DatatypeInfo info = (DatatypeInfo)iter.next();
      if( info.datatype_id == dType_id )
      {
	table = info.data_table;
	break;
      }
    }
    return table;
  }

  public static void main (String [] s)
  {
    DBDatatype dbdt = DBDatatype.getInstance();
    String table = dbdt.getDatatypeTable("soundings");

    System.out.println("The table for sounding " + table);
    table = dbdt.getDatatypeTable(802);
    System.out.println("The table for 802 " + table);
  }
}


