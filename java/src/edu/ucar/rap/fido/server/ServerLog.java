// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:44:39 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  ServerLog
//
//  $Id: ServerLog.java,v 1.9 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server;

import edu.ucar.rap.util.log.*;
import java.util.*;

/**
 *  This class is a wrapper for the edu.ucar.rap.util.log.Log class.
 *  It provides extra functionality for FIDO server logging.
 */
public class ServerLog
{
  /** Socket handler and message task module. */
  public static final String MODULE_SOCKET_HANDLER = "socket-handler";
  /** Host map module. */
  public static final String MODULE_HOST_MAP = "host-map";
  /** Command module. */
  public static final String MODULE_COMMAND = "command";
  /** Retriever module. */
  public static final String MODULE_RETRIEVER = "retriever";
  /** Config module. */
  public static final String MODULE_CONFIG = "config";
  /** Update Notification System. */
  public static final String MODULE_UPDATE = "update";
  /** Msg Handling module. */
  public static final String MODULE_MSG_HANDLER = "msg-handler";
  /**  Log levels for various sections. */
  private static HashMap logLevels = new HashMap();

  /**
   *  No need to instantiate.
   */
  private ServerLog()
  {
  }

  /**
   *  Set the log file directory.
   *
   * @param path
   */
  public static void setFilePath( String path )
  {
    Log.getInstance().setFilePath( path );
  }

  /**
   *  Set the log file prefix.
   *
   * @param prefix
   */
  public static void setFilenamePrefix( String prefix )
  {
    Log.getInstance().setFileNamePrefix( prefix );
  }

  /**
   *  Set log level for a named module.
   */
  public static void setLogLevel( String moduleName, int level )
  {
    Integer intLevel = new Integer( level );
    logLevels.put( moduleName, intLevel );
  }

  /**
   *  Get the log level for a named module.
   */
  public static int getLogLevel( String moduleName )
  {
    Integer intLevel = (Integer)logLevels.get( moduleName );
    int level = ((Log)Log.getInstance()).getLogLevel();
    if( intLevel != null )
    {
      level = intLevel.intValue();
    }
    return level;
  }

  /**
   *  Set the application name.
   */
  public static void setAppName( String appName )
  {
    Log.getInstance().setAppName( appName );
  }

  /**
   *  Set the log level.
   */
  public static void setLogLevel( int level )
  {
    Log.getInstance().setLogLevel( level );
  }

  /**
   *  Get the log level.
   */
  public static int getLogLevel()
  {
    return ((Log)Log.getInstance()).getLogLevel();
  }

  /**
   *  Enable logging to screen.
   */
  public static void setLogToScreen( boolean enabled )
  {
    Log.getInstance().setLogToScreen( enabled );
  }

  /**
   *  Enable logging to screen.
   */
  public static void setLogToFile( boolean enabled )
  {
    Log.getInstance().setLogToFile( enabled );
  }

  /**
   *  Enable logging to screen.
   */
  public static void setLogToDB( boolean enabled )
  {
    Log.getInstance().setLogToDB( enabled );
  }

  /**
   *  Get a string with module and client info to use in
   *  a log message.
   */
  private static String getPrefixString( String moduleName )
  {
    String prefixString = null;
    if( moduleName != null )
    {
      prefixString = "[Module: " + moduleName;
    }
    String clientName = ClientNameMap.getInstance().getClientName();
    if( clientName != null )
    {
      if( prefixString == null )
      {
        prefixString = "[Client: " + clientName;
      }
      else
      {
        prefixString += " Client: " + clientName;
      }
    }
    if( prefixString != null )
    {
      prefixString += "]";
    }
    return prefixString;
  }

  /**
   *  Log a message.
   */
  public static void log( String msg, int severity, Throwable t )
  {
    //  Only call Log.log() if severity is less than the
    //  default log level.  This avoids the bottleneck of
    //  the Log.log() synchronization.
    if( severity <= getLogLevel() )
    {
      String text = getPrefixString( null ) + " " + msg;
      Log.log( text, severity, t );
    }
  }

  /**
   *  Log a message.
   */
  public static void log( String moduleName, String msg, int severity, Throwable t )
  {
    //  When logging a named section, the severity has
    //  to be less or equal to both the level for the named section
    //  and the default log level.
    int level = getLogLevel( moduleName );
    if( severity <= level && severity <= getLogLevel() )
    {
      String text = getPrefixString( moduleName ) + " " + msg;
      Log.log( text, severity, t );
    }
  }

  /**
   *  Log a debug message.
   */
  public static void debug( String moduleName, String msg )
  {
    log( moduleName, msg, Severity.DEBUG, null);
  }

  /**
   *  Log a verbose message.
   */
  public static void verbose( String moduleName, String msg )
  {
    log( moduleName, msg, Severity.VERBOSE_DEBUG, null);
  }

  /**
   *  Log an info message.
   */
  public static void info( String moduleName, String msg )
  {
    log( moduleName, msg, Severity.INFO, null);
  }

  /**
   *  Log a warning message.
   */
  public static void warning( String moduleName, String msg, Throwable t )
  {
    log( moduleName, msg, Severity.WARNING, t);
  }

  /**
   *  Log a warning message.
   */
  public static void warning( String moduleName, String msg )
  {
    log( moduleName, msg, Severity.WARNING, null);
  }

  /**
   *  Log an error message.
   */
  public static void error( String moduleName, String msg, Throwable t )
  {
    log( moduleName, msg, Severity.ERROR, t);
  }

  /**
   *  Log an error message.
   */
  public static void error( String moduleName, String msg )
  {
    log( moduleName, msg, Severity.ERROR, null);
  }
}


