// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
// ** Copyright UCAR (c) 1992 - 2012
// ** University Corporation for Atmospheric Research(UCAR)
// ** National Center for Atmospheric Research(NCAR)
// ** Research Applications Laboratory(RAL)
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
// ** 2012/9/24 14:56:36
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*

package edu.ucar.rap.util.time;

import java.net.URL;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.TimeZone;

/**
 * An object that represents the information contained in a _latest_data_info
 * file.
 *
 * @author Aaron Braeckel
 */
public class LatestDataInfo
{
  /** Not commonly used */
  private URL _urlToLatestFile;

  /** The time at which the data is valid */
  private Date _validTime;

  /** The time at which the data was generated */
  private Date _genTime;

  /** Generic user info, part 1 */
  private String _userInfo1;

  /** Generic user info, part 2 */
  private String _userInfo2;

  /**
   * The name of the process/program that created the file that this class is
   * representing
   */
  private String _fileCreator;

  /** The type of data.  MDV, SPDB, NetCDF, etc */
  private String _dataType;

  /** The file extension.  mdv, nc, etc */
  private String _fileExt;

  private String _displacedDirPath = "";
  private boolean _useXml = true;
  private boolean _useAscii = true;
  private boolean _useFmq = true;
  private boolean _saveLatestReadInfo = false;
  private String _latestReadInfoLabel = "";
  private int _fmqNSlots = 2500;
  private boolean _readFmqFromStart = false;
  private String _ldataFileName = "latest_data_info";
  private String _relativeDataPath = "";
  private int _maxTime = 0;
  private int _prevModTime = 0;

  public LatestDataInfo( URL urlToLatestData, Date validTime )
  {
    _urlToLatestFile = urlToLatestData;
    _validTime = validTime;
  }

  /**
   * Constructor for LatestDataInfo that will be sent or received from a DsLDataServer
   * @param validTime
   */
  public LatestDataInfo( Date validTime )
  {
    _validTime = validTime;
  }

  public boolean equals( Object o )
  {
    if( o instanceof LatestDataInfo )
    {
      LatestDataInfo otherInfo = (LatestDataInfo) o;

      if( _urlToLatestFile.equals( otherInfo.getUrlToLatestFile(  ) ) )
      {
        if( _validTime.getTime(  ) == otherInfo.getValidTime(  ).getTime(  ) )
        {
          if( ( _genTime == null && otherInfo.getGenTime() == null )
              || ( _genTime != null && _genTime.equals( otherInfo.getGenTime() )))
          {
            if( ( _userInfo1 + _userInfo2 ).equals( otherInfo.getUserInfo1(  )
                    + otherInfo.getUserInfo2(  ) ) )
            {
              return true;
            }
          }
        }
      }
    }
    return false;
  }

  public int hashCode()
  {
    return toString().hashCode();
  }

  public String toString()
  {
    return "LatestDataInfo: "+_validTime+": "+_urlToLatestFile+": "+_genTime+": "+
        _userInfo1+": "+_userInfo2+": "+_fileCreator;
  }

  public String getDataType(  )
  {
    return _dataType;
  }

  public String getFileCreator(  )
  {
    return _fileCreator;
  }

  public String getFileExtension(  )
  {
    return _fileExt;
  }

  public long getForecastLeadSeconds(  )
  {
    if ( _genTime == null ) { return 0; }
    return ( getValidTime(  ).getTime(  ) - getGenTime(  ).getTime(  ) ) / 1000;
  }

  public Date getGenTime(  )
  {
    if ( _genTime == null ) { return null; }
    return (Date)_genTime.clone();
  }

  public URL getUrlToLatestFile(  )
  {
    return _urlToLatestFile;
  }

  public Date getValidTime(  )
  {
    return (Date)_validTime.clone();
  }

  public String getUserInfo1(  )
  {
    return _userInfo1;
  }

  public String getUserInfo2(  )
  {
    return _userInfo2;
  }

  public String getDisplacedDirPath()
  {
    return _displacedDirPath;
  }

  public String getLdataFileName()
  {
    return _ldataFileName;
  }

  public boolean getUseXml()
  {
    return _useXml;
  }

  public boolean getUseAscii()
  {
    return _useAscii;
  }

  public boolean getSaveLatestReadInfo()
  {
    return _saveLatestReadInfo;
  }

  public String getLatestReadInfoLabel()
  {
    return _latestReadInfoLabel;
  }

  public boolean getUseFmq()
  {
    return _useFmq;
  }

  public String getFmqNSlotsStr()
  {
    if ( _fmqNSlots < 1 )
    {
      return "";
    }
    return "" + _fmqNSlots;
  }

  public boolean getReadFmqFromStart()
  {
    return _readFmqFromStart;
  }

  public String getRelativeDataPath()
  {
    return _relativeDataPath;
  }

  public String getMaxTimeStr()
  {
    return "" + _maxTime;
  }

  public String getPrevModTimeStr()
  {
    return "" + _prevModTime;
  }

  public void setDataType( String dataType )
  {
    _dataType = dataType;
  }

  public void setFileExtension( String ext )
  {
    _fileExt = ext;
  }

  public void setFileCreator( String creator )
  {
    _fileCreator = creator;
  }

  public void setGenTime( Date date )
  {
    _genTime = date;
  }

  public void setGenTime( Date validTime, int forecastLeadSecs )
  {
    _genTime = new Date( validTime.getTime(  ) - ( forecastLeadSecs * 1000 ) );
  }

  public void setUserInfo1( String info )
  {
    _userInfo1 = info;
  }

  public void setUserInfo2( String info )
  {
    _userInfo2 = info;
  }

  public void setDisplacedDirPath( String path )
  {
    _displacedDirPath = path;
  }

  public void getLdataFileName( String ldataFilenName )
  {
    _ldataFileName = ldataFilenName;
  }


  public void setUseXml( boolean useXml )
  {
    _useXml = useXml;
  }

  public void setUseAscii( boolean useAscii )
  {
    _useAscii = useAscii;
  }

  public void setSaveLatestReadInfo( boolean saveLatestReadInfo )
  {
    _saveLatestReadInfo = saveLatestReadInfo;
  }

  public void setLatestReadInfoLabel( String latestReadInfoLabel )
  {
    _latestReadInfoLabel = latestReadInfoLabel;
  }

  public void setUseFmq( boolean useFmq )
  {
    _useFmq = useFmq;
  }

  public void setFmqNSlots( int fmqNSlots )
  {
    _fmqNSlots = fmqNSlots;
  }

  public void setReadFmqFromStart( boolean readFmqFromStart )
  {
    _readFmqFromStart = readFmqFromStart;
  }

  public void setRelativeDataPath( String path )
  {
    _relativeDataPath = path;
  }

  public void setMaxTime( int time )
  {
    _maxTime = time;
  }

  public void setPrevModTime( int time )
  {
    _prevModTime = time;
  }

  /**
   * Gets the message information in XML format
   * @return An XML String representing this message
   */
  public String toXML()
  {
    String displacedDirPath = ( ( _displacedDirPath.length() > 0 ) ?
                                "  <displaced_dir_path>" + getDisplacedDirPath() + "</displaced_dir_path>\n" : "" );

    GregorianCalendar cal = new GregorianCalendar( TimeZone.getTimeZone( "UTC" ) );
    Date time = getGenTime();
    boolean isForecast = true;
    if ( time == null ) {
      time = getValidTime();
      isForecast = false;
    }
    cal.setTime( time );

    String msg =
      "<latest_data_info>\n" +
      "  <unix_time>" + ( ( int ) ( time.getTime() / 1000 ) ) + "</unix_time>\n" +
      "  <year>" + cal.get( Calendar.YEAR ) + "</year>\n" +
      "  <month>" + ( cal.get( Calendar.MONTH ) + 1 ) + "</month>\n" +
      "  <day>" + cal.get( Calendar.DATE ) + "</day>\n" +
      "  <hour>" + cal.get( Calendar.HOUR_OF_DAY ) + "</hour>\n" +
      "  <min>" + cal.get( Calendar.MINUTE ) + "</min>\n" +
      "  <sec>" + cal.get( Calendar.SECOND ) + "</sec>\n" +
      "  <rel_data_path>" + getRelativeDataPath() + "</rel_data_path>\n" +
      "  <file_ext>" + getFileExtension() + "</file_ext>\n" +
      "  <data_type>" + getDataType() + "</data_type>\n" +
      "  <user_info1>" + getUserInfo1() + "</user_info1>\n" +
      "  <user_info2>" + getUserInfo2() + "</user_info2>\n" +
      "  <is_forecast>" + (( isForecast == true ) ? "true" : "false" ) + "</is_forecast>\n" +
      "  <forecast_lead_secs>" + (( isForecast == true ) ? getForecastLeadSeconds() : 0 ) +"</forecast_lead_secs>\n" +
      displacedDirPath +
      "  <writer>" + getFileCreator() + "</writer>\n" +
      "  <max_time>" + getMaxTimeStr() + "</max_time>\n" +
      "  <prev_mod_time>" + getPrevModTimeStr() + "</prev_mod_time>\n" +
      "</latest_data_info>\n";

    return msg;
  }

}


