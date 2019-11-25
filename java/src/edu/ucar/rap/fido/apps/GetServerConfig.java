// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:51:8 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  GetServerConfig
//
//  $Id: GetServerConfig.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.apps;

import edu.ucar.rap.fido.client.*;
import edu.ucar.rap.fido.msg.*;

/**
 *  This class gets configuration info from a server
 *  and dumps it to standard output.
 *
 *  Usage: java edu.ucar.rap.fido.apps.GetServerConfig [host] [port]
 */
public class GetServerConfig
{
  private static int DEFAULT_PORT = 4556;
  private static String DEFAULT_HOST = "localhost";

  public static void main(String[] args)
  {
    String host = DEFAULT_HOST;
    int port = DEFAULT_PORT;

    if( args.length > 0 )
    {
      host = args[ 0 ];
    }
    if( args.length > 1 )
    {
      try
      {
        port = Integer.valueOf( args[ 1 ] ).intValue();
      }
      catch( Throwable t )
      {
        System.err.println( "Invalid port: " + args[ 1 ] + ". Using default (" + DEFAULT_PORT + ")." );
      }
    }

    // Initialize the proxy
    FIDOProxy proxy = FIDOProxy.getFIDO();
    proxy.setPingStrategy( FIDOProxy.PING_STRATEGY_NEVER );
    proxy.startClient( port, host );
    //  Sleep to wait for connection
    try
    {
      Thread.sleep( 3000 );
    }
    catch( Throwable t )
    {
    }

    FIDORequest request = FIDORequestFactory.createRequest( FIDOCommand.GET_SERVER_INFO );
    request.put( FIDOMsgConst.KEY_SERVER_INFO_TYPE, FIDOMsgConst.VALUE_SERVER_INFO_TYPE_CONFIG );
    FIDOResponse response = request.getResponse();
    String serverInfo = (String)response.get( FIDOMsgConst.KEY_SERVER_INFO );
    System.out.println( serverInfo );

    proxy.stopClient();
  }
}


