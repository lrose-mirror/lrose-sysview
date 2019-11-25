// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:51:6 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  FIDOServerInfo
//
//  $Id: FIDOServerInfo.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.apps;

import edu.ucar.rap.fido.client.*;
import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.util.log.*;
import java.util.*;

/**
 *
 */
public class FIDOServerInfo
{
  private static final String USAGE_STRING =
      "Usage: java GetServerInfo [-port port] [-host hostname] {config|memory|thread|data|all}";

  private static final int DEFAULT_PORT = 4556;
  private static final String DEFAULT_HOST = "localhost";

  private static final String INFO_TYPE_MEMORY = "memory";
  private static final String INFO_TYPE_CONFIG = "config";
  private static final String INFO_TYPE_THREAD = "thread";
  private static final String INFO_TYPE_DATA = "data";
  private static final String INFO_TYPE_ALL = "all";

  /** The host running the FIDO server. */
  private String host = DEFAULT_HOST;
  /** The port for the FIDO server. */
  private int port = DEFAULT_PORT;
  /** The type of information to get from the server. */
  private String infoType = INFO_TYPE_ALL;
  /** Map of info types to FIDO constants. */
  private static HashMap infoTypeMap;

  static
  {
    infoTypeMap = new HashMap();
    infoTypeMap.put( INFO_TYPE_MEMORY, FIDOMsgConst.VALUE_SERVER_INFO_TYPE_MEMSTATS );
    infoTypeMap.put( INFO_TYPE_CONFIG, FIDOMsgConst.VALUE_SERVER_INFO_TYPE_CONFIG );
    infoTypeMap.put( INFO_TYPE_THREAD, FIDOMsgConst.VALUE_SERVER_INFO_TYPE_THREADSTATS);
    infoTypeMap.put( INFO_TYPE_DATA, FIDOMsgConst.VALUE_SERVER_INFO_TYPE_DATA );
  }

  /**
   *
   */
  public FIDOServerInfo()
  {
  }

  /**
   *
   */
  public FIDOServerInfo( String [] args )
  {
    parseArgs( args );
  }

  /**
   *
   */
  public FIDOServerInfo( String infoType )
  {
    this.infoType = infoType;
  }

  /**
   *
   */
  protected boolean connect() throws Exception
  {
    boolean connected = false;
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
    //  Determine if the connection was successful
    if( proxy.getFIDOState() == FIDOProxy.FIDO_STATE_AVAILABLE )
    {
      connected = true;
    }
    else
    {
      String errorString = "Could not connect to FIDO server (" + host + ":" + port + " )";
      throw new Exception( errorString );
    }
    return connected;
  }

  /**
   *
   */
  protected void disconnect()
  {
    FIDOProxy proxy = FIDOProxy.getFIDO();
    proxy.stopClient();
  }

  /**
   *  Get server information about the requested information type.
   *
   * @param infoType The requested information type.
   * @param start  If true, then start the FIDO client before requesting the information.
   * @param stop If true, then stop the FIDO client before returning.
   * @return The requested information.
   */
  public String getInfo( String infoType, boolean start, boolean stop ) throws Exception
  {
    String serverInfoType = (String)infoTypeMap.get( infoType );

    if( start )
    {
      if( ! connect() )
      {
        //  Couldn't connect.
        return "";
      }
    }

    FIDORequest request = FIDORequestFactory.createRequest( FIDOCommand.GET_SERVER_INFO );
    request.put( FIDOMsgConst.KEY_SERVER_INFO_TYPE, serverInfoType );
    FIDOResponse response = request.getResponse();
    String serverInfo = (String)response.get( FIDOMsgConst.KEY_SERVER_INFO );

    if( stop )
    {
      disconnect();
    }

    return serverInfo;
  }

  /**
   *  Get server information about the requested information type.  This
   *  method assumes that the caller has already initialized the
   *  FIDO client.
   *
   * @param infoType The requested information type.
   * @return The requested information.
   */
  public String getInfo( String infoType ) throws Exception
  {
    return getInfo( infoType, false, false );
  }

  /**
   *  Get server information.
   *
   *  @return
   */
  public String getInfo() throws Exception
  {
    StringBuffer infoBuffer = new StringBuffer();
    if( infoType.equals( INFO_TYPE_ALL ) )
    {
      infoBuffer.append( getInfo( INFO_TYPE_CONFIG, true, false ) );
      infoBuffer.append( getInfo( INFO_TYPE_MEMORY ) );
      infoBuffer.append( getInfo( INFO_TYPE_THREAD ) );
      infoBuffer.append( getInfo( INFO_TYPE_DATA, false, true ) );
    }
    else
    {
      infoBuffer.append( getInfo( infoType, true, true ) );
    }

    return infoBuffer.toString();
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
            ! infoType.equals( INFO_TYPE_DATA ) &&
            ! infoType.equals( INFO_TYPE_ALL ) )
        {
          usage( 1 );
        }
      }

      i++;
    }
  }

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
   *
   * @param args
   */
  public static void main( String[] args )
  {
    Log.getInstance().setLogToDB( false );
    Log.getInstance().setLogToFile( false );
    Log.getInstance().setLogToScreen( true );
    Log.getInstance().setLogLevel( Severity.INFO );
    FIDOServerInfo serverInfo = new FIDOServerInfo( args );
    try
    {
      String infoString = serverInfo.getInfo();
      System.out.println( infoString );
    }
    catch( Exception e )
    {
      Log.info( "Couldn't get server information: " + e.getMessage() );
    }
    System.exit( 0 );
  }
}


