// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:37:9 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  IDataConst
//
//  $Id: IDataConst.java,v 1.28 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data;

/**
 *
 */
public interface IDataConst
{

  //Missing value(s)
  public static final double MISSING_DOUBLE = -9999.0;


  //
  // Interpolation constants.
  //
  public static final String INTERPOLATE_HEIGHT   = "height";
  public static final String INTERPOLATE_PRESSURE = "pressure";


  //
  //  Dimension constants.
  //
  public static final String DIM_TIME  = "time";
  public static final String DIM_INDEX = "index";
  public static final String DIM_ELEV  = "elev";
  public static final String DIM_HGHT  = "hght";
  public static final String DIM_PRES  = "pressure";
  public static final String DIM_LAT   = "lat";
  public static final String DIM_LON   = "lon";
  public static final String DIM_SITE  = "site";
  public static final String DIM_FIELD = "field";
  public static final String DIM_X     = "cols";
  public static final String DIM_Y     = "rows";
  public static final String DIM_HALFLEVEL = "half_sigma_level";
  public static final String DIM_FULLLEVEL = "full_sigma_level";
  public static final String DIM_HEIGHT    = "height";

  //
  //  Variable constants.
  //
  public static final String VAR_TIMESTAMP   = "dt";
  public static final String VAR_TIME        = "time";
  //Yes varlatitude and varlat need to be different because of
  //COORDS convention NetCDF files
  public static final String VAR_LATITUDE    = "latitude";
  public static final String VAR_LONGITUDE   = "longitude";
  public static final String VAR_LAT         = "lat";
  public static final String VAR_LON         = "lon";
  public static final String VAR_ELEVATION   = "elevation";
  public static final String VAR_LANDUSE     = "landuse";
  public static final String VAR_X           = "x";
  public static final String VAR_Y           = "y";
  public static final String VAR_LEVEL_SIGMA    = "sigma";
  public static final String VAR_LEVEL_HEIGHT   = "height";
  public static final String VAR_LEVEL_PRESSURE = "pressure";
  public static final String VAR_PSTAR       = "pstar";


  //********************************************************//
  //**** If you add a variable here you must add the real name
  //**** below.  These are file names written out by Rong for
  //**** MM5 data.
  //********************************************************//
  public static final String PRESSURE_FILENAME = "P";
  public static final String TEMPERATURE_FILENAME = "T";
  public static final String UWIND_FILENAME    = "U";
  public static final String VWIND_FILENAME    = "V";
  public static final String WWIND_FILENAME    = "W";
  public static final String CLW_FILENAME      = "CLW";
  public static final String GROUNDT_FILENAME  = "GROUNDT";
  public static final String LHFX_FILENAME     = "LHFX";
  public static final String LWDOWN_FILENAME   = "LWDOWN";
  public static final String PBL_FILENAME      = "PBL";
  public static final String PREC_FILENAME     = "PREC";
  public static final String Q_FILENAME        = "Q";
  public static final String RNW_FILENAME      = "RNW";
  public static final String SHFX_FILENAME     = "SHFX";
  public static final String SNOWCOVR_FILENAME = "SNOWCOVR";
  public static final String SOILT1_FILENAME   = "SOILT1";
  public static final String SOILT2_FILENAME   = "SOILT2";
  public static final String SOILT3_FILENAME   = "SOILT3";
  public static final String SOILT4_FILENAME   = "SOILT4";
  public static final String SOILT5_FILENAME   = "SOILT5";
  public static final String SOILT6_FILENAME   = "SOILT6";
  public static final String SWDOWN_FILENAME   = "SWDOWN";
  public static final String T2_FILENAME       = "T2";
  public static final String TSEASFC_FILENAME  = "TSEASFC";
  public static final String U10_FILENAME      = "U10";
  public static final String V10_FILENAME      = "V10";

  public static final String VAR_PRESSURE    = PRESSURE_FILENAME;
  public static final String VAR_TEMPERATURE = TEMPERATURE_FILENAME;
  public static final String VAR_UWIND       = UWIND_FILENAME;
  public static final String VAR_VWIND       = VWIND_FILENAME;
  public static final String VAR_WWIND       = WWIND_FILENAME;
  public static final String VAR_CLW         = CLW_FILENAME;
  public static final String VAR_GROUNDT     = GROUNDT_FILENAME;
  public static final String VAR_LHFX        = LHFX_FILENAME;
  public static final String VAR_LWDOWN      = LWDOWN_FILENAME;
  public static final String VAR_PBL         = PBL_FILENAME;
  public static final String VAR_PREC        = PREC_FILENAME;
  public static final String VAR_Q           = Q_FILENAME;
  public static final String VAR_RNW         = RNW_FILENAME;
  public static final String VAR_SHFX        = SHFX_FILENAME;
  public static final String VAR_SNOWCOVR    = SNOWCOVR_FILENAME;
  public static final String VAR_SOILT1      = SOILT1_FILENAME;
  public static final String VAR_SOILT2      = SOILT2_FILENAME;
  public static final String VAR_SOILT3      = SOILT3_FILENAME;
  public static final String VAR_SOILT4      = SOILT4_FILENAME;
  public static final String VAR_SOILT5      = SOILT5_FILENAME;
  public static final String VAR_SOILT6      = SOILT6_FILENAME;
  public static final String VAR_SWDOWN      = SWDOWN_FILENAME;
  public static final String VAR_T2          = T2_FILENAME;
  public static final String VAR_TSEASFC     = TSEASFC_FILENAME;
  public static final String VAR_U10         = U10_FILENAME;
  public static final String VAR_V10         = V10_FILENAME;
  //Derived fields, no corresponding filenames
  public static final String VAR_RH          = "RH";
  public static final String VAR_DEWPOINT    = "DEWPOINT";
  public static final String VAR_Q2          = "Q2";
  public static final String VAR_GEOP        = "GEOP";  //geopotential height
  public static final String VAR_DEWPOINTD   = "DEWPOINTD"; // DewPoint depression
  public static final String VAR_CENTER_LON  = "CENTER_LONGITUDE";
  public static final String VAR_CONE_FACTOR = "CONE_FACTOR";
  public static final String VAR_HALFLEVEL   = "half_sigma_level";
  public static final String VAR_FULLLEVEL   = "full_sigma_level";


  public final static String LONG_NAME_PRESSURE            = "pressure";
  public final static String LONG_NAME_TEMPERATURE         = "temperature";
  public final static String LONG_NAME_UWIND               = "u_wind";
  public final static String LONG_NAME_VWIND               = "v_wind";
  public final static String LONG_NAME_WWIND               = "w_wind";
  public final static String LONG_NAME_CLW                 = "cloud_water_mixing_ratio";
  public final static String LONG_NAME_GROUNDT             = "ground_temperature";
  public final static String LONG_NAME_LHFX                = "surface_latent_heat_flux";
  public final static String LONG_NAME_LWDOWN              = "downward_longwave_radiation";
  public final static String LONG_NAME_PBL                 = "planetary_boundary_layer_height";
  public final static String LONG_NAME_PREC                = "precipitation_accumulation";
  public final static String LONG_NAME_Q                   = "water_vapor_mixing_ratio";
  public final static String LONG_NAME_RNW                 = "rain_water_mixing_ratio";
  public final static String LONG_NAME_SHFX                = "surface_sensible_heat_flux";
  public final static String LONG_NAME_SNOWCOVR            = "snowcover";
  public final static String LONG_NAME_SOILT1              = "soil_temperature_layer1";
  public final static String LONG_NAME_SOILT2              = "soil_temperature_layer2";
  public final static String LONG_NAME_SOILT3              = "soil_temperature_layer3";
  public final static String LONG_NAME_SOILT4              = "soil_temperature_layer4";
  public final static String LONG_NAME_SOILT5              = "soil_temperature_layer5";
  public final static String LONG_NAME_SOILT6              = "soil_temperature_layer6";
  public final static String LONG_NAME_SWDOWN              = "downward_shortwave_radiation";
  public final static String LONG_NAME_T2                  = "temperature_2meter";
  public final static String LONG_NAME_TSEASFC             = "sea_surface_temperature";
  public final static String LONG_NAME_U10                 = "u_wind_10meter";
  public final static String LONG_NAME_V10                 = "v_wind_10meter";
  public static final String LONG_NAME_HALFLEVEL           = "half_sigma_level";
  public static final String LONG_NAME_FULLLEVEL           = "full_sigma_level";
  public static final String LONG_NAME_RH                  = "relative_humidity";
  public static final String LONG_NAME_GEOP                = "geopotential_height";
  public static final String LONG_NAME_LANDUSE             = "landuse_catagories";

  //Constants necessary for inserting qc information into a dataset.

  public final static String PRES_QC = "pres_qc";
  public final static String TMPC_QC = "tmpc_qc";
  public final static String DWPC_QC = "dwpc_qc";
  public final static String UWND_QC = "uwnd_qc";
  public final static String VWND_QC = "vwnd_qc";
  public final static String SPED_QC = "sped_qc";
  public final static String GUMS_QC = "gums_qc";
  public final static String WSTD_QC = "wstd_qc";
  public final static String SRAD_QC = "srad_qc";
  public final static String P15M_QC = "p15m_qc";
  public final static String P24M_QC = "p24m_qc";

  //
  //  Attribute constants.
  //
  public final static String ATTRIBUTE_UNITS                        = "units";
  public final static String ATTRIBUTE_BAD_VALUE                    = "bad_value";
  public final static String ATTRIBUTE_DESCRIPTION                  = "description";

  //  Unit attribute constants
  public final static String ATTRIBUTE_UNITS_SECOND                 = "s";
  public final static String ATTRIBUTE_UNITS_MINUTE                 = "min";
  public final static String ATTRIBUTE_UNITS_HOUR                   = "hour";

  public final static String ATTRIBUTE_UNITS_DEGREES_NORTH          = "degrees_north";
  public final static String ATTRIBUTE_UNITS_DEGREES_EAST           = "degrees_east";
  public final static String ATTRIBUTE_UNITS_HALF_SIGMA             = "level";
  public final static String ATTRIBUTE_UNITS_FULL_SIGMA             = "level";
  public final static String ATTRIBUTE_UNITS_PSTAR                  = "Pa";

  public final static String ATTRIBUTE_UNITS_MILLIMETERS            = "mm";
  public final static String ATTRIBUTE_UNITS_CENTIMETERS            = "cm";
  public final static String ATTRIBUTE_UNITS_METERS                 = "m";
  public final static String ATTRIBUTE_UNITS_KILOMETERS             = "km";
  public final static String ATTRIBUTE_UNITS_FEET                   = "ft";
  public final static String ATTRIBUTE_UNITS_MILES                  = "mi";

  public final static String ATTRIBUTE_UNITS_GRAMS                  = "g";
  public final static String ATTRIBUTE_UNITS_KILOGRAMS              = "kg";

  public final static String ATTRIBUTE_UNITS_METERS_PER_SECOND      = "m/s";
  public final static String ATTRIBUTE_UNITS_MILES_PER_HOUR         = "mph";

  public final static String ATTRIBUTE_UNITS_CELSIUS                = "C";
  public final static String ATTRIBUTE_UNITS_FAHRENHEIT             = "F";
  public final static String ATTRIBUTE_UNITS_KELVIN                 = "K";

  public final static String ATTRIBUTE_UNITS_BAR                    = "bar";
  public final static String ATTRIBUTE_UNITS_MILLIBARS              = "mb";
  public final static String ATTRIBUTE_UNITS_PASCALS                = "Pa";
  public final static String ATTRIBUTE_UNITS_HECTOPASCALS           = "hPa";
  public final static String ATTRIBUTE_UNITS_MILLIMETERS_MERCURY    = "mm Hg";
  public final static String ATTRIBUTE_UNITS_POUNDS_PER_SQUARE_INCH = "psi";
  public final static String ATTRIBUTE_UNITS_RADIATION              = "W/m^2";
  public final static String ATTRIBUTE_UNITS_CATEGORIES             = "categories";
  public final static String ATTRIBUTE_UNITS_KILOAMPS               = "kA";

  public static final String CLW_UNITS      = "kg/kg";
  public static final String GROUNDT_UNITS  = ATTRIBUTE_UNITS_KELVIN;
  public static final String LHFX_UNITS     = ATTRIBUTE_UNITS_RADIATION;
  public static final String LWDOWN_UNITS   = ATTRIBUTE_UNITS_RADIATION;
  public static final String PRESSURE_UNITS = ATTRIBUTE_UNITS_PASCALS;
  public static final String PBL_UNITS      = ATTRIBUTE_UNITS_METERS;
  public static final String PREC_UNITS     = ATTRIBUTE_UNITS_CENTIMETERS;
  public static final String Q_UNITS        = "kg/kg";
  public static final String RNW_UNITS      = "kg/kg";
  public static final String SHFX_UNITS     = ATTRIBUTE_UNITS_RADIATION;
  public static final String SNOWCOVR_UNITS = " ";
  public static final String SOILT1_UNITS   = ATTRIBUTE_UNITS_KELVIN;
  public static final String SOILT2_UNITS   = ATTRIBUTE_UNITS_KELVIN;
  public static final String SOILT3_UNITS   = ATTRIBUTE_UNITS_KELVIN;
  public static final String SOILT4_UNITS   = ATTRIBUTE_UNITS_KELVIN;
  public static final String SOILT5_UNITS   = ATTRIBUTE_UNITS_KELVIN;
  public static final String SOILT6_UNITS   = ATTRIBUTE_UNITS_KELVIN;
  public static final String SWDOWN_UNITS   = ATTRIBUTE_UNITS_RADIATION;
  public static final String TEMPERATURE_UNITS = ATTRIBUTE_UNITS_KELVIN;
  public static final String T2_UNITS       = ATTRIBUTE_UNITS_KELVIN;
  public static final String TSEASFC_UNITS  = ATTRIBUTE_UNITS_KELVIN;
  public static final String UWIND_UNITS    = ATTRIBUTE_UNITS_METERS_PER_SECOND;
  public static final String U10_UNITS      = ATTRIBUTE_UNITS_METERS_PER_SECOND;
  public static final String VWIND_UNITS    = ATTRIBUTE_UNITS_METERS_PER_SECOND;
  public static final String V10_UNITS      = ATTRIBUTE_UNITS_METERS_PER_SECOND;
  public static final String WWIND_UNITS    = ATTRIBUTE_UNITS_METERS_PER_SECOND;
  public static final String DEWPOINT_UNITS = ATTRIBUTE_UNITS_KELVIN;
  /** Dewpoint depression units which is T - DewPoint */
  public static final String DEWPOINTD_UNITS = "delta T";
  public static final String GEOP_UNITS      = ATTRIBUTE_UNITS_METERS;

}


