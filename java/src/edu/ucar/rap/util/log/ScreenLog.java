// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:52:16 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//////////////////////////////////////////////////////////////////////////////
// File: javaUtils.log.ScreenLog.java
// By David Leberknight
// This code may be freely distributed and reused by anyone, anytime.
// Log to the screen / java console.

package edu.ucar.rap.util.log;

import java.net.*;
import java.io.*;
import java.util.*;
import java.text.*;

public class ScreenLog implements ILog
{
  private static final String sep = "- - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -";

  public ScreenLog() { }

  public synchronized void logIt( String text, int severity, Throwable t )
  {
//    if( text == null )
//    {
//      text = " WARNING: null log text.";
//    }
//
//    if( t != null )
//    {
//      text += " : " + ExceptionToString.toString( t );
//    }
//    logIt( Log.timestamp(), severity, text );

    Hashtable h = new Hashtable();

    h.put(ILog.LOG_SEVERITY,new Integer(severity));
    if( t != null )
    {
      h.put(ILog.LOG_EXCEPTION_INFO,t);
    }
    h.put(ILog.LOG_PRIMARY_INFO,text);

    //logIt( Log.timestamp(), severity, message );
    logIt( h );

  }

  public synchronized void logIt( Hashtable h )
  {
//    Integer sevObject = (Integer) h.get( LOG_SEVERITY );
//    int severity = sevObject.intValue();
//
//    String text = (String)(h.get(LOG_PRIMARY_INFO));
//    Throwable t = (Throwable)(h.get(LOG_EXCEPTION_INFO));
//
//    if( text == null )
//    {
//      text = " WARNING: null log text.";
//    }
//
//    if( t != null )
//    {
//      text += " : " + ExceptionToString.toString( t );
//    }
//    logIt( Log.timestamp(), severity, text );

    logIt( Log.timestamp(), h );//severity, message );

  }

  public synchronized void logItButNotToDB( String msg, int severity, Throwable t )
  {
    logIt( msg, severity, t );
  }

  private void outputMessage( String msg )
  {
    // One line at a time...
    msg = msg.replace( '\r', ' ' );
    String oneLineString = "";
    String remainingString = msg;
    int i = remainingString.indexOf( '\n' );
    boolean atLeastOne = false;
    while( i > -1 )
    {
      atLeastOne = true;
      oneLineString = remainingString.substring( 0, i );
      System.out.println( oneLineString );
      remainingString = remainingString.substring( i + 1,
        remainingString.length() );
      i = remainingString.indexOf( '\n' );
      if( remainingString.trim().length() == 0 )
      {
        i = -1;
      }
    }

    if( ! atLeastOne )
    {
      System.out.println( msg );
    }
    else
    {
      if( remainingString.trim().length() != 0 )
      {
        System.out.println( remainingString );
      }
    }
  }

//  public synchronized void logIt( String timestamp, int sev, String msg )
  public synchronized void logIt( String timestamp, Hashtable h )
  {
    try
    {
      Integer sevObject = (Integer) h.get( LOG_SEVERITY );
      int sev = sevObject.intValue();
      //ing logString = timestamp + " " + Severity.asText( sev ) + " " + msg;
      String msg = "";
      if( sev <= Severity.WARNING )
      {
        // Put the separator for Warnings and Errors, not Debugs or Infos.
        msg = sep + '\n' + msg;
      }


      //String text = (String)(h.get(LOG_PRIMARY_INFO));
      Throwable t = (Throwable)(h.get(LOG_EXCEPTION_INFO));

      //String msg = "";//text;

      msg += timestamp + " " + Severity.asText( sev );// + " " + formatMsg( msg );

//      if( text == null )
//      {
//        msg = "(null text)";
//      }

      if( t != null )
      {
        msg += " : " + ExceptionToString.toString( t );
      }

      Enumeration msgKeys = h.keys();
      while( msgKeys.hasMoreElements() )
      {
        String key = (String)msgKeys.nextElement();
        // 2 special cases: Severity and Throwable
        if( ! key.equals( ILog.LOG_SEVERITY ) && ! key.equals( ILog.LOG_EXCEPTION_INFO ) )
        {
          msg += " : " + h.get( key ).toString();
        }
      }

     // msg = formatMsg( msg );
      outputMessage( msg );
    }
    catch( Throwable t )
    {
      System.out.println( "Couldn't log error!  Caught: " +
        ExceptionToString.toString( t ) );
    }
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

  public void setLogToFile( boolean f )
  {
  }

  public void setLogToScreen( boolean f )
  {
  }

  public void setLogToMsg( boolean f )
  {
  }

  public void setMsgServletURL( String url )
  {
  }
}




