// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:39:9 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  FIDOProxy
//
//  $Id: FIDOProxy.java,v 1.20 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.client;


import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.fido.data.*;

import java.net.*;
import java.util.*;

/**
 *  The FIDOProxy class handles messages for the client.
 *  Incoming messages are handled by handleMsg(), and
 *  outgoing messages are sent by sendMsg().
 */
public class FIDOProxy implements IFIDOClientClient, IFIDOStateChangedObserver
{
  /** Run ping thread only while there are pending messages (default). */
  public static final int PING_STRATEGY_MESSAGE = 1;

  /** Run ping thread continuously. */
  public static final int PING_STRATEGY_ALWAYS  = 2;

  /** Don't run the ping thread. */
  public static final int PING_STRATEGY_NEVER   = 3;

  /** Default FIDO server port */
  public static final int DEFAULT_PORT = 4556;  // default

  /** Default FIDO server host */
  public static final String DEFAULT_HOST = "localhost";  // default (for testing)

  /** FIDOProxy is a singleton. */
  private static FIDOProxy fido = null;

  /**
   *  Flag indicates whether stopPing() should interrupt the ping thread.
   *  This speeds up the stopping of the thread, but might cause trouble.
   */
  private static final boolean INTERRUPT_PING = true;

  /** FIDOProxy currently supports one client. */
  private FIDOClient client = null;

  private int pingStrategy = PING_STRATEGY_MESSAGE;

  private HashMap pendingRequests = new HashMap();

  private PingThread ping = null;

  /** Message timeout. */
  private int timeoutSeconds = 30;

  /** Time to wait after message timeout before retrying. */
  private int timeBetweenRetries = 5;

  /** Maximum number of retries before giving up. */
  private int numRetries = 6;

  /** The current FIDO connection state. */
  private int fidoState = FIDO_STATE_UNAVAILABLE;

  /** The registered state changed observers. */
  private ArrayList stateChangedObservers = new ArrayList();

  /** The active update notification requests. */
  private HashMap notifications = new HashMap();

  /** Flag indicating whether notification updates are enabled or disabled. */
  private boolean notificationsEnabled = true;

  private static Object lock;

  /**
   *  This class holds the necessary information
   *  required to resend update notification requests.
   */
  private class NotificationMsg
  {
    protected Msg request;
    protected IFIDOMsgHandler handler;
    protected boolean enabled = notificationsEnabled;

    protected NotificationMsg( Msg r, IFIDOMsgHandler h )
    {
      request = r;
      handler = h;
    }
    protected Msg getRequest() { return request; }
    protected IFIDOMsgHandler getHandler() { return handler; }
    protected void setEnabled( boolean e ) { enabled = e; }
    protected boolean isEnabled() { return enabled; }
    protected String getId() { return (String)request.get( FIDOMsgConst.KEY_ID ); }
  }

  static
  {
    fido = new FIDOProxy();
    lock = fido;
  }

  /**
   *   Get the FIDOProxy instance.
   */
  public static FIDOProxy getFIDO() // Singleton "virtual constructor"
  {
    return fido;
  }

  /**
   * Optionally set synch lock. Do before calling getFido() the first time.
   */
  public static void setLock( Object mutex )
  {
    lock = mutex;
  }

  /**
   * FIDOProxy is a Singleton.  See getFIDO().
   */
  private FIDOProxy()
  {
  }

  /**
   *  Set the message timeout, in seconds.
   */
  public void setMessageTimeout( int timeout )
  {
    synchronized ( lock ) {
      timeoutSeconds = timeout;
      numRetries = timeoutSeconds / timeBetweenRetries;
    }
  }

  /**
   *  Get the message timeout.
   */
  public int getMessageTimeout()
  {
    return timeoutSeconds;
  }

  /**
   *  Get the number of retries allowed.
   */
  public int getNumRetries()
  {
    return numRetries;
  }

  /**
   *  Get the time to wait between retries.
   */
  public int getTimeBetweenRetries()
  {
    return timeBetweenRetries;
  }

  /**
   *  Get the average ping response time.
   */
//  public synchronized int getAvgPingResponseTime()
//  {
//    if( ping != null )
//    {
//      return ping.getAvgPingResponseTime();
//    }
//    return 0;
//  }

  /**
   *  Set asynchronous message mode for the client.
   *  If this is set to false, then the ping strategy is
   *  automatically set to PING_STRATEGY_NEVER.  It is
   *  not recommended to run the ping thread when
   *  asynchronous messaging is turned off.
   */
  public void setAsyncMsg( boolean asyncMsg )
  {
    synchronized ( lock ) {
        if( !asyncMsg )
        {
          setPingStrategy( PING_STRATEGY_NEVER );
        }
        client.setAsyncMsg( asyncMsg );
    }
  }

  /**
   *  Set ping strategy.
   */
  public void setPingStrategy( int strategy )
  {
    synchronized ( lock ) {
        pingStrategy = strategy;
        if( pingStrategy == PING_STRATEGY_ALWAYS && client != null && client.isConnectionOK() )
        {
          startPing();
        }
        else if( pingStrategy == PING_STRATEGY_NEVER )
        {
          stopPing();
        }
    }
  }

  /**
   *  Get the ping strategy.
   */
  public int getPingStrategy()
  {
    return pingStrategy;
  }

  /**
   *  Add an observer to be notified when the FIDO state changes.
   */
  public void addFIDOStateChangedObserver( IFIDOStateChangedObserver o )
  {
    synchronized ( lock ) {
        stateChangedObservers.add( o );
    }
  }

  /**
   *  Remove a FIDO state change observer.
   */
  public void removeFIDOStateChangedObserver( IFIDOStateChangedObserver o )
  {
    synchronized( lock )
    {
      stateChangedObservers.remove( o );
    }
  }

  /**
   *  Start the client using the default port and host.
   */
  public void startClient()
  {
    Log.warning( "Old FIDO client is starting.  This should no longer be used.", null );
    startClient( DEFAULT_PORT, DEFAULT_HOST );
  }

  /**
   *  Start the client.
   *
   *  @param u The FIDO server URL.
   */
  public void startClient( URL u )
  {
    String host = u.getHost();
    int port = ( u.getPort() != -1 ) ? u.getPort() : DEFAULT_PORT;
    startClient( port, host );
  }

  /**
   *  Start the client.
   *
   * @param port The FIDO server port.
   * @param host The FIDO server host.
   */
  public void startClient( int port, String host)
  {
    synchronized( lock )
    {
      client = new FIDOClient( this );
      client.setPort( port );
      client.setHost( host );

      Thread t = new Thread( client );
      t.start();
    }
  }

  /**
   *  Start the ping thread, which monitors the FIDO connection.
   */
  private void startPing()
  {
    if( ping == null )
    {
      ping = new PingThread();
      ping.start();
    }
  }

  /**
   *  Stop the client.
   */
  public void stopClient()
  {
    synchronized ( lock ) {
        stopPing();
        if( client.connectionOK )
        {
    //      client.stopPending();
          Msg m = new Msg( edu.ucar.rap.msg.IdGenerator.getId(), FIDOMsgConst.COMMAND_QUIT );
          client.sendMsg( m, false );
        }
        client.stop();
    }
  }

  /**
   *  Stop the ping thread.
   */
  private void stopPing()
  {
    if( ping != null)
    {
      ping.stopPing();
      try
      {
        if( INTERRUPT_PING )
        {
          ping.interrupt();
        }
        ping.join();
      }
      catch (Throwable t)
      {
      }
      ping = null;
    }
  }

  /**
   *   Handle an incoming message.  The message handling
   *   will be delegated to the message handler if one
   *   has been registered.
   *
   * @param response The incoming message.
   */
  public void handleMsg( Msg response )
  {
    synchronized ( lock ) {
        String id = (String)response.get( Msg.KEY_ID );

        String error = (String)response.get( FIDOMsgConst.KEY_FIDO_ERROR );
        boolean msgNotSent = error != null && error.equals( FIDOMsgConst.VALUE_FIDO_ERROR_MESSAGE_NOT_SENT );
        if( id != null )
        {
          IFIDOMsgHandler handler = (IFIDOMsgHandler)pendingRequests.get( id );
          if( handler != null )
          {
            boolean removeHandler = handler.handleMsg( response );
            if( removeHandler || msgNotSent )
            {
              Log.verbose( "FIDOProxy.handleMsg() - Removing (" + id + ", " + handler +
                         ") from pendingRequests.");
              pendingRequests.remove( id );

              if( ( pingStrategy == PING_STRATEGY_MESSAGE ) &&
                  ( pendingRequests.size() == 0 ) )
              {
                stopPing();
              }
            }
          }
          else
          {
            Log.warning( "FIDOProxy.handleMsg() - No message handler for message received: " + response, null );
          }
        }
        else
        {
          Log.warning( "FIDOProxy.handleMsg() - Received invalid message (null id): " + response, null );
        }
    }
  }

  /**
   *  Send a synchronous message to the FIDO server, with a timeout.
   *
   *  @param request The request message.
   *  @param timeout Maximum amount of time to wait for response, in milliseconds.
   *  @return The response message.
   *
   */
  public Msg sendMsgSynch( Msg request, long timeout )
  {
    synchronized ( lock ) {
        SynchMsgHandler mh = new SynchMsgHandler( lock );
        mh.setTimeout( timeout );
        return sendMsgSynch( request, mh );
    }
  }

  /**
   *  Send a synchronous message.
   *
   *  @param request The request message.
   *  @return The response message.
   */
  public Msg sendMsgSynch( Msg request )
  {
    SynchMsgHandler mh = new SynchMsgHandler( lock );
    return sendMsgSynch( request, mh );
  }

  /**
   *
   */
  private Msg sendMsgSynch( Msg request, SynchMsgHandler mh )
  {
    return mh.sendMsg( request );
  }

  /**
   *  Send an asynchronous message.
   */
  public void sendMsg( Msg request, IFIDOMsgHandler handler )
  {
    synchronized ( lock ) {
        //  Save new data notification requests so they can be resent.
        if( request.isa( FIDOMsgConst.COMMAND_REGISTER_DATA_OBSERVER ) )
        {
          addUpdate( request, handler );
        }
        else if( request.isa( FIDOMsgConst.COMMAND_REMOVE_DATA_OBSERVER ) )
        {
          removeUpdate( request );
        }

        if( fidoState == FIDO_STATE_AVAILABLE )
        {
          //  FIDO is available, so send the message.
          if( handler != null )
          {
            Log.verbose( "FIDOProxy.sendMsg() - Adding (" + request.get( Msg.KEY_ID ) + ", " +
                       handler + ") to pendingRequests.");
            pendingRequests.put( request.get( Msg.KEY_ID ), handler );
          }
          client.sendMsg( request );

          if( pingStrategy == PING_STRATEGY_MESSAGE )
          {
            startPing();
          }
        }
        else
        {
          // FIDO is unavailable
          if( request.isa( FIDOMsgConst.COMMAND_REGISTER_DATA_OBSERVER ) )
          {
            // no-op, message will be sent when connection reestablished
          }
          else if( request.isa( FIDOMsgConst.COMMAND_REMOVE_DATA_OBSERVER ) )
          {
            //  No-op
          }
          else if( handler != null )
          {
            Msg response = request.createResponse();
            response.error( "Can't send message.", null );
            response.put( FIDOMsgConst.KEY_FIDO_ERROR, FIDOMsgConst.VALUE_FIDO_ERROR_MESSAGE_NOT_SENT );
            handler.handleMsg( response );
          }
        }
    }
  }

  /**
   *  Set the FIDO state.
   */
  public void setFIDOState( int newState )
  {
    synchronized ( lock ) {
        fidoState = newState;
        if( fidoState == FIDO_STATE_UNAVAILABLE )
        {
          stopPing();
        }
        else if( pingStrategy == PING_STRATEGY_ALWAYS )
        {
          startPing();
        }
        notifyStateObservers( fidoState );
    }
  }

  /**
   *  Get the current FIDO state.
   */
  public int getFIDOState()
  {
    return fidoState;
  }

  /**
   *  Notify observers that the state has changed.
   */
  private void notifyStateObservers( int newState )
  {
    Iterator iter = stateChangedObservers.iterator();
    while( iter.hasNext() )
    {
      IFIDOStateChangedObserver o = (IFIDOStateChangedObserver)iter.next();
      o.fidoStateChanged( newState );
    }
  }

  public void resendUpdates()
  {
    synchronized ( lock ) {
        Iterator iter = notifications.keySet().iterator();
        while( iter.hasNext() )
        {
          ArrayList al = (ArrayList)notifications.get( iter.next() );
          for( int i = 0; i < al.size(); i++ )
          {
            NotificationMsg nm = (NotificationMsg)al.get( i );
            if( nm.isEnabled() )
            {
              sendMsg( nm.getRequest(), nm.getHandler() );
            }
          }
        }
        Log.debug( "Update notification requests resent." );
    }
  }


  /**
   *  Enabled or disable a single notification request.
   */
  private void enableNotificationMsg( boolean enable, NotificationMsg nm )
  {
    if( enable )
    {
      if( ! nm.isEnabled() )
      {
        nm.setEnabled( true );
        if( fidoState == FIDO_STATE_AVAILABLE )
        {
          sendMsg( nm.getRequest(), nm.getHandler() );
        }
      }
    }
    else
    {
      if( nm.isEnabled() )
      {
        nm.setEnabled( false );

        if( fidoState == FIDO_STATE_AVAILABLE )
        {
          Msg orig = nm.getRequest();
          Msg request = new Msg( (String)orig.get( FIDOMsgConst.KEY_ID ), FIDOMsgConst.COMMAND_REMOVE_DATA_OBSERVER );
          request.put( FIDOMsgConst.KEY_DATA_TYPE, orig.get( FIDOMsgConst.KEY_DATA_TYPE ) );
          sendMsg( request, null );
        }
      }
    }
  }

  /**
   *  Enable all updates.
   *
   *  @param enabled If true, then enable updates, otherwise disable updates.
   */
  public void enableUpdates( boolean enabled )
  {
    synchronized ( lock ) {
      enableUpdates( enabled, FIDOMsgConst.VALUE_DATA_TYPE_ALL );
    }
  }


  /**
   *  Enable updates for a given data type.
   *
   *  @param enabled If true, then enable updates, otherwise disable updates.
   *  @param dataType The data type.
   */
  public void enableUpdates( boolean enabled, String dataType )
  {
    synchronized ( lock ) {
        if( dataType.equals( FIDOMsgConst.VALUE_DATA_TYPE_ALL ) )
        {
          notificationsEnabled = enabled;

          Iterator iter = notifications.keySet().iterator();
          while( iter.hasNext() )
          {
            String type = (String)iter.next();
            ArrayList al = (ArrayList)notifications.get( type );
            if( al != null )
            {
              for( int i = 0; i < al.size(); i++ )
              {
                NotificationMsg nm = (NotificationMsg)al.get( i );
                enableNotificationMsg( enabled, nm );
              }
            }
          }
        }
        else
        {
          ArrayList al = (ArrayList)notifications.get( dataType );
          if( al != null )
          {
            for( int i = 0; i < al.size(); i++ )
            {
              NotificationMsg nm = (NotificationMsg)al.get( i );
              enableNotificationMsg( enabled, nm );
            }
          }
        }
        Log.debug( ( enabled ? "Enabled" : "Disabled" ) +
                   " new data notification updates for " + dataType + " data." );
    }
  }

  /**
   *  Add the update so that it can be resent if the connection
   *  goes away.
   */
  private void addUpdate( Msg request, IFIDOMsgHandler handler )
  {
    String dataType = (String)request.get( FIDOMsgConst.KEY_DATA_TYPE );
    ArrayList al = (ArrayList)notifications.get( dataType );
    if( al == null )
    {
      al = new ArrayList();
      notifications.put( dataType, al );
    }
    boolean found = false;
    for( int i = 0; i < al.size(); i++ )
    {
      NotificationMsg nm = (NotificationMsg)al.get( i );
      if( nm.getId() == request.get( FIDOMsgConst.KEY_ID ) )
      {
        found = true;
      }
    }
    if( ! found )
    {
      al.add( new NotificationMsg( request, handler ) );
    }
  }

  /**
   *  Remove the notification update associated with the message.
   */
  public void removeUpdate( Msg request )
  {
    synchronized( lock )
    {
      Object id = request.get( Msg.KEY_ID );
      if( id != null )
      {
        Iterator iter = notifications.keySet().iterator();
        while( iter.hasNext() )
        {
          String type = (String)iter.next();
          ArrayList al = (ArrayList)notifications.get( type );
          if( al != null )
          {
            for( int i = 0; i < al.size(); i++ )
            {
              NotificationMsg nm = (NotificationMsg)al.get( i );
              Msg m = nm.getRequest();
              Object id2 = m.get( Msg.KEY_ID );
              if( id.equals( id2 ) )
              {
                al.remove( i );
                return;
              }
            }
          }
        }

      }
      else
      {
        Log.warning( "Message has no id key: " + request, null );
      }
    }
  }

  /**
   *  Remove all new data notification updates.
   */
  public void removeUpdates()
  {
    synchronized ( lock ) {
      removeUpdates( FIDOMsgConst.VALUE_DATA_TYPE_ALL );
    }
  }

  /**
   *  Remove new data notification updates for a given data type.
   */
  public void removeUpdates( DataType dataType )
  {
    removeUpdates( dataType.toString() );
  }

  /**
   *  Remove new data notification updates for a given data type.
   */
  public void removeUpdates( String dataType )
  {
    synchronized ( lock ) {
      if( dataType.equals( FIDOMsgConst.VALUE_DATA_TYPE_ALL ) )
      {
        Iterator iter = notifications.keySet().iterator();
        while( iter.hasNext() )
        {
          String type = (String)iter.next();
          ArrayList al = (ArrayList)notifications.get( type );
          if( al != null )
          {
            for( int i = 0; i < al.size(); i++ )
            {
              NotificationMsg nm = (NotificationMsg)al.get( i );
              enableNotificationMsg( false, nm );
            }
          }
        }
        notifications.clear();
      }
      else
      {
        ArrayList al = (ArrayList)notifications.get( dataType );
        if( al != null )
        {
          for( int i = 0; i < al.size(); i++ )
          {
            NotificationMsg nm = (NotificationMsg)al.get( i );
            enableNotificationMsg( false, nm );
          }
          notifications.remove( dataType );
        }
      }
    }
  }

  /** Required to implement IFIDOStateChangedObserver. */
  public void fidoStateChanged( int newState )
  {
    //  This method does nothing
  }
}


