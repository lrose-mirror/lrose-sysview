// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:0:49 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.misc;

import edu.ucar.rap.util.log.LoggerUtils;

import java.io.File;
import java.io.FileNotFoundException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.logging.Logger;

public class URLUtils
{
  private static final Logger _log =
      Logger.getLogger( URLUtils.class.getName() );

  /**
   * Create a URL based on the given String url.  First the location is checked
   * for a protocol, and if a protocol is present then a URL is returned based
   * on the String.  Then the local filesystem is checked for a file
   * residing at the location.  Then the classpath is checked using
   * ClassLoader.getResource() to see if it is in a JAR file or on the local
   * filesystem classpath.
   * @param location
   * @return
   * @throws MalformedURLException when the given String is not a valid URL
   * @throws FileNotFoundException when no files could be found in the classpath or at the
   * direct URL interpretation of the URL string
   */
  public static URL getURL( String location )
      throws MalformedURLException, FileNotFoundException
  {
    //if there is a :// in the String, then it is a fully-specified URL string and
    //has its protocol attached.  Just create a URL from it since
    //it has all its information
    //http://...  file:///tmp/...  jar:http://www.xxx.yyy/jarfile.jar!/mypackage/myclass.class
    if( location.indexOf( ":/" ) != -1 )
    {
      return new URL( location );
    }

    //otherwise try getting it as a resource in case it resides in a JAR file
    //or as a relative path on the local machine
    URL fileUrl;
    try
    {
      fileUrl = URLUtils.class.getClassLoader().getResource( location );
      if( fileUrl != null )
      {
        return fileUrl;
      }
    }
    catch ( Throwable t )
    {
      LoggerUtils.logStackTrace( _log, t );
    }

    fileUrl = new URL( "file", null, 0, location );
    //see if the file exists as a file on the current machine
    if( new File( location ).exists() )
    {
      return fileUrl;
    }

    //if it doesn't reside on the local machine or in a JAR then throw an Exception
    throw new FileNotFoundException( "Location '"+location+"' not found on local filesystem or in a JAR file");
  }

  /**
   * Get the file name for a particular URL.  For example:
   *    file:///tmp/foo.bar would return foo.bar
   *    http://weather.aero/happiness.txt would return happiness.txt
   * @param url
   * @return
   */
  public static String getFileName( URL url ){
    String theFileName = url.getFile();
    int indexOfLastSeparator = theFileName.lastIndexOf( "/" );
    if( indexOfLastSeparator != -1 ){
      theFileName = theFileName.substring( indexOfLastSeparator + 1, theFileName.length());
    }
    return theFileName;
  }

  /**
   * For human-readable purposes it is often undesirable to show file paths as "file:///d1/foo/happy.xml", humans
   * have an easier time understanding the path without the URL syntax ("file://", in this case).  This method produces
   * a human-readable version of
   * @param url
   * @return
   */
  public static String getCleanString(URL url) {
    String urlStr = url.toString();
    urlStr = urlStr.replace( "file:", "" );  //remove file:// syntax
    return urlStr;
  }
}


