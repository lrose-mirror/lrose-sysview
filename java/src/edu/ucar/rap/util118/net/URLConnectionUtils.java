// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:4:7 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util118.net;

import java.net.HttpURLConnection;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.io.IOException;
import java.io.BufferedInputStream;

/**
 * Utilities for making URL connections
 * <p>Company: UCAR/NCAR</p>
 * @author braeckel@ucar.edu
 * @version %I%, %G%
 */

public class URLConnectionUtils
{
  /**
   * Private constructor to enforce that this is a utility class and is not to be
   * instantiated
   */
  private URLConnectionUtils(){}

  /**
   * Returns an InputStream to the given URL with the appropriate request
   * properties set.  If returnBuffered is true, a BufferedInputStream is
   * return wrapped around the InputStream from the URL
   * @param url
   * @param keepAlive whether or not the connection should be a Keep-Alive
   * connection (see the HTTP definition of Keep-Alive)
   * @return a BufferedInputStream that is connected to the given URL
   * @throws IOException
   */
  public static InputStream getInputStream( URL url, boolean returnBuffered, boolean keepAlive ) throws IOException
  {
    URLConnection con = url.openConnection();
    //disable Keep Alive if it is not desired
    if( !keepAlive )
    {
      con.setRequestProperty( "Connection", "close" );
    }
    else
    {
      con.setRequestProperty( "Connection", "Keep-Alive" );
    }
    if( returnBuffered )
    {
      return new BufferedInputStream( con.getInputStream() );
    }
    else
    {
      return con.getInputStream();
    }
  }

  /**
   * Return an InputStream to the given URL with no Keep-Alive
   * @param url
   * @param returnBuffered wrap the returned InputStream in a BufferedInputStream
   * @return
   * @throws IOException
   */
  public static InputStream getInputStreamNoKeepAlive( URL url, boolean returnBuffered )
      throws IOException
  {
    return getInputStream( url, returnBuffered, false );
  }

  /**
   * Return an InputStream to the given URL with no Keep-Alive and no buffering
   * wrapped around the InputStream
   * @param url
   * @return
   * @throws IOException
   */
  public static InputStream getInputStreamNoKeepAlive( URL url ) throws IOException
  {
    return getInputStream( url, false, false );
  }
}


