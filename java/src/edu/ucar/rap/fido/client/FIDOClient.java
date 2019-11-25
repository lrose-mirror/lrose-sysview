// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:39:4 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  FIDOClient
//
//  $Id: FIDOClient.java,v 1.14 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.client;
import java.io.*;
import java.net.*;
import edu.ucar.rap.util.misc.ThreadPool;
import edu.ucar.rap.msg.Msg;
import edu.ucar.rap.util.log.*;

import java.util.*;

/**
 *  This class manages a socket connection to a
 *  FIDO server.
 */
class FIDOClient implements Runnable
{
  /** The default client name. */
  protected static final String DEFAULT_CLIENT_NAME = "FIDOClient";

  /** Prefix for message threads. */
  protected static final String MSG_THREAD_PREFIX = "FIDOMsg";

  /** The server port. */
  protected int port = 4556;

  /** The server host. */
  protected String host = "localhost";

  /** The socket connection to the server. */
  protected Socket socket = null;

  /** When true, the client thread will stop. */
  protected boolean stop = false;

  /** When true, the client has a connection to the server. */
  protected boolean connectionOK = false;

  /** The FIDOProxy instance. */
  protected IFIDOClientClient proxy = null;

  /** Unsent message threads. */
  protected ArrayList msgSenders = new ArrayList();

  /** When true, client thread is paused.  */
  protected boolean paused = false;

  /**  Number of seconds to wait between connect retries */
  protected int sleepTime = 5;

  /**  Number of connect retries before quitting. */
  protected int maxRetries = 6;

  /**  Amount of time to wait after pausing before retrying (in seconds). */
  protected int waitAfterPaused = 30;

  /**  When true, messages will be sent asynchronously when possible. */
  protected boolean asyncMsg = true;

  /**  The thread pool for message sending. */
  protected ThreadPool msgThreadPool;

  /**
   *  Create a new FIDOClient instance.
   *
   *  @param proxy The FIDO proxy.
   */
  protected FIDOClient( IFIDOClientClient proxy )
  {
    this.proxy = proxy;
    try
    {
      msgThreadPool = new ThreadPool( MSG_THREAD_PREFIX, 1, 4 );
    }
    catch( Throwable t )
    {
      Log.error( "FIDOClient - Couldn't create thread pool.", t );
    }
  }

  /**
   *  Set the server port.
   *
   *  @param newPort the server port.
   */
  void setPort( int newPort )
  {
    port = newPort;
  }

  /**
   *  Get the server port.
   *
   * @return The server port.
   */
  int getPort()
  {
    return port;
  }

  /**
   *  Set the server host.
   *
   * @param newHost The server host.
   */
  void setHost( String newHost )
  {
    host = newHost;
  }

  /**
   *  Get the server host.
   *
   * @return The server host.
   */
  String getHost()
  {
    return host;
  }

  /**
   *  Get connection status.
   *
   * @return true if the connection is ok, false otherwise.
   */
  boolean isConnectionOK()
  {
    return connectionOK;
  }

  /**
   *  Get the socket.
   *
   * @return The socket.
   */
  Socket getSocket()
  {
    return socket;
  }

  /**
   *  Set paused.
   *
   * @param paused True if the client is in paused mode, false otherwise.
   */
  void setPaused( boolean paused )
  {
    this.paused = paused;
    Log.debug( "FIDOClient: " + ( paused ? "PAUSED" : "RUNNING" ) );
  }

  /**
   *  Find out if this client is paused.
   *
   * @return True if the client is in pasued mode, false otherwise.
   */
  boolean isPaused()
  {
    return paused;
  }

  /**
   *  Set asynchronous messaging.
   *
   * @param asyncMsg True for asynchronous messages, false for synchronous messages.
   */
  void setAsyncMsg( boolean asyncMsg )
  {
    this.asyncMsg = asyncMsg;
  }


  /**
   *  Attempt to connect to the server.
   *
   * @return Returns true if the socket was created successfully.
   */
  private boolean makeSocket()
  {
    boolean madeSocket = false;
    try {
      socket = new Socket( getHost(), getPort() );
      madeSocket = true;
    }
    catch( Throwable t )
    {
      Log.debug( "Couldn't make socket: " + t );
    }
    return madeSocket;
  }

  /**
   *  Run the client thread.
   */
  public void run()
  {
    try {
      stop = false;
      int numRetries = 0;
      boolean first = true;
      boolean connected = false;

      while( ! stop )
      {
        if( paused )
        {
          Log.verbose( "FIDOClient: in paused mode. sleeping for " + waitAfterPaused + " seconds." );
          try
          {
            Thread.sleep( waitAfterPaused * 1000 );
          }
          catch( Throwable t ) {}
          Log.verbose( "FIDOClient: done with pause. Attempting to reconnect again." );
          numRetries = 0;
          first = true;
          connected = false;
          setPaused( false );
        }


        if( ! connectionOK )
        {
          //  Attempt to connect.
          connectionOK = makeSocket();
        }

        if( connectionOK )//  && ! stop )
        {
          //
          //  Client has connection to server.
          //

          if( first )
          {
            // Just got connected or reconnected
            numRetries = 0;
            first = false;
            Log.info( "FIDOClient: Connected to FIDO Server \"" + getHost() +
                      ":" + getPort() + "\"." );

            if( ! connected )
            {
              proxy.setFIDOState( IFIDOStateChangedObserver.FIDO_STATE_AVAILABLE );
              connected = true;
            }

            // Resend all notification updates now:
            proxy.resendUpdates();
          }

          try
          {
            //  Handle next incoming message
            InputStream socketIn = socket.getInputStream();
            ObjectInputStream in = new ObjectInputStream( socketIn );
            Msg response = (Msg) in.readObject();

            Log.verbose( "FIDOClient.run() - Read message: " + response );
            handleMsg( response );
          }
          catch( IOException ioe )
          {
            if( ! stop )
            {
              Log.warning( "FIDOClient: Connection lost to FIDO server \"" + getHost() +
                           ":" + getPort() + "\".", ioe );
            }
            try
            {
              socket.close();
            }
            catch( Throwable t )
            {
            }
            socket = null;
            connectionOK = false;
            first = true;
          }
          catch( ClassNotFoundException cnfe )
          {
            Log.error( "Received a message with class problems.", cnfe );
          }
          catch( OutOfMemoryError oome )
          {
            //  The message was too big to fit in available memory, so
            //  clean up, log the error, and attempt to continue.
            System.gc();
            Log.error( "FIDOClient: Ran out of memory.", oome );
          }
        }
        else
        {
          //
          //  Client does NOT have connection to server.
          //

          if( numRetries >= maxRetries )
          {
            //  Could not make connection.
            Log.info( "FIDOClient: Could not connect to server \"" + getHost() +
                      ":" + getPort() + "\" after " + numRetries + " retries." );
            if( connected )
            {
              proxy.setFIDOState( IFIDOStateChangedObserver.FIDO_STATE_UNAVAILABLE );
              connected = false;
            }
            setPaused( true );
          }
          else
          {
            //  Sleep and try again
            try
            {
              Thread.sleep( sleepTime * 1000 );
            }
            catch( Throwable t )
            {
            }
            numRetries++;
          }
        }
      }
    }
    catch( Throwable t )
    {
      Log.error( "FIDO Client encountered unrecoverable error.", t );
      Log.info( "Stopping FIDOClient" );
    }
    finally
    {
      try
      {
        Log.info( "Stopping FIDOClient" );
        stopAllUnsentMessages();
        try
        {
          if( socket != null )
          {
            socket.close();
          }
        }
        catch ( Throwable t )
        {
        }
        socket = null;
        if( proxy.getFIDOState() == IFIDOStateChangedObserver.FIDO_STATE_AVAILABLE )
        {
          proxy.setFIDOState( IFIDOStateChangedObserver.FIDO_STATE_UNAVAILABLE );
        }
      }
      catch( Throwable t )
      {
        Log.warning( "Unexpected exception while stopping FIDOClient.", t );
      }
      finally
      {
        Log.verbose( "FIDOClient run() has ended." );
      }
      System.gc();
    }
  }

  /**
   *  Stop the client thread.
   */
  void stop()
  {
    stop = true;
  }

  /**
   *  Kills all of the live message threads.
   */
  private void stopAllUnsentMessages()
  {
    synchronized( msgSenders )
    {
      Log.debug( "Stopping unsent messages");
      Iterator iter = msgSenders.iterator();
      while( iter.hasNext() )
      {
        MsgSender ms = (MsgSender)iter.next();
        ms.stop();
      }
      msgThreadPool.stopThreads();
      msgSenders.clear();
      Log.debug( "Done stopping unsent messages" );
    }
  }

  /**
   *  Remove a thread from the collection of
   *  unsent message threads.
   *
   * @param ms The message sender.
   */
  void removeMsgThread( MsgSender ms )
  {
    synchronized( msgSenders )
    {
      msgSenders.remove( ms );
    }
  }

  /**
   *  Handle an incoming message.
   *
   * @param response
   */
  private void handleMsg( Msg response )
  {
    proxy.handleMsg( response );
  }

  /**
   *  Send a message, either synchronous or asynchronous.
   *
   *  @param request The message to send.
   *  @param asynchronous If true, the message will be sent asynchronously.
   */
  void sendMsg( Msg request, boolean asynchronous )
  {
    try
    {
      MsgSender sender = new MsgSender( request, this );

      if( asynchronous )
      {
        synchronized( msgSenders )
        {
          msgThreadPool.queue( sender );
          msgSenders.add( sender );
        }
      }
      else
      {
        sender.run();
      }
    }
    catch( Throwable t )
    {
      Log.error( "Could not send " + ( asynchronous ? "asynchronous" : "synchronous" )
                 + " message.", t );
    }
  }

  /**
   *  Send an asynchronous message.
   *
   * @param request The message to send.
   */
  void sendMsg( Msg request )
  {
    sendMsg( request, asyncMsg );
  }

}


