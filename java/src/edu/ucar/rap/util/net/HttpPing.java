// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:58:12 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.net;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.logging.Logger;

import edu.ucar.rap.util.log.LoggerUtils;

/**
 * A class that will contact an HTTP URL and return the time taken to recieve a
 * reply.  The URL is contacted but not read, the time taken is simply the time
 * it takes to confirm a request and response from the remote server.
 *
 * @author Aaron Braeckel
 *
 */

public class HttpPing {
  private static final Logger _log =
      Logger.getLogger( HttpPing.class.getName() );

  /**
   * The timeout on all HTTP connections made by this class
   */
  private int _connectionTimeoutMs = 30000;

  public HttpPing() {
  }

  /**
   * Perform a single ping
   * @param httpUrl
   * @return
   * @throws IOException
   */
  protected int doPing( URL httpUrl ) throws IOException
  {
    long timeTaken;
    InputStream inputStream = null;
    try
    {
      long startTime = System.currentTimeMillis();
      inputStream = URLConnectionUtils.getInputStream(
          httpUrl,
          URLConnectionUtils.BUFFERED_STREAM_FALSE,
          _connectionTimeoutMs );
      timeTaken = System.currentTimeMillis() - startTime;
    }
    //whether we get an Exception or not, close the stream
    finally
    {
      if( inputStream != null )
      {
        try
        {
          inputStream.close(  );
        }
        catch( IOException ioe )
        {
          LoggerUtils.logStackTrace( _log, ioe );
        }
      }
    }
    return (int)timeTaken;
  }

  /**
   * Get the ping time to the given URL
   * @param httpUrl
   * @return
   * @throws IOException
   */
  public int ping( URL httpUrl ) throws IOException
  {
    //use the ping() instead of doPing() so that we get built in validation on
    //the URL.  This also gives us a unified path for calls to doPing()
    return ping( httpUrl, false );
  }

  /**
   * Get the ping time to the given URL.  May optionally discard the first
   * ping if the first ping is typically slower (which many times it is).  This
   * is partially due to classloading types of issues.  If discardFirstPing is
   * set to true, then 2 requests are made and the time of the first is discarded.
   *
   * @param httpUrl the url to contact
   * @param discardFirstPing discard the first ping's time if true.  Two pings
   * are made instead of 1
   * @return
   * @throws IOException
   */
  public int ping( URL httpUrl, boolean discardFirstPing ) throws IOException
  {
    return averagePing( httpUrl, 1, discardFirstPing );
  }

  /**
   * Get an average ping time for several pings.  May optionally discard the first
   * ping if the first ping is typically slower (which many times it is).  This
   * is partially due to classloading types of issues.  If the average of 2 pings
   * is specified and discardFirstPing is set to true, then 3 requests are made
   * and the average of the latter two are returned.
   *
   * When multiple pings are executed, they are done so sequentially rather than
   * in parallel.  This is so there is no need to worry about additional load
   * being imposed on the server and therefore skewing the results.
   *
   * @param httpUrl the url to contact
   * @param numTries the number of pings to make and average
   * @param discardFirstPing discard the first ping's time.  This means numTries + 1
   * pings will be made, but only the latter numTries pings will be included in
   * the average
   * @return
   * @throws IOException
   */
  public int averagePing( URL httpUrl, int numTries, boolean discardFirstPing ) throws IOException
  {
    if( !validHttpURL( httpUrl ) )
    {
      throw new IllegalArgumentException( "Expecting HTTP URL, got "+httpUrl );
    }
    if( numTries < 1 )
    {
      throw new IllegalArgumentException( "The number of tries must be at least 1" );
    }
    long totalPingTime = 0;
    int numPings = numTries;
    if( discardFirstPing )
    {
      numPings++;
    }
    for( int i = 0; i < numPings; i++ )
    {
      int curPing = doPing( httpUrl );
      _log.finest( "Ping "+(i+1)+": "+ curPing + " ms");
      //discard stats on the first ping if discardFirstPing is set
      if( i == 0 && discardFirstPing )
      {
        continue;
      }

      //add the current ping to the total
      totalPingTime += curPing;
    }

    int averagePingTime = Math.round( totalPingTime / numTries );
    return averagePingTime;
  }

  public static boolean validHttpURL( URL url )
  {
    return url.getProtocol().equals( "http" );
  }

  /**
   * Set the timeout on all HTTP connections made by this class
   * @param timeout
   */
  public void setConnectionTimeoutMs( int timeout )
  {
    if( timeout < 0 )
    {
      throw new IllegalArgumentException( "Timeout may not be less than 0" );
    }
    _connectionTimeoutMs = timeout;
  }

  public int getConnectionTimeoutMs()
  {
    return _connectionTimeoutMs;
  }

  public static void main( String[] args )
  {
    String urlStr = "http://jaws-prototype1.net";
    try {
      URL url = new URL( urlStr );
      HttpPing pinger = new HttpPing();
      int ping = pinger.averagePing( url, 5, true );
      _log.info( "Ping to "+ url +" was "+ ping + " ms");
    }
    catch (IOException ex) {
      ex.printStackTrace();
    }
  }
}
