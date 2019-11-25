// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:51:58 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.apps;

import edu.ucar.rap.fido.client.*;
import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.msg.*;

import edu.ucar.rap.util.time.CalendarWrapper;
import java.util.*;

public class TestNewIterator
{

  public TestNewIterator()
  {
  }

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

    FIDORequest request = FIDORequestFactory.createGetDataRequest( DataType.SOUNDING );
    request.setDateRange( CalendarWrapper.valueOf( "2002-03-01 00:00:00" ), CalendarWrapper.valueOf( "2002-03-05 13:00:00" ) );
    request.setSiteCode( "KSLC" );
    System.out.println( "Sending request: " + request );
    FIDOResponse response = request.getResponse();

    DataSet ds = response.getDataSet();
    Iterator iter = ds.iterator();
    while( iter.hasNext() )
    {
      DataSetAdapter dsa = (DataSetAdapter)iter.next();
      System.out.println( dsa );
    }
    proxy.stopClient();
  }
}


