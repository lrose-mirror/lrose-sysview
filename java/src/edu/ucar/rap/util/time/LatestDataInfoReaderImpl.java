// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:56:45 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.time;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.Date;
import java.util.StringTokenizer;
import java.util.logging.Logger;

import edu.ucar.rap.util.log.LoggerUtils;


/**
 * Reads _latest_data_info files in the plain-text format.  The format expected
 * is as follows:
 * unix_time YYYY MM DD hh mm ss
 * file
 * extension
 * writer
 * filename
 * lead time used (0 or 1)
 * lead time secs
 *
 * @author Aaron Braeckel
 */
public class LatestDataInfoReaderImpl implements LatestDataInfoReader
{
  private static final Logger _log =
    Logger.getLogger( LatestDataInfoReaderImpl.class.getName(  ) );
  public static final String TRUE = "1";
  public static final String FALSE = "0";

  /**
   * Contact our URL and parse a LatestDataInfo object from it
   *
   * @return
   *
   * @throws IOException
   */
  public LatestDataInfo getLatestTimeInfo( InputStream is, String urlToLDataInfoFile ) throws IOException
  {
    LatestDataInfo info = null;
    BufferedReader bufReader = null;
    try
    {
      bufReader = new BufferedReader( new InputStreamReader( is ) );
      String line = bufReader.readLine(  );

      //parse out the valid time information.  Currently only the unixTime
      //is read, as it is independent of a time zone.
      //if desired, the valid time could be parsed out of the rest of this line
      StringTokenizer tokenizer = new StringTokenizer( line, " " );
      String unixTime = tokenizer.nextToken(  );
      Date validTime = new Date( Long.parseLong( unixTime ) * 1000 );

      //file extension
      String fileExt = bufReader.readLine(  );

      //writer
      String writer = bufReader.readLine(  );

      //filename
      String filename = bufReader.readLine(  );

      //use the first part of the URL, but add on the filename part as the actual file
      String urlStr = urlToLDataInfoFile;
      //figure out the type of separator used with this url.  For HTTP it would
      //be '/', with files it will be platform-dependent
      String separator = "/";
      if( urlToLDataInfoFile.startsWith( "file" ) )
      {
        separator = System.getProperty( "file.separator" );
      }

      //cut off the _latest_data_info.xml portion, append the relative path
      //together these make the absolute path to the file this LDataInfo is describing
      int lastSeparatorIndex = urlStr.lastIndexOf( separator );
      URL urlToFile =
        new URL( urlStr.substring( 0, lastSeparatorIndex + 1 ) + filename );

      //lead time used?
      String leadTimeUsedStr = bufReader.readLine(  );
      boolean leadTimeUsed = false;
      int leadTimeSecs = 0;

      if( leadTimeUsedStr.equals( TRUE ) )
      {
        leadTimeUsed = true;
        leadTimeSecs = Integer.parseInt( bufReader.readLine(  ) );
      }

      info = new LatestDataInfo( urlToFile, validTime );
      info.setFileExtension( fileExt );
      info.setFileCreator( writer );
      info.setUserInfo1( filename );
      info.setUserInfo2( writer );
      info.setGenTime( validTime, leadTimeSecs );
    }

    //whether we get an Exception or not, close the stream
    finally
    {
      if( bufReader != null )
      {
        try
        {
          bufReader.close(  );
        }
        catch( IOException ioe )
        {
          LoggerUtils.logStackTrace( _log, ioe );
        }
      }
    }

    return info;
  }

  /*
    public static void main( String[] args ){
      try{
        URL url = new URL( "file:///tmp/_latest_data_info" );
        LatestDataInfoReader reader = new LatestDataInfoReaderImpl( url );
        LatestDataInfo info = reader.getLatestTimeInfo();
        info.getUrlToLatestFile();
      }
      catch( Exception e ){
        e.printStackTrace();
      }
    }
  */
}


