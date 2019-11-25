// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:11 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  DBSiteLatestData
//
//  $Id: DBSiteLatestData.java,v 1.8 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.db;

import edu.ucar.rap.util.time.*;
import edu.ucar.rap.util.db.*;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.util.time.CalendarWrapper;
import java.sql.*;
import java.util.*;

/**
 *
 */
public class DBSiteLatestData implements Runnable
{
  /** Database table for site information. */
  private static final String DB_DATATABLE = "site_latest_data";

  private static int SLEEP_TIME = 5000;

  /** Singleton instance. */
  private static DBSiteLatestData instance = null;

  /** The DBSetup for the wxdb database. */
  private WxdbSetup dbSetup;

  /** Map of site codes to latest timestamps. */
  private Map latestTimestamps = Collections.synchronizedMap( new HashMap() );

  /**
   *
   */
  private DBSiteLatestData()
  {
  }

  /**
   *  Get the DBSites instance.
   */
  public static synchronized DBSiteLatestData getInstance()
  {
    if( instance == null )
    {
      instance = new DBSiteLatestData();
      instance.init();
    }
    return instance;
  }

  /**
   *
   */
  private void init()
  {
    dbSetup = WxdbSetupFactory.getWxdbSetup( WxdbSetupFactory.WXDB_DATABASE_REAL_TIME );
    Thread t = new Thread( instance );
    t.start();
  }

  /**
   *
   */
  public void run()
  {
    try
    {
      while( true )
      {
  JDBC_Connection connection = null;
  Statement statement        = null;
  ResultSet rs               = null;
        String sql = "select * from " + DB_DATATABLE;
        try
        {
          connection = new JDBC_Connection( dbSetup );
          statement = connection.createStatement();
          if( statement.execute( sql ) )
          {
            rs = statement.getResultSet();
            while( rs.next() )
            {
              String siteCode = rs.getString( IDBDataConst.DB_SITE_CODE );
              CalendarWrapper cw = new CalendarWrapper( rs.getTimestamp( IDBDataConst.DB_TIMESTAMP ) );
              latestTimestamps.put( siteCode, cw );
            }
          }
        }
        catch( Throwable t )
        {
          Log.error( "Could not get data from table: " + DB_DATATABLE, t );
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

        try
        {
          Thread.sleep( SLEEP_TIME );
        }
        catch( Throwable ignore ) {}
      }

    }
    catch( Throwable t )
    {
      Log.error( "Unexpected exepction: " + t, t );
    }
  }

  /**
   *
   */
  public CalendarWrapper getLatestTimestamp( String siteCode )
  {
    CalendarWrapper cw = null;
    cw = (CalendarWrapper)latestTimestamps.get( siteCode );
    return cw;
  }
}


