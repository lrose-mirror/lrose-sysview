// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:39:31 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  FIDOConnection
//
//  $Id: FIDOConnection.java,v 1.13 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.client;

import edu.ucar.rap.fido.msg.*;

import edu.ucar.rap.util.log.*;
import edu.ucar.rap.msg.*;
import edu.ucar.rap.xml.EnvironmentVariables;

/**
 *  This class provides a simple synchronous interface to a FIDO server.  The
 *  code sample below shows the proper way to use this class to connect to
 *  a FIDO server and send a message.
 *
 *  <pre>
 *   FIDOConnection connection = new FIDOConnection( "fido-server-host", 4556 );
 *   boolean connected = connection.connect();
 *   if( connected )
 *   {
 *      //  Make a FIDO request.
 *      FIDORequest request = FIDORequestFactory.createPingRequest();
 *      //  send the request and get the response
 *      FIDOResponse response = connection.sendRequest( request );
 *      //  Disconnect
 *      connection.disconnect();
 *   }
 *   else
 *   {
 *      //  ERROR - Couldn't connect to the FIDO server.
 *   }
 *  </pre>
 *
 *  Important Note: This class is not thread-safe.  If you have more than one thread that
 *  will be sending requests to the server, you will need one FIDOConnection for each thread.
 *
 */
public class FIDOConnection implements IFIDOStateChangedObserver, IFIDOMsgHandler
{
  /** The default connection timeout value, in milliseconds. */
  public static final int DEFAULT_CONNECTION_TIMEOUT = 5000;
  /** The default message timeout value, in milliseconds. */
  public static final int DEFAULT_MSG_TIMEOUT = 300000; //  5 minutes.

  /** The FIDO server host. */
  private String host;
  /** The FIDO server port. */
  private int port;
  /** This flag indicates whether a connection to the server exists. */
  private boolean connected;
  /** The last response received. */
  private Msg response;
  /** Lock for connecting to the server. */
  private Object connectionLock = new Object();
  /** Lock for sending message. */
  private Object msgLock = new Object();

  /**
   *  Create a new FIDOConnection instance.  The host and the port will be
   *  taken from the values for the "FIDO_SERVER_HOST" and "FIDO_PORT"
   *  environment values.  If these are not set, then the FIDOProxy default
   *  values will be used.
   */
  public FIDOConnection()
  {
    String host = EnvironmentVariables.get( "FIDO_SERVER_HOST", FIDOProxy.DEFAULT_HOST );
    String strPort = EnvironmentVariables.get( "FIDO_PORT", "" + FIDOProxy.DEFAULT_PORT );
    int port = FIDOProxy.DEFAULT_PORT;
    try
    {
      port = Integer.valueOf( strPort ).intValue();
    }
    catch( NumberFormatException ex )
    {
      Log.warning( "The FIDO port must be an integer. Using default value.", null );
    }

    init( host, port );
  }

  /**
   *  Create a new FIDOConnection instance.
   *
   *  @param host
   *  @param port
   */
  public FIDOConnection( String host, int port )
  {
    init( host, port );
  }

  private void init( String host, int port )
  {
    this.host = host;
    this.port = port;
    FIDOProxy proxy = FIDOProxy.getFIDO();
    proxy.addFIDOStateChangedObserver( this );
    setConnected( ( ( proxy.getFIDOState() == FIDOProxy.FIDO_STATE_AVAILABLE ) ? true : false ) );
  }

  /**
   *  Get the state of the FIDO connection.
   *
   * @return Returns true if the client is connected to the server, otherwise returns false.
   */
  public boolean isConnected()
  {
    return connected;
  }

  /**
   *  Set the connection state.
   *
   * @return
   */
  private void setConnected( boolean connected )
  {
    this.connected = connected;
  }

  /**
   * Connect to the FIDO server, using the default timeout value.
   *
   * @return  Returns true if connection succeeded, false otherwise.
   */
  public boolean connect()
  {
    return connect( DEFAULT_CONNECTION_TIMEOUT );
  }

  /**
   *  Connect to the FIDO server.
   *
   * @param timeout The amount of time in milliseconds to wait for a successful connection.
   *
   * @return Returns true if connection succeeded, false otherwise.
   */
  public boolean connect( int timeout )
  {
    try
    {
      FIDOProxy proxy = FIDOProxy.getFIDO();
      setConnected( ( ( proxy.getFIDOState() == FIDOProxy.FIDO_STATE_AVAILABLE ) ? true : false ) );
      if( isConnected() )
      {
        Log.debug( "Trying to connect to FIDO when already connected.");
      }
      else
      {
        synchronized( connectionLock )
        {
          //  Start the client, and wait for it to connect.  When
          //  a connection is made, then fidoStateChanged() will be
          //  called, and that will wake up this thread.  If a connection
          //  is not made, then this thread will wake up after timeout
          //  milliseconds.
          proxy.startClient( port, host );
          try
          {
            connectionLock.wait( timeout );
          }
          catch( InterruptedException ignore ) {}

          if( ! isConnected() )
          {
            //  Did not connect, so stop the client thread.
            proxy.stopClient();
          }
        }
      }
    }
    catch ( Throwable t )
    {
      Log.error( "Trouble connecting to server", t );
    }
    return isConnected();
  }

  /**
   *  Disconnect from the FIDO server.
   */
  public void disconnect()
  {
    FIDOProxy proxy = FIDOProxy.getFIDO();
    proxy.stopClient();
  }

  /**
   *  Send a FIDO request.
   *
   * @param request
   * @return The response from FIDO.
   */
  public FIDOResponse sendRequest( FIDORequest request )
  {
    return sendRequest( request, DEFAULT_MSG_TIMEOUT );
  }

  /**
   *  Send a FIDO request.
   *
   * @param request
   * @param timeout
   * @return The response from FIDO.
   */
  public FIDOResponse sendRequest( FIDORequest request, int timeout )
  {
    request.finalizeMsg();
    Msg m = sendMsg( request.getMsg(), timeout );
    FIDOResponse response = new FIDOResponse( m );
    return response;
  }

  /**
   *  Send a message to the server.
   *
   * @param request The request message.
   * @return The response message.
   */
  public Msg sendMsg( Msg request )
  {
    return sendMsg( request, DEFAULT_MSG_TIMEOUT );
  }

  /**
   *  Send a message to the server.
   *
   * @param request The request message.
   * @param timeout The timeout value in milliseconds.
   * @return The response message.
   */
  public Msg sendMsg( Msg request, int timeout )
  {
    synchronized( msgLock )
    {
      try
      {
        this.response = null;
        FIDOProxy proxy = FIDOProxy.getFIDO();
        proxy.sendMsg( request, this );

        try
        {
          msgLock.wait( timeout );
        }
        catch( InterruptedException ignore ) {}

        //  If there is no response, then return an error message
        //  back to the caller.
        if( this.response == null )
        {
          response = request.createResponse();
          response.error( "Could not send message, timed out waiting for response.", null );
        }
      }
      catch( Throwable t )
      {

      }
      return this.response;
    }
  }

  /**
   *  Send a FIDO request asynchronously.
   *
   * @param request
   * @param handler
   */
  public void sendRequest( FIDORequest request, IFIDOMsgHandler handler )
  {
    Msg msg = request.getMsg();
    sendMsg( msg, handler );
  }

  /**
   *  Send a message asynchronously.
   *
   * @param msg
   * @param handler
   */
  public void sendMsg( Msg msg, IFIDOMsgHandler handler )
  {
    try
    {
      FIDOProxy proxy = FIDOProxy.getFIDO();
      proxy.sendMsg( msg, handler );
    }
    catch( Throwable t )
    {
      Log.error( "Trouble sending message.", t );
    }
  }

  /**
   *  This method is called when the state of the FIDO server
   *  changes.
   *
   * @param newState The new FIDO server state.
   */
  public void fidoStateChanged( int newState )
  {
    if( newState == FIDOProxy.FIDO_STATE_AVAILABLE )
    {
      synchronized( connectionLock )
      {
          connected = true;
          connectionLock.notifyAll();
      }
    }
    else
    {
      connected = false;
    }
  }

  /**
   *  Handle a FIDO response message.
   *
   * @param response The response message.
   * @return
   */
  public boolean handleMsg( Msg response )
  {
    synchronized( msgLock )
    {
      this.response = response;
      msgLock.notifyAll();
    }
    return true;
  }

  /**
   *  Connect to a FIDO server.
   *
   *   Usage: java edu.ucar.rap.alert.FIDOConnection [FIDO_SERVER_HOST=host] [FIDO_PORT=port] [timeout=timeout]
   */
  public static void main( String [] args )
  {
    try
    {
      final String usage = "Usage: java edu.ucar.rap.alert.FIDOConnection [FIDO_SERVER_HOST=host] [FIDO_PORT=port] [timeout=timeout]";
      EnvironmentVariables.init( args );
      String host = EnvironmentVariables.get( "FIDO_SERVER_HOST", FIDOProxy.DEFAULT_HOST );
      String strPort = EnvironmentVariables.get( "FIDO_PORT", "" + FIDOProxy.DEFAULT_PORT );
      int port = FIDOProxy.DEFAULT_PORT;
      try
      {
        port = Integer.valueOf( strPort ).intValue();
      }
      catch( NumberFormatException ex )
      {
        System.err.println( "The port argument must be a valid integer. Using default value." );
      }
      int timeout = DEFAULT_MSG_TIMEOUT;
      String strTimeout = EnvironmentVariables.get( "timeout", "" + DEFAULT_MSG_TIMEOUT );
      try
      {
        timeout = Integer.valueOf( strTimeout ).intValue();
      }
      catch( NumberFormatException ex )
      {
        System.err.println( "The port argument must be a valid integer. Using default value." );
      }

      System.out.println( "Connecting to FIDO." );
      FIDOConnection connection = new FIDOConnection( host, port );
      boolean connectedToFIDO = connection.connect( timeout );

      if( connectedToFIDO )
      {
        System.out.println( "Connected to FIDO (" + host + ":" + port + ")." );
      }
      else
      {
        System.out.println( "Did not connect to FIDO (" + host + ":" + port + ") after " + timeout + " milliseconds." );
      }

      //  Try to send a message that should get a response.
      System.out.println( "Sending PING request to FIDO." );
      FIDORequest request = FIDORequestFactory.createPingRequest();
      FIDOResponse response = connection.sendRequest( request, timeout );
      if( response.hasErrors() )
      {
        System.out.println( "The PING response contained errors." );
        response.printErrors( new java.io.OutputStreamWriter( System.out ) );
      }
      else
      {
        System.out.println( "Received PING response." );
      }
      connection.disconnect();
    }
    catch( Throwable t )
    {
      t.printStackTrace();
    }
    System.exit( 1 );
  }
}


