// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:29:3 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.xml;

import edu.ucar.rap.util.time.*;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.JDOMException;

import org.jdom2.input.SAXBuilder;

import java.io.IOException;

import java.net.URL;

import java.util.Date;
import java.io.InputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.BufferedInputStream;


/**
 * Reads _latest_data_info.xml files in the XML format.  An example of the
 * format expected is as follows:
 <pre>
   &lt;latest_data_info&gt;
     &lt;unix_time&gt;1077669664&lt;/unix_time&gt;
     &lt;year&gt;2004&lt;/year&gt;
     &lt;month&gt;02&lt;/month&gt;
     &lt;day&gt;25&lt;/day&gt;
     &lt;hour&gt;00&lt;/hour&gt;
     &lt;min&gt;41&lt;/min&gt;
     &lt;sec&gt;04&lt;/sec&gt;
     &lt;rel_data_path&gt;20020423/123456.mdv&lt;/rel_data_path&gt;
     &lt;file_ext&gt;mdv&lt;/file_ext&gt;
     &lt;data_type&gt;mdv&lt;/data_type&gt;
     &lt;url&gt;http://titan.rap.ucar.edu/tmp/junk/_latest_data_info.xml&lt;/url&gt;
     &lt;user_info1&gt;LdataWriter&lt;/user_info1&gt;
     &lt;user_info2&gt;20020423/123456.mdv&lt;/user_info2&gt;
     &lt;writer&gt;LdataWriter&lt;/writer&gt;
     &lt;is_forecast&gt;false&lt;/is_forecast&gt;
     &lt;forecast_lead_secs&gt;0&lt;/forecast_lead_secs&gt;
   &lt;/latest_data_info&gt;
 </pre>
 * @author Aaron Braeckel
 */
public class LatestDataInfoReaderXMLImpl implements LatestDataInfoReader
{
  public static final String UNIX_TIME_ELEM = "unix_time";
  public static final String YEAR_ELEM = "year";
  public static final String MONTH_ELEM = "month";
  public static final String DAY_ELEM = "day";
  public static final String HOUR_ELEM = "hour";
  public static final String MINUTE_ELEM = "min";
  public static final String SECOND_ELEM = "sec";
  public static final String FILE_NAME_ELEM = "rel_file_path";
  //OLD name, used here in case there are two different versions of the XML in the same app
  public static final String ALTERNATE_FILE_NAME_ELEM = "rel_data_path";
  public static final String FILE_EXTENSION_ELEM = "file_ext";
  public static final String DATA_TYPE_ELEM = "data_type";
  public static final String USER_INFO1_ELEM = "user_info1";
  public static final String USER_INFO2_ELEM = "user_info2";
  public static final String IS_FORECAST_ELEM = "is_forecast";
  public static final String FORECAST_LEAD_SECS_ELEM = "forecast_lead_secs";
  public static final String WRITER_ELEM = "writer";
  public static final String URL_ELEM = "url";
  private SAXBuilder _builder = new SAXBuilder();

  /**
   * Construct a LatestDataInfo object from the file at the URL
   * @return
   * @throws IOException
   */
  public LatestDataInfo getLatestTimeInfo( InputStream is, String urlToLDataInfoFile ) throws IOException
  {
    LatestDataInfo info = getLatestTimeInfoWithParser( is, urlToLDataInfoFile );
    return info;
  }

  protected LatestDataInfo getLatestTimeInfoWithParser( InputStream is, String urlToLDataInfoFile )
      throws IOException
  {
    LatestDataInfo info = null;

    InputStream inputStream = is;

    try
    {
      //wrap the passed-in InputStream in a buffered one.  This does little harm if
      //it's already buffered, but gives a significant performance boost if it
      //isn't
      inputStream = new BufferedInputStream( inputStream );
      Document doc = _builder.build( is );
//      System.out.println( "LatestDataInfoReaderXMLImpl contacting "+ _url );
      Element rootElement = doc.getRootElement(  );

      //validTime - required
      //for the time being ignore the year/month/day etc time format because
      //the unix time should always be present.  The year/month/day format is in
      //the GMT time zone, though, remember!
      Element unixTimeElem = rootElement.getChild( UNIX_TIME_ELEM );

      if( unixTimeElem == null )
      {
        throw new JDOMException( UNIX_TIME_ELEM + " element required" );
      }

      Date validTime =
        new Date( Long.parseLong( unixTimeElem.getText(  ) ) * 1000 );

      //filename - required
      Element filenameElem = rootElement.getChild( FILE_NAME_ELEM );

      //if the FILE_NAME_ELEM is not found, try the alternate
      //this is used because the FILE_NAME_ELEM name changed and it's easier
      //to check for both than to anticipate all issues with the versions
      if( filenameElem == null )
      {
        filenameElem = rootElement.getChild( ALTERNATE_FILE_NAME_ELEM );
      }

      if( ( filenameElem == null ) || filenameElem.getText(  ).equals( "" ) )
      {
        throw new JDOMException( FILE_NAME_ELEM + " element required" );
      }

      String filename = filenameElem.getText(  );

      //use the first part of the URL, but add on the filename part as the actual file
      String urlStr = urlToLDataInfoFile.toString(  );
      String separator = "/";

      if( urlStr.startsWith( "file" ) )
      {
        separator = System.getProperty( "file.separator" );
      }

      int lastSeparatorIndex = urlStr.lastIndexOf( separator );
      URL urlToFile =
        new URL( urlStr.substring( 0, lastSeparatorIndex + 1 ) + filename );

      info = new LatestDataInfo( urlToFile, validTime );

      //is forecast
      Element isForecastElem = rootElement.getChild( IS_FORECAST_ELEM );
      boolean isForecast = false;
      if( isForecastElem != null )
      {
        isForecast = Boolean.getBoolean( isForecastElem.getText() );
      }

      //lead time (forecast secs)
      int leadTimeSecs = 0;
      Element leadTimeElem = rootElement.getChild( FORECAST_LEAD_SECS_ELEM );

      if( leadTimeElem != null )
      {
        leadTimeSecs = Integer.parseInt( leadTimeElem.getText(  ) );
      }
      //if there is no lead time but this is a forecast, throw an Exception
      else
      {
        if( isForecast )
        {
          throw new JDOMException( FORECAST_LEAD_SECS_ELEM + " element required when is_forecast is true" );
        }
      }

      info.setGenTime( validTime, leadTimeSecs );

      //file ext
      Element fileExtElem = rootElement.getChild( FILE_EXTENSION_ELEM );

      if( fileExtElem != null )
      {
        info.setFileExtension( fileExtElem.getText(  ) );
      }

      //data type
      Element dataTypeElem = rootElement.getChild( DATA_TYPE_ELEM );

      if( dataTypeElem != null )
      {
        info.setDataType( dataTypeElem.getText(  ) );
      }

      //user info 1
      Element userInfo1Elem = rootElement.getChild( USER_INFO1_ELEM );

      if( userInfo1Elem != null )
      {
        String userInfo1 = userInfo1Elem.getText(  );
        info.setUserInfo1( userInfo1 );
      }

      //user info 2
      Element userInfo2Elem = rootElement.getChild( USER_INFO2_ELEM );

      if( userInfo2Elem != null )
      {
        String userInfo2 = userInfo2Elem.getText(  );
        info.setUserInfo2( userInfo2 );
      }

      //writer/file creator
      Element writerElem = rootElement.getChild( WRITER_ELEM );

      if( writerElem != null )
      {
        info.setFileCreator( writerElem.getText(  ) );
      }

      //url?  not currently handled or understood what role this element might be
    }
    catch( JDOMException jdome )
    {
      if( is != null ){
        is.close();
      }
      jdome.printStackTrace();
      throw new IOException( "LatestDataInfoReaderXMLImpl threw: "
        + jdome.toString(  ) );
    }
    finally{
      if( is != null ){
        is.close();
      }
    }
    return info;
  }

  protected LatestDataInfo getLatestTimeInfoWithManualParsing( InputStream is, String urlToLDataInfoFile )
      throws IOException
  {
    LatestDataInfo info = null;

    BufferedReader reader = null;
    InputStreamReader isReader = null;
    try
    {
      isReader = new InputStreamReader( is );
      reader = new BufferedReader( isReader );
      StringBuffer buffer = new StringBuffer();
      String line;
      while( ( line = reader.readLine() ) != null ){
        buffer.append( line );
      }

      //validTime - required
      //for the time being ignore the year/month/day etc time format because
      //the unix time should always be present.  The year/month/day format is in
      //the GMT time zone, though, remember!
      Integer curStartIndex = new Integer( buffer.indexOf( ">" ) + 1 );
      Object[] returnValues = new Object[2];

      //valid time - required
      getContentsOfElementNamed( buffer, UNIX_TIME_ELEM, curStartIndex, returnValues );
      Date validTime = new Date (
          Integer.parseInt(
          (String)returnValues[0]) * 1000L );


      //filename - required
      getContentsOfElementNamed( buffer, FILE_NAME_ELEM, curStartIndex, returnValues );
      String filename = (String) returnValues[0];
      if( ( filename == null ) )
      {
        throw new IOException( FILE_NAME_ELEM + " element required" );
      }


      //use the first part of the URL, but add on the filename part as the actual file
      String urlStr = urlToLDataInfoFile.toString(  );
      String separator = "/";

      if( urlStr.startsWith( "file" ) )
      {
        separator = System.getProperty( "file.separator" );
      }

      int lastSeparatorIndex = urlStr.lastIndexOf( separator );
      URL urlToFile =
          new URL( urlStr.substring( 0, lastSeparatorIndex + 1 ) + filename );

      info = new LatestDataInfo( urlToFile, validTime );

      //lead time (forecast secs) - OPTIONAL, defaults to 0
      int leadTimeSecs = 0;
      getContentsOfElementNamed( buffer, FORECAST_LEAD_SECS_ELEM, curStartIndex, returnValues );
      String leadTimeStr = (String) returnValues[0];

      if( leadTimeStr != null )
      {
        leadTimeSecs = Integer.parseInt( leadTimeStr );
      }

      info.setGenTime( validTime, leadTimeSecs );

      //file ext
      getContentsOfElementNamed( buffer, FILE_EXTENSION_ELEM, curStartIndex, returnValues );
      String fileExtStr = (String) returnValues[0];

      if( fileExtStr != null )
      {
        info.setFileExtension( fileExtStr );
      }

      //data type
      getContentsOfElementNamed( buffer, DATA_TYPE_ELEM, curStartIndex, returnValues );
      String dataTypeStr = (String) returnValues[0];
      if( dataTypeStr != null )
      {
        info.setDataType( dataTypeStr );
      }

      //user info 1
      getContentsOfElementNamed( buffer, USER_INFO1_ELEM, curStartIndex, returnValues );
      String userInfo1Str = (String) returnValues[0];
      if( userInfo1Str != null )
      {
        info.setUserInfo1( userInfo1Str );
      }

      //user info 2
      getContentsOfElementNamed( buffer, USER_INFO2_ELEM, curStartIndex, returnValues );
      String userInfo2Str = (String) returnValues[0];
      if( userInfo2Str != null )
      {
        info.setUserInfo2( userInfo2Str );
      }

      //writer/file creator
      getContentsOfElementNamed( buffer, WRITER_ELEM, curStartIndex, returnValues );
      String writerStr = (String) returnValues[0];
      if( writerStr != null )
      {
        info.setFileCreator( writerStr );
      }

      //url?  not currently handled or understood what role this element might be

    }
    finally{
      if( is != null ){
        is.close();
      }
      if( reader != null ){
        reader.close();
      }
      if( isReader != null ){
        isReader.close();
      }
    }
    return info;
  }

  /**
   *
   * @param elementName
   * @param startIndex
   * @param endOfElementIndex
   * @return
   */
  protected void getContentsOfElementNamed( StringBuffer buffer, String elementName, Integer startIndex, Object[] returnArray ){
    //the index where <ELEMENT_NAME> ends
    int start =  buffer.indexOf( elementName, startIndex.intValue() );
    if( start == -1 ){
      returnArray[0] = null;
      returnArray[1] = startIndex;
      return;
    }
    //add on the length of the element name
    start +=  + elementName.length() + 1;
    //the index where </ELEMENT_NAME> starts
    int end = buffer.indexOf( elementName, start ) - 2;
    returnArray[0] = buffer.substring( start, end );
    returnArray[1] = new Integer( end + 2 + elementName.length() + 2 );
  }

  /*
    public static void main( String [] args ){
      try{
        URL url = new URL( "file:///home/braeckel/down/_latest_data_info.xml" );
        LatestDataInfoReader reader = new LatestDataInfoReaderXMLImpl( url );
        LatestDataInfo info = reader.getLatestTimeInfo();
        info.getUrlToLatestFile();
      }
      catch( Exception e ){
        e.printStackTrace();
      }
    }
  */
}


