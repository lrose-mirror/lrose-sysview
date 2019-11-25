// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
// ** Copyright UCAR (c) 1992 - 2002
// ** University Corporation for Atmospheric Research(UCAR)
// ** National Center for Atmospheric Research(NCAR)
// ** Research Applications Program(RAP)
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
// ** 2002/7/18 21:33:32
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
/////////////////////////////////////////////////////////////////////////////
//
// NOTE: This class may modify IN PLACE the url that is passed in
//       by resolving the host, port, and file specifications
//       The caller is responsible for keeping a copy of the
//       original URL if it is needed.
//
//  PORTED from libs/dsserver/src/DsLocator/DsLocator.cc on 1/17/06 by Aaron Braeckel
//
// Originally written by Terri L. Betancourt RAP, NCAR, Boulder, CO, 80307, USA
// January 1999
//
/////////////////////////////////////////////////////////////////////////////
package edu.ucar.rap.dsserver;

import edu.ucar.rap.didss.DsMsgPart;
import edu.ucar.rap.didss.DsUrl;
import edu.ucar.rap.dsserver.dsservermgr.DsServerMgrCommunicator;

import java.io.IOException;
import java.util.Hashtable;
import java.util.Vector;
import java.util.logging.Logger;

/**
 * A class that maps server names to well-known port numbers in the DS-infrastructure.
 *
 * This class was (and is, on an ongoing basis) based on information in libs/dsserver/src/include/dsserver/DsLocator.hh
 */
public class DsLocator
{
  private static final Logger _log = Logger.getLogger( DsLocator.class.getName() );
  /**
   * Well-known port lookup table
   *
   * NOTE: for non-translating servers (URL Translator == false)
   *       there must be a one-to-one correspondance between the
   *       executable name and the URL Protocol.
   */
  private static ServerInfo[] _serverInfo = {
      //
      // Executable  Port     URL      URL
      //    Name     Offset   Protocol Translator
      //
      new ServerInfo( "servmap",                 5432,   "",    false ),
      new ServerInfo( "procmap",                 5433,   "",    false ),
      new ServerInfo( "DataMapper",              5434,   "",    false ),
      new ServerInfo( "DsServerMgr",             5435,   "",    false ),
      new ServerInfo( "DsMdvServer",             5440,   "mdvp",false ),
      new ServerInfo( "DsSpdbServer",            5441,   "spdbp",false ),
      new ServerInfo( "DsProxyServer",           5442,   "proxyp",false ),
      new ServerInfo( "DsFmqServer",             5443,   "fmqp", false ),
      new ServerInfo( "DsFileServer",            5444,   "filep",false ),
      new ServerInfo( "DsFCopyServer",           5445,   "fcopyp", false ),
      new ServerInfo( "DsTitanServer",           5446,   "titanp", false ),
      new ServerInfo( "DsLdataServer",           5447,   "ldatap", false ),
      new ServerInfo( "CSpareServer",            5448,   "",     false ),
      new ServerInfo( "DSpareServer",            5449,   "",     false ),
      new ServerInfo( "Ltg2Symprod",             5450,   "spdbp",true ),
      new ServerInfo( "AcTrack2Symprod",         5451,   "spdbp",true ),
      new ServerInfo( "Bdry2Symprod",            5452,   "spdbp",true ),
      new ServerInfo( "Chunk2Symprod",           5453,   "spdbp",true ),
      new ServerInfo( "FltPath2Symprod",         5454,   "spdbp",true ),
      new ServerInfo( "Mad2Symprod",             5455,   "spdbp",true ),
      new ServerInfo( "Metar2Symprod",           5456,   "spdbp",true ),
      new ServerInfo( "Pirep2Symprod",           5457,   "spdbp",true ),
      new ServerInfo( "PosnRpt2Symprod",         5458,   "spdbp",true ),
      new ServerInfo( "Sigmet2Symprod",          5459,   "spdbp",true ),
      new ServerInfo( "Tstorms2Symprod",         5460,   "spdbp",true ),
      new ServerInfo( "TrecGauge2Symprod",       5461,   "spdbp",true ),
      new ServerInfo( "Vergrid2Symprod",         5462,   "spdbp",true ),
      new ServerInfo( "WxHazards2Symprod",       5463,   "spdbp",true ),
      new ServerInfo( "BasinGenPt2Symprod",      5464,   "spdbp",true ),
      new ServerInfo( "GenPt2Symprod",           5465,   "spdbp",true ),
      new ServerInfo( "GenPtField2Symprod",      5466,   "spdbp",true ),
      new ServerInfo( "Acars2Symprod",           5467,   "spdbp",true ),
      new ServerInfo( "HydroStation2Symprod",    5468,   "spdbp",true ),
      new ServerInfo( "SigAirMet2Symprod",       5469,   "spdbp",true ),
      new ServerInfo( "StormPolygon2Symprod",    5470,   "spdbp",true ),
      new ServerInfo( "WMS2MdvServer",           5471,   "mdvp", true ),
      new ServerInfo( "GenPoly2Symprod",         5472,   "spdbp",true ),
      new ServerInfo( "Rhi2Symprod",             5473,   "spdbp",true ),
      new ServerInfo( "DsMdvClimoServer",        5474,   "mdvp", true ),
      new ServerInfo( "Edr2Symprod",             5475,   "spdbp",true ),
      new ServerInfo( "Sndg2Symprod",            5476,   "spdbp",true ),
      new ServerInfo( "simpleAcTrack2Symprod",   5477,   "spdbp",true ),
      new ServerInfo( "Asdi2Symprod",            5478,   "spdbp",true ),
      new ServerInfo( "acPosVector2Symprod",     5479,   "spdbp",true ),
      new ServerInfo( "WWA2Symprod",             5480,   "spdbp",true ),
      new ServerInfo( "StnAscii2Symprod",        5481,   "spdbp",true ),
      new ServerInfo( "NcMdvServer",             5482,   "mdvp", true ),
      new ServerInfo( "Sigwx2Symprod",           5483,   "spdbp",true ),
      new ServerInfo( "GenPolyStats2Symprod",    5484,   "spdbp",true ),
      new ServerInfo( "LtgGroup2Symprod",        5485,   "spdbp",true ),
      new ServerInfo( "Taf2Symprod",             5486,   "spdbp",true ),
      new ServerInfo( "SunCal2Symprod",          5487,   "spdbp",true ),
      new ServerInfo( "DeTectGenPoly2Symprod",   5488,   "spdbp",true ),
      new ServerInfo( "Amdar2Symprod",           5489,   "spdbp",true ),
      new ServerInfo( "spare_ll",                5490,   "spdbp",true ),
      new ServerInfo( "spare_mm",                5491,   "spdbp",true ),
      new ServerInfo( "spare_nn",                5492,   "spdbp",true ),
      new ServerInfo( "spare_oo",                5493,   "spdbp",true ),
      new ServerInfo( "spare_pp",                5494,   "spdbp",true ),
      new ServerInfo( "spare_qq",                5495,   "spdbp",true ),
      new ServerInfo( "spare_rr",                5496,   "spdbp",true ),
      new ServerInfo( "spare_ss",                5497,   "spdbp",true ),
      new ServerInfo( "spare_tt",                5498,   "spdbp",true ),
      new ServerInfo( "spare_uu",                5499,   "spdbp",true ),
      new ServerInfo( "spare_vv",                5500,   "spdbp",true ),
      new ServerInfo( "HTTPDsMdvServer",         80,     "http",false ),
  };
  /**
   * A mapping of String (server name) -> ServerInfo.  This is used so that we can make a
   * quick lookup instead of iterating over _serverInfo when looking up ServerInfo by
   * server name
   */
  private static final Hashtable _serverInfoTable = createServerInfoTable( _serverInfo );

  public DsLocator()
  {
  }

  /**
   * Resolve three parts of the URL host, port, and file.
   * The param specification of the URL must be resolved explicitly.  In this case,
   * resolving means determining the actual host, port, and file from the DsServerMgr and
   * other places based on the given URL.  The DsUrl that is passed in is updated to
   * reflect the resolution, rather than a new one being returned
   * <p/>
   * If allowMgrContact is false, will not contact DsServerMgr,
   * just uses the default port instead if port must be resolved.
   *
   * @param url the url that is resolved.  This object is also updated and is the real
   *            result of this method
   * @return a boolean indicating the need to contact a server based on the resolved URL
   *         true:  server contact is specified
   *         false: local disk i/o is specified
   */
  public static boolean resolve( DsUrl url, boolean allowMgrContact )
  {
    String origUrl = url.toString();
    //if the URL doesn't have a protocol, then we shouldn't need to contact the server
    //because this is a local file
    if( url.getProtocol().equals( "" ) )
    {
      return false;
    }
    resolveHost( url );

    // check forwarding
    if( url.forwardingActive() )
    {
      // set port to 0 to force contact
      if( url.getPort() < 0 )
      {
        url.setPort( DsUrl.DEFAULT_PORT_INDICATOR );
      }
    }

    //
    // Resolve the port
    //
    boolean contactServer = resolvePort( url, allowMgrContact );

    //
    // Resolve the file path if this is not a local file
    //
    if( !contactServer )
    {
      resolveFile( url );
    }
//    System.out.println( "Resolved "+origUrl + " to "+ url );
    return contactServer;
  }

  /**
   * Can be resolved explicitly or through the resolve() methods
   */
  public static void resolveHost( DsUrl url )
  {
    /* If the host is empty, we can look it up in the DataMapper
    //fill out the host name of necessary
    String host = url.getHost();
    if( host.equals("") )
    {
      //
      // Contact DataMapper to get the host name
      //
      DmapAccess dmap;
      if ( dmap.reqSelectedInfo( url.getDatatype(), url.getFile() ))
        return( -1 );
      if (dmap.getNInfo() < 1) {
        return (-1);
      }
      DMAP_info_t dmapInfo = dmap.getInfo( 0 );
      url.setHost(dmapInfo.hostname);

    }
    */
  }

  /**
   * Resolve the given URL to include the correct port.  If allowMgrContact is false, no
   * requests will be sent to the DsServerMgr and default port values will be used
   *
   * @param url the URL to resolve.  This object is updated with the correct port values
   * @param allowMgrContact if false, the DsServerMgr will not be contacted
   * @return true if the URL should be requested from a server, rather than using local
   *         I/O
   */
  public static boolean resolvePort( DsUrl url, boolean allowMgrContact )
  {
    boolean serverIo, contactMgr, setPort;
    int port;

    //
    // Get the port, specified or not
    //
    port = url.getPort();

    //
    // Determine if the localhost keyword is specified for no server contact.
    // Note that if there is a translator we must contact the server.
    //
    String trans = url.getTranslator();
    String param = url.getParamFile();

    //
    // Use the port number to see if we should force a server connect
    // or if we have the option to use local disk I/O
    //
    switch( port )
    {
/*    Using 0 indicates that the server should be contacted instead of making LOCAL file
      access.  According to Mike Dixon, this is not necessary for the Java implementation
      case 0:
        //
        // Specified but unknown port, force a server connect
        // NOTE: useful for debugging client & server on localhost
        //
        serverIo = true;
        contactMgr = true;
        setPort = true;
        break;
*/
      case DsUrl.DEFAULT_PORT_INDICATOR:
        //
        // Specified default port, force a server connect but don't
        // contact serverMgr -- assume server is already running
        //
        serverIo = true;
        contactMgr = true;
        setPort = true;
        break;
      default:
        //
        // Specified known port, use it without question
        //
        serverIo = true;
        contactMgr = false;
        setPort = false;
        break;
    }

    //
    // If necessary, set the url port
    //
    if( setPort )
    {
      port = getDefaultPort( getServerName( url ) );
      if( port == -1 )
      {
        throw new IllegalArgumentException( "ERROR - no default port for url" );
      }
      url.setPort( port );
    }

    //
    // If necessary, contact the DsServerMgr to kick off the server
    //
    if( contactMgr && allowMgrContact )
    {
      DsServerMgrCommunicator serverMgrCommunicator = new DsServerMgrCommunicator();
      int waitMsecs = 30000;
      int newPort;
      try
      {
        _log.info( "Contacting DsServerMgr for port" );
        DsUrl resolvedUrl = serverMgrCommunicator.findActualUrl( url, waitMsecs );
        newPort = resolvedUrl.getPort();
        //for the time being, just set the port.  Is there any reason we would want the
        //whole URL?
        url.setPort( newPort );
      }
      catch( IOException e )
      {
        e.printStackTrace();
        _log.severe( "ERROR - cannot resolve port from ServerMgr" );
      }
    }

    //
    // Let the caller know the intent for server connection, if requested
    //
    return serverIo;
  }

  public static void resolveFile( DsUrl url )
  {
    /*
       //
       // Fill out the file path
       //
       String filePath;
       RapDataDir.fillPath( url, filePath );
       url.setFile( filePath );
       url.getURLStr();
       if ( !url.isValid() ) {
          return( -1 );
       }
    */
  }

  /**
   * Parameter specification must be resolved explicitly,
   * i.e., is not called from resolve()
   *
   * returns: 0 on success, -1 on failure
   */
  public static boolean resolveParam(
      DsUrl url, String serverName, boolean doesParamExist )
  {
    //
    // Initialize the flag for parameter file existence
    //
    if( doesParamExist )
    {
      doesParamExist = false;
    }

    //
    // Resolve the file first because we're going to
    // use the file path in locating the parameter file
    //
    resolveFile( url );
    return true;

    /*
       //
       // See if there is a parameter specification in the url
       //
       String paramSpec;
       String paramPath;

       paramSpec = url.getParamFile();

       // if no param spec, then use default String "params"

       if ( paramSpec.length() == 0) {
         paramSpec = "params";
       }

       if ( paramSpec.charAt(0) == '/' ) {

         //
         // Explicit parameter path starts with '/',
         // so it is fully qualified -- use it as is.
         //
         paramPath = paramSpec;

       } else {

         // compute param name

         String paramName = "_";
         paramName += serverName;
         paramName += ".";
         paramName += paramSpec;

         // look for a '_serverName.paramSpec' file
         // in the URL data directory

         RapDataDir.fillPath( url.getFile(), paramPath );
         paramPath += PATH_DELIM;
         paramPath += paramName;

         // check if file exists

         if (!Path.exists(paramPath)) {

           // no luck, try DS_PARAMS_DIR if it exists

           char *dsParamsDir = getenv("DS_PARAMS_DIR");
           if (dsParamsDir != NULL) {
       paramPath = dsParamsDir;
       paramPath += PATH_DELIM;
       paramPath += paramName;
           }

         } // if (!Path.exists ...

       } // if ( paramSpec[0] == '/' )

       if ( Path.exists( paramPath ) ) {
          //
          // We've got a param path, put it in the url
          //
          url.setParamFile( paramPath );
          url.getURLStr();
          if ( !url.isValid() ) {
             return( -1 );
          }

          //
          // Set the existence flag, if requested
          //
          if ( doesParamExist ) {
             *doesParamExist = true;
          }
       }

       return( 0 );

    */
  }

  /**
   * Ping the server specified in the URL, to make sure it is available.
   * If not up and port is not specified, contact the server mgr to set up the server.
   */
  public static void pingServer( DsUrl url )
      throws IOException
  {
    pingServer( url, 10000 );
  }

  /**
   * Ping the server specified in the URL, to make sure it is available.
   * If not up and port is not specified, contact the server mgr to set up the server.
   */
  public static void pingServer( DsUrl url, int timeoutMs )
      throws IOException
  {
    try
    {
      checkServerStatusOK( url, timeoutMs );
    }
    catch( IOException e )
    {
      //un-comment this if you want to see the actual stack trace of the failure
//      e.printStackTrace();
      if( url.getPort() == 0 ||
	  url.getPort() == DsLocator.getDefaultPort( url ) )
      {
        url.setPort( DsUrl.DEFAULT_PORT_INDICATOR );
        DsLocator.resolve( url, true );
        // try the check again, using ServerMgr-supplied port
        checkServerStatusOK( url, timeoutMs );
      }
      else
      {
        // not using default port, so no point in retrying
        throw e;
      }
    }
  }

  /**
   * Ensure that the server is alive and gives back a status message.
   *
   * @param url
   * @throws IOException if we do not get a reply from the server
   */
  protected static void checkServerStatusOK( DsUrl url, int timeoutMs )
      throws IOException
  {
    // compose message
    DsServerMsg msg = new DsServerMsg( DsServerMsg.IS_ALIVE_CMD, 0 );
    msg.setCategory( DsServerMsg.SERVER_STATUS_CATEGORY );
    Communicator c = new Communicator();
    DsServerMsg response = c.sendMessage( msg, url, timeoutMs, false );
    Vector parts = response.getPartsVector();
    try
    {
      IntPart intPart = new IntPart( (DsMsgPart) parts.elementAt( 0 ) );
      StringPart strPart = new StringPart( (DsMsgPart) parts.elementAt( 1 ) );
      //      System.out.println( "Status is "+intPart.getIntegerValue()+", message:'"+strPart.getString()+"'");
    }
    catch( IllegalArgumentException e )
    {
      e.printStackTrace();
      throw new IOException(
          "Expected a status code and a status message from the server" + ".  Recieved " +
              parts.size() + " parts" );
    }
  }

  /**
   * Get server executable name from URL
   * The server name is derived from a unique combination of the
   * URL protocol and translator.  Called by DsServerMgr.
   *
   */
  public static String getServerName( DsUrl url )
  {
    //
    // If a traslator is specified in the url,
    // it must be the name of the executable
    //
    String urlTranslator = url.getTranslator();
    if( urlTranslator.length() > 0 )
    {
      return urlTranslator;
    }

    //
    // Otherwise, the serverName is based on the protocol
    //
    String urlProtocol = url.getProtocol();
    for( int i = 0; i < _serverInfo.length; i++ )
    {
      ServerInfo info = _serverInfo[ i ];
      if( urlProtocol.equals( info.protocol ) && !info.urlTranslating )
      {
        return info.serverName;
      }
    }
    throw new IllegalArgumentException( "No server name found for '" + url + "'" );
  }

  /**
   * Get the default port for a DsUrl
   * The default port is derived from a unique combination of the
   * URL protocol and translator.
   *
   * @return port number on success
   */
  public static int getDefaultPort( String serverName )
  {
//    System.out.println( "Getting default port for "+serverName );
    ServerInfo info = (ServerInfo)_serverInfoTable.get( serverName );
    if( info == null )
    {
      throw new IllegalArgumentException( "Unknown server named '" + serverName + "'" );
    }
    return info.port;
  }

  /**
   * Get the default port for a named server.  Called by DsServerMgr.
   *
   * @return port number on success
   */
  public static int getDefaultPort( DsUrl url )
  {
    String serverName;
    if( ( serverName = getServerName( url ) ) != null )
    {
      return getDefaultPort( serverName );
    }
    throw new IllegalArgumentException( "Unknown server named '" + serverName + "'" );
  }

  /**
   * Create a Hashtable of ServerInfo.serverName (String) -> ServerInfo instance based on
   * the given array
   * @param info
   */
  private static Hashtable createServerInfoTable( ServerInfo[] info )
  {
    Hashtable table = new Hashtable();
    for( int i = 0; i < info.length; i++ )
    {
      ServerInfo curInfo = info[i];
      table.put( curInfo.serverName, curInfo );
    }
    return table;
  }

  private static class ServerInfo
  {
    private String serverName;
    private int port;
    private String protocol;
    private boolean urlTranslating;

    private ServerInfo(
        String serverName, int port, String protocol, boolean urlTranslating )
    {
      this.serverName = serverName;
      this.port = port;
      this.protocol = protocol;
      this.urlTranslating = urlTranslating;
    }
  }
}
