// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:3 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.db;

import java.sql.*;
import java.util.*;
import edu.ucar.rap.util.db.*;
import edu.ucar.rap.util.log.*;

public class DBSiteDatatype implements IDBDataConst
{
  /** Database table for site datatype information. */
  private static final String DB_DATATABLE = "wxdb_site_datatype";

  private static DBSiteDatatype dbSiteDatatype;

  /** The DBSetup for the wxdb database. */
  private WxdbSetup dbSetup;

  private ArrayList siteDatatypeInfo = new ArrayList();

  private class SiteDatatypeInfo
  {
    int siteId;
    String siteType;
    String dataType;
  }

  /**
   *  Get the DBSiteDataType instance.
   */
  public static synchronized DBSiteDatatype getInstance()
  {
    if( dbSiteDatatype == null )
    {
      dbSiteDatatype = new DBSiteDatatype();
      dbSiteDatatype.init();
    }
    return dbSiteDatatype;
  }

  /**
   *  Create the singleton instance.
   */
  private DBSiteDatatype()
  {

  }

  /** Initialize the siteDatatypeInfo list. */
  protected void init()
  {
    dbSetup = WxdbSetupFactory.getWxdbSetup( WxdbSetupFactory.WXDB_DATABASE_ARCHIVE );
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

        while( rs.next() )
        {
          int siteDatatypeId = rs.getInt( DB_SITEDATATYPEID );
          String siteType = rs.getString( DB_SITE_TYPE );
          String dataType = rs.getString( DB_DATATYPE );
          addSiteDatatype( siteDatatypeId, siteType, dataType );
        }
      }
      else
      {
        Log.warning( "DBSiteDatatype.init() - Couldn't execute statement: " + sql, null );
      }
    }
    catch( Throwable t )
    {
      Log.warning( "DBSiteDatatype.init() - Query Failed: " + sql, t);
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
   *  Add a siteDatatype to the list.
   */
  private void addSiteDatatype( int siteDatatypeId, String siteType, String dataType )
  {
    SiteDatatypeInfo newInfo = new SiteDatatypeInfo();
    newInfo.siteId = siteDatatypeId;
    newInfo.siteType = siteType;
    newInfo.dataType = dataType;
    siteDatatypeInfo.add( newInfo );
  }

  /**
   *  Returns the site datatype id for the site type and data type.
   *  Returns -1 if no site datatype id is found.
   */
  public int getSiteDatatypeId( String siteType, String dataType )
  {
    Iterator iter = siteDatatypeInfo.iterator();
    int id = -1;
    while( iter.hasNext() )
    {
      SiteDatatypeInfo info = (SiteDatatypeInfo)iter.next();
      if( info.siteType.equals( siteType ) && info.dataType.equals( dataType ) )
      {
        id = info.siteId;
        break;
      }
    }
    return id;
  }

  public Vector getSiteDatatypeIds(String datatype)
  {
    Vector v = new Vector();
    Iterator iter = siteDatatypeInfo.iterator();
    int id = -1;
    while( iter.hasNext() )
    {
      SiteDatatypeInfo info = (SiteDatatypeInfo)iter.next();
      if( info.dataType.equalsIgnoreCase(datatype) )
      {
        v.add(new Integer(info.siteId));
      }
    }
    return v;
  }

  public static void main (String [] s)
  {
    DBSiteDatatype dbsdi = DBSiteDatatype.getInstance();
    Vector v ;

    v = dbsdi.getSiteDatatypeIds("sams");

    for (int i = 0; i < v.size(); i++)
    {
      Integer   sdi = (Integer)(v.get(i));
      System.out.println("SAMS Site data type id : " + sdi);
    }

    v = dbsdi.getSiteDatatypeIds("profiler");

    for (int i = 0; i < v.size(); i++)
    {
      Integer   sdi = (Integer)(v.get(i));
      System.out.println("Profiler Site data type id : " + sdi);
    }

    v = dbsdi.getSiteDatatypeIds("soundings");

    for (int i = 0; i < v.size(); i++)
    {
      Integer   sdi = (Integer)(v.get(i));
      System.out.println("Soundings Site data type id : " + sdi);
    }
  }
}


