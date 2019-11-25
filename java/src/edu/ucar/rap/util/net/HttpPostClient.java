// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:58:20 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/**
 * Created by braeckel on Jun 18, 2008
 */
package edu.ucar.rap.util.net;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.Socket;
import java.net.URL;

import edu.ucar.rap.util.io.IOUtils;

/**
 * This is a simple class that takes three mandatory command-line arguments -
 *   url - the URL to a service that accepts HTTP POST requests
 *   input file - the file to send as a request to the server
 *   output file - the file to write out the response to
 *
 * optionally, "-soap" may be appended as a command line option to and a simple SOAP envelope will
 * be added around the request.  This MUST be the 4th command line argument
 *
 * the class may be run similarly to:
 * <pre>   HttpPostClient http://weather.aero/wcs/soap /tmp/request.xml /tmp/response.xml</pre>
 */
public class HttpPostClient {
  public static void main( String[] args )
      throws Exception
  {
    if( args == null || args.length < 3 )
    {
      System.err.println( "Usage: <url> <request filename> <response filename> -soap (optional)" );
      System.exit( 0 );
    }

    String url = args[0];
    InputStream requestStream = new BufferedInputStream( new FileInputStream( new File( args[1]) ) );
    OutputStream responseStream = new BufferedOutputStream( new FileOutputStream( new File( args[2] ) ) );
    long start = System.currentTimeMillis();

    boolean wrapInSoapEnvelope = false;
    if( args.length > 3 && args[3].equals( "-soap" ) )
    {
      wrapInSoapEnvelope = true;
    }

    try {
      makeRequest( url, requestStream, responseStream, wrapInSoapEnvelope );
    } catch( IOException e ) {
      e.printStackTrace();
    }

    System.out.println( "HttpPostClient request to " + args[ 0 ] + " took " + ( System.currentTimeMillis() - start ) + " ms to execute.  Response written to "+args[2] );
  }

  private static String wrapInSOAPEnvelope( String request )
  {
    StringBuffer soapReq = new StringBuffer( "<SOAP-ENV:Envelope xmlns:SOAP-ENV=\"http://schemas.xmlsoap.org/soap/envelope/\"><SOAP-ENV:Header/><SOAP-ENV:Body>" );
    soapReq.append( request );
    soapReq.append( "</SOAP-ENV:Body></SOAP-ENV:Envelope>" );
    return soapReq.toString();
  }

  private static void makeRequest( final String url, final InputStream requestStream,
                                   final OutputStream responseStream, final boolean wrapInSoapEnvelope ) throws IOException {
    URL host = new URL( url );
    HttpURLConnection con = (HttpURLConnection) host.openConnection();
    con.setDoOutput( true );
    con.setDoInput( true );
    con.setRequestMethod( "POST" );
    con.setUseCaches( false );
    con.setConnectTimeout( 30000 );
    con.setReadTimeout( 30000 );
    //setting the content type can be very important for some service implementations, i.e. they'll
    //throw an HTTP 500 error if you try to pass in XML without the content type set properly
    //for now, we just always set it to text/xml because it can be difficult to determine this by filename.
    //not everyone will set their filenames properly, and it's currently overkill to do a bunch of
    //"smart" file extension -> mime type mappings
    con.setRequestProperty( "Content-Type", "text/xml" );
    con.connect();
    //stream the request to the server
    OutputStream requestOS = con.getOutputStream();
    byte[] requestData = IOUtils.getBytes( requestStream );
    if( wrapInSoapEnvelope )
    {
      String text = new String( requestData );
      text = wrapInSOAPEnvelope( text );
      requestData = text.getBytes();
    }
    requestOS.write( requestData );
    requestOS.flush();
    requestOS.close();

    //get the response and write it out
    InputStream responseIS = con.getInputStream();
    byte[] responseData = IOUtils.getBytes( responseIS );
    responseStream.write( responseData );
    responseStream.flush();
    responseStream.close();
    responseIS.close();
  }

  private static void makeRequest2( String url, InputStream requestStream, OutputStream responseStream ) throws IOException
  {
    String httpStr = "http://";
    String xmldata = IOUtils.getString( requestStream );
    try {
      //Create socket
      int port = 80;
      String host = url.substring( httpStr.length() );
      int firstSlash = host.indexOf( "/" );
      host = host.substring( 0, firstSlash );
      System.out.println( host );
      InetAddress addr = InetAddress.getByName(host);
      Socket sock = new Socket(addr, port);

      //Send header
      String path = "/wcs/soap";
      BufferedWriter  wr = new BufferedWriter(new OutputStreamWriter(sock.getOutputStream(),"UTF-8"));
      // You can use "UTF8" for compatibility with the Microsoft virtual machine.
      wr.write("POST " + path + " HTTP/1.0\r\n");
      wr.write("Host: "+ host + "\r\n");
      wr.write("Content-Length: " + xmldata.length() + "\r\n");
      wr.write("Content-Type: text/xml; charset=\"utf-8\"\r\n");
      wr.write("\r\n");

      //Send data
      wr.write(xmldata);
      wr.flush();

      // Response
      BufferedReader rd = new BufferedReader(new InputStreamReader(sock.getInputStream()));
      String line;
      while((line = rd.readLine()) != null)
	System.out.println(line);
    } catch (Exception e) {
      e.printStackTrace();
    }
  }
}


