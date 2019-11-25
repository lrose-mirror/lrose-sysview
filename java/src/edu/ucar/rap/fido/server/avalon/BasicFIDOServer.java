// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:49:26 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  BasicFIDOServer
//
//  $Id: BasicFIDOServer.java,v 1.10 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server.avalon;

import java.io.*;
import java.net.*;
import org.apache.phoenix.Block;
import org.apache.avalon.*;
import org.apache.cornerstone.services.sockets.*;
import org.apache.cornerstone.services.connection.*;
import edu.ucar.rap.util.log.*;

/**
 *  Basic FIDO server class.  Concrete subclasses should implement handleConnection().  They
 *  should also call setListenerName() with a unique listener name.
 */
public abstract class BasicFIDOServer
    implements Block, Composer, Configurable, Initializable,
    ConnectionHandlerFactory, ConnectionHandler
{

  /**
   *  The name of the Listener.  Subclasses should change this in init()
   *  before calling BasicFIDOServer.init().
   */
  protected String listenerName = "FIDOListener";

  /** The server port */
  protected int port = 0;

  /** The configuration */
  protected Configuration configuration;

  /**  The socket manager. */
  protected SocketManager socketManager;

  /**  The connection manager */
  protected ConnectionManager connectionManager;

  protected Object initLock = new Object();

  /**
   *  Set the component manager.
   */
  public void compose( final ComponentManager componentManager )
    throws ComponentManagerException
  {
    try
    {
      socketManager = (SocketManager)componentManager.lookup( "org.apache.cornerstone.services.sockets.SocketManager" );
      connectionManager = (ConnectionManager)componentManager.lookup( "org.apache.cornerstone.services.connection.ConnectionManager" );
    }
    catch( Throwable t )
    {
      Log.error( "Caught exception: " + t, t );
    }
  }


  /**
   *   Set the configuration.
   */
  public void configure( final Configuration configuration )
    throws ConfigurationException
  {
    this.configuration = configuration;
  }


  /**
   *   Initialize the server.
   */
  public void init()
  {
    try
    {
      synchronized( initLock )
      {
        Log.getInstance().setLogLevel( Severity.WARNING );
        Log.getInstance().setLogToScreen( false );
        Log.getInstance().setLogToFile( true );
        Log.getInstance().setLogToDB( false );

        try {
          //  Get the port from the configuration
          port = configuration.getChild( "port" ).getValueAsInt();
          Log.info( getListenerName() + " started. Listening on port " + port + "." );
        }
        catch (ConfigurationException ce)
        {
          Log.error( "Couldn't get port from configuration.", ce );
        }

        try {
          //  Get the server socket factory
          final ServerSocketFactory factory = socketManager.getServerSocketFactory( "plain" );
          final ServerSocket serverSocket = factory.createServerSocket( port );
          connectionManager.connect( getListenerName() , serverSocket, this );
        }
        catch (Throwable t)
        {
          Log.error( "Couldn't create socket.", t );
        }
      }
    }
    catch( Throwable t )
    {
      System.err.println( "BasicFIDOServer.init() - Unexpected exception: " + t );
    }
 }

  /**
   * Construct an appropriate ConnectionHandler.
   *
   * @return the new ConnectionHandler
   * @exception Exception if an error occurs
   */
  public ConnectionHandler createConnectionHandler()
    throws Exception
  {
    //Can return this because the ConnectionHandler is thread safe
    return this;
  }

  /**
   *   Handle a connection.
   */
  public abstract void handleConnection( Socket connection ) throws IOException, ProtocolException;

  /**
   *  Set the listener name.
   */
  public void setListenerName(String newListenerName)
  {
    listenerName = newListenerName;
  }

  /**
   *  Get the listener name.
   */
  public String getListenerName()
  {
    return listenerName;
  }

}


