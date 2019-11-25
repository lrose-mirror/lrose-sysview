// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:58:27 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.net;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;

/**
 * Utilities for making URL connections
 * <p>Company: UCAR/NCAR</p>
 * @author braeckel@ucar.edu
 * @version %I%, %G%
 */

public class URLConnectionUtils
{
  public static final boolean KEEP_ALIVE_FALSE = false;
  public static final boolean KEEP_ALIVE_TRUE = true;

  protected static final String CLOSE_STR = "close";
  protected static final String KEEP_ALIVE_STR = "Keep-Alive";

  public static final boolean BUFFERED_STREAM_TRUE = true;
  public static final boolean BUFFERED_STREAM_FALSE = false;

  /** Default timeout is 10 seconds */
  public static final int DEFAULT_TIMEOUT_MS = 30000;

  /**
   * Get an InputStream from the given URL using the given access method.
   * Defaults to a buffered stream, no keep-alive, and the DEFAULT_TIMEOUT_MS
   * @param url the URL to contact
   * @return an InputStream to the given URL
   * @throws IOException if there is a problem contacting the given URL
   */
  public static InputStream getInputStream( URL url )
      throws IOException
  {
    return getInputStream( url, BUFFERED_STREAM_TRUE, KEEP_ALIVE_FALSE, DEFAULT_TIMEOUT_MS );
  }

  /**
   * Make a connection with the given options.  Keep-alive defaults to false
   * @param url the URL to contact
   * @param returnBuffered if true, wraps the InputStream in a BufferedInputStream
   * @param timeoutMs the connection and read timeout for the connection
   * @throws IOException if there is a problem contacting the given URL
   * @return an InputStream to the given URL
   */
  public static InputStream getInputStream( URL url, boolean returnBuffered, int timeoutMs )
      throws IOException
  {
    return getInputStream( url, returnBuffered, KEEP_ALIVE_FALSE, timeoutMs );
  }

  /**
   * Get an InputStream from the given URL string using the given access method
   * and options.
   * @param url the URL to contact
   * @param returnBuffered whether or not the InputStream is returned wrapped
   * in a BufferedInputStream or not
   * @param keepAlive whether or not the connection is a Keep-Alive connection
   * (see HTTP protocol).  Not recommended typically, as this can be the source of
   * a memory leak
   * @param timeoutMs if a connection has not been made in this time, an IOException
   * is thrown and the connection is terminated.  Note that some HTTP client
   * libraries do not support this option (notably the core Java 1.2 - 1.4 libraries)
   * @return an InputStream to the given URL
   * @throws IOException if there is a problem contacting the given URL
   */
  public static InputStream getInputStream( URL url, boolean returnBuffered, boolean keepAlive, int timeoutMs )
      throws IOException
  {
    if( url == null )
    {
      throw new NullPointerException( "URL cannot be null" );
    }
    InputStream is;
    //timeout ignored, not settable in Java 1.4
    is = getInputStreamCore( url, keepAlive, timeoutMs );

    if( returnBuffered )
    {
      return new BufferedInputStream( is );
    }
    else
    {
      return is;
    }
  }

  /**
   * Returns an InputStream to the given URL with the appropriate request
   * properties set.  If returnBuffered is true, a BufferedInputStream is
   * return wrapped around the InputStream from the URL
   * @param url the URL to contact
   * @param keepAlive whether or not the connection should be a Keep-Alive
   * connection (see the HTTP definition of Keep-Alive)
   * @param timeoutMs if a connection has not been made in this time, an IOException is
   * thrown and the connection is terminated
   * @return an InputStream that is connected to the given URL
   * @throws IOException if there is a problem contacting the URL
   */
  private static InputStream getInputStreamCore( URL url, boolean keepAlive, int timeoutMs ) throws IOException
  {
    URLConnection con = url.openConnection();

    //disable Keep Alive if it is not desired
    if( keepAlive )
    {
      con.setRequestProperty( "Connection", KEEP_ALIVE_STR );
    }
    else
    {
      con.setRequestProperty( "Connection", CLOSE_STR );
    }
    con.setConnectTimeout( timeoutMs );
    con.setReadTimeout( timeoutMs );
    if( con instanceof HttpURLConnection ) {
      String httpAgent = System.getProperty( "http.agent" );
      if( httpAgent == null ) {
        httpAgent = System.getProperty( "java.vm.name" ) + System.getProperty( "java.vm.version" );
      }
      con.setRequestProperty("User-Agent", httpAgent );
    }
    return con.getInputStream();
  }

  public static void main( String[] args )
  {
    new URLConnectionUtils();
    try
    {
      URL url = new URL( "http://www.google.com" );
      //test JAKARTA_HTTP_CLIENT_METHOD
      long t1 = System.currentTimeMillis();
      int numTries = 10;
      InputStream is;
      BufferedReader reader;
      String line = null;
      for( int i = 0; i < numTries; i++ )
      {
        System.out.println( i +": " );
        is = getInputStream( url, BUFFERED_STREAM_TRUE, KEEP_ALIVE_FALSE, DEFAULT_TIMEOUT_MS );
        reader = new BufferedReader( new InputStreamReader( is ) );
        while( ( line = reader.readLine() ) != null )
        {
          //System.out.println( line );
        }
        is.close();
        try
        {
          Thread.currentThread().sleep( 2000 );
        }
        catch (InterruptedException ex)
        {
        }
      }
      System.out.println( "Connect took "+ (System.currentTimeMillis() - t1 ) + " ms" );
      //test JAVA_CORE_METHOD
      t1 = System.currentTimeMillis();
      for( int i = 0; i < numTries; i++ )
      {
        is = getInputStream( url, BUFFERED_STREAM_TRUE, KEEP_ALIVE_FALSE, DEFAULT_TIMEOUT_MS );
        reader = new BufferedReader( new InputStreamReader( is ) );
        while( ( line = reader.readLine() ) != null )
        {
          //System.out.println( line );
        }
        is.close();
      }
      System.out.println( "Connect took "+ (System.currentTimeMillis() - t1 ) + " ms" );
    }
    catch( IOException ioe )
    {
      ioe.printStackTrace();
    }
  }
}


