// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/13 16:4:36 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.msg;

import edu.ucar.rap.util.log.*;
import java.rmi.*;

import edu.ucar.rap.msg.command.PassMsgToRMICommand;
import edu.ucar.rap.xml.EnvironmentVariables;

import java.util.Hashtable;

import edu.ucar.rap.util.time.CalendarWrapper;

/**
 * Title:
 * Description:
 * Company:
 * @author
 * @version $Id: RMIProxy.java,v 1.2 2012/09/20 22:47:29 gaydos Exp $
 */

public class RMIProxy
{
  /** After 5 minutes do not use a cached connection */
  private final static int TIME_OUT_SECONDS = 300;

  /** List of connections, keyed by RMI connect string */
  private static Hashtable serviceCache   = new Hashtable();

  /** Date that the connection was established */
  private static Hashtable serviceAgeHash = new Hashtable();

  /** Screen log */
  private static ScreenLog log = new ScreenLog();

  /** Unique number for a message */
  private static int msgNum = 0;

  /** This determines if we should use a firewall proxy if RMI connection fails */
  private static boolean enableMessageForwardingToServlet = false;

  /**
   * Default Constructor
   */
  public RMIProxy()
  {
  }


  /**
   * Get a unique message ID
   *
   * @return A unique message ID
   */
  public static int getNextMessageId()
  {
    return msgNum++;
  }


  /**
   * Set the flag to forward messages (default is false)
   *
   * @param enableMsgForwarding
   */
  public static void setEnableMessageForwarding( boolean enableMsgForwarding )
  {
    enableMessageForwardingToServlet = enableMsgForwarding;
  }

  /**
   * Send a request to an RMI service
   *
   * @param request The request to send to the RMI service
   * @param rmihost The hostname where the RMI service is running
   * @return The response message
   */
  public static Msg sendMsg( Msg request, String rmihost )
  {
    return sendMsg( request, rmihost, IMsgHandlerRMI.SERVICE_NAME );
  }


  /**
   * Send a request to an RMI service
   *
   * @param request The request to send to the RMI service
   * @param rmihost The hostname where the RMI service is running
   * @param serviceName The name of the RMI service
   * @return The response message
   */
  public static Msg sendMsg( Msg request, String rmihost, String serviceName )
  {
    Throwable error = null;

    try
    {
      /* get the remote service */
      IMsgHandlerRMI messageHandler = findRemoteService( rmihost + serviceName );

      /* send the message to the remote service */
      Msg reply = messageHandler.handleMsg( request );

      return reply;
    }
    catch( Throwable t0 )
    {
      if( enableMessageForwardingToServlet )
      {
        try
        {
          Msg msgReq = new Msg( IdGenerator.getId(), PassMsgToRMICommand.COMMAND_PASS_TO_RMI );
          msgReq.put( PassMsgToRMICommand.KEY_MESSAGE_REQUEST, request );
          msgReq.put( PassMsgToRMICommand.KEY_RMI_HOST, rmihost );

          Msg msgRes = ServletProxy.sendMsg( msgReq, EnvironmentVariables.get( "FIREWALL_SERVLET_URL" ) );

          return (Msg) msgRes.get( PassMsgToRMICommand.KEY_MESSAGE_RESPONSE );
        }
        catch( Throwable t1 )
        {
          Log.warning( "RMIProxy.sendMsg", t1 );
          error = t1;
        }
      }
      else
      {
        Log.warning( "RMIProxy.sendMsg", t0 );
        error = t0;
      }
    }

    /* create an error message */
    Msg replyERROR = new Msg( "-1", "Failure" ); // return failure msg
    replyERROR.warning( "Unable to send Msg " + request, error );

    return replyERROR;
  }


  /**
   * Find the requested RMI service, either from the cache or make a new connection
   *
   * @param rmiConnectString The string passed to the Naming.lookup method ("rmi://host:port/service_name")
   * @return The service named by the rmiConnectString parameter
   */
  private static IMsgHandlerRMI findRemoteService( String rmiConnectString ) throws Throwable
  {
    IMsgHandlerRMI service = null;

    /* try to find the service in the cache */
    if(serviceCache.get(rmiConnectString) != null)
    {
      CalendarWrapper now  = CalendarWrapper.now();
      CalendarWrapper then = (CalendarWrapper) serviceAgeHash.get(rmiConnectString);

      /* if the service has not timed out, get it and update the age hash */
      if(now.getTime() - then.getTime() < TIME_OUT_SECONDS)
      {
        service = (IMsgHandlerRMI) serviceCache.get(rmiConnectString);
        serviceAgeHash.put(rmiConnectString, CalendarWrapper.now());
      }
    }

    /* test to see if the connection is still valid */
    if( service != null )
    {
      try
      {
        CalendarWrapper cw = service.getServiceInitDate();
      }
      catch( Throwable ignore )
      {
        /* the connection is no longer valid, set this to null so we reconnect */
        service = null;
      }
    }

    /* if the service was not found in the cache, make a new one */
    if( service == null )
    {
      service = (IMsgHandlerRMI) Naming.lookup( rmiConnectString );
      serviceCache.put( rmiConnectString, service );
      serviceAgeHash.put( rmiConnectString, CalendarWrapper.now() );
    }

    return service;
  }


  /**
   * Log an error
   *
   * @param logString The error message
   * @param t The throwable object
   * @param rmiHost The rmi host
   */
  public static void logError( String logString, Throwable t, String rmiHost )
  {
    Msg m = new Msg( "-1", "Log" );
    m.error( logString, t );
    sendMsg( m, rmiHost  );
    log.logIt( logString, Severity.ERROR, t );
  }


  /**
   * Log a warning message
   *
   * @param logString The warning message
   * @param t The throwable object
   * @param rmiHost The rmi host
   */
  public static void logWarning( String logString, Throwable t, String rmiHost  )
  {
    Msg m = new Msg( "-1", "Log" );
    m.warning( logString, t );
    sendMsg( m , rmiHost );
    log.logIt( logString, Severity.WARNING, t );
  }


  /**
   * Log an info message
   *
   * @param logString The info message
   * @param t The throwable object
   * @param rmiHost The rmi host
   */
  public static void logInfo( String logString, Throwable t, String rmiHost  )
  {
    Msg m = new Msg( "-1", "Log" );
    String exceptionString = "";
    if( t != null )
    {
      exceptionString = ExceptionToString.toString( t );
    }
    sendMsg( m, rmiHost  );
    log.logIt( logString, Severity.INFO, t );
  }


  /**
   * Log a debug message
   *
   * @param logString The debug message
   */
  public static void logDebug( String logString )
  {
    // No Msg or Throwable for DEBUG.
    log.logIt( "GSTREAM *DEBUG* LOG : " + logString, Severity.DEBUG, (Throwable)null );
  }


  /**
   * Log a fatal message
   *
   * @param logString The fatal message
   * @param t The throwable object
   * @param rmiHost The rmi host
   */
  public static void logFatal( String logString, Throwable t, String rmiHost  )
  {
    Msg m = new Msg( "-1", "Log" );
    String exceptionString = "";
    if( t != null )
    {
      exceptionString = ExceptionToString.toString( t );
    }
    sendMsg( m, rmiHost );
    log.logIt( logString, Severity.FATAL, t );
  }
}


