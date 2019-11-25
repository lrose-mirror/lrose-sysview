// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:49:27 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  FIDODataServer
//
//  $Id: FIDODataServer.java,v 1.15 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server.avalon;

import java.io.*;
import java.net.*;
import org.apache.cornerstone.services.connection.*;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.fido.server.*;
import edu.ucar.rap.fido.server.config.XMLConfigFile;

/**
 *
 */
public class FIDODataServer extends BasicFIDOServer implements FIDODataService
{
  /**
   *
   */
  protected static final String LISTENER_NAME = "FIDODataServer";

  /** The property name for the XML configuration file. */
  protected static final String FIDO_XML_CONFIG_PROPERTY = "fido.config";

  /**
   *  Initialize the server.
   */
  public void init()
  {
    try
    {
      System.out.println( "Initializing server...." );
      setListenerName( LISTENER_NAME );
      super.init();
      Log.getInstance().setAppName( LISTENER_NAME );
      String xmlConfigFilename = System.getProperty( FIDO_XML_CONFIG_PROPERTY );
      if( xmlConfigFilename == null )
      {
        System.out.println( "No configuration specified.  FIDO running with default configuration." );
      }
      else
      {
        System.out.println( "Starting FIDO server with configuration: " + xmlConfigFilename );
        configureFIDO( xmlConfigFilename );
      }
      Log.info( LISTENER_NAME + " started." );
    }
    catch( Throwable t )
    {
      System.err.println( "FIDODataServer.init() - Caught unexpected exception: " + t );
      t.printStackTrace();
      Log.error( "FIDODataServer.init() - Caught unexpected exception: " + t, t );
    }
  }

  /**
   *  Configure the server.
   */
  public void configureFIDO( String xmlConfigFilename )
  {
    XMLConfigFile configFile = new XMLConfigFile( xmlConfigFilename );
    configFile.configure( true, true );
  }

  /**
   *   Handle a connection.
   */
  public void handleConnection( Socket socket )
    throws IOException, ProtocolException
  {
    SocketHandler sock = null;
    synchronized( initLock )
    {
      try
      {
        sock = new SocketHandler( socket );
      }
      catch( Throwable t )
      {
        Log.error( "Unable to create SocketHandler", t );
      }
    }
    try
    {
      sock.handleSocket();
    }
    catch( Throwable t )
    {
      Log.error( "Unable to handleSocket", t );
    }
  }
}


