// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
// ** Copyright UCAR (c) 1992 - 2012
// ** University Corporation for Atmospheric Research(UCAR)
// ** National Center for Atmospheric Research(NCAR)
// ** Research Applications Laboratory(RAL)
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
// ** 2012/9/5 16:16:9
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
package edu.ucar.rap.dsserver;

import edu.ucar.rap.didss.DsMsgIOException;
import edu.ucar.rap.didss.DsMsgPart;
import edu.ucar.rap.didss.DsUrl;
import edu.ucar.rap.didss.DsUrlInvalidException;
import edu.ucar.rap.util118.CSerializableInputStream;
import edu.ucar.rap.util118.CSerializableOutputStream;
import edu.ucar.rap.util118.SkuHeader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

/**
 * Base class handling communications with a DsServer.
 *
 * @author Nancy Rehak, Aaron Braeckel
 */
public class Communicator
{
  /**
   * The property name for the default read timeout value
   */
  public static final String READ_TIMEOUT_PROPERTY = "edu.ucar.rap.dsserver.readTimeout";


  /**
   * The property name for the default connect timeout value
   */
  public static final String CONNECT_TIMEOUT_PROPERTY = "edu.ucar.rap.dsserver.connectTimeout";


  /**
   * The default-default read timeout value (Used if system property above is not set)
   */
  public static final int DEFAULT_READ_TIMEOUT_MS = 30000;


  /**
   * The default-default connect timeout value (Used if system property above is not set)
   */
  public static final int DEFAULT_CONNECT_TIMEOUT_MS = 30000;


  /**
   * The default read timeout value (Only this one should be used outside of the static block)
   */
  private static int _defaultReadTimeoutMs = DEFAULT_READ_TIMEOUT_MS;


  /**
   * The default timeout value (Only this one should be used outside of the static block)
   */
  private static int _defaultConnectTimeoutMs = DEFAULT_CONNECT_TIMEOUT_MS;


  /**
   * Set the correct default timeout value
   */
  static
  {
    String readTimeoutStr    = System.getProperty( READ_TIMEOUT_PROPERTY, "" + DEFAULT_READ_TIMEOUT_MS );
    String connectTimeoutStr = System.getProperty( CONNECT_TIMEOUT_PROPERTY, "" + DEFAULT_CONNECT_TIMEOUT_MS );

    try
    {
      _defaultReadTimeoutMs = Integer.parseInt( readTimeoutStr );
      _defaultConnectTimeoutMs = Integer.parseInt( connectTimeoutStr );
    }
    catch( Throwable t )
    {
      t.printStackTrace();
    }

    try
    {
      _defaultConnectTimeoutMs = Integer.parseInt( connectTimeoutStr );
    }
    catch( Throwable t )
    {
      t.printStackTrace();
    }
  }

  public DsServerMsg sendMessage( DsServerMsg msg, String serverUrl, String tunnelUrl, int readTimeoutMs, boolean allowMgrContact )
      throws IOException
  {
    return sendMessage( msg, serverUrl, tunnelUrl, readTimeoutMs, _defaultConnectTimeoutMs, allowMgrContact );
  }

  public DsServerMsg sendMessage( DsServerMsg msg, String serverUrl, String tunnelUrl, boolean allowMgrContact )
      throws IOException
  {
    return sendMessage( msg, serverUrl, tunnelUrl, _defaultReadTimeoutMs, _defaultConnectTimeoutMs, allowMgrContact );
  }


  /**
   * First attempts to send the message to the resolved URL specified
   * (see DsLocator.resolve()).  If this fails, DsLocator.pingServer() is called to start
   * the service.  If this fails, the Exception is thrown.  If it succeeds, the message
   * is sent directly to the service again.  Any Exceptions are thrown to the
   * caller of this method.
   *
   * In brief, if the server is not available, the DsServerMgr is asked to restart the
   * service and the request is tried again.  Any terminal error conditions are thrown
   * to the caller.
   *
   * If errors are found in the reply (server contact was successful but
   * the reply contains errors) an IOException is thrown
   *
   * @param msg the message to be sent
   * @param serverUrl the URL of the server/service to which the message will be sent
   * @param tunnelUrl the URL of the tunnel through which to send the message.  If null,
   * it is ignored
   * @param allowMgrContact if true, the DsServerMgr may be contacted to start the service
   * or to provide the port on which the service is currently available
   * @param readTimeoutMs the timeout (in ms) of the connections to the server
   * @return the response to the sent message
   * @throws IOException if there are any unrecoverable problems or an error in the reply
   */
  public DsServerMsg sendMessage( DsServerMsg msg, String serverUrl, String tunnelUrl, int readTimeoutMs, int connectTimeoutMs, boolean allowMgrContact )
      throws IOException
  {
    DsUrl url;
    try
    {
      url = new DsUrl( serverUrl );
      if( tunnelUrl != null )
      {
        url.setTunnelUrl( tunnelUrl );
      }
    }
    catch( DsUrlInvalidException e )
    {
      e.printStackTrace();
      throw new IOException( "Error while creating DsUrl: "+e.getMessage() );
    }
    return sendMessage( msg, url, readTimeoutMs, connectTimeoutMs, allowMgrContact );
  }

  public DsServerMsg sendMessage( DsServerMsg msg, DsUrl url, int readTimeoutMs, boolean allowMgrContact )
      throws IOException
  {
    return sendMessage( msg, url, readTimeoutMs, _defaultConnectTimeoutMs, allowMgrContact );
  }

  public DsServerMsg sendMessage( DsServerMsg msg, DsUrl url, boolean allowMgrContact )
      throws IOException
  {
    return sendMessage( msg, url, _defaultReadTimeoutMs, _defaultConnectTimeoutMs, allowMgrContact );
  }

  /**
   * First attempts to send the message to the resolved URL specified
   * (see DsLocator.resolve()).  If this fails, DsLocator.pingServer() is called to start
   * the service.  If this fails, the Exception is thrown.  If it succeeds, the message
   * is sent directly to the service again.  Any problems are thrown to the
   * caller of this method.
   *
   * In brief, if the server is not available, the DsServerMgr is asked to restart the
   * service and the request is tried again.  Any terminal error conditions are thrown
   * to the caller.
   *
   * If errors are found in the reply (server contact was successful but
   * the reply contains errors) an IOException is thrown
   *
   * @param msg the message to be sent
   * @param url the URL of the server/service to which the message will be sent.  NOTE:
   * this object is updated with port information via the DsLocator.resolve() method
   * @param allowMgrContact if true, the DsServerMgr may be contacted to start the service
   * or to provide the port on which the service is currently available
   * @param connectTimeoutMs the timeout (in ms) of the connections to the server
   * @return the response to the sent message
   * @throws IOException if there are any unrecoverable problems or an error in the reply
   */
  public DsServerMsg sendMessage( DsServerMsg msg, DsUrl url, int readTimeoutMs, int connectTimeoutMs, boolean allowMgrContact )
      throws IOException
  {
    //first fill in any missing port numbers.  Depending on allowMgrContact and the URL
    //this might end up hitting the DsServerMgr
    DsLocator.resolve( url, allowMgrContact );

    DsServerMsg reply;

    //then contact the service
    try
    {
      reply = _sendRequestMsg( msg, url, readTimeoutMs, connectTimeoutMs );
    }
    catch( IOException e )
    {
      //contacting failed.  If we're allowed, contact the DsServerMgr to start the service
      if( allowMgrContact )
      {
        System.out.println( "Error while contacting '"+url+"', pinging server and asking "+
            "DsServerMgr to start service if necessary" );
        DsLocator.pingServer( url, connectTimeoutMs );
        System.out.println( "Server pinged successfully.  Re-sending message" );
        //the service should be started now.  Retry sending
        reply = _sendRequestMsg( msg, url, readTimeoutMs, connectTimeoutMs );
      }
      //otherwise throw the Exception.  Without contacting the DsServerMgr there's nothing
      //else to do
      else
      {
//        System.out.println( "Error while contacting '\"+url+\"'.  Not contacting DsServerMgr "+
//          "because allowMgrContact=" + allowMgrContact );
        throw e;
      }
    }

    //this throws an IOException if there are errors present in the reply
    ensureNoErrorsInReply( reply, url );

    return reply;
  }

  /**
   * Send multiple messages to a DsServer, using a single socket connection
   * @param messages The list of messages to send
   * @param url The url to send to
   * @param allowMgrContact Allow contact with the DsServerMgr for port lookup and to start a server as necessary
   * @return
   * @throws IOException
   */
  public List< DsServerMsg > sendMessages( List< DsServerMsg > messages, DsUrl url, boolean allowMgrContact )
    throws IOException
  {
    // TODO implement these as needed
    if( url.getTunnelUrl() != null || url.getProtocol().equals( "http") || url.getProxyUrl() != null )
    {
      throw new UnsupportedOperationException( "Proxy URLs are not implemented for muitiple messages on this communicator yet" );
    }

    // first fill in any missing port numbers.  Depending on allowMgrContact and the URL
    // this might end up hitting the DsServerMgr
    DsLocator.resolve( url, allowMgrContact );

    Socket serverSocket = null;
    List< DsServerMsg > replies = new ArrayList< DsServerMsg >(  );
    CSerializableOutputStream serverOutputStream = null;
    CSerializableInputStream serverInputStream = null;

    try
    {
      // Open the connection.
      serverSocket = new Socket();
      serverSocket.setSoTimeout( DEFAULT_READ_TIMEOUT_MS );
      serverSocket.connect( new InetSocketAddress( url.getHost(), url.getPort() ), DEFAULT_CONNECT_TIMEOUT_MS );
      OutputStream outS = serverSocket.getOutputStream();
      InputStream inS = serverSocket.getInputStream();

      serverOutputStream = new CSerializableOutputStream( outS );
      serverInputStream = new CSerializableInputStream( inS );

      for ( DsServerMsg msg : messages )
      {
        DsServerMsg reply = sendDirectMessage( msg, serverOutputStream, serverInputStream );
        ensureNoErrorsInReply( reply, url );
        replies.add( reply );
      }
    }
    finally
    {
      //close everything
      if ( serverSocket != null )
      {
        serverSocket.close();
      }
      if( serverOutputStream != null )
      {
        serverOutputStream.close();
      }
      if( serverInputStream != null )
      {
        serverInputStream.close();
      }
    }

    return replies;
  }

  protected DsServerMsg _sendRequestMsg( DsServerMsg message, DsUrl url, int readTimeoutMs )
      throws IOException
  {
    return _sendRequestMsg( message, url, readTimeoutMs, _defaultConnectTimeoutMs );
  }

  /************************************
   * Sends the get data message to the server and processes the reply.  No resolving or
   * pinging of servers are performed, this is the basic message-sending method.  Any
   * communication errors throw IOExceptions, but no Exceptions are thrown if the reply
   * contains errors from the server.  This method decides whether to use the tunnel or to
   * send directly based on the 'tunnel_url' param in the URL.  The same is true for
   * 'proxy_url'.  If these are set, the tunnel or proxy is used to send the request
   *
   * @param message    the data request message to send to the server.
   * @param url the URL of the server/service to which the message will be sent
   * @param readTimeoutMs the timeout on the connection
   *
   * @exception IOException
   *                   if there is an exception generated during the
   *                     I/O operations.
   */
  protected DsServerMsg _sendRequestMsg( DsServerMsg message, DsUrl url, int readTimeoutMs, int connectTimeoutMs )
      throws IOException
  {
    DsServerMsg replyMessage;
    //send it through the tunnel
    if( url.getTunnelUrl() != null )
    {
      replyMessage = sendTunnelledMessage( url, message, readTimeoutMs, connectTimeoutMs );
    }
    // send it to an http-enabled DsServer
    else if( url.isHttpUrl()) {
      replyMessage = sendHTTPMessage( url.getHttpUrlString(), message,
				      readTimeoutMs, connectTimeoutMs );
    }
    //send it through a proxy
    else if( url.getProxyUrl() != null )
    {
      throw new UnsupportedOperationException( "Proxy URLs are not implemented on this communicator yet" );
    }
    //send it directly to the server
    else
    {
      replyMessage = sendDirectMessage( url, message, readTimeoutMs, connectTimeoutMs );
    }
    return replyMessage;
  }

  protected DsServerMsg makeMessage( CSerializableInputStream stream )
      throws IOException
  {
    return new DsServerMsg( stream );
  }

  /**
   * Send a message through the tunnel
   * @param url
   * @param msg
   * @return the reply
   * @throws IOException
   */
  protected DsServerMsg sendTunnelledMessage( DsUrl url, DsServerMsg msg, int connectTimeout, int readTimeout )
      throws IOException
  {
    String host = url.getHost();
    int port = url.getPort();
    String tunnelUrlStr = url.getTunnelUrl();
    URL tunnelUrl = new URL( tunnelUrlStr );
    InputStream inS;
    OutputStream outS;
    URLConnection tunnelURLConnection;
    int totalLen = SkuHeader.HEADER_LEN + msg.getMessageSize();
    CSerializableOutputStream serverOutputStream = null;
    CSerializableInputStream serverInputStream = null;
    DsServerMsg reply = null;
    try
    {
      tunnelURLConnection = tunnelUrl.openConnection();
      tunnelURLConnection.setUseCaches( false );
      tunnelURLConnection.setDoOutput( true );
      tunnelURLConnection.setDoInput( true );
      tunnelURLConnection.setConnectTimeout( connectTimeout );
      tunnelURLConnection.setReadTimeout( readTimeout );
      //Keep-Alive behavior is transparently managed by Java (since at least Java 6) so it doesn't make a whole lot of
      //sense to explicitly make use of it here.  http://www.io.com/~maus/HttpKeepAlive.html
      //Keep-Alive also has less utility in HTTP 1.1 since by default all connections are kept alive
//      tunnelURLConnection.setRequestProperty( "Connection", "Keep-Alive" );
      tunnelURLConnection.setRequestProperty( "Content-type", "application/dsmessage" );
      tunnelURLConnection.setRequestProperty( "Content-length", "" + totalLen );

      //The DsServerTunnel parses host and port from the User Agent for routing to backend hosts.  If an application
      //has set its default http.agent, then keep that (for logging purposes on the server, generally) but also tack
      //on the appropriate DsServerTunnel host and port information
      //The DsServerTunnel supports both a UrlPart method and a User-Agent method, but when tested this was not
      //working.  The C client libraries appear to use the User-Agent method
      String userAgentStr = "Java DsServer 1.0: ";
      if( System.getProperty("http.agent" ) != null ){
        userAgentStr = System.getProperty("http.agent" ) +"/"+userAgentStr;
      }
      tunnelURLConnection.setRequestProperty( "User-Agent", userAgentStr + host + ":" + port );

      // Get the output stream
      outS = tunnelURLConnection.getOutputStream();
      if( outS == null )
      {
        throw new IOException( "ERROR: Got null OutputStream from URLConnection." );
      }

      //System.out.println("Sending message with length: " + totalLen);
      // Write to the output stream.
      serverOutputStream = new CSerializableOutputStream( outS );
      msg.write( serverOutputStream );
      serverOutputStream.flush();

      // Returning here causes no connection to be made.
      // if (true) return null;
      tunnelURLConnection.connect();
      inS = tunnelURLConnection.getInputStream();
      if( inS == null )
      {
        throw new IOException( "ERROR: Got null InputStream from URLConnection." );
      }

      // Initialize the input stream with the tunnel reply.
      serverInputStream = new CSerializableInputStream( inS );
      reply = makeMessage( serverInputStream );
    }
    finally
    {
      //close everything
      if( serverOutputStream != null )
      {
        serverOutputStream.close();
      }
      if( serverInputStream != null )
      {
        serverInputStream.close();
      }
    }

    return reply;
  }

  /**
   * Sends a message directly to a server which supports HTTP header-wrapped requests.
   *
   * @param dsUrl           the DsUrl of the server
   * @param msg             the DsServerMsg to send
   * @param connectTimeout  the integer number of milliseconds to wait for connection before timing out
   * @param readTimeout     the integer number of milliseconds to wait for response before timing out
   * @return the reply
   * @throws IOException
   */
  protected DsServerMsg sendHTTPMessage( String urlString, DsServerMsg msg, int connectTimeout, int readTimeout )
      throws IOException
  {
    URL url = new URL( urlString );
    InputStream inS;
    OutputStream outS;
    URLConnection urlConnection;
    int totalLen = SkuHeader.HEADER_LEN + msg.getMessageSize();
    CSerializableOutputStream serverOutputStream = null;
    CSerializableInputStream serverInputStream = null;
    DsServerMsg reply = null;
    try
    {
      urlConnection = url.openConnection();
      urlConnection.setUseCaches( false );
      urlConnection.setDoOutput( true );
      urlConnection.setDoInput( true );
      urlConnection.setConnectTimeout( connectTimeout );
      urlConnection.setReadTimeout( readTimeout );
      //Keep-Alive behavior is transparently managed by Java (since at least Java 6) so it doesn't make a whole lot of
      //sense to explicitly make use of it here.  http://www.io.com/~maus/HttpKeepAlive.html
      //Keep-Alive also has less utility in HTTP 1.1 since by default all connections are kept alive
//      tunnelURLConnection.setRequestProperty( "Connection", "Keep-Alive" );
      urlConnection.setRequestProperty( "Content-type", "application/dsmessage" );
      urlConnection.setRequestProperty( "Content-length", "" + totalLen );
      // We have to set the User-Agent explicitly here, because the http.agent system property which
      // may have been set earlier by the application is not automatically used when opening a
      // connection under Java Web Start.
      urlConnection.setRequestProperty("User-Agent", System.getProperty( "http.agent" ) );

      // Get the output stream
      outS = urlConnection.getOutputStream();
      if( outS == null )
      {
        throw new IOException( "ERROR: Got null OutputStream from URLConnection." );
      }

      //System.out.println("Sending message with length: " + totalLen);
      // Write to the output stream.
      serverOutputStream = new CSerializableOutputStream( outS );
      msg.write( serverOutputStream );
      serverOutputStream.flush();

      // Returning here causes no connection to be made.
      // if (true) return null;
      urlConnection.connect();
      inS = urlConnection.getInputStream();
      if( inS == null )
      {
        throw new IOException( "ERROR: Got null InputStream from URLConnection." );
      }

      // Initialize the input stream with the tunnel reply.
      serverInputStream = new CSerializableInputStream( inS );
      reply = makeMessage( serverInputStream );
    }
    finally
    {
      //close everything
      if( serverOutputStream != null )
      {
        serverOutputStream.close();
      }
      if( serverInputStream != null )
      {
        serverInputStream.close();
      }
    }

    return reply;
  }

  /**
   * Send a message directly to the server (no tunneling or proxying)
   * @param url
   * @param msg
   * @return
   * @throws IOException
   */
  protected DsServerMsg sendDirectMessage( DsUrl url, DsServerMsg msg )
      throws IOException
  {
    return sendDirectMessage( url, msg, _defaultReadTimeoutMs, _defaultConnectTimeoutMs );
  }


  /**
   * Send a message directly to the server (no tunneling or proxying)
   * @param url
   * @param msg
   * @param readTimeoutMs
   * @return
   * @throws IOException
   */
  protected DsServerMsg sendDirectMessage( DsUrl url, DsServerMsg msg, int readTimeoutMs )
      throws IOException
  {
    return sendDirectMessage( url, msg, readTimeoutMs, _defaultConnectTimeoutMs );
  }

  /**
   * Send a message directly to the server (no tunneling or proxying). This method handles opening and closing
   * the socket connection and in/out streams for a single message
   * @param url The DSUrl of the server being contacted
   * @param msg The message to send to the server
   * @param readTimeoutMs
   * @param connectTimeoutMs
   * @return The server reply message
   * @throws IOException
   */
  protected DsServerMsg sendDirectMessage( DsUrl url, DsServerMsg msg, int readTimeoutMs, int connectTimeoutMs  )
    throws IOException
  {
    // Open the connection.
    Socket serverSocket = null;
    DsServerMsg reply = null;
    CSerializableOutputStream serverOutputStream = null;
    CSerializableInputStream serverInputStream = null;
    try
    {
      serverSocket = new Socket();
      serverSocket.setSoTimeout( readTimeoutMs );
      serverSocket.connect( new InetSocketAddress( url.getHost(), url.getPort() ), connectTimeoutMs );
      OutputStream outS = serverSocket.getOutputStream();
      InputStream inS = serverSocket.getInputStream();

      serverOutputStream = new CSerializableOutputStream( outS );
      serverInputStream = new CSerializableInputStream( inS );
      reply = sendDirectMessage( msg, serverOutputStream, serverInputStream );
    }
    finally
    {
      //close everything
      if ( serverSocket != null )
      {
        serverSocket.close();
      }
      if( serverOutputStream != null )
      {
        serverOutputStream.close();
      }
      if( serverInputStream != null )
      {
        serverInputStream.close();
      }
    }

    return reply;
  }


  /**
   * Send a message directly to the server (no tunneling or proxying).
   * @param msg The DsServerMsg to send
   * @param serverOutputStream The stream to write to
   * @param serverInputStream The stream where the message response will be written
   * @return The server reply
   * @throws IOException
   */
  protected DsServerMsg sendDirectMessage( DsServerMsg msg, CSerializableOutputStream serverOutputStream,
    CSerializableInputStream serverInputStream )
      throws IOException
  {
      // Send the request.
      msg.write( serverOutputStream );
      serverOutputStream.flush();
      return makeMessage( serverInputStream );
  }

  /**
   * Ensure that there are no errors present in the reply.  If there are, throw an
   * IOException with the text of the error
   * @param reply
   * @param url
   * @throws IOException
   */
  protected void ensureNoErrorsInReply( DsServerMsg reply, DsUrl url )
      throws IOException
  {
    // Check for any indication of an error in the reply message
    int error = reply.getError();
    if( error != 0 )
    {
      String errorMsg = null;

      int[] errorDataTypes = new int[ reply.getNumParts() ];
      int i=0;

      Enumeration parts_enum = reply.getParts();
      while( parts_enum.hasMoreElements() )
      {
        DsMsgPart part = (DsMsgPart)parts_enum.nextElement();

        if( i >= errorDataTypes.length )
          break;

        errorDataTypes[i] = part.getDataType();
        i++;
      }

      // Get the error message from the reply message, if one was included.
      // If more than one is included, combine them into a single message.
      Enumeration error_msg_enum = reply.getErrorStrings();
      while( error_msg_enum.hasMoreElements() )
      {
        String error_msg = (String) error_msg_enum.nextElement();
        if( errorMsg == null )
        {
          errorMsg = error_msg;
        }
        else
        {
          errorMsg = errorMsg + "\n" + error_msg;
        }
      }

      throw new DsMsgIOException( "Error returned from server while contacting "+ url+": "+ errorMsg,
                                  errorDataTypes );
    }
  }

  public static void main( String[] args ) throws Exception{

    try {
      URL tunnelUrl = new URL( "http://weather.aero" );
      URLConnection tunnelURLConnection = tunnelUrl.openConnection();
      tunnelURLConnection.setUseCaches( false );
      tunnelURLConnection.setDoOutput( true );
      tunnelURLConnection.setDoInput( true );
      tunnelURLConnection.setConnectTimeout( 10000 );
      tunnelURLConnection.setReadTimeout( 10000 );
      //Keep-Alive behavior is transparently managed by Java (since at least Java 6) so it doesn't make a whole lot of
      //sense to explicitly make use of it here.  http://www.io.com/~maus/HttpKeepAlive.html
      //Keep-Alive also has less utility in HTTP 1.1 since by default all connections are kept alive
//      tunnelURLConnection.setRequestProperty( "Connection", "Keep-Alive" );
      tunnelURLConnection.setRequestProperty( "Content-type", "application/dsmessage" );
      // tunnelURLConnection.setRequestProperty( "Content-length", "" );
      tunnelURLConnection
          .setRequestProperty( "User-Agent", "Java DsServer 1.0: alpine:80" );

      // Get the output stream
      OutputStream outS = tunnelURLConnection.getOutputStream();
      if( outS == null )
      {
        throw new IOException( "ERROR: Got null OutputStream from URLConnection." );
      }

      // Returning here causes no connection to be made.
      // if (true) return null;
      tunnelURLConnection.connect();
      InputStream inS = tunnelURLConnection.getInputStream();
      if( inS == null )
      {
        throw new IOException( "ERROR: Got null InputStream from URLConnection." );
      }

      // Check for HTTP headers which should be stripped off
      // if( inS.markSupported() ) {
        int MAXBYTES = 2000;
        byte[] bytes = new byte[ MAXBYTES ];
        inS.mark( bytes.length );
        int avail = inS.available();
        int bytesRead = 0;
        char[] chars = new char[]{'0','0','0','0'};
        while( bytesRead < MAXBYTES ) {
           chars[3] = (char)( inS.read() );
          bytesRead++;
           System.out.print( chars[3] );
           if (chars[0] == '\r' && chars[1] == '\n' && chars[2] == '\r' && chars[3] == '\n') {
             System.err.println( "end of headers" );
             break;
           } else {
             chars[0] = chars[1];
             chars[1] = chars[2];
             chars[2] = chars[3];
           }
        }
      // }
    } catch( IOException e ) {
      e.printStackTrace();
    }

    System.out.println( "End" );
  }
}
