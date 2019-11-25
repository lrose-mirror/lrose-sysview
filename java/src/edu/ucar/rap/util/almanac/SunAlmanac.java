// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:57:55 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.almanac;

import java.util.*;

/**
 * <p>Title: </p>
 *
 * <p>Description: <BR>
 *
 * </p>
 *
 * <p>Company: National Center for Atmospheric Research</p>
 *
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: SunAlmanac.java,v 1.2 2012/09/25 16:51:55 gaydos Exp $
 */
public class SunAlmanac extends Almanac
{
  public static final double SUNRISE               = 0.01454;
  public static final double SUNSET                = 0.01454;
  public static final double CIVIL_TWILIGHT        = 0.10453;
  public static final double NAUTICAL_TWILIGHT     = 0.20791;
  public static final double ASTROMONICAL_TWILIGHT = 0.30902;


  private static final double MILLIS_PER_DAY = 24.0 * 60.0 * 60.0 * 1000.0;


  private static final double[][] MEAN_ECLIPTIC_LONGITUDE_OF_THE_SUN = new double[][] {
    /*     */ new double[] { }, /* index adjustment */
    /* Jan */ new double[] { 280.834, 281.820, 282.806, 283.791, 284.777, 285.763, 286.748, 287.734, 288.720, 289.705, 290.691, 291.677, 292.662, 293.648, 294.634, 295.619, 296.605, 297.590, 298.576, 299.562, 300.547, 301.533, 302.519, 303.504, 304.490, 305.476, 306.461, 307.447, 308.433, 309.418, 310.404 },
    /* Feb */ new double[] { 311.390, 312.375, 313.361, 314.346, 315.332, 316.318, 317.303, 318.289, 319.275, 320.260, 321.246, 322.232, 323.217, 324.203, 325.189, 326.174, 327.160, 328.146, 329.131, 330.117, 331.102, 332.088, 333.074, 334.059, 335.045, 336.031, 337.016, 338.002, 338.988 },
    /* Mar */ new double[] { 339.226, 340.212, 341.198, 342.183, 343.169, 344.155, 345.140, 346.126, 347.112, 348.097, 349.083, 350.068, 351.054, 352.040, 353.025, 354.011, 354.997, 355.982, 356.968, 357.954, 358.939, 359.925, 000.911, 001.896, 002.882, 003.868, 004.853, 005.839, 006.824, 007.810, 008.796 },
    /* Apr */ new double[] { 009.781, 010.767, 011.753, 012.738, 013.724, 014.710, 015.695, 016.681, 017.667, 018.652, 019.638, 020.624, 021.609, 022.595, 023.581, 024.566, 025.552, 026.537, 027.523, 028.509, 029.494, 030.480, 031.466, 032.451, 033.437, 034.423, 035.408, 036.394, 037.380, 038.365 },
    /* May */ new double[] { 039.351, 040.337, 041.322, 042.308, 043.293, 044.279, 045.265, 046.250, 047.236, 048.222, 049.207, 050.193, 051.179, 052.164, 053.150, 054.136, 055.121, 056.107, 057.093, 058.078, 059.064, 060.049, 061.035, 062.021, 063.006, 063.992, 064.978, 065.963, 066.949, 067.935, 068.920 },
    /* Jun */ new double[] { 069.906, 070.892, 071.877, 072.863, 073.849, 074.834, 075.820, 076.805, 077.791, 078.777, 079.762, 080.748, 081.734, 082.719, 083.705, 084.691, 085.676, 086.662, 087.648, 088.633, 089.619, 090.605, 091.590, 092.576, 093.561, 094.547, 095.533, 096.518, 097.504, 098.490 },
    /* Jul */ new double[] { 099.475, 100.461, 101.447, 102.432, 103.418, 104.404, 105.389, 106.375, 107.361, 108.346, 109.332, 110.317, 111.303, 112.289, 113.274, 114.260, 115.246, 116.231, 117.217, 118.203, 119.188, 120.174, 121.160, 122.145, 123.131, 124.117, 125.102, 126.088, 127.073, 128.059, 129.045 },
    /* Aug */ new double[] { 130.030, 131.016, 132.002, 132.987, 133.973, 134.959, 135.944, 136.930, 137.916, 138.901, 139.887, 140.873, 141.858, 142.844, 143.829, 144.815, 145.801, 146.786, 147.772, 148.758, 149.743, 150.729, 151.715, 152.700, 153.686, 154.672, 155.657, 156.643, 157.629, 158.614, 159.600 },
    /* Sep */ new double[] { 160.585, 161.571, 162.557, 163.542, 164.528, 165.514, 166.499, 167.485, 168.471, 169.456, 170.442, 171.428, 172.413, 173.399, 174.385, 175.370, 176.356, 177.341, 178.327, 179.313, 180.298, 181.284, 182.270, 183.255, 184.241, 185.227, 186.212, 187.198, 188.184, 189.169 },
    /* Oct */ new double[] { 190.155, 191.141, 192.126, 193.112, 194.098, 195.083, 196.069, 197.054, 198.040, 199.026, 200.011, 200.997, 201.983, 202.968, 203.954, 204.940, 205.925, 206.911, 207.897, 208.882, 209.868, 210.854, 211.839, 212.825, 213.810, 214.796, 215.782, 216.767, 217.753, 218.739, 219.724 },
    /* Nov */ new double[] { 220.710, 221.696, 222.681, 223.667, 224.653, 225.638, 226.624, 227.610, 228.595, 229.581, 230.566, 231.552, 232.538, 233.523, 234.509, 235.495, 236.480, 237.466, 238.452, 239.437, 240.423, 241.409, 242.394, 243.380, 244.366, 245.351, 246.337, 247.322, 248.308, 249.294 },
    /* Dec */ new double[] { 250.279, 251.265, 252.251, 253.236, 254.222, 255.208, 256.193, 257.179, 258.165, 259.150, 260.136, 261.122, 262.107, 263.093, 264.078, 265.064, 266.050, 267.035, 268.021, 269.007, 269.992, 270.978, 271.964, 272.949, 273.935, 274.921, 275.906, 276.892, 277.878, 278.863, 279.849 },
  };

  private static final double[] melotsNewStyleCenturyCorrectionMinor = { 000.322, 000.107, -000.107, -000.322 };
  private static final double[] melotsNewStyleCenturyCorrectionMajor = { -000.577, -000.449, -000.320, -000.192, -000.064, 000.064, 000.192, 000.320, 000.449, 000.577 };

  private static final double[] melotsOldStyleCenturyCorrectionMinor = { -001.157, -000.386, 000.386, 001.157 };
  private static final double[] melotsOldStyleCenturyCorrectionMajor = { -001.070, 002.015,   005.101,   008.186,   011.271,   014.356,   017.441,   020.526,   023.611,   026.697 };

  private static final double[] melotsYearCorrectionMajor = { -000.370, -000.339, -000.309, -000.278, -000.247, -000.216, -000.185, -000.154, -000.123, -000.093, -000.062, -000.031, 000.000, 000.031, 000.062, 000.093, 000.123, 000.154, 000.185, 000.216, 000.247, 000.278, 000.309, 000.339, 000.370 };
  private static final double[] melotsYearCorrectionMinor = { 000.358, 000.119, -000.119, -000.358 };

  private static final double[] elopotsCenturyCorrectionMinor = { -002.58, -000.86, 000.86, 002.58 };
  private static final double[] elopotsCenturyCorrectionMajor = { 251.97, 258.85, 265.73, 272.61, 279.49, 286.37, 293.25, 300.14, 307.02, 313.90 };

  private static final double[] elopotsYearCorrectionMinor = { -000.03, -000.01, 000.01, 000.03 };
  private static final double[] elopotsYearCorrectionMajor = { -000.83, -000.76, -000.69, -000.62, -000.55, -000.48, -000.41, -000.34, -000.28, -000.21, -000.14, -000.07, 000.00, 000.07, 000.14, 000.21, 000.28, 000.34, 000.41, 000.48, 000.55, 000.62, 000.69, 000.76, 000.83 };


  /**
   * Calls other getSunrise method
   *
   * @param obsDate Calendar
   * @param longitude double The longitude negative values are west, positive values are east
   * @param latitude double The latitude negative values are south, positive values are north
   * @param event double Can be one of the following: SUNRISE, CIVIL_TWILIGHT, NAUTICAL_TWILIGHT, or ASTRONOMIcAL_TWILIGHT
   * @return Calendar The UTC date and time of the sunrise event
   */
  public static Calendar getSunrise( Calendar obsDate, double longitude, double latitude, double event )
  {
    int yearUTC  = obsDate.get( Calendar.YEAR );
    int monthUTC = obsDate.get( Calendar.MONTH ) + 1;
    int dateUTC  = obsDate.get( Calendar.DATE );

    return getSunrise( yearUTC, monthUTC, dateUTC, longitude, latitude, event );
  }


  /**
   * Calculate the sunrise for a specific day and location
   *
   * Information found on http://www.moonstick.com/sunriseset.htm<BR>
   *
   * The general accuracies involved in this algorithm are as follows.
   * mean ecliptic longitude of the sun 	  \u00B10.002\u00B0
   * ecliptic longitude of perigee of the sun     \u00B10.02\u00B0
   * mean anomaly of the sun 	  	          \u00B10.02\u00B0
   * ecliptic longitude of the sun 	          \u00B10.01\u00B0
   * declination of the sun 	  	          \u00B10.01\u00B0
   * right ascension of the sun 	  	  \u00B10.01\u00B0
   * equation of time 	  	                  \u00B10.01\u00B0
   * mean time of sunrise/sunset 	  	  \u00B10
   * time of sunrise/sunset (in the tropics)      \u00B10.01\u00B0 (\u00B1 3 seconds)
   *
   * @param yearUTC int The year
   * @param monthUTC int The month
   * @param dateUTC int The date
   * @param longitude double The longitude negative values are west, positive values are east
   * @param latitude double The latitude negative values are south, positive values are north
   * @param event double Can be one of the following: SUNRISE, CIVIL_TWILIGHT, NAUTICAL_TWILIGHT, or ASTRONOMIcAL_TWILIGHT
   * @return Calendar The UTC date and time of the sunrise event
   */
  public static Calendar getSunrise( int yearUTC, int monthUTC, int dateUTC, double longitude, double latitude, double event )
  {
    double melots     = calculateMeanEclipticLongitudeOfTheSun( yearUTC, monthUTC, dateUTC );
    double elopots    = calculateEclipticLongitudeOfPerigeeOfTheSun( yearUTC );
    double maots      = melots - elopots;
    double elots      = melots + 1.915 * sin( maots ) + 0.020 * sin( 2 * maots );
    double dots       = asin( sin( elots ) * 0.39777 );
    double raots      = elots - atan( sin( elots * 2.0 ) / ( 23.2377 + cos( elots * 2.0 ) ) );
    double eot        = raots - melots;
    double mtosr      = 90.0 - longitude;
    double tosr       = mtosr - asin( tan( latitude ) * tan( dots ) + event / cos( latitude ) / cos(dots) ) + eot;

    /* make sure there is a sunrise */
    if( Double.isNaN( tosr ) )
    {
      return null;
    }

    Calendar sunrise = makeCalendar( tosr );
    sunrise.set( Calendar.YEAR, yearUTC );
    sunrise.set( Calendar.MONTH, monthUTC - 1 );
    sunrise.set( Calendar.DATE, dateUTC );

    return sunrise;
  }


  /**
   * Calls other getSunset method
   *
   * @param obsDate Calendar
   * @param longitude double The longitude negative values are west, positive values are east
   * @param latitude double The latitude negative values are south, positive values are north
   * @param event double Can be one of the following: SUNRISE, CIVIL_TWILIGHT, NAUTICAL_TWILIGHT, or ASTRONOMIcAL_TWILIGHT
   * @return Calendar The UTC date and time of the sunset event
   */
  public static Calendar getSunset( Calendar obsDate, double longitude, double latitude, double event )
  {
    int yearUTC  = obsDate.get( Calendar.YEAR );
    int monthUTC = obsDate.get( Calendar.MONTH ) + 1;
    int dateUTC  = obsDate.get( Calendar.DATE );

    return getSunset( yearUTC, monthUTC, dateUTC, longitude, latitude, event );
  }


  /**
   * Calculate the sunset for a specific day and location
   *
   * The general accuracies involved in this algorithm are as follows.
   * mean ecliptic longitude of the sun 	  \u00B10.002\u00B0
   * ecliptic longitude of perigee of the sun     \u00B10.02\u00B0
   * mean anomaly of the sun 	  	          \u00B10.02\u00B0
   * ecliptic longitude of the sun 	          \u00B10.01\u00B0
   * declination of the sun 	  	          \u00B10.01\u00B0
   * right ascension of the sun 	  	  \u00B10.01\u00B0
   * equation of time 	  	                  \u00B10.01\u00B0
   * mean time of sunrise/sunset 	  	  \u00B10
   * time of sunrise/sunset (in the tropics)      \u00B10.01\u00B0 (\u00B1 3 seconds)
   *
   * @param yearUTC int The year
   * @param monthUTC int The month
   * @param dateUTC int The date
   * @param longitude double The longitude negative values are west, positive values are east
   * @param latitude double The latitude negative values are south, positive values are north
   * @param event double Can be one of the following: SUNSET, CIVIL_TWILIGHT, NAUTICAL_TWILIGHT, or ASTRONOMIcAL_TWILIGHT
   * @return Calendar The UTC date and time of the sunset event
   */
  public static Calendar getSunset( int yearUTC, int monthUTC, int dateUTC, double longitude, double latitude, double event )
  {
    double melots     = calculateMeanEclipticLongitudeOfTheSun( yearUTC, monthUTC, dateUTC );
    double elopots    = calculateEclipticLongitudeOfPerigeeOfTheSun( yearUTC );
    double maots      = melots - elopots;
    double elots      = melots + 1.915 * sin( maots ) + 0.020 * sin( 2 * maots );
    double dots       = asin( sin( elots ) * 0.39777 );
    double raots      = elots - atan( sin( elots * 2.0 ) / ( 23.2377 + cos( elots * 2.0 ) ) );
    double eot        = raots - melots;
    double mtoss      = 270.0 - longitude;
    double toss       = mtoss + asin( tan( latitude ) * tan( dots ) + event / cos( latitude ) / cos(dots) ) + eot;

    /* make sure there is a sunset */
    if( Double.isNaN( toss ) )
    {
      return null;
    }

    Calendar sunset = makeCalendar( toss );
    sunset.set( Calendar.YEAR, yearUTC );
    sunset.set( Calendar.MONTH, monthUTC - 1 );
    sunset.set( Calendar.DATE, dateUTC );

    return sunset;
  }


  /**
   * Make a Calendar object from a given time (in degrees)
   *
   * @param time double A time in degrees
   * @return Calendar A time in UTC
   */
  private static Calendar makeCalendar( double time )
  {
    double hour = time / 360.0 * 24.0;
    while( hour < 0 ) hour += 360.0;
    while( hour >= 360 ) hour -= 360;
    double min  = ( hour - (int) hour ) * 60;
    double sec  = ( min - (int) min ) * 60;

    Calendar cal = Calendar.getInstance( TimeZone.getTimeZone( "UTC" ) );
    cal.set( Calendar.HOUR_OF_DAY, (int) hour );
    cal.set( Calendar.MINUTE, (int) min );
    cal.set( Calendar.SECOND, (int) sec );

    return cal;
  }


  /**
   *
   * @param monthUTC int Number of the month (1-12)
   * @param dateUTC int Day of the month (1-x)
   *
   * @return double
   */
  private static double calculateMeanEclipticLongitudeOfTheSun( int yearUTC, int monthUTC, int dateUTC )
  {
    double melots = MEAN_ECLIPTIC_LONGITUDE_OF_THE_SUN[monthUTC][dateUTC - 1];

    /* if the month is january or february, we use the previous year for this calcualtion */
    if( monthUTC == 1 || monthUTC == 2 )
    {
      yearUTC--;
    }

    int century = yearUTC / 100;
    int decade  = yearUTC % 100;

    melots += melotsNewStyleCenturyCorrectionMajor[ century / 4 ] + melotsNewStyleCenturyCorrectionMinor[ century % 4 ] +
              melotsYearCorrectionMajor[ decade / 4 ] + melotsYearCorrectionMinor[ decade % 4 ];

    return melots;
  }


  /**
   * Calculate the ecliptic longitude of perigree of the sun using lookup tables
   *
   * @param yearUTC int The year in question
   * @return double The ELOPOTS
   */
  private static double calculateEclipticLongitudeOfPerigeeOfTheSun( int yearUTC )
  {
    int century = yearUTC / 100;
    int decade  = yearUTC % 100;

    double elopots = elopotsCenturyCorrectionMinor[ century % 4 ] + elopotsCenturyCorrectionMajor[ century / 4 ] +
                     elopotsYearCorrectionMinor[ decade % 4 ] + elopotsYearCorrectionMajor[ decade / 4 ];

    return elopots;
  }


  /**
   * Convenience method to compute the sin in degrees
   *
   * @param degrees double
   * @return double
   */
  private static double sin( double degrees )
  {
    return Math.sin( degrees * ( Math.PI / 180.0 ) );
  }


  /**
   * Convenience method to compute the cos in degrees
   *
   * @param degrees double
   * @return double
   */
  private static double cos( double degrees )
  {
    return Math.cos( degrees * ( Math.PI / 180.0 ) );
  }


  /**
   * Convenience method to compute the tan in degrees
   *
   * @param degrees double
   * @return double
   */
  private static double tan( double degrees )
  {
    return Math.tan( degrees * ( Math.PI / 180.0 ) );
  }


  /**
   * Convenience method to return the atan in degrees
   *
   * @param oa double
   * @return double
   */
  private static double atan( double oa )
  {
    return( 180.0 / Math.PI ) * Math.atan( oa );
  }


  /**
   * Convenience method to return the atan in degrees
   *
   * @param oa double
   * @return double
   */
  private static double atan2( double o, double a )
  {
    return( 180.0 / Math.PI ) * Math.atan2( o, a );
  }


  /**
   * Convenience method to return the asin in degrees
   *
   * @param oh double
   * @return double
   */
  private static double asin( double oh )
  {
    return( 180.0 / Math.PI ) * Math.asin( oh );
  }


  /**
   * Convenience method to return the acos in degrees
   *
   * @param oa double
   * @return double
   */
  private static double acos( double ah )
  {
    return( 180.0 / Math.PI ) * Math.acos( ah );
  }


  /**
   * Example of use and test
   *
   * @param args String[]
   */
  public static void main( String[] args )
  {
    Calendar date = Calendar.getInstance( TimeZone.getTimeZone( "UTC" ) );

    System.out.println( "Sunrise: " + SunAlmanac.getSunrise( 2006, 5, 19, -105.3, 40.0, SUNRISE ).getTime() );
    System.out.println( "Sunset : " + SunAlmanac.getSunset( 2006, 5, 19, -105.3, 40.0, SUNSET ).getTime() );

    Calendar alaskaRise = SunAlmanac.getSunrise( 2005, 12, 21, -163.0, 70, SUNRISE );
    Calendar alaskaSet  = SunAlmanac.getSunset( 2005, 12, 21, -163.0, 70, SUNSET );
    System.out.println( "AlaskaRise: " + ( ( alaskaRise == null ) ? "The sun will not rise on this date" : alaskaRise.getTime() ) );
    System.out.println( "AlaskaSet : " + ( ( alaskaSet == null ) ? "The sun will not set on this date" : alaskaSet.getTime() ) );

    System.out.println( "Moon Illumination: " + MoonAlmanac.getMoonIllumination( 2006, 5, 25, 17, 23, 0 ) );
  }
}


