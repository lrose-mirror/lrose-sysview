// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:51:55 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  GetServerInfo
//
//  $Id: GetServerInfo.java,v 1.4 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.apps;

import edu.ucar.rap.fido.client.*;
import edu.ucar.rap.fido.msg.*;
import java.util.*;

/**
 *  This class connects to a FIDO server and gets information about the server.
 *  This class may be run as an application with the following usage:<BR><BR>
 *
 *  "Usage: java GetServerInfo [-port port] [-host hostname] {config|memory|all}"<BR><BR>
 *
 *  Or another application can create a GetServerInfo instance and call the getInfo()
 *  method to get the server information.
 */
public class GetServerInfo
{
  private static final String USAGE_STRING =
      "Usage: java GetServerInfo [-port port] [-host hostname] {config|memory|thread|all}";
  private static final String INFO_TYPE_MEMORY = "memory";
  private static final String INFO_TYPE_CONFIG = "config";
  private static final String INFO_TYPE_THREAD = "thread";
  private static final String INFO_TYPE_ALL = "all";

  private static final int DEFAULT_PORT = 4556;
  private static final String DEFAULT_HOST = "localhost";

  private static HashMap infoTypeMap;

  static
  {
    infoTypeMap = new HashMap();
    infoTypeMap.put( INFO_TYPE_MEMORY, FIDOMsgConst.VALUE_SERVER_INFO_TYPE_MEMSTATS );
    infoTypeMap.put( INFO_TYPE_CONFIG, FIDOMsgConst.VALUE_SERVER_INFO_TYPE_CONFIG );
    infoTypeMap.put( INFO_TYPE_THREAD, FIDOMsgConst.VALUE_SERVER_INFO_TYPE_THREADSTATS);
  }

  /** The host running the FIDO server. */
  private String host = DEFAULT_HOST;
  /** The port for the FIDO server. */
  private int port = DEFAULT_PORT;
  /** The type of information to get from the server. */
  private String infoType = INFO_TYPE_ALL;

  /**
   *  Print out usage information and exit.
   *
   * @param exitCode
   */
  private static void usage( int exitCode )
  {
    System.err.println( USAGE_STRING );
  }

  /**
   *  Create a new GetServerInfo instance.
   *
   */
  public GetServerInfo()
  {
  }

  /**
   *  Create a new GetServerInfo instance.
   *
   * @param args command line arguments.
   */
  private GetServerInfo( String [] args )
  {
    parseArgs( args );
  }

  /**
   *  Create a GetServerInfo instance.
   *
   * @param infoType The type of server information to get.
   */
  public GetServerInfo( String infoType )
  {
    this.infoType = infoType;
  }

  /**
   *  Set the FIDO server host.
   *
   * @param host The host running the FIDO server.
   */
  public void setHost( String host )
  {
    this.host = host;
  }

  /**
   *  Get the FIDO server host.
   *
   * @return The host running the FIDO server.
   */
  public String getHost()
  {
    return host;
  }

  /**
   *  Set the FIDO server port.
   * @param port The server port.
   */
  public void setPort( int port )
  {
    this.port = port;
  }

  /**
   *  Get the FIDO server port.
   * @return The server port.
   */
  public int getPort()
  {
    return port;
  }

  /**
   * Set the server information type.
   *
   * @param infoType
   */
  public void setInfoType( String infoType ) throws IllegalArgumentException
  {
    if( infoType.equals( INFO_TYPE_CONFIG ) ||
        infoType.equals( INFO_TYPE_MEMORY ) ||
        infoType.equals( INFO_TYPE_THREAD ) ||
        infoType.equals( INFO_TYPE_ALL ) )
    {
      this.infoType = infoType;
    }
    else
    {
      throw new IllegalArgumentException( "Invalid server information type." );
    }
  }

  /**
   *  Get the server information type.
   *
   * @return
   */
  public String getInfoType()
  {
    return infoType;
  }


  /**
   *  Get server information about the requested information type.
   *
   * @param infoType
   * @return
   */
  public String getInfo( String infoType )
  {
    String serverInfoType = (String)infoTypeMap.get( infoType );

    FIDORequest request = FIDORequestFactory.createRequest( FIDOCommand.GET_SERVER_INFO );
    request.put( FIDOMsgConst.KEY_SERVER_INFO_TYPE, serverInfoType );
    FIDOResponse response = request.getResponse();
    String serverInfo = (String)response.get( FIDOMsgConst.KEY_SERVER_INFO );

    return serverInfo;
  }

  /**
   *
   * @return
   */
  public String getInfo()
  {
    String strInfo = null;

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

    if( this.infoType.equals( INFO_TYPE_ALL ) )
    {
      StringBuffer sb = new StringBuffer();
      String str = getInfo( INFO_TYPE_CONFIG );
      sb.append( "Server Configuration:\n" );
      sb.append( "--------------------\n" );
      sb.append( str + "\n" );
      str = getInfo( INFO_TYPE_MEMORY );
      sb.append( "Server Memory Usage:\n" );
      sb.append( "--------------------\n" );
      sb.append( str + "\n" );
      str = getInfo( INFO_TYPE_THREAD );
      sb.append( "Thread statistics:\n" );
      sb.append( "--------------------\n" );
      sb.append( str + "\n" );
      strInfo = sb.toString();
    }
    else
    {
      strInfo = getInfo( this.infoType );
    }

    proxy.stopClient();

    return strInfo;
  }

  /**
   *  Parse the command line arguments.
   *
   * @param args
   */
  private void parseArgs( String [] args )
  {
    final int length = args.length;
    int i = 0;
    while( i < length )
    {
      String arg = args[ i ];

      if( arg.equals( "-help" ) )
      {
        usage( 0 );
      }
      if( arg.equals( "-host" ) )
      {
        i++;
        if( i < length )
        {
          host = args[ i ];
        }
        else
        {
          usage( 1 );
        }
      }
      else if( arg.equals( "-port" ) )
      {
        i++;
        if( i < length )
        {
          port = Integer.valueOf( args[ i ] ).intValue();
        }
        else
        {
          usage( 1 );
        }
      }
      else
      {
        infoType = args[ i ];
        if( ! infoType.equals( INFO_TYPE_MEMORY ) &&
            ! infoType.equals( INFO_TYPE_CONFIG ) &&
            ! infoType.equals( INFO_TYPE_THREAD ) &&
            ! infoType.equals( INFO_TYPE_ALL ) )
        {
          usage( 1 );
        }
      }

      i++;
    }
  }

  /**
   *
   * @param args
   */
  public static void main( String[] args )
  {
    GetServerInfo gsi = new GetServerInfo( args );
    String serverInfo = gsi.getInfo();
    System.out.println( serverInfo );
  }
}


