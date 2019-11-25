// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:58:3 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//////////////////////////////////////////////////////////////////////////////
// File: javaUtils.log.DBLog.java
// By David Leberknight
// This code may be freely distributed and reused by anyone, anytime.
// The max length of any string is 255 (to be portable across all DBMSs).
// Assumes that there is a database table, reachable via the given
// DBSetup object, defined more or less as follows (give or take your DBMS):
/*

CREATE TABLE app_error_log(
dt DATETIME NOT NULL,
severity TINYINT,
primary_info VARCHAR(255),
exception_info VARCHAR(255),
application VARCHAR(255),
client_info VARCHAR(255),
node VARCHAR(255),
INDEX IDX_app_error_log_1 (dt));

*/

package edu.ucar.rap.util.db;

import java.net.*;
import java.io.*;
import java.util.*;
import java.text.*;
import java.sql.*;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.util.time.CalendarWrapper;

// WARNING !!!
// Potential deadlock...
// Be careful not to call this directly.
// Instead, go through class Log.

public class DBLog implements ILog
{

  protected DBSetup dbSetup = null;

  private boolean ableToWriteToDB = true;

  public DBLog() { }

  public DBLog( DBSetup dbs )
  {
    dbSetup = dbs;
  }

  public synchronized void logItButNotToDB( String msg, int severity, Throwable t )
  {
  }

  public synchronized void logIt( String text, int severity, Throwable t )
  {
      Hashtable m = new Hashtable();
      m.put(ILog.LOG_SEVERITY, new Integer(severity));
      m.put(ILog.LOG_PRIMARY_INFO, text);
      if( t != null )
      {
        m.put( ILog.LOG_EXCEPTION_INFO,  t );
      }
      logIt( m );
  }

  public synchronized void logIt(Hashtable h)
  {
    JDBC_Connection dbConnection = null;
    String insertQuery = "";
    try
    {
      Timestamp timestamp = CalendarWrapper.now().getTimestamp();

      insertQuery =	"insert into app_error_log " +
        "(dt, severity, primary_info, exception_info, application, client_info, node ) " +
        "values ( ?, ?, ?, ? , ?, ?, ?) ";

      dbConnection = new JDBC_Connection( dbSetup );

      dbConnection.beginTransaction();

      PreparedStatement stmt = null;

      stmt = dbConnection.prepareStatement( insertQuery );
      if( stmt == null && ableToWriteToDB )
      {
        ableToWriteToDB = false;
        Log.getInstance().logItButNotToDB( "Can't write to DB in DBLog.", Severity.WARNING, null );
        return;
      }
      else if( stmt == null )
      {
        return;
      }

      int    severity_int         = ((Integer)(h.get(LOG_SEVERITY))).intValue();
      String primary_info_text    = (String)(h.get(LOG_PRIMARY_INFO));
      //String exception_info_text  = ((Throwable)(h.get(LOG_EXCEPTION_INFO))).toString());
      Throwable exception_info    = (Throwable)(h.get(LOG_EXCEPTION_INFO));
      String exception_info_text  = ( exception_info == null ) ? "null" : ExceptionToString.toString( exception_info );
      String application_text     = (String)(h.get(LOG_APPLICATION));
      String client_info_text = (String)(h.get(LOG_CLIENT_INFO));
      String node_text            = (String)(h.get(LOG_NODE));

      primary_info_text    = ( primary_info_text == null ) ? "null" : formatStringForDB( primary_info_text );
      exception_info_text  = ( exception_info_text == null ) ? "null" : formatStringForDB( exception_info_text );
      application_text     = ( application_text == null ) ? "null" : formatStringForDB( application_text );
      client_info_text     = ( client_info_text == null ) ? "null" : formatStringForDB( client_info_text );
      node_text            = ( node_text == null ) ? "null" : formatStringForDB( node_text );

      stmt.setTimestamp( 1,timestamp );

      if(severity_int != -1)
      {
        stmt.setInt(2, severity_int);
      }
      else
      {
        stmt.setNull(2, Types.INTEGER);
      }

      if(primary_info_text != null)
      {
        stmt.setString(3, primary_info_text);
      }
      else
      {
        stmt.setNull(3, Types.VARCHAR);
      }

      if(exception_info_text != null)
      {
        stmt.setString(4, exception_info_text);
      }
      else
      {
        stmt.setNull(4, Types.VARCHAR);
      }

      if(application_text != null)
      {
        stmt.setString(5, application_text);
      }
      else
      {
        stmt.setNull(5, Types.VARCHAR);
      }

      if(client_info_text != null)
      {
        stmt.setString(6, client_info_text);
      }
      else
      {
        stmt.setNull(6, Types.VARCHAR);
      }

      if(node_text != null)
      {
        stmt.setString(7, node_text);
      }
      else
      {
        stmt.setNull(7, Types.VARCHAR);
      }

      stmt.executeUpdate( );
      stmt.close();

      dbConnection.commitTransaction();

      dbConnection.close();
      dbConnection = null;
    }
    catch( Throwable t2 )
    {
      if( dbConnection != null )
      {
        dbConnection.rollbackTransaction();
      }
      Log.getInstance().logItButNotToDB( "ERROR writing to DB !!! : " + h.get(LOG_PRIMARY_INFO),Severity.ERROR, t2 );
    }
    finally
    {
      if( dbConnection != null ) // Will be null if all is OK.
      {
        dbConnection.close();
        dbConnection = null;
      }
    }
  }

  // Format the message by changing new lines, and truncating to 255 chars.
  private String formatStringForDB( String msg )
  {
    if ((msg == null) || (msg.length() ==0))
    {
      return null;
    }

    msg = msg.replace( '\r', ' ' );
    msg = msg.replace( '\n', '.' );
    if( msg.length() > 255 )
    {
      msg = msg.substring( 0, 254 );
    }
    return msg;
  }

  // ILog methods we don't care about
  public void setFileNamePrefix( String prefix )
  {
  }

  public void setAppName( String app )
  {
  }

  public void setFilePath( String path )
  {
  }

  public void setLogLevel( int ll )
  {
    // ignore.  Use Log's
  }

  public void setLogToDB( boolean f )
  {
  }

  public void setLogToMsg( boolean f )
  {
  }

  public void setLogToFile( boolean f )
  {
  }

  public void setLogToScreen( boolean f )
  {
  }

  public void setMsgServletURL( String url )
  {
  }

}






