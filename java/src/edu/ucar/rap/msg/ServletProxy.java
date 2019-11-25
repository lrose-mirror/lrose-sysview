// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/20 14:50:41 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.msg;

import edu.ucar.rap.util.log.*;

import edu.ucar.rap.util.time.CalendarWrapper;
import java.io.*;
//import javax.servlet.*;
//import javax.servlet.http.*;
import java.net.*;

/**
 * Title:
 * Description:
 * Company:
 * @author
 * @version 1.0
 */

public class ServletProxy
{
  //private static ServletProxy instance = null;

  private static ScreenLog log = new ScreenLog();
  private static int msgNum = 0;

  public static int getNextMessageId()
  {
    return msgNum++;
  }

  public static Msg sendMsg( Msg request, String urlToMsgHandlingServletAsString )
  {
    Throwable error;
    String hostName = "<HOSTNAME>";
    String errorText = "";
    try
    {
      URL         url     = new URL( urlToMsgHandlingServletAsString );
      HttpMessage httpMsg = new HttpMessage( url );
      hostName = url.getHost();

      //Log.info( "ServletProxy: About to Send Message : " + request );
      // DO NOT LOG INFO - causes infinite logging for MsgLog.

      InputStream in = httpMsg.sendPostMessage( request );
      ObjectInputStream ois = new ObjectInputStream( in );
      Msg reply = (Msg) ois.readObject();

      //Log.info( "ServletProxy: Received Message Reply : " + reply );
      // DO NOT LOG INFO - causes infinite logging for MsgLog.

      return reply;
    }
    catch( Throwable t )
    {
      //Log.warning( "ServletProxy.sendMsg Check the TomCat logs for more information ( " + hostName + " :/opt/tomcat/logs)", t );
      // DO NOT LOG ERROR - causes infinite logging for MsgLog.
      errorText = "ServletProxy.sendMsg Check the TomCat logs for more information ( " + hostName + " :/opt/tomcat/logs)";
      Log.error( errorText, t );
      error = t;
    }

    Msg replyERROR = new Msg( "-1", "Failure" ); // return failure msg
    replyERROR.error( "Unable to send Msg " + request, error );

    return replyERROR;
  }

  public static void logError( String logString, Throwable t, String HOSTNAME )
  {
    Msg m = new Msg( "-1", "Log" );
    String exceptionString = "";
    if( t != null )
    {
      exceptionString = ExceptionToString.toString( t );
    }
    m.error( logString, t );
//    m.put( Msg.KEY_ERROR_SEVERITY, Msg.VALUE_SEVERITY_ERROR );
//    m.put( Msg.KEY_ERROR_DESCRIPTION, logString );
//    m.put( Msg.KEY_ERROR_EXCEPTION, exceptionString );
    sendMsg( m, HOSTNAME );
    log.logIt( logString, Severity.ERROR, t );
  }

  public static void logWarning( String logString, Throwable t, String HOSTNAME  )
  {
    Msg m = new Msg( "-1", "Log" );
    m.warning( logString, t );
    sendMsg( m, HOSTNAME );
    log.logIt( logString, Severity.WARNING, t );
  }

  public static void logInfo( String logString, Throwable t, String HOSTNAME  )
  {
    Msg m = new Msg( "-1", "Log" );
    String exceptionString = "";
    if( t != null )
    {
      exceptionString = ExceptionToString.toString( t );
    }

    // DONT SEND INFOS in Msg
//    m.error( logString, exceptionString );
//    m.put( Msg.KEY_ERROR_SEVERITY, Msg.VALUE_SEVERITY_INFO );
//    m.put( Msg.KEY_ERROR_DESCRIPTION, logString );
//    m.put( Msg.KEY_ERROR_EXCEPTION, exceptionString );
    sendMsg( m, HOSTNAME );
    log.logIt( logString, Severity.INFO, t );
  }

//  public static void logDebug( String logString )
//  {
//    // No Msg or Throwable for DEBUG.
//    log.logIt( "GSTREAM *DEBUG* LOG : " + logString, Severity.DEBUG, (Throwable)null );
//  }

  public static void logFatal( String logString, Throwable t, String HOSTNAME  )
  {
    Msg m = new Msg( "-1", "Log" );
    String exceptionString = "";
    if( t != null )
    {
      exceptionString = ExceptionToString.toString( t );
    }
//    m.put( Msg.KEY_ERROR_SEVERITY, Msg.VALUE_SEVERITY_FATAL );
//    m.put( Msg.KEY_ERROR_DESCRIPTION, logString );
//    m.put( Msg.KEY_ERROR_EXCEPTION, exceptionString );
    sendMsg( m, HOSTNAME );
    log.logIt( logString, Severity.FATAL, t );
  }

  public static void main( String[] args )
  {
    if( args.length != 1 )
    {
      System.out.println( "Usage:\n  java edu.ucar.rap.msg.ServletProxy [servlet_url]" );
      System.exit( 0 );
    }
    String servletURL = args[0];
    Msg    request    = new Msg( "ONE", IMsgConst.COMMAND_GET_TIME );
    Msg    response   = ServletProxy.sendMsg( request, servletURL );

    CalendarWrapper currentTime = (CalendarWrapper) response.get( edu.ucar.rap.msg.command.GetTimeCommand.KEY_TIMESTAMP );
    System.out.println( "Retrieved current time from " + servletURL + ": " + currentTime.toString() );
  }

}


