// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:37:26 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  FIDOMsgConst
//
//  $Id: FIDOMsgConst.java,v 1.60 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.msg;

import edu.ucar.rap.msg.IMsgConst;

/**
 *  This class contains constants to be used in FIDO messages.
 */
public interface FIDOMsgConst extends IMsgConst
{
  public final static String FIDO_COMMAND_PACKAGE = "edu.ucar.rap.fido.server.command.";
  public final static String FIDO_COMMAND = "Command";

  /**  Message commands - values for KEY_COMMAND ................... **/
  //  For each message command X, the server will have a class named
  //  fido.server.command.XHandler.
  public final static String COMMAND_LOGIN       = FIDO_COMMAND_PACKAGE + "Login" + FIDO_COMMAND;
  public final static String COMMAND_QUIT        = FIDO_COMMAND_PACKAGE + "Quit" + FIDO_COMMAND;
  public final static String COMMAND_LOG         = FIDO_COMMAND_PACKAGE + "Log" + FIDO_COMMAND;
  public final static String COMMAND_PING        = FIDO_COMMAND_PACKAGE + "Ping" + FIDO_COMMAND;
  public final static String COMMAND_GET_FILE               = FIDO_COMMAND_PACKAGE + "GetFile" + FIDO_COMMAND;
  public final static String COMMAND_GET_DATA               = FIDO_COMMAND_PACKAGE + "GetData" + FIDO_COMMAND;
  public final static String COMMAND_GET_AVAILABLE_DATA     = FIDO_COMMAND_PACKAGE + "GetAvailableData" + FIDO_COMMAND;
  public final static String COMMAND_GET_LATEST_DATA        = FIDO_COMMAND_PACKAGE + "GetLatestData" + FIDO_COMMAND;
  public final static String COMMAND_GET_LATEST_AVAILABLE_DATA = FIDO_COMMAND_PACKAGE + "GetLatestAvailableData" + FIDO_COMMAND;
  public final static String COMMAND_GET_META_DATA          = FIDO_COMMAND_PACKAGE + "GetMetaData" + FIDO_COMMAND;
  public final static String COMMAND_GET_SITE_AVAILABLE_DATA = FIDO_COMMAND_PACKAGE + "GetSiteAvailableData" + FIDO_COMMAND;
  public final static String COMMAND_REGISTER_DATA_OBSERVER = FIDO_COMMAND_PACKAGE + "RegisterDataObserver" + FIDO_COMMAND;
  public final static String COMMAND_NEW_DATA_NOTIFICATION  = FIDO_COMMAND_PACKAGE + "NewDataNotification" + FIDO_COMMAND;
  public final static String COMMAND_REMOVE_DATA_OBSERVER   = FIDO_COMMAND_PACKAGE + "RemoveDataObserver" + FIDO_COMMAND;
  public final static String COMMAND_DIR_LIST               = FIDO_COMMAND_PACKAGE + "DirList" + FIDO_COMMAND;
  public final static String COMMAND_GET_LATEST_FILENAME    = FIDO_COMMAND_PACKAGE + "GetLatestFilename" + FIDO_COMMAND;
  public final static String COMMAND_DELEGATE_TO_FIDO       = FIDO_COMMAND_PACKAGE + "DelegateToFIDO" + FIDO_COMMAND;
  public final static String COMMAND_GET_SERVER_INFO        = FIDO_COMMAND_PACKAGE + "GetServerInfo" + FIDO_COMMAND;
  public final static String COMMAND_SHUTDOWN               = FIDO_COMMAND_PACKAGE + "Shutdown" + FIDO_COMMAND;
  public final static String COMMAND_DAO                    = FIDO_COMMAND_PACKAGE + "DAO" + FIDO_COMMAND;

  //  Server option commands
  public final static String COMMAND_SET_LOG_LEVEL   = FIDO_COMMAND_PACKAGE + "SetLogLevel" + FIDO_COMMAND;

  /**  Parameter keys .............................. **/
  public final static String KEY_CLIENT_NAME = "client_name";
  public final static String KEY_DATA_TYPE   = "data_type";
  public final static String KEY_DATA_CLASS  = "data_class";
  public final static String KEY_DATA        = "data";
  public final static String KEY_FILE_NAME   = "file_name";
  public final static String KEY_FILE_DATA   = "file_data";
  public final static String KEY_FILE_FORMAT = "file_format";
  public final static String KEY_CONSTRAINTS = "contraints";
  public final static String KEY_DECORATOR   = "decorator";
  public final static String KEY_LOG_LEVEL   = "log_level";
  public final static String KEY_FIDO_ERROR  = "fido_error";
  public final static String KEY_DIR_NAME    = "directory_name";
  public final static String KEY_DIR_LIST    = "directory_list";
  public final static String KEY_DOMAIN      = "domain";
  public final static String KEY_FILENAME_FILTER = "filename_filter";
  public final static String KEY_HOSTNAME    = "hostname";
  //public final static String KEY_STATION_TYPE = "station_type";
  public final static String KEY_SITE_TYPE = "site_type";
  public final static String KEY_DB_DATATYPE = "db_datatype";
  public final static String KEY_SUB_MSG     = "sub_msg";
  public final static String KEY_DATERANGE   = "date_range";
  public final static String KEY_VALIDTIMES  = "valid_times";
  public final static String KEY_DATA_SOURCE = "data_source";
  public final static String KEY_FDDA_RUN_TYPE = "fdda_run_type";
  public final static String KEY_MSG_SOURCE  = "msg_source";
  public final static String KEY_DATA_FIELDS = "data_fields";
  public final static String KEY_SERVER_INFO_TYPE = "server_info_type";
  public final static String KEY_SERVER_INFO = "server_info";
  public final static String KEY_USER_DATA = "user_data";
  public final static String KEY_ALERT_UPDATE = "alert_update";
  public final static String KEY_SITE_UPDATE = "site_update";
  public final static String KEY_CALCULATED_UPDATE = "calculated_update";
  public final static String KEY_CALCULATED_THRESHOLD = "calculated_threshold";
  public final static String KEY_SERVER_TASK_LOG = "server_task_log";
  public static final String KEY_DATE_LIST = "Key Date List"; /* expects a long[] */
  public static final String KEY_SERVER_URL = "Server URL";
  public static final String KEY_TUNNEL_URL = "Tunnel URL";
  public static final String KEY_DAO_REQUEST = "DAO Request";
  public static final String KEY_VERTLOWER = "vertlower";
  public static final String KEY_VERTUPPER = "vertupper";
  public static final String KEY_VERTTYPE = "verttype";
  public static final String KEY_RETRIEVER = "retriever";


  /**  Possible values for parameter keys ........................... **/

  // For KEY_DATA_TYPE:
  public final static String VALUE_DATA_TYPE_ALL                      = "All";
  public final static String VALUE_DATA_TYPE_TERRAIN                  = "Terrain";
  public final static String VALUE_DATA_TYPE_LIGHTNING                = "Lightning";
  public final static String VALUE_DATA_TYPE_SURFACE                  = "Surface";
  public final static String VALUE_DATA_TYPE_RANGESURFACE             = "RangeSurface";
  public final static String VALUE_DATA_TYPE_PROFILER                 = "Profiler";
  public final static String VALUE_DATA_TYPE_SOUNDING                 = "Sounding";
  public final static String VALUE_DATA_TYPE_SATELLITE                = "Satellite";
  public final static String VALUE_DATA_TYPE_MM5                      = "MM5";
  public final static String VALUE_DATA_TYPE_PSEUDO_SURFACE           = "PseudoSurface";
  public final static String VALUE_DATA_TYPE_PSEUDO_PROFILER          = "PseudoProfiler";
  public final static String VALUE_DATA_TYPE_PSEUDO_SOUNDING          = "PseudoSounding";
  public final static String VALUE_DATA_TYPE_RONG_MM5                 = "RongMM5";
  public final static String VALUE_DATA_TYPE_VMET_MM5                 = "VmetMM5";
  public final static String VALUE_DATA_TYPE_CLIMO_MM5                = "ClimoMM5";
  public final static String VALUE_DATA_TYPE_CQT_MM5                  = "CQTMM5";
  public final static String VALUE_DATA_TYPE_CQT_MM5_AVAILABLE_DATA   = "CQTMM5AvailableData";
  public final static String VALUE_DATA_TYPE_SAMS_STATISTICS          = "SAMSStats";
  public final static String VALUE_DATA_TYPE_SAMS_VARIANCE_STATISTICS = "SAMSVarianceStats";
  public final static String VALUE_DATA_TYPE_SCIPUFF_DOSAGE           = "ScipuffDosage";
  public final static String VALUE_DATA_TYPE_MDV                      = "MDV";
  public final static String VALUE_DATA_TYPE_MICROSTEPSURFACE         = "MicrostepSurface";

// For KEY_DATA_CLASS:
  public final static String VALUE_DATA_CLASS_BYTE_ARRAY = "byte[]";
  public final static String VALUE_DATA_CLASS_STRING     = "String";
  public final static String VALUE_DATA_CLASS_VISAD_DATA = "visad.Data";
  public final static String VALUE_DATA_CLASS_DATASET    = "DataSet";
  public final static String VALUE_DATA_CLASS_MDV        = "edu.ucar.rap.mdv.core.Mdv";
  //public final static String VALUE_DATA_CLASS_COMPOSITE_DATASET = "CompositeDataSet";

  // For KEY_FILE_FORMAT:
  public final static String VALUE_FILE_FORMAT_NETCDF = "netcdf";

  //  For KEY_DATA_SOURCE:
  public final static String VALUE_DATA_SOURCE_ARCHIVE = "archive";
  public final static String VALUE_DATA_SOURCE_LATEST  = "latest";

  // For KEY_DECORATOR:
  public final static String VALUE_DECORATOR_UNIT_CONVERSION      = "UnitConversion";
  public final static String VALUE_DECORATOR_DATA_CONVERSION      = "DataConversion";
  public final static String VALUE_DECORATOR_QC                   = "QC";
  public final static String VALUE_DECORATOR_SAMS_QC              = "qc_sams";
  public final static String VALUE_DECORATOR_SOUNDING_QC          = "qc_soundings";
  public final static String VALUE_DECORATOR_HEIGHT_INTERPOLATE   = "HeightInterpolate";
  public final static String VALUE_DECORATOR_PRESSURE_INTERPOLATE = "PressureInterpolate";
  public final static String VALUE_DECORATOR_PSEUDO_SOUNDING      = "PseudoSounding";

  // For KEY_STATION_TYPE:
  //public final static String VALUE_STATION_TYPE_SAMS  = "sams";
  //public final static String VALUE_STATION_TYPE_METAR = "metar";
  //public final static String VALUE_STATION_TYPE_RAWS  = "raws";

  // For VALUE_DECORATOR_UNIT_CONVERSION:
  public final static String VALUE_DECORATOR_UNIT_CONVERSION_CELSIUS_TO_FAHRENHEIT = "CelsiusToFahrenheit";
//  public final static String VALUE_DECORATOR_UNIT_CONVERSION_METERS_PER_SECOND_TO_MILES_PER_HOUR = "MpsToMph";
  public final static String VALUE_DECORATOR_UNIT_CONVERSION_KM_TO_MILE = "KMToMile";

  // For VALUE_DECORATOR_DATA_CONVERSION:
  public final static String VALUE_DECORATOR_DATA_CONVERSION_BADVALUE_TO_NAN = "BadValueToNaN";
  public final static String VALUE_DECORATOR_DATA_CONVERSION_POPULATION_CONTROL = "PopulationControl";


  public final static String VALUE_FIDO_ERROR_MESSAGE_NOT_SENT = "FIDOUnavailable";

  //  Server info values
  public final static String VALUE_SERVER_INFO_TYPE_CONFIG = "ServerInfoConfig";
  public final static String VALUE_SERVER_INFO_TYPE_MEMSTATS = "ServerInfoMemStats";
  public final static String VALUE_SERVER_INFO_TYPE_THREADSTATS = "ServerInfoThreadStats";
  public final static String VALUE_SERVER_INFO_TYPE_DATA = "ServerInfoData";

  public final static String VALUE_CALCULATE_UPDATE_WIND_CHILL = "WindChill";
  public final static String VALUE_CALCULATE_UPDATE_HEAD_INDEX = "HeatIndex";

  //  DAO commands
  public final static String VALUE_DAO_REQUEST_DATA = "DAOData";
  public final static String VALUE_DAO_REQUEST_META_DATA = "DAOMetaData";
  public final static String VALUE_DAO_REQUEST_AVAILABLE_DATA = "DAOAvailableData";

  public final static String VALUE_VERTTYPE_Z = "Z";
  public final static String VALUE_VERTTYPE_PRESSURE = "Pressure";
}


