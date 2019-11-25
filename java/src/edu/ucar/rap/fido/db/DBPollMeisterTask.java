// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:12 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  DBPollMeisterTask
//
//  $Id: DBPollMeisterTask.java,v 1.14 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.db;

import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.fido.retriever.*;
import edu.ucar.rap.fido.server.*;

import edu.ucar.rap.util.db.*;

import java.sql.*;
import java.util.*;

/**
 *  This class implements PollMeisterTask for database sources.  It looks for
 *  new data records in the database, and notifies
 *  the NotificationMgr when new data arrives.
 */
public class DBPollMeisterTask extends PollMeisterTask
{
  /** Database connection information. */
  protected DBSetup dbSetup = WxdbSetupFactory.getWxdbSetup( WxdbSetupFactory.WXDB_DATABASE_REAL_TIME );

  /** The time for last new data. */
  private long lastDataTime = 0;

  /** Map of data types to database tables. */
  private static HashMap tableNames;

  static // ADD: COMPLETE THIS LIST !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!
  {
    tableNames = new HashMap();
    tableNames.put( FIDOMsgConst.VALUE_DATA_TYPE_LIGHTNING, "lightning_data" );
    tableNames.put( FIDOMsgConst.VALUE_DATA_TYPE_SURFACE, "surface_data" );
    tableNames.put( FIDOMsgConst.VALUE_DATA_TYPE_RANGESURFACE, "range_surface_data" );
    tableNames.put( FIDOMsgConst.VALUE_DATA_TYPE_PROFILER, "profiler_meta" );
    tableNames.put( FIDOMsgConst.VALUE_DATA_TYPE_SOUNDING, "sounding_meta" );
    tableNames.put( FIDOMsgConst.VALUE_DATA_TYPE_PSEUDO_SURFACE, "pseudo_surface_data" );
    tableNames.put( FIDOMsgConst.VALUE_DATA_TYPE_PSEUDO_PROFILER, "pseudo_profiler_meta" );
    tableNames.put( FIDOMsgConst.VALUE_DATA_TYPE_PSEUDO_SOUNDING, "pseudo_sounding_meta" );
  }

  /**
   *  Create a new DBPollMeister instance.
   *
   *  @param client The NotificationClient to be informed when
   *                new data arrives.
   */
  public DBPollMeisterTask( NotificationClient client )
  {
    super( client );
  }

  /**
   *  Get the timestamp for the latest data.
   */
  public long getLatestTimestamp()
  {
    return lastDataTime;
  }

  /**
   *  Check to see if new data has arrived.  If there is new data,
   *  inform the NotificationClient.
   *
   *  @param aok If false, then there were errors on the previous
   *             attempt.
   */
  protected boolean lookForNewData( boolean aok )
  {
    StringBuffer sql = new StringBuffer( "SELECT max(dt) \"maxdt\" from " );
    sql.append( (String)tableNames.get( getDataType() ) );
    DBRetriever.buildQuery( getConstraints(), sql );
    ServerLog.debug( ServerLog.MODULE_UPDATE, "DB query string: " + sql );

    JDBC_Connection connection = new JDBC_Connection( dbSetup );
    ResultSet rs = null;
    Statement statement = null;

    long now = 0;

    try
    {
      statement = connection.createStatement();
      if( statement == null )
      {
        if( aok )
        {
          ServerLog.error( ServerLog.MODULE_UPDATE, "JDBC_Connection created null statement.", null );
        }
        else
        {
          ServerLog.debug( ServerLog.MODULE_UPDATE, "ONCE AGAIN, JDBC_Connection created null statement." );
        }

        return false;
      }
      else
      {
        int rowCount = 0;

        boolean queryExecuted = statement.execute( sql.toString() );

        if( queryExecuted )
        {
          rs = statement.getResultSet();

          // how many rows?
          rs.last();
          rowCount = rs.getRow();
          rs.beforeFirst();
          if (rowCount == -1)
          {
            rowCount = 0;
          }

          if( rs == null )
          {
            if( aok )
            {
              ServerLog.error( ServerLog.MODULE_UPDATE, "Query returned null ResultSet: " + sql );
            }
            else
            {
              ServerLog.debug( ServerLog.MODULE_UPDATE, "ONCE AGAIN, fyi, Query returned null ResultSet: " + sql );
            }
            return false;
          }
          else
          {
            rs.next(); // assume 1 (one) row
            Timestamp ts = (Timestamp) rs.getTimestamp( "maxdt" );
            if( rs.wasNull() )
            {
              if( aok )
              {
                ServerLog.debug( ServerLog.MODULE_UPDATE, "Query returned null TimeStamp: " + sql );
              }
              else
              {
                ServerLog.debug( ServerLog.MODULE_UPDATE, "ONCE AGAIN, Query returned null TimeStamp: " + sql );
              }
              return false;
            }
            else
            {
              now = ts.getTime();
            }
          }
        }
        else
        {
          if( aok )
          {
            ServerLog.error( ServerLog.MODULE_UPDATE, "Query did not execute on DBMS: " + sql );
          }
          else
          {
            ServerLog.debug( ServerLog.MODULE_UPDATE, "ONCE AGAIN, Query did not execute on DBMS: " + sql );
          }
          return false;
        }
     }

      connection.close();
      connection = null;
    }
    catch( Throwable t )
    {
      if( aok )
      {
        ServerLog.error( ServerLog.MODULE_UPDATE, "Failed DB QUERY!", t );
      }
      else
      {
        ServerLog.debug( ServerLog.MODULE_UPDATE, "ONCE AGAIN, Failed DB QUERY!" );
      }
      return false;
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
  ServerLog.error(ServerLog.MODULE_UPDATE,"Could not close database connection.",t);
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
  ServerLog.error(ServerLog.MODULE_UPDATE,"Could not close database statement.",t);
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
  ServerLog.error(ServerLog.MODULE_UPDATE,"Could not close result set.",t);
      }
    }

    /** @todo Add a check for new records with same timestamp as previous max timestamp query. */
    if( now > lastDataTime )
    {
      lastDataTime = now;
      ServerLog.debug( ServerLog.MODULE_UPDATE, "New record(s) found for " + getDataType() + " data..." );
      NotificationMgr nm = NotificationMgr.getInstance();
      nm.newData( this );
      nm = null;
    }
    return true;
  }
}


