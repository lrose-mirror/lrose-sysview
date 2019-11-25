// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/13 16:4:39 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  MsgHandlerRMI
//
//  $Id: MsgHandlerRMI.java,v 1.4 2012/09/20 22:47:29 gaydos Exp $
//
package edu.ucar.rap.msg;

import edu.ucar.rap.util.db.DBLog;
import edu.ucar.rap.util.db.LogDBSetup;
import java.rmi.*;
import edu.ucar.rap.msg.command.*;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.xml.EnvironmentVariables;
import java.rmi.registry.*;

/**
 *  This class handles messages through RMI.
 */
public class MsgHandlerRMI extends edu.ucar.rap.msg.MonitorableRMIService implements IMsgHandlerRMI
{
  /**
   *  Create a new MsgHandlerRMI instance.
   */
  public MsgHandlerRMI() throws java.rmi.RemoteException
  {
  }

  /**
   *  Handle a message.
   *
   *  @param request The request message.
   *  @return The response message.
   */
  public Msg handleMsg( Msg request ) throws RemoteException
  {
    Msg response = request.createResponse();
    ICommand cmd = null;
    String command = (String)request.get( Msg.KEY_COMMAND );

    try
    {
      // create a new command handler
      Log.debug( "MsgHandlerRMI.handleMsg() - Got the message " + response + "." );
      cmd = makeCommand( request );
      Log.debug( "MessageHandlerImpl.handleMsg() - Made the handler." );

      // handle this command
      cmd.handleCommand( request, response );
    }
    catch( Throwable t )
    {
      Log.error( "MsgHandlerRMI.handleMsg() - Unable to handle command:" + command, t );

      response.error( "MsgHandlerRMI.handleMsg() - Unable to create command handler for: " + command, t  );
    }

    return response;
  }


  /**
   *  Make a command handler to handle the request.
   */
  protected ICommand makeCommand( Msg request ) throws ClassNotFoundException,
                                                       IllegalAccessException,
                                                       InstantiationException
  {
    /* Create the appropriate Command Handler */
    String cmdName = (String)request.get( Msg.KEY_COMMAND );
    Class cmdClass = Class.forName( cmdName );
    ICommand cmd = (ICommand)cmdClass.newInstance();

    return cmd;
  }

  private static void configureLogging()
  {
    String logToScreen = EnvironmentVariables.get("LOG_TO_SCREEN", "true" );
    String logToFile = EnvironmentVariables.get("LOG_TO_FILE", "true" );
    String logToDB = EnvironmentVariables.get("LOG_TO_DB", "false" );
    String logLevel = EnvironmentVariables.get("LOG_LEVEL", "INFO" );

    int severity = Severity.asInt( logLevel );
    Log.getInstance().setLogLevel( severity );

    boolean logToScreenB = true;
    boolean logToFileB = true;
    boolean logToDBB = true;
    try
    {
      logToScreenB =  new Boolean( logToScreen ).booleanValue();
      logToFileB = new Boolean( logToFile ).booleanValue();
      logToDBB = new Boolean( logToDB ).booleanValue();
    }
    catch( Throwable ignore ){}
    Log.getInstance().setLogToScreen( logToScreenB );
    Log.getInstance().setLogToFile( logToFileB );
    Log.getInstance().setAppName( "MsgHandlerRMI" );
    Log.getInstance().setFileNamePrefix( "MsgHandlerRMI" );
    Log.getInstance().setFilePath( EnvironmentVariables.get("LOG_DIR", "." ) );
    Log.getInstance().setLogToDB( logToDBB );
    Log.getInstance().setDBLog( new DBLog( new LogDBSetup() ) );
  }


  /**
   *  Start or stop this service.
   */
  public static void main( String[] args )
  {
    try
    {
      EnvironmentVariables.init( args );
      configureLogging();

      String serviceName = EnvironmentVariables.get( "service_name", SERVICE_NAME );

      if( args.length > 0 )
      {
        if( args[0].equals( "stop" ) )
        {
          Naming.unbind( serviceName );
          return;
        }
      }

      /* try to get the RMI Registry */
      Registry registry = LocateRegistry.getRegistry();

      /* Check to see if there is an active registry */
      try
      {
        String[] list = registry.list();
        Log.info( "Found existing registry." );
      }
      catch( Throwable t )
      {
        Log.info( "TRYING TO create new registry." );
        registry = LocateRegistry.createRegistry( registry.REGISTRY_PORT );
      }

      /* check to see if this service is already bound to the registry */
      if( registry.list().length > 0 )
      {
        Remote remote = registry.lookup( serviceName );
        if( remote != null )
        {
          Log.info( serviceName + " service is already bound to this registry.  Exiting" );
          System.exit( 0 );
        }
      }

      Log.info( "TRYING TO register " + serviceName + " with RMI registry." );
      MsgHandlerRMI mh = new MsgHandlerRMI();
      registry.rebind( serviceName, mh );

      Log.info( "Success." );
    }
    catch( Throwable t )
    {
      Log.warning( "Unable to register MsgHandlerRMI with RMI registry. " + args, t );
      System.exit( 1 );
    }
  }
}


