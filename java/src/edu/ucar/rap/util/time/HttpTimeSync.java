// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:56:33 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.time;

import edu.ucar.rap.util.log.LoggerUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.util.Date;
import java.util.logging.Logger;

/**
 * A TimeSync that accesses a url to get the current server time.  The URL provided is assumed
 * to simply return the current unix time of the server.
 *
 * All implementations of this class so far use a dynamic language (such as PHP) as the target URL to return the current
 * server time.
 *
 * @author Aaron Braeckel
 *
 */
public class HttpTimeSync extends TimeSync
{
  private static final Logger _log =
    Logger.getLogger( HttpTimeSync.class.getName(  ) );
  /**
   * The URL to access to get the current server time in Unix time (milliseconds)
   */
  private URL _url;
  private int _validTimeWindowSecs = 0;
  /**
   * The timeout on all HTTP connections made by this class
   */
  private int _connectionTimeoutMs = 30000;

  /**
   * Default constructor needed for bean compliance.  DO NOT USE
   */
  public HttpTimeSync(  )
  {
    super( 60 );
  }

  public HttpTimeSync( URL url, int validTimeWindowSecs )
  {
    super( validTimeWindowSecs );
    setUrl( url );
  }

  public Date getRemoteTime(  ) throws IOException
  {
    BufferedReader bufReader = null;
    Date remoteTime = null;

    try
    {
      URLConnection con = _url.openConnection();
      con.setReadTimeout( _connectionTimeoutMs );
      con.setConnectTimeout( _connectionTimeoutMs );
      InputStream is = con.getInputStream();

      InputStreamReader reader = new InputStreamReader( is );
      bufReader = new BufferedReader( reader );
      String line = bufReader.readLine(  );
      long remoteMs = Long.parseLong( line );
      remoteTime = new Date( remoteMs );
      is.close();
    }
    finally
    {
      try
      {
        if( bufReader != null )
        {
          bufReader.close(  );
        }
      }
      catch( IOException ioe )
      {
        LoggerUtils.logStackTrace( _log, ioe );
      }
    }

    return remoteTime;
  }

  public void setUrl( URL url )
  {
    _url = url;
  }

  public String getUrlString(  )
  {
    if( _url == null )
    {
      return null;
    }

    return _url + "";
  }

  public void setUrlString( String urlString )
  {
    try
    {
      _url = new URL( urlString );
    }
    catch( MalformedURLException mue )
    {
      mue.printStackTrace(  );
    }
  }

  public void setValidTimeWindowSecs( int secs )
  {
    _validTimeWindowSecs = secs;
  }

  public int getValidTimeWindowSecs(  )
  {
    return _validTimeWindowSecs;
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

  public static void main( String[] args ) throws Exception
  {
    System.out.println( "Cur time is "+System.currentTimeMillis() );
    HttpTimeSync sync = new HttpTimeSync( new URL( "http://www.rap.ucar.edu/~braeckel/time.php" ), 400 );
    System.out.println( "Difference is "+ (new Date().getTime() - sync.getRemoteTime().getTime() ));
    System.out.println( sync.isLocalTimeSynced() );
  }
}


