// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:52:4 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//////////////////////////////////////////////////////////////////////////////
// File: javaUtils.log.Log.java
// By David Leberknight
// This code may be freely distributed and reused by anyone, anytime.
// The Singleton Composite Log.

package edu.ucar.rap.util.log;

import java.net.*;
import java.io.*;
import java.util.Date;
import java.util.*;
import java.text.*;
public class Log implements ILog
{
  // All logging is synchronized using the Singleton Log object as the monitor.
  private static ILog fileLog;
  private static ILog screenLog;
  private static ILog dbLog;
  private static ILog msgLog;
  private static Log theInstance = null; // Singleton

  // Defaults:
  private static boolean logToScreen = true;
  private static boolean logToFile = true;
  private static boolean logToDB = false;
  private static boolean logToMsg = false;
  private static int     logLevel = Severity.WARNING;
  private static String  hostname = "unknown";
  private static String  appname = "unknown";
  private static String  msgServletURL = "localhost";

  static
  {
    theInstance = new Log();
    screenLog = new ScreenLog();

    hostname = getHostName();
  }

  private Log() {} // Singleton

  public static Log getInstance()
  {
    return theInstance;
  }

  //******* CONVENIENCE METHODS *******//
  public static void log( String text, int severity, Throwable t )
  {
    if( passesSeverityThreshhold( severity ))
    {
      getInstance().logIt( text, severity, t );
    }
  }

  public static void log(Hashtable h)
  {
    getInstance().logIt(h);
  }

  //verbose logging
  public static void verbose(String text)
  {
    if( passesSeverityThreshhold( Severity.VERBOSE_DEBUG ) )
    {
      log( text, Severity.VERBOSE_DEBUG, null);
    }
  }

  public static void verbose( Hashtable h )
  {
    if( passesSeverityThreshhold( Severity.VERBOSE_DEBUG ) )
    {
      h.put( ILog.LOG_SEVERITY, new Integer( Severity.VERBOSE_DEBUG ) );
      log( h );
    }
  }

  //debug info
  public static void debug(String text)
  {
    if( passesSeverityThreshhold( Severity.DEBUG ) )
    {
      log( text, Severity.DEBUG, null);
    }
  }

  public static void debug( Hashtable h )
  {
    if( passesSeverityThreshhold( Severity.DEBUG ) )
    {
      h.put( ILog.LOG_SEVERITY, new Integer( Severity.DEBUG ) );
      log( h );
    }
  }

  //info logging
  public static void info( String text )
  {
    if( passesSeverityThreshhold( Severity.INFO ) )
    {
      log( text, Severity.INFO, null );
    }
  }

  public static void info( Hashtable h )
  {
    if( passesSeverityThreshhold( Severity.INFO ) )
    {
      h.put( ILog.LOG_SEVERITY, new Integer( Severity.INFO ) );
      log( h );
    }
  }

  //warning error logging
  public static void warning( String text, Throwable t )
  {
    if( passesSeverityThreshhold( Severity.WARNING ) )
    {
      log( text, Severity.WARNING, t );
    }
  }

  public static void warning( Hashtable h )
  {
    if( passesSeverityThreshhold( Severity.WARNING ) )
    {
      h.put( ILog.LOG_SEVERITY, new Integer( Severity.WARNING ) );
      log( h );
    }
  }

  //error error logging
  public static void error( String text, Throwable t )
  {
    if( passesSeverityThreshhold( Severity.ERROR ) )
    {
      log( text, Severity.ERROR, t );
    }
  }

  public static void error( Hashtable h )
  {
    if( passesSeverityThreshhold( Severity.ERROR ) )
    {
      h.put( ILog.LOG_SEVERITY, new Integer( Severity.ERROR ) );
      log( h );
    }
  }

  //fatal error logging
  public static void fatal( String text, Throwable t )
  {
    if( passesSeverityThreshhold( Severity.FATAL ) )
    {
      log( text, Severity.FATAL, t );
    }
    //System.exit(0);
  }

  public static void fatal( Hashtable h )
  {
    if( passesSeverityThreshhold( Severity.FATAL ) )
    {
      h.put( ILog.LOG_SEVERITY, new Integer( Severity.FATAL) );
      //System.exit(0);
    }
  }

  private static boolean passesSeverityThreshhold( int severity )
  {
    Log log = (Log)getInstance();
    return ( severity <= log.getLogLevel() );
  }

  /////////////////////////////////////////////////////////////////////////////
  private static String getHostName( )
  {
      try
      {
          return java.net.InetAddress.getLocalHost().getHostName();
      }
      catch( Throwable t )
      {
          return "unknown";
      }
  }

  public void setFileNamePrefix( String prefix )
  {
    if( fileLog == null )
    {
      fileLog = new FileLog();
    }
    fileLog.setFileNamePrefix( prefix );
  }


  public void setAppName( String aName )
  {
    appname = aName;
  }

  public void setFilePath( String path )
  {
    if( fileLog == null )
    {
      fileLog = new FileLog();
    }
    fileLog.setFilePath( path );
  }

  public void setMsgServletURL( String url )
  {
//    if( msgLog == null )
//    {
//      msgLog = new MsgLog();
//    }
//    msgServletURL = url;
//    msgLog.setMsgServletURL( msgServletURL );
  }

  public static String timestamp()
  {
    String timeStamp = "<";
    Date today = new Date();
    timeStamp += DateFormat.getDateTimeInstance(
      DateFormat.SHORT, DateFormat.MEDIUM ).format( today );
    timeStamp += ">";
    return timeStamp;
  }

  public void setDBLog( ILog dbLog )
  {
    this.dbLog = dbLog;
  }

  public void setLogLevel( int ll )
  {
    logLevel = ll;
  }

  public int getLogLevel()
  {
    return logLevel;
  }

  public void setLogToScreen( boolean f )
  {
    logToScreen = f;
  }

  public void setLogToMsg( boolean f )
  {
    logToMsg = f;
  }

  public void setLogToDB( boolean f )
  {
    logToDB = f;
  }

  public boolean getLogToDB( )
  {
    return logToDB;
  }

  public void setLogToFile( boolean f )
  {
    logToFile = f;
  }

  public synchronized void logIt( String text, int severity, Throwable t )
  {
    Hashtable h = new Hashtable();
    h.put(ILog.LOG_SEVERITY,new Integer(severity));
    if( t != null )
    {
      h.put(ILog.LOG_EXCEPTION_INFO,t);
    }
    h.put(ILog.LOG_PRIMARY_INFO,text);
    logIt( h );
  }

  public synchronized void logIt( Hashtable h )
  {
    Integer sevObject = (Integer) h.get( ILog.LOG_SEVERITY );
    int severity = sevObject.intValue();

    String text = (String)(h.get(LOG_PRIMARY_INFO));
    Throwable t = (Throwable)(h.get(LOG_EXCEPTION_INFO));

    if( h.get( ILog.LOG_APPLICATION ) == null )
    {
      h.put(ILog.LOG_APPLICATION,appname);
    }

    h.put(ILog.LOG_NODE,hostname);

    String exceptionText = "";

    if( t != null )
    {
      exceptionText = ExceptionToString.toString( t );
    }

    if( text == null )
    {
      text = "(null text)";
    }

    // Make sure that h has an exception if ERROR
    // Warning doesn't need and exception.
    Throwable bug = (Throwable)h.get( ILog.LOG_EXCEPTION_INFO );
    if( bug == null )
    {
      //if( severity == Severity.ERROR || severity == Severity.WARNING )
      if( severity == Severity.ERROR )
      {
        try
        {
          throw new Exception( "Log-generated Exception to get stack trace" );
        }
        catch( Exception e )
        {
          exceptionText = ExceptionToString.toString( e );
          h.put(ILog.LOG_EXCEPTION_INFO, e);
        }
      }
    }

//    // Log everything to the screen:
//    if( logToScreen )
//    {
//      screenLog.logIt( text, severity, t );
//    }

    // Check the logging severity level to see if we should log to file or db.
    // If the logging severity level is WARNING and this message is DEBUG
    // then don't log it.  (Assumes the javaUtils.Severity constants).
    if( severity <= getLogLevel() )
    {
      if( logToScreen )
      {
        screenLog.logIt( h );
      }
      if( logToFile )
      {
        try
        {
          // If the client has passed in a file name base, use it.
          if( fileLog == null )
          {
            fileLog = new FileLog();
          }
          fileLog.logIt( h );
        }
        catch( Throwable t2 )
        {
          text = "Unable to log to file: " +  text + " : " + exceptionText;
          h.put( "LOG ERROR", text + " : " + t2 );
          screenLog.logIt( h );
        }
      }
      if( logToMsg )
      {
        try
        {
          //msgLog.setFileNamePrefix( msgServletURL );
          msgLog.logIt( h );
        }
        catch( Throwable t6 )
        {
          text = "Unable to log to msg: " +  text + " : " + exceptionText + " : " + t6;
          h.put( "LOG ERROR", text );
          screenLog.logIt( h );
        }
      }
      if( logToDB )
      {
        try
        {
          if( dbLog == null )
          {
            throw new Exception( "DB connection never initialized." );
          }
          dbLog.logIt( h );
        }
        catch( Throwable t3 )
        {
          text = "Unable to log to DB !!! " + text + " : " + exceptionText;
          logItButNotToDB( text, Severity.ERROR, t3 );
        }
      }
    }
  }

  // some database (and JDBC) errors should not be logged to the database....
  public synchronized void logItButNotToDB( String msg, int severity, Throwable t )
  {
    if( passesSeverityThreshhold( severity ) )
    {
      // Turn off DB logging, logIt, then turn DB logging back the way it was.
      boolean b = getLogToDB();
      theInstance.setLogToDB( false );
      theInstance.logIt( msg, severity, t );
      theInstance.setLogToDB( b );
    }
  }
}


