// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:13:54 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * DatamapInfo
 *
 * Version 2.0
 *
 * 11 Oct 2002
 *
 */

package edu.ucar.rap.sysview.extensions;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.text.NumberFormat;
import java.util.TreeMap;
import java.util.Date;

import edu.ucar.rap.didss.DsMsgPart;
import edu.ucar.rap.sysview.params.Parameters;
import edu.ucar.rap.util118.ByteDump;
import edu.ucar.rap.util118.CSerializableInputStream;
import edu.ucar.rap.util118.DateFormater;
import edu.ucar.rap.util118.UDate;
import edu.ucar.rap.util118.UnixDate;

/******************************************
 *
 * DatamapInfo
 *
 * Class used to hold the information returned
 * by the Data Mapper process for a single data
 * type.
 * Mirrors data_mapper.h:DMAP_info_t
 *
 * @author John Teague
 * @see rap/include/dsserver/data_mapper.h
 *
 *Change from util118:  DatamapInfo is now a TreeMap
 ******************************************/

public class DatamapInfo extends TreeMap implements IMapInfoConst
{
  /**
   * Constants
   */

  private final static int DMAP_HOSTNAME_LEN 	= 128;
  private final static int DMAP_IPADDR_LEN 	= 64;
  private final static int DMAP_DATATYPE_LEN 	= 32;
  private final static int DMAP_DIR_LEN 	= 256;
  private final static int DMAP_STATUS_LEN 	= 128;
  private final static int DMAP_SPARE_LEN 	= 128;
  private final static int DMAP_INFO_NBYTES_32 	= 24;

  private final static int DMAP_INFO_USPARE_SZ 	= 26;

  /**
   * Absolute start time.
   */

  private UnixDate _startTime;

  /**
   * Absolute end time.
   */

  private UnixDate _endTime;

  /**
   * Time of latest entry added
   */

  private UnixDate _latestTime;

  /**
   * Time of last registration by scout or client
   */

  private UnixDate _lastRegTime;

  /**
   * Total number of files
   */

  private float _nfiles;

  /**
   * Total number of bytes
   */

  private float _totalBytes;

  /**
   * Spare (int)
   */

  private int[] _uspare = new int[DMAP_INFO_USPARE_SZ];

  /**
   * Hostname
   */

  private String _hostname;

  /**
   * IP Address
   */

  private String _ipaddr;

  /**
   * Data Type
   */

  private String _dataType;

  /**
   * Directory
   */

  private String _dir;

  /**
   * Status
   */

  private String _status;


  private UnixDate _fileTime;

  /**
   * Spare (char)
   */

  private String _cspare;

  /**
   * My DsMsgPart
   */

  private DsMsgPart _infoPart = null;

  /***********************************
   * "Null" constructor.  This creates a DatamapInfo object with all
   * fields set to null values.
   */

  public DatamapInfo()
  {
    this(0, 0, 0, 0, 0, 0,
         "", "", "", "", "");
  }

  /************************************
   * Constructs a DatamapInfo object with the given field values.
   *
   * @param startTime 	Absolute start time
   * @param endTime	Absolute end time
   * @param latestTime  	Time of latest entry added
   * @param lastRegTime 	Time of last registration by scout or client
   * @param nfiles     	Total number of files
   * @param totalBytes  	Total number of bytes
   * @param hostname   	Data host
   * @param ipaddr	Data host IP address
   * @param dataType	Data Type
   * @param dir		Data Directory
   * @param status 	Data status string
   */

   public DatamapInfo(int startTime, int endTime,
                      int latestTime, int lastRegTime,
                      float nfiles, float totalBytes,
                      String hostname, String ipaddr,
                      String dataType, String dir, String status)
  {

    this(startTime,endTime,latestTime,lastRegTime,nfiles,totalBytes,
          hostname,ipaddr,dataType,dir,status,null);
  }

 /************************************
   * Constructs a DatamapInfo object with the given field values.
   *
   * @param startTime 	Absolute start time
   * @param endTime	Absolute end time
   * @param latestTime  	Time of latest entry added
   * @param lastRegTime 	Time of last registration by scout or client
   * @param nfiles     	Total number of files
   * @param totalBytes  	Total number of bytes
   * @param hostname   	Data host
   * @param ipaddr	Data host IP address
   * @param dataType	Data Type
   * @param dir		Data Directory
   * @param status 	Data status string
   * @param fileTime          the time associated with the XML file that held that status info (or NULL)
   *
   */

   public DatamapInfo(int startTime, int endTime,
                      int latestTime, int lastRegTime,
                      float nfiles, float totalBytes,
                      String hostname, String ipaddr,
                      String dataType, String dir, String status, UnixDate fileTime)
  {

    setStartTime(startTime);
    setEndTime(endTime);
    setLatestTime(latestTime);
    setLastRegTime(lastRegTime);

    setNFiles(nfiles);
    setTotalBytes(totalBytes);

    setHostname(hostname);
    setIpAddr(ipaddr);
    setDataType(dataType);
    setDataDir(dir);
    setStatus(status);
    setFileTime(fileTime);
  }


  /************************************
   * Constructs a DatamapInfo object from the given DsMsgPart
   *
   * @param dmapInfoPart	DMAP_INFO_PART
   */

  public DatamapInfo(DsMsgPart dmapInfoPart)
    throws IOException
  {
     this(0, 0, 0, 0, 0, 0,
         "", "", "", "", "");

     setInfoPart( dmapInfoPart );

     loadDmapInfo();
  }

  /***********************************
   * Load my data members from the DsMsgPart byte stream
   *
   * //@param byte_array 	Message part data
   *
   * @see edu.ucar.rap.didss.DsMsgPart
   */

  private void loadDmapInfo()
    throws IOException
  {
    if (_infoPart == null) {
      return;
    }

    CSerializableInputStream stream =
      new CSerializableInputStream(new ByteArrayInputStream(_infoPart.getData()));

    setStartTime(stream.readInt());
    setEndTime(stream.readInt());
    setLatestTime(stream.readInt());
    setLastRegTime(stream.readInt());

    setNFiles(stream.readFloat());
    setTotalBytes(stream.readFloat());

    stream.skipBytes(DMAP_INFO_USPARE_SZ * 4);

    setHostname(stream.readString(DMAP_HOSTNAME_LEN));
    setIpAddr(stream.readString(DMAP_IPADDR_LEN));
    setDataType(stream.readString(DMAP_DATATYPE_LEN));
    setDataDir(stream.readString(DMAP_DIR_LEN));
    setStatus(stream.readString(DMAP_STATUS_LEN));

    // Including this to fully check incoming packet.  Necessary?

    stream.skipBytes(DMAP_SPARE_LEN);
  }

  /***********************************
   * Returns the string equivalent of the object.
   *
   * @return        the string equivalent of the object.
   */

  public String toString()
  {
    return(_dataType + " " + _dir + " " + _hostname + " " + _ipaddr + " " +
           _status   + " " + _startTime + " "       + _endTime      + " " +
           _latestTime + " " + _lastRegTime + " " + _nfiles + " " + _totalBytes);
  }


  ////////////////////
  // Access methods //
  ////////////////////


  /*****************************
   * Set the DsMsgPart
   *
   * @param    infoPart
   */

  public void setInfoPart(DsMsgPart infoPart)
  {
    _infoPart = infoPart;
    put( KEY_INFO_PART, _infoPart );
  }

  /*****************************
   * Get the DsMsgPart
   *
   * @return    DsMsgPart
   */

  public DsMsgPart getInfoPart()
  {
    return (_infoPart);
  }


  /*****************************
    * Set the data type
    *
    * @param  dataType   the data type.
    */

   public void setDataType(String dataType)
   {
     _dataType = dataType;
     put( KEY_DATA_TYPE, _dataType );
   }

   /*****************************
    * Returns the data type
    *
    * @return     the data type.
    */

   public String getDataType()
   {
     return(_dataType);
   }

  /*****************************
    * Set the data type
    *
    * @param  ft   the file time (if an XML status file)
    */

   public void setFileTime(UnixDate ft)
   {
     _fileTime = ft;
     put( KEY_FILE_TIME, _fileTime );
   }

   /*****************************
    * Returns the data type
    *
    * @return     the data type.
    */

   public UnixDate getFileTime()
   {
     return(_fileTime);
   }

  /*****************************
   * Set the data directory
   *
   * @param   dir  the data dir
   */

  public void setDataDir(String dir)
  {
    _dir = dir;
    put( KEY_DIR, _dir );
  }

  /*****************************
   * Returns the data directory
   *
   * @return     the data dir
   */

  public String getDataDir()
  {
    return(_dir);
  }


  /**
   * Sets the host on this DatamapInfo object. Used by the DatamapInfoList to override the remote
   * Datamap server's notion of what its host name is, forcing the host name to be whatever host
   * name the querying entity used to contact the Datamap server.
   *
   * @param hostname  the String host name to assume for this DatamapInfo object
   */
  void setHostname(String hostname) {
    _hostname = hostname;
    put( KEY_HOST, _hostname );
  }

  /*****************************
   * Returns the data host name
   *
   * @return      the data host name.
   */

  public String getHostname()
  {
    return(_hostname);
  }

  /*****************************
   * Set the data ipaddr
   *
   * @param   ipaddr   the data ipaddr.
   */

  public void setIpAddr(String ipaddr)
  {
    _ipaddr = ipaddr;
    put( KEY_IP_ADDR, _ipaddr );
  }

  /*****************************
   * Returns the data ipaddr
   *
   * @return      the data ipaddr.
   */

  public String getIpAddr()
  {
    return(_ipaddr);
  }

  /*****************************
   * Set the data status value.
   *
   * @param  status  the current data status.
   *
   */

  public void setStatus(String status)
  {
    _status = status;
    put( KEY_STATUS, _status );
  }

  /*****************************
   * Returns the data status value.
   *
   * @return    the current data status.
   *
   */

  public String getStatus()
  {
    return(_status);
  }


  /*****************************
   * Set the starttime
   *
   * @param    startTime  the absolute start time.
   *
   */

  public void setStartTime(int startTime)
  {
    _startTime = new UnixDate(startTime);

    int date = (int)(_startTime.getTime()/1000);
    if (date <= 1)
    {
      put( KEY_START_TIME, "Unknown");
    }
    else
    {
      put( KEY_START_TIME, "" + new UDate(date) );
    }
  }


  /*****************************
   * Returns the starttime
   *
   * @return      the absolute start time.
   *
   */

  public UnixDate getStartTime()
  {
    return(_startTime);
  }

  /*****************************
   * Set the end time
   *
   * @param   endTime   the absolute end time.
   *
   */

  public void setEndTime(int endTime)
  {
    _endTime = new UnixDate(endTime);

    int date = (int)(_endTime.getTime()/1000);
    if (date <= 1)
    {
      put( KEY_END_TIME, "Unknown");
    }
    else
    {
      put( KEY_END_TIME, "" + new UDate(date) );
    }
  }

  /*****************************
   * Returns the end time
   *
   * @return      the absolute end time.
   *
   */

  public UnixDate getEndTime()
  {
    return(_endTime);
  }

  /*****************************
   * Set the latest entry time
   *
   * @param   latestTime   the latest entry time.
   *
   */

  public void setLatestTime(int latestTime)
  {
    _latestTime = new UnixDate(latestTime);

    int date = (int)(_latestTime.getTime()/1000);
    if (date <= 1)
    {
      put( KEY_LATEST_TIME, "Unknown");
    }
    else
    {
      put( KEY_LATEST_TIME, "" + new UDate(date) );
    }
  }

  /*****************************
   * Returns the latest entry time
   *
   * @return      the latest entry time.
   *
   */

  public UnixDate getLatestTime()
  {
    return(_latestTime);
  }

  /*****************************
   * Set the last registration time
   *
   * @param   lastRegTime   the last registration time
   *
   */

  public void setLastRegTime(int lastRegTime)
  {
    _lastRegTime = new UnixDate(lastRegTime);
    put( KEY_LAST_REG_TIME, _lastRegTime);

    int date = (int)(_lastRegTime.getTime()/1000);
    if (date <= 1)
    {
      put( KEY_LAST_REG_TIME_DISPLAY, "Unknown");
    }
    else
    {
      put( KEY_LAST_REG_TIME_DISPLAY, "" + new UDate(date) );
    }
  }

  /*****************************
   * Returns the last registration time
   *
   * @return      the last registration time.
   *
   */

  public UnixDate getLastRegTime()
  {
    return(_lastRegTime);
  }

  /**
   * Gets the Date object associated with the given key. Many of the keys map to a String version
   * of the dates in the Map from which this object extends. Sometimes it is desired to get the
   * actual Date, rather than a string representation. This method provides that access.
   *
   * @param key  the String key defined in IMapInfoConst for one of the time types
   * @return the Date object for that key, if found, or null if not found or the key is null
   */
  public Date getTime( String key ) {
    if( KEY_LAST_REG_TIME.equals( key ) ) {
      return getLastRegTime();
    } else if( KEY_LATEST_TIME.equals( key ) ) {
      return getLatestTime();
    } else if( KEY_FILE_TIME.equals( key ) ) {
      return getFileTime();
    } else if( KEY_START_TIME.equals( key ) ) {
      return getStartTime();
    } else if( KEY_END_TIME.equals( key ) ) {
      return getEndTime();
    } else {
      return null;
    }
  }

  /*****************************
   * Set the total number of files
   *
   * @param  nFiles	the total number of files
   *
   */

  public void setNFiles(float nFiles)
  {
    _nfiles = nFiles;
    put( KEY_NUM_FILES, fmtSize(_nfiles) );
  }

  /*****************************
   * Returns the total number of files
   *
   * @return 	the total number of files
   *
   */

  public float getNFiles()
  {
    return (_nfiles);
  }

  /*****************************
   * Set the total number of bytes
   *
   * @param totalBytes	the total number of bytes
   *
   */

  protected void setTotalBytes(float totalBytes)
  {
    _totalBytes = totalBytes;
    put( KEY_TOTAL_BYTES, fmtSize(_totalBytes) );
  }

  /*****************************
   * Returns the total number of bytes
   *
   * @return 	the total number of bytes
   *
   */

  public float getTotalBytes()
  {
    return (_totalBytes);
  }

  public static String fmtSize(double size)
  {
    NumberFormat nf = NumberFormat.getInstance();

    String fmtString = "";
    double fSize;

    if (size < 1) {
        fmtString = " ";
    } else if (size < 1e3) {                     // 1-999
        fmtString = nf.format(size);
    } else if (size < 10e3) {                    // 1.0K-9.9K
        fSize = size/1e3;
        nf.setMaximumFractionDigits(1);
        fmtString  = nf.format(fSize) + "K";
    } else if (size < 1000e3) {                  // 10K-999K
        fSize = size/1e3;
        nf.setMaximumFractionDigits(0);
        fmtString  = nf.format(fSize) + "K";
    } else if (size < 10e6) {                    // 1.0M-9.9M
        fSize = size/1e6;
        nf.setMaximumFractionDigits(1);
        fmtString  = nf.format(fSize) + "M";
    } else if (size < 1000e6) {                  // 10M-999M
        fSize = size/1e6;
        nf.setMaximumFractionDigits(0);
        fmtString  = nf.format(fSize) + "M";
    } else if (size < 10e9) {                    // 1.0G-9.9G
        fSize = size/1e9;
        nf.setMaximumFractionDigits(1);
        fmtString  = nf.format(fSize) + "G";
    } else if (size < 1000e9) {                  // 10G-999G
        fSize = size/1e9;
        nf.setMaximumFractionDigits(0);
        fmtString  = nf.format(fSize) + "G";
    } else if (size < 10e12) {                   // 1.0T-9.9T
        fSize = size/1e12;
        nf.setMaximumFractionDigits(1);
        fmtString  = nf.format(fSize) + "T";
    } else {					 // 10T - inf
        fSize = size/1e12;
        nf.setMaximumFractionDigits(0);
        fmtString  = nf.format(fSize) + "T";
    }
    return fmtString;
  }

  /*****************************
   * Print me to the stream
   *
   * @param stream
   *
   */

  public void print(PrintStream stream)
  {
    Parameters p = Parameters.getInstance();
    stream.println("---------------------------------------");
    stream.println("Data Type      : " + getDataType());
    stream.println("Data Dir       : " + getDataDir());
    stream.println("Host Name      : " + getHostname());
    stream.println("Host IP        : " + getIpAddr());
    stream.println("Data status    : " + getStatus());
    stream.println("Start Time     : " + DateFormater.format(getStartTime(),"yyyy/MM/dd hh:mm:ss"));
    stream.println("End Time       : " + DateFormater.format(getEndTime(),"yyyy/MM/dd hh:mm:ss"));
    stream.println("Latest Time    : " + DateFormater.format(getLatestTime(),"yyyy/MM/dd hh:mm:ss"));
    stream.println("Last Reg Time  : " + DateFormater.format(getLastRegTime(),"yyyy/MM/dd hh:mm:ss"));
    stream.println("Number of files: " + fmtSize(getNFiles()));
    stream.println("Total Bytes    : " + fmtSize(getTotalBytes()));
  }

  /*****************************
   * Dump my Info Part data
   *
   */

  public void dump()
  {
    ByteDump bd = new ByteDump(_infoPart.getData());
    bd.printHex();
  }

}  // end of class DatamapInfo


