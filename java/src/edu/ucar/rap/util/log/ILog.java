// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:51:55 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//////////////////////////////////////////////////////////////////////////////
// File: javaUtils.log.ILog.java
// By David Leberknight
// This interface should be used by the class that configures the logging
// parameters for an application.
// Note: It is assumed that these classes will be used in a multi-threaded
// context.  All logging is synchronized using the Singleton Log object as
// the monitor.  If you wish to change any of the logging parameters,
// pay attention to the possible implications for other Threads.

package edu.ucar.rap.util.log;

import java.util.*;

public interface ILog
{
  // NOTE: Log has some static convenience methods that YOU SHOULD USE:
  // Log.debug( String s )
  // Log.info( String s )
  // Log.warning( String s, Throwable t )
  // Log.error( String s, Throwable t )
  // Log.fatal( String s, Throwable t )

  // CONFIGURATION METHODS
  public void    setLogToScreen( boolean b );
  public void    setLogToFile( boolean b );
  public void    setLogToDB( boolean b );
  public void    setLogToMsg( boolean b );

  public void    setLogLevel( int severity ); // threshhold ... see Severity.java
  public void    setFileNamePrefix( String prefix );
  public void    setAppName( String app );
  public void    setFilePath( String path );
  public void    setMsgServletURL( String url );

  // LOGGING METHODS (used internally by Log) - Use Log's static convenience methods
  public void logIt( String text, int severity, Throwable t );
  public void logIt( Hashtable h );

  // Database (and JDBC) errors should not be logged to the database...
  public void logItButNotToDB( String msg, int severity, Throwable t );

  public final static String LOG_SEVERITY         = "severity";
  public final static String LOG_PRIMARY_INFO     = "primary_info";
  public final static String LOG_EXCEPTION_INFO   = "exception_info";
  public final static String LOG_APPLICATION      = "application";
  public final static String LOG_CLIENT_INFO      = "client_info";
  public final static String LOG_NODE             = "node";
}


