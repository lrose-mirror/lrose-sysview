// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/4 23:50:1 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.datamap;

import edu.ucar.rap.didss.DsMsgPart;
import edu.ucar.rap.util118.DateFormater;
import edu.ucar.rap.util118.UnixDate;
import edu.ucar.rap.util118.ByteDump;
import edu.ucar.rap.util118.CSerializableInputStream;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Label;
import java.awt.Panel;

import java.io.InputStream;
import java.io.PrintStream;
import java.io.IOException;
import java.io.ByteArrayInputStream;
import java.io.FileOutputStream;

import java.text.NumberFormat; 

import java.util.Date;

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
 ******************************************/

public class DatamapInfo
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
   * @parm startTime 	Absolute start time 
   * @parm endTime	Absolute end time 
   * @parm latestTime  	Time of latest entry added
   * @parm lastRegTime 	Time of last registration by scout or client 
   * @parm nfiles     	Total number of files 
   * @parm totalBytes  	Total number of bytes 
   * @parm hostname   	Data host 
   * @parm ipaddr	Data host IP address 
   * @parm dataType	Data Type 
   * @parm dir		Data Directory 
   * @parm status 	Data status string 
   */ 

   public DatamapInfo(int startTime, int endTime, 
                      int latestTime, int lastRegTime, 
                      float nfiles, float totalBytes, 
                      String hostname, String ipaddr, 
                      String dataType, String dir, String status)
  {
    _startTime = new UnixDate(startTime);
    _endTime = new UnixDate(endTime);
    _latestTime = new UnixDate(latestTime);
    _lastRegTime = new UnixDate(lastRegTime);

    _nfiles = nfiles;
    _totalBytes = totalBytes; 
     
    _hostname = hostname;
    _ipaddr = ipaddr;
    _dataType = dataType;
    _dir = dir;
    _status = status;
  }


  /************************************
   * Constructs a DatamapInfo object from the given DsMsgPart
   *
   * @parm dmapInfo	DMAP_INFO_PART
   */

  public DatamapInfo(DsMsgPart dmapInfoPart) 
    throws IOException
  {
     this(0, 0, 0, 0, 0, 0,
         "", "", "", "", "");

     _infoPart = dmapInfoPart;

     loadDmapInfo();
  }

  /***********************************
   * Load my data members from the DsMsgPart byte stream
   *
   * @parm byte_array 	Message part data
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
   * @parm    DsMsgPart 
   */

  public void setInfoPart(DsMsgPart infoPart)
  {
    _infoPart = infoPart;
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
   * @parm     the data type.
   */

  public void setDataType(String dataType)
  {
    _dataType = dataType;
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
   * Set the data directory
   *
   * @parm     the data dir
   */

  public void setDataDir(String dir)
  {
    _dir = dir;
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


  /*****************************
   * Set the data host name
   *
   * @parm      the data host name.
   */

  public void setHostname(String hostname)
  {
    _hostname = hostname; 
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
   * @parm      the data ipaddr.
   */

  public void setIpAddr(String ipaddr)
  {
    _ipaddr = ipaddr;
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
   * @parm    the current data status.
   *
   */

  public void setStatus(String status)
  {
    _status = status; 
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
   * @parm      the absolute start time.
   *
   */

  public void setStartTime(int startTime)
  {
    _startTime = new UnixDate(startTime);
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
   * @parm      the absolute end time.
   *
   */

  public void setEndTime(int endTime)
  {
    _endTime = new UnixDate(endTime);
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
   * @parm      the latest entry time.
   *
   */

  public void setLatestTime(int latestTime)
  {
    _latestTime = new UnixDate(latestTime);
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
   * @parm      the last registration time
   *
   */

  public void setLastRegTime(int lastRegTime)
  {
    _lastRegTime = new UnixDate(lastRegTime);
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

  /*****************************
   * Set the total number of files
   *
   * @parm 	the total number of files
   *
   */

  public void setNFiles(float nFiles)
  {
    _nfiles = nFiles;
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
   * @parm 	the total number of bytes 
   *
   */

  protected void setTotalBytes(float totalBytes)
  {
    _totalBytes = totalBytes;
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
   * @parm 	output stream
   *
   */

  public void print(PrintStream stream)
  {
    stream.println("---------------------------------------");
    stream.println("Data Type      : " + getDataType());
    stream.println("Data Dir       : " + getDataDir());
    stream.println("Host Name      : " + getHostname());
    stream.println("Host IP        : " + getIpAddr());
    stream.println("Data status    : " + getStatus());
    stream.println("Start Time     : " + DateFormater.format(getStartTime()));
    stream.println("End Time       : " + DateFormater.format(getEndTime()));
    stream.println("Latest Time    : " + DateFormater.format(getLatestTime()));
    stream.println("Last Reg Time  : " + DateFormater.format(getLastRegTime()));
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
    //bd.printDec();
    //bd.printOct();
  }

}  // end of class DatamapInfo
