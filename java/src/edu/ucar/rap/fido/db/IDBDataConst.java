// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:21 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  IDBDataConst
//
//  $Id: IDBDataConst.java,v 1.19 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.db;

import edu.ucar.rap.fido.data.IDataConst;

/**
 *  This interface contains column names for tables in the database.
 */
public interface IDBDataConst extends IDataConst
{
  public final static String DB_TIMESTAMP         = "dt";
  public final static String DB_SITE_CODE         = "site_code";
  public final static String DB_LATITUDE          = "latitude";
  public final static String DB_LONGITUDE         = "longitude";
  public final static String DB_ELEVATION         = "elevation";
  public final static String DB_SITE_DATATYPE_ID  = "site_datatype_id";
  public final static String DB_RUNTIME           = "runtime";
  public final static String DB_MODEL_TYPE        = "model_type";
  public final static String DB_VSBK              = "vsbk"; //visibility in km
  public final static String DB_PMSL              = "pmsl"; //sea level pressure in hecto Pascals
  public final static String DB_ALTM              = "altm"; //altitude in meters
  public final static String DB_TMPC              = "tmpc"; //temperature in Celsius
  public final static String DB_DWPC              = "dwpc"; //Dew point in Celsius
  public final static String DB_DRCT              = "drct"; //Wind Direction in degrees
  public final static String DB_SPED              = "sped"; //Wind Speed in m/s
  public final static String DB_GUMS              = "gums"; //Wind gusts in m/s
  public final static String DB_P01M              = "p01m"; //1 hour precip in mm
  public final static String DB_P15M              = "p15m"; //15 minute precip in mm
  public final static String DB_P24M              = "p24m"; //24 hour precip in mm
  public final static String DB_SELV              = "selv"; //elevation in m
  public final static String DB_UWND              = "uwnd"; //U wind in m/s
  public final static String DB_VWND              = "vwnd"; //V wind in m/s
  public final static String DB_WWND              = "wwnd"; //vertical wind in m/s
  public final static String DB_WSTD              = "wstd"; //wind direction standard deviation in degrees
  public final static String DB_PROFILER_TYPE     = "type"; //type code for profiler (W or T)
  public final static String DB_PRES              = "pres"; //pressure in hPa (hecto Pascal)
  public final static String DB_HGHT              = "hght"; //height in m
  public final static String DB_SRAD              = "srad"; //Solar radiation in W/m^2
  public final static String DB_RELH              = "relh"; //Rel humidity in %
  public final static String DB_SMO1              = "smo1"; //Soil moisture at 10 cm in %
  public final static String DB_SMO2              = "smo2"; //Soil moisture at 20 cm in %
  public final static String DB_SMO3              = "smo3"; //Soil moisture at 30 cm in %
  public final static String DB_SMO4              = "smo4"; //Soil moisture at 50 cm in %
  public final static String DB_STMC              = "stmc"; //Soil temperature in  Celsius
  public final static String DB_AMPLITUDE         = "amplitude";
  public final static String DB_WINDCHILL         = "windchill";
  public final static String DB_WBGT              = "WetBulbGlobeTemp";
  /** @deprecated Use DB_SITE_DATATYPE_ID. */
  public final static String DB_SITEDATATYPEID = "site_datatype_id";

  public final static String DB_CURRENT_LATITUDE  = "current_latitude";
  public final static String DB_CURRENT_LONGITUDE = "current_longitude";
  public final static String DB_CURRENT_ELEVATION = "current_elevation";
  public final static String DB_WMO_CODE          = "wmo_code";
  public final static String DB_SITE_DESC         = "site_desc";
  public final static String DB_SITE_TYPE         = "site_type";
  public final static String DB_SITE_STATE        = "site_state";
  public final static String DB_SITE_CNTRY        = "site_cntry";
  public final static String DB_PRODUCTS          = "products";
  public final static String DB_UNIT_NAME         = "unit_name";
  public final static String DB_UNIT_ID           = "unit_id";
  public final static String DB_UNIT_DESC         = "unit_desc";
  public final static String DB_FIELD_NAME        = "field_name";
  public final static String DB_FIELD_ID          = "field_id";
  public final static String DB_FIELD_DESC        = "field_desc";
  public final static String DB_DATATYPE          = "datatype";
  public final static String DB_DATATYPE_ID       = "datatype_id";
  public final static String DB_DATA_TABLE        = "data_table";
  public final static String DB_DATATYPE_DESC     = "datatype_desc";

  /**  Wind profiler type. */
  public final static String DB_PROFILER_TYPE_W = "W";

  /**  Temp profiler type. */
  public final static String DB_PROFILER_TYPE_T = "T";

  //Adding stuff for NIMA
  public final static String DB_PROFILER_TYPE_W_NIMA = "W_NIMA_QC";
  public final static String DB_PROFILER_TYPE_T_NIMA = "T_NIMA_QC";

  public final static String DB_WWND_QC     = "wwnd_qc";
  public final static String DB_UWND_QC     = "uwnd_qc";
  public final static String DB_VWND_QC     = "vwnd_qc";
  public final static String DB_T_UNCORR_QC = "T_uncorr_qc";
  public final static String DB_T_CORR_QC   = "T_corr_qc";
  public final static String DB_T_BEST_QC   = "T_best_qc";
  public final static String DB_T_UNCORR    = "T_uncorr";
  public final static String DB_T_CORR      = "T_corr";
  public final static String DB_T_BEST      = "T_best";

  /** Constants to retrieve domain information */
  public final static String DB_DOMAIN_NAME            = "domain";
  public final static String DB_LAT_SOUTH_DOMAIN_VALUE = "lat_south";
  public final static String DB_LAT_NORTH_DOMAIN_VALUE = "lat_north";
  public final static String DB_LON_EAST_DOMAIN_VALUE  = "lon_east";
  public final static String DB_LON_WEST_DOMAIN_VALUE  = "lon_west";
  public final static String DB_ACTIVE_DOMAIN_VALUE    = "active";

  //More database variables for the sams_*_statistics table
  public static final String DB_MONTH              = "month";              // Month of year.
  public static final String DB_MINUTE_INTERVAL    = "minute_interval";    // Minute interval between SAMS observations.
  public static final String DB_HOUR_OF_DAY        = "hour_of_day";
  public static final String DB_STANDARD_DEVIATION = "standard_deviation";
  public static final String DB_MEAN               = "mean";
  public static final String DB_SAMPLE_SIZE        = "sample_size";



}


