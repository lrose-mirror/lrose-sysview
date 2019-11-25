// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:43:57 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.output;

/**
 * <p>Title: </p>
 * <p>Description: </p>
 * <p>Company: </p>
 * @author unascribed
 * @version 1.0
 */

public interface IGribConst
{

  // PDSDATA for GRIB
  public static final int pds_length1   = 0;
  public static final int pds_length2   = 0;
  public static final int pds_length3   = 28;
  public static final int table_version = 2;
  public static final int center_id     = 07;
  public static final int process_id    = 95;
  public static final int grid_id       = 255;
  public static final int gds_flag      = 128;
  public static final String param_id   = "0";   // get from input data
  public static final int level_id      = 107;   // get from input data 107 = sigma 100 = pressure
  public static final int level_val1    = 3;     // get from input data
  public static final int level_val2    = 232;   // get from input data
  public static final int century       = 2;     // get from input data year of century from ref_century;
  public static final int month         = 1;     // get from input data 1 = january;
  public static final int day           = 13;    // get from input data
  public static final int hour          = 0;
  public static final int minute        = 0;
  public static final int time_unit     = 1;     // 1 = time_per1 = a forecast hour
  public static final int time_per1     = 12;     // forecast hour
  public static final int time_per2     = 0;
  public static final int time_range    = 0;
  public static final int ave_incl1     = 0;
  public static final int ave_incl2     = 0;
  public static final int missing_num   = 0;
  public static final int ref_century   = 20;    // get from input data
  public static final int sub_center    = 0;
  public static final int scale1        = 0;
  public static final int scale2        = 1;

  //GDSDATA
  public static final int gds_length1   = 0;
  public static final int gds_length2   = 0;
  public static final int gds_length3   = 42;
  public static final int vert_param    = 0;
  public static final int vert_location = 255;
  public static final int data_type     = 3;    // lambert conformal fixed
  public static final int ni1           = 0;
  public static final int ni2           = 61;  // get from input data
  public static final int nj1           = 0;
  public static final int nj2           = 61;  // get from input data
  public static final int first_lat1    = 0;    // get from input data
  public static final int first_lat2    = 125;  // get from input data
  public static final int first_lat3    = 209;  // get from input data
  public static final int first_lon1    = 129;  // get from input data
  public static final int first_lon2    = 193;  // get from input data
  public static final int first_lon3    = 236;  // get from input data
  public static final int res_flag      = 8;    // get from input data
  public static final int center_lon1   = 129;  // get from input data
  public static final int center_lon2   = 185;  // get from input data
  public static final int center_lon3   = 104;  // get from input data
  public static final int dx1           = 0;    // get from input data
  public static final int dx2           = 13;   // get from input data
  public static final int dx3           = 5;    // get from input data
  public static final int dy1           = 0;    // get from input data
  public static final int dy2           = 13;   // get from input data
  public static final int dy3           = 5;    // get from input data
  public static final int proj_flag     = 0;    // get from input data
  public static final int scan_mode     = 64;
  public static final int ref_lat11     = 0;    // get from input data
  public static final int ref_lat12     = 234;  // get from input data
  public static final int ref_lat13     = 96;   // get from input data
  public static final int ref_lat21     = 0;    // get from input data
  public static final int ref_lat22     = 117;  // get from input data
  public static final int ref_lat23     = 48;   // get from input data
  public static final int pole_lat1     = 0;
  public static final int pole_lat2     = 0;
  public static final int pole_lat3     = 0;
  public static final int pole_lon1     = 0;
  public static final int pole_lon2     = 0;
  public static final int pole_lon3     = 0;

  /**
   * The first part of the constant name must come from the *_FILENAME
   * values in IDataConst.  Two codes using the same code value is
   * valid.
   */
  public static final String P_CODE = "001";
  public static final String U_CODE = "33";
  public static final String V_CODE = "34";
  public static final String T_CODE = "011";
  public static final String Q_CODE = "053";
  public static final String CLW_CODE = "153";
  public static final String RNW_CODE = "170";
  public static final String RADTEND_CODE = "237";
  public static final String W_CODE = "040";
  public static final String PP_CODE = "238";
  public static final String PSTARCRS_CODE = "191";
  public static final String GROUNDT_CODE = "011";
  public static final String RAINCON_CODE = "063";
  public static final String RAINNON_CODE = "062";
  public static final String TERRAIN_CODE = "008";
  public static final String MAPFACCR_CODE = "239";
  public static final String MAPFACDT_CODE = "240";
  public static final String CORIOLIS_CODE = "241";
  public static final String RESTEMP_CODE = "242";
  public static final String LATITCRS_CODE = "176";
  public static final String LONGICRS_CODE = "177";
  public static final String LANDUSE_CODE = "225";
  //**** Need these lowercase constants for compatibility ****//
  //**** with IDataConst in fido                          ****//
  public static final String latitude_CODE = "176";
  public static final String longitude_CODE = "177";
  public static final String landuse_CODE = "225";
  public static final String pstar_CODE   = "191";
  public static final String elevation_CODE = "008";
//  public static final String SNOWCOVR_CODE = "243";
  public static final String SNOWCOVR_CODE = "238";
  public static final String TSEASFC_CODE = "080";
  public static final String PBL_CODE = "221";
  public static final String REGIME_CODE = "244";
  public static final String SHFX_CODE = "122";
  public static final String LHFX_CODE = "121";
  public static final String UST_CODE = "253";
  public static final String SWDOWN_CODE = "111";
  public static final String LWDOWN_CODE = "112";
  public static final String SOILT1_CODE = "085";
  public static final String SOILT2_CODE = "085";
  public static final String SOILT3_CODE = "085";
  public static final String SOILT4_CODE = "085";
  public static final String SOILT5_CODE = "085";
  public static final String SOILT6_CODE = "085";
  public static final String ALBD_CODE = "084";
  public static final String SLMO_CODE = "086";
  public static final String SFEM_CODE = "245";
  public static final String SFZO_CODE = "246";
  public static final String THERIN_CODE = "247";
  public static final String SFHC_CODE = "248";
  public static final String SCFX_CODE = "091";
  public static final String SIGMAH_CODE = "175";
  public static final String RH_CODE = "052";
  public static final String PRES_CODE = "001";
  public static final String HGT_CODE = "007";
  public static final String U10_CODE = "33";
  public static final String V10_CODE = "34";
  public static final String T2_CODE = "011";
  public static final String Q2_CODE = "053";
  public static final String GEOP_CODE = "007";
  public static final String DEWPOINT_CODE = "017";
  public static final String DEWPOINTD_CODE = "018";
  public static final String PREC_CODE = "061";

}


