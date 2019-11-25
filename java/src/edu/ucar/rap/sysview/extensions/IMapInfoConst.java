// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:14:7 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * ImapInfoConst
 *
 * Version 2.0
 *
 * 11 Oct 2002
 *
 */

package edu.ucar.rap.sysview.extensions;

public interface IMapInfoConst
{
  public static String NO_DISPLAY                = "_no_display";
  public static String KEY_DATA_TYPE             = "00 Data Type";
  public static String KEY_DIR                   = "01 Data Dir";
  public static String KEY_DATA_HOST             = "02 Data Mapper Host";
  public static String KEY_END_TIME              = "21 End Time"; // UnixDate
  public static String KEY_FILE_TIME             = "File Time"; // UnixDate
  public static String KEY_HB_TIME               = "25 Heartbeat Time";
  public static String KEY_HOST                  = "10 Host";
  public static String KEY_HOST_NAME             = "host_name" + NO_DISPLAY;//no_display";
  public static String KEY_INSTANCE              = "06 Process Instance";
  public static String KEY_INFO_PART             = "info_part" + NO_DISPLAY;
  public static String KEY_IP_ADDR               = "11 IP Addr";
  public static String KEY_LATEST_TIME           = "27 Latest Entry Time";
  public static String KEY_LAST_REG_TIME         = "26 Last Registration Time";
  public static String KEY_LAST_REG_TIME_DISPLAY = "last_reg_time" + NO_DISPLAY;
  public static String KEY_MAX_REG_INTERVAL      = "26 Max Register Interval"; //INTEGER
  public static String KEY_NAME                  = "05 Process Name";
  public static String KEY_NUM_FILES             = "30 Total Number of Files"; // a Float
  public static String KEY_NUM_REG               = "28 Num Registrations"; //Integer
  public static String KEY_PID                   = "16 PID"; //INTEGER
  public static String KEY_PROCESS_HOST          = "07 Process Host";
  public static String KEY_PROCMAP_INFO          = "procmap_info" + NO_DISPLAY;
  public static String KEY_PRIORITY              = "50 Priority";
  public static String KEY_RAW_STATUS            = "Status" + NO_DISPLAY;
  public static String KEY_STATUS                = "40 Status Value";
  public static String KEY_STATUS_STR            = "41 Status String";
  public static String KEY_START_TIME            = "20 Start Time";
  public static String KEY_TOTAL_BYTES           = "31 Total Number of Bytes";  //a Float
  public static String KEY_USER                  = "15 User";
  public static String KEY_LATE_REFERENCE        = "22 Late Reference";
  public static String KEY_LATE_DATA_SECS        = "23 Late Time (secs)";
  public static String KEY_VERY_LATE_DATA_SECS   = "24 Very Late Time (secs)";
}


