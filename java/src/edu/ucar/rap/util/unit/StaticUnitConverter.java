// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:45:58 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.unit;

import edu.ucar.rap.util.log.*;
import java.io.*;
import java.util.*;

/**
 * Convert values between temperature units.  This class uses
 * reflection to retrieve conversion factors and common units
 * to know how to convert between units.  The converter first
 * converts from the units given to the common units, then from
 * the common units to the requested units.  This is so we don't
 * have to type out conversion units for every possible conversion.
 * When adding a new unit, it is required to have the string
 * constant, common units, and conversion factors to/from the
 * common units.  The value of the constant string must match the
 * variable names for the common units and conversion factors.
 * This is required since reflection is used.  Each conversion
 * factor is an array of 3 double.  [0] is first added to the
 * given value, that is then multiplied by [1], and finally
 * [2] is added to that number.
 *
 * @author David Hahn and Troy Sandblom
 * @version $Id: StaticUnitConverter.java,v 1.8 2012/09/25 16:51:55 gaydos Exp $
 */
public class StaticUnitConverter implements Serializable
{
    private double badDataValue = -9999.0;
    private String fromUnits = null;
    private String toUnits   = null;
    private double[] toFactor = null;
    private double[] fromFactor = null;


    /**
     * Time constant strings
     */
    public static final String SECOND    = "second";
    public static final String MINUTE    = "minute";
    public static final String HOUR      = "hour";
    public static final String DAY       = "day";
    public static final String WEEK      = "week";
    public static final String YEAR      = "year";
    public static final String DECADE    = "decade";
    public static final String CENTURY   = "century";
    public static final String MILLENIUM = "millenium";


    /**
     * Time common units
     */
    public static final String second_common_units    = DAY;
    public static final String minute_common_units    = DAY;
    public static final String hour_common_units      = DAY;
    public static final String day_common_units       = DAY;
    public static final String week_common_units      = DAY;
    public static final String year_common_units      = DAY;
    public static final String decade_common_units    = DAY;
    public static final String century_common_units   = DAY;
    public static final String millenium_common_units = DAY;


    /**
     * Time conversion constants
     */
    public static final double[] second_to_day    = new double[] { 0, 1.0/86400.0, 0 };
    public static final double[] day_to_second    = new double[] { 0, 86400.0, 0 };
    public static final double[] minute_to_day    = new double[] { 0, 1.0/1440.0, 0 };
    public static final double[] day_to_minute    = new double[] { 0, 1440, 0 };
    public static final double[] hour_to_day      = new double[] { 0, 1.0/24.0, 0 };
    public static final double[] day_to_hour      = new double[] { 0, 24, 0 };
    public static final double[] day_to_day       = new double[] { 0, 1, 0 };
    public static final double[] week_to_day      = new double[] { 0, 7, 0 };
    public static final double[] day_to_week      = new double[] { 0, 1.0/7.0, 0 };
    public static final double[] year_to_day      = new double[] { 0, 365.24, 0 };
    public static final double[] day_to_year      = new double[] { 0, 1.0/365.24, 0 };
    public static final double[] decade_to_day    = new double[] { 0, 3652.40, 0 };
    public static final double[] day_to_decade    = new double[] { 0, 1.0/3652.40, 0 };
    public static final double[] century_to_day   = new double[] { 0, 36524.0, 0 };
    public static final double[] day_to_century   = new double[] { 0, 1.0/36524.0, 0 };
    public static final double[] millenium_to_day = new double[] { 0, 365240.0, 0 };
    public static final double[] day_to_millenium = new double[] { 0, 1.0/365240.0, 0 };


    /**
     * Mass rate constant strings
     */
    public static final String GRAMS_PER_SECOND = "grams_per_second";
    public static final String GRAMS_PER_MINUTE = "grams_per_minute";


    /**
     * Mass rate common units
     */
    public static final String grams_per_second_common_units = GRAMS_PER_SECOND;
    public static final String grams_per_minute_common_units = GRAMS_PER_SECOND;


    /**
     * Mass rate conversion constants
     */
    public static final double[] grams_per_second_to_grams_per_second = new double[] { 0, 1.0, 0 };
    public static final double[] grams_per_second_to_grams_per_minute = new double[] { 0, 60.0, 0 };
    public static final double[] grams_per_minute_to_grams_per_second = new double[] { 0, 1.0 / 60.0, 0 };


    /**
     * Pressure constant strings
     */
    public static final String BARS                   = "bars";
    public static final String MILLIBARS              = "millibars";
    public static final String PASCALS                = "pascals";
    public static final String HECTOPASCALS           = "hectopascals";
    public static final String POUNDS_PER_SQUARE_INCH = "pounds_per_square_inch";
    public static final String MILLIMETERS_MERCURY    = "millimeters_mercury";
    public static final String INCHES_MERCURY         = "inches_mercury";


    /**
     * Pressure common units
     */
    public static final String bars_common_units                   = MILLIBARS;
    public static final String millibars_common_units              = MILLIBARS;
    public static final String pascals_common_units                = MILLIBARS;
    public static final String hectopascals_common_units           = MILLIBARS;
    public static final String pounds_per_square_inch_common_units = MILLIBARS;
    public static final String millimeters_mercury_common_units    = MILLIBARS;
    public static final String inches_mercury_common_units         = MILLIBARS;


    /**
     * Pressure conversion constants
     */
    public static final double[] bars_to_millibars                   = { 0, 1000.0, 0 };
    public static final double[] millibars_to_bars                   = { 0, 1.0 / 1000.0, 0 };
    public static final double[] pascals_to_millibars                = { 0, 0.01, 0 };
    public static final double[] millibars_to_pascals                = { 0, 100, 0 };
    public static final double[] hectopascals_to_millibars           = { 0, 1.0, 0 };
    public static final double[] millibars_to_hectopascals           = { 0, 1.0, 0 };
    public static final double[] pounds_per_square_inch_to_millibars = { 0, 68.948, 0 };
    public static final double[] millibars_to_pounds_per_square_inch = { 0, 0.0145, 0 };
    public static final double[] millimeters_mercury_to_millibars    = { 0, 1.333224, 0 };
    public static final double[] millibars_to_millimeters_mercury    = { 0, 1.0 / 1.333224, 0 };
    public static final double[] inches_mercury_to_millibars         = { 0, 33.863886, 0 };
    public static final double[] millibars_to_inches_mercury         = { 0, 1.0 / 33.863886, 0 };
    public static final double[] millibars_to_millibars              = { 0, 1, 0 };



    /**
     * Speed constant strings
     */
    public static final String METERS_PER_SECOND   = "meters_per_second";
    public static final String MILES_PER_HOUR      = "miles_per_hour";
    public static final String KILOMETERS_PER_HOUR = "kilometers_per_hour";
    public static final String KNOTS               = "knots";
    public static final String MACH                = "mach";
    public static final String LIGHTSPEED          = "lightspeed";


    /**
     * Speed common units
     */
    public static final String meters_per_second_common_units   = METERS_PER_SECOND;
    public static final String miles_per_hour_common_units      = METERS_PER_SECOND;
    public static final String kilometers_per_hour_common_units = METERS_PER_SECOND;
    public static final String knots_common_units               = METERS_PER_SECOND;
    public static final String mach_common_units                = METERS_PER_SECOND;
    public static final String lightspeed_common_units          = METERS_PER_SECOND;


    /**
     * Speed conversion constants
     */
    public static final double[] miles_per_hour_to_meters_per_second      = new double[] { 0, 0.44704, 0 };
    public static final double[] meters_per_second_to_miles_per_hour      = new double[] { 0, 2.237414, 0 };
    public static final double[] kilometers_per_hour_to_meters_per_second = new double[] { 0, 0.277778, 0 };
    public static final double[] meters_per_second_to_kilometers_per_hour = new double[] { 0, 3.6, 0 };
    public static final double[] knots_to_meters_per_second               = new double[] { 0, 0.514444, 0 };
    public static final double[] meters_per_second_to_knots               = new double[] { 0, 1.943846, 0 };
    public static final double[] lightspeed_to_meters_per_second          = new double[] { 0, 300000000.0, 0 };
    public static final double[] meters_per_second_to_lightspeed          = new double[] { 0, 1.0 / 300000000.0, 0 };
    public static final double[] mach_to_meters_per_second                = new double[] { 0, 331.5, 0 };
    public static final double[] meters_per_second_to_mach                = new double[] { 0, 1.0 / 331.5, 0 };
    public static final double[] meters_per_second_to_meters_per_second   = new double[] { 0, 1.0, 0 };


    /**
     * Length constant strings
     */
    public static final String MILLIMETERS = "millimeters";
    public static final String CENTIMETERS = "centimeters";
    public static final String METERS      = "meters";
    public static final String KILOMETERS  = "kilometers";
    public static final String FEET        = "feet";
    public static final String INCHES      = "inches";
    public static final String MILES       = "miles";
    public static final String NAUTICAL_MILES = "nautical_miles";
    public static final String YARDS       = "yards";
    public static final String GOLF_BALLS  = "golfballs";


    /**
     * Length common units
     */
    public static final String millimeters_common_units = METERS;
    public static final String centimeters_common_units = METERS;
    public static final String meters_common_units      = METERS;
    public static final String kilometers_common_units  = METERS;
    public static final String feet_common_units        = METERS;
    public static final String inches_common_units      = METERS;
    public static final String miles_common_units       = METERS;
    public static final String nautical_miles_common_units = METERS;
    public static final String yards_common_units       = METERS;
    public static final String golfballs_common_units   = METERS;


    /**
     * Length conversion constants
     */
    public static double[] millimeters_to_meters = new double[] { 0, 0.001, 0 };
    public static double[] meters_to_millimeters = new double[] { 0, 1000, 0 };
    public static double[] centimeters_to_meters = new double[] { 0, 0.01, 0 };
    public static double[] meters_to_centimeters = new double[] { 0, 100, 0 };
    public static double[] kilometers_to_meters  = new double[] { 0, 1000, 0 };
    public static double[] meters_to_kilometers  = new double[] { 0, 0.001, 0 };
    public static double[] feet_to_meters        = new double[] { 0, 0.3048, 0 };
    public static double[] meters_to_feet        = new double[] { 0, 1.0 / 0.3048, 0 };
    public static double[] inches_to_meters      = new double[] { 0, 0.0254, 0 };
    public static double[] meters_to_inches      = new double[] { 0, 39.3785, 0 };
    public static double[] miles_to_meters       = new double[] { 0, 1609.344, 0 };
    public static double[] meters_to_miles       = new double[] { 0, 1.0 / 1609.344, 0 };
    public static double[] nautical_miles_to_meters = new double[] { 0, 1852, 0 };
    public static double[] meters_to_nautical_miles = new double[] { 0, 1.0 / 1852.0, 0 };
    public static double[] yards_to_meters       = new double[] { 0, 0.9142, 0 };
    public static double[] meters_to_yards       = new double[] { 0, 1.0938, 0 };
    public static double[] golfballs_to_meters   = new double[] { 0, 0.042672, 0 };
    public static double[] meters_to_golfballs   = new double[] { 0, 23.43457, 0 };
    public static double[] meters_to_meters      = new double[] { 0, 1, 0 };


    /**
     * Temperature constant strings
     */
    public static final String CELSIUS    = "celsius";
    public static final String FAHRENHEIT = "fahrenheit";
    public static final String KELVIN     = "kelvin";
    public static final String RANKINE    = "rankine";


    /**
     * Temperature common units
     */
    public static final String celsius_common_units    = CELSIUS;
    public static final String fahrenheit_common_units = CELSIUS;
    public static final String kelvin_common_units     = CELSIUS;
    public static final String rankine_common_units    = CELSIUS;


    /**
     * Temperature conversion constants
     */
    public static double[] fahrenheit_to_celsius = new double[] { -32.0, 5.0/9.0, 0 };
    public static double[] celsius_to_fahrenheit = new double[] { 0, 9.0/5.0, 32 };
    public static double[] kelvin_to_celsius     = new double[] { -273.15, 1, 0 };
    public static double[] celsius_to_kelvin     = new double[] { 273.15, 1, 0 };
    public static double[] rankine_to_celsius    = new double[] { -491.67, 5.0/9.0, 0 };
    public static double[] celsius_to_rankine    = new double[] { 0, 9.0/5.0, 491.67 };
    public static double[] celsius_to_celsius    = new double[] { 0, 1, 0 };


    /**
     *  Mass constant strings
     */
    public static final String MILLIGRAMS = "milligrams";
    public static final String GRAMS      = "grams";
    public static final String KILOGRAMS  = "kilograms";
    public static final String SLUGS      = "slugs";
    public static final String POUNDS     = "pounds";


    /**
     *  Mass common units
     */
    public static final String milligrams_common_units = GRAMS;
    public static final String grams_common_units = GRAMS;
    public static final String kilograms_common_units = GRAMS;
    public static final String slugs_common_units = GRAMS;
    public static final String pounds_common_units = GRAMS;


    /**
     *  Mass conversion constants.
     */
    public static double[] milligrams_to_grams = new double[] { 0.0, 1.0 / 1000.0, 0.0 };
    public static double[] grams_to_milligrams = new double[] { 0.0, 1000.0, 0.0 };
    public static double[] kilograms_to_grams = new double[] { 0.0, 1000.0, 0.0 };
    public static double[] grams_to_kilograms = new double[] { 0.0, 1.0 / 1000.0, 0.0 };
    public static double[] grams_to_slugs = new double[] { 0.0, 1.0 / 14593.9, 0.0 };
    public static double[] slugs_to_grams = new double[] { 0.0, 14593.9, 0.0 };
    public static double[] grams_to_pounds = new double[] { 0.0, 0.002205, 0.0 };
    public static double[] pounds_to_grams = new double[] { 0.0, 1.0 / 0.002205, 0.0 };
    public static double[] grams_to_grams = new double[] { 0.0, 1.0, 0.0 };


    /**
     * Angle/direction constant strings
     */
    public static final String RADIANS = "radians";
    public static final String DEGREES = "degrees";
    public static final String MILS    = "mils";


    /**
     * Angle/direction common units
     */
    public static final String radians_common_units = RADIANS;
    public static final String degrees_common_units = RADIANS;
    public static final String mils_common_units    = RADIANS;

    /**
     * Angle/direction conversion constants
     */
    public static final double[] radians_to_degrees = new double[] { 0.0, 180.0 / Math.PI, 0.0 };
    public static final double[] degrees_to_radians = new double[] { 0.0, Math.PI / 180.0, 0.0 };
    public static final double[] radians_to_mils    = new double[] { 0.0, 3200.0 / Math.PI, 0.0 };
    public static final double[] mils_to_radians    = new double[] { 0.0, Math.PI / 3200.0, 0.0 };
    public static final double[] radians_to_radians = new double[] { 0.0, 1.0, 0.0 };

    /**
     *  Radiation constant strings
     */
    public static final String LANGLEYS_PER_MINUTE = "langleys_per_minute";
    public static final String WATTS_PER_METER_SQUARED = "watts_per_meter_squared";

    /**
     *  Radiation common units
     */
    public static final String langleys_per_minute_common_units = WATTS_PER_METER_SQUARED;
    public static final String watts_per_meter_squared_common_units = WATTS_PER_METER_SQUARED;

    /**
     *  Radiation conversion constants.
     */
    public static double[] langleys_per_minute_to_watts_per_meter_squared = new double[] { 0.0, 697.3d, 0.0 };
    public static double[] watts_per_meter_squared_to_watts_per_meter_squared = new double[] { 0.0, 1.0, 0.0 };
    public static double[] watts_per_meter_squared_to_langleys_per_minute = new double[] { 0.0, 1 / 697.3d, 0.0 };


    /**
     * List all of the available units for each category
     */
    public static final String[] TIME_UNITS = new String[] { SECOND, MINUTE, HOUR, DAY, WEEK, YEAR, DECADE, CENTURY, MILLENIUM };
    public static final String[] PRESSURE_UNITS = new String[] { MILLIBARS, BARS, PASCALS, HECTOPASCALS, POUNDS_PER_SQUARE_INCH, MILLIMETERS_MERCURY, INCHES_MERCURY };
    public static final String[] SPEED_UNITS = new String[] { METERS_PER_SECOND, MILES_PER_HOUR, KILOMETERS_PER_HOUR, KNOTS, MACH, LIGHTSPEED };
    public static final String[] LENGTH_UNITS = new String[] { MILLIMETERS, CENTIMETERS, METERS, KILOMETERS, FEET, INCHES, MILES, NAUTICAL_MILES, YARDS, GOLF_BALLS };
    public static final String[] TEMPERATURE_UNITS = new String[] { CELSIUS, FAHRENHEIT, KELVIN, RANKINE };
    public static final String[] MASS_UNITS = new String[] { MILLIGRAMS, GRAMS, KILOGRAMS, SLUGS, POUNDS };
    public static final String[] ANGLE_UNITS = new String[] { DEGREES, RADIANS, MILS };
    public static final String[] RADIATION_UNITS = new String[] { LANGLEYS_PER_MINUTE, WATTS_PER_METER_SQUARED };


    public static Map<String,String> _humanReadableUnitMap = new HashMap();
    public static Map<String,String> _htmlFormattedUnitMap = new HashMap();
    static
    {
      _humanReadableUnitMap.put( SECOND, "Seconds" );
      _humanReadableUnitMap.put( MINUTE, "Minutes" );
      _humanReadableUnitMap.put( HOUR, "Hours" );
      _humanReadableUnitMap.put( DAY, "Days" );
      _humanReadableUnitMap.put( WEEK, "Weeks" );
      _humanReadableUnitMap.put( YEAR, "Years" );
      _humanReadableUnitMap.put( DECADE, "Decades" );
      _humanReadableUnitMap.put( CENTURY, "Centuries" );
      _humanReadableUnitMap.put( MILLENIUM, "Millennia" );
      _humanReadableUnitMap.put( BARS, "b" );
      _humanReadableUnitMap.put( MILLIBARS, "mb" );
      _humanReadableUnitMap.put( PASCALS, "Pa" );
      _humanReadableUnitMap.put( HECTOPASCALS, "hPa" );
      _humanReadableUnitMap.put( POUNDS_PER_SQUARE_INCH, "PSI" );
      _humanReadableUnitMap.put( MILLIMETERS_MERCURY, "mm Hg" );
      _humanReadableUnitMap.put( INCHES_MERCURY, "in Hg" );
      _humanReadableUnitMap.put( METERS_PER_SECOND, "m/s" );
      _humanReadableUnitMap.put( MILES_PER_HOUR, "mph" );
      _humanReadableUnitMap.put( KILOMETERS_PER_HOUR, "km/h" );
      _humanReadableUnitMap.put( KNOTS, "knots" );
      _humanReadableUnitMap.put( MACH, "mach" );
      _humanReadableUnitMap.put( LIGHTSPEED, "lightspeed" );
      _humanReadableUnitMap.put( MILLIMETERS, "mm" );
      _humanReadableUnitMap.put( CENTIMETERS, "cm" );
      _humanReadableUnitMap.put( METERS, "m" );
      _humanReadableUnitMap.put( KILOMETERS, "km" );
      _humanReadableUnitMap.put( FEET, "ft" );
      _humanReadableUnitMap.put( INCHES, "in" );
      _humanReadableUnitMap.put( MILES, "mi" );
      _humanReadableUnitMap.put( NAUTICAL_MILES, "nm" );
      _humanReadableUnitMap.put( YARDS, "yds" );
      _humanReadableUnitMap.put( GOLF_BALLS, "Golf Balls" );
      _humanReadableUnitMap.put( CELSIUS, "deg C" );
      _humanReadableUnitMap.put( FAHRENHEIT, "deg F" );
      _humanReadableUnitMap.put( KELVIN, "deg K" );
      _humanReadableUnitMap.put( RANKINE, "deg R" );
      _humanReadableUnitMap.put( MILLIGRAMS, "mg" );
      _humanReadableUnitMap.put( GRAMS, "g" );
      _humanReadableUnitMap.put( KILOGRAMS, "kg" );
      _humanReadableUnitMap.put( SLUGS, "Slugs" );
      _humanReadableUnitMap.put( POUNDS, "Pounds" );
      _humanReadableUnitMap.put( RADIANS, "Radians" );
      _humanReadableUnitMap.put( DEGREES, "Degrees" );
      _humanReadableUnitMap.put( MILS, "Mils" );
      _humanReadableUnitMap.put( LANGLEYS_PER_MINUTE, "Lg/min" );
      _humanReadableUnitMap.put( WATTS_PER_METER_SQUARED, "w/m^2" );
      _humanReadableUnitMap.put( "percent", "%" );

      _htmlFormattedUnitMap.put( SECOND, "Seconds" );
      _htmlFormattedUnitMap.put( MINUTE, "Minutes" );
      _htmlFormattedUnitMap.put( HOUR, "Hours" );
      _htmlFormattedUnitMap.put( DAY, "Days" );
      _htmlFormattedUnitMap.put( WEEK, "Weeks" );
      _htmlFormattedUnitMap.put( YEAR, "Years" );
      _htmlFormattedUnitMap.put( DECADE, "Decades" );
      _htmlFormattedUnitMap.put( CENTURY, "Centuries" );
      _htmlFormattedUnitMap.put( MILLENIUM, "Millennia" );
      _htmlFormattedUnitMap.put( BARS, "b" );
      _htmlFormattedUnitMap.put( MILLIBARS, "mb" );
      _htmlFormattedUnitMap.put( PASCALS, "Pa" );
      _htmlFormattedUnitMap.put( HECTOPASCALS, "hPa" );
      _htmlFormattedUnitMap.put( POUNDS_PER_SQUARE_INCH, "PSI" );
      _htmlFormattedUnitMap.put( MILLIMETERS_MERCURY, "mm Hg" );
      _htmlFormattedUnitMap.put( INCHES_MERCURY, "in Hg" );
      _htmlFormattedUnitMap.put( METERS_PER_SECOND, "m/s" );
      _htmlFormattedUnitMap.put( MILES_PER_HOUR, "mph" );
      _htmlFormattedUnitMap.put( KILOMETERS_PER_HOUR, "km/h" );
      _htmlFormattedUnitMap.put( KNOTS, "knots" );
      _htmlFormattedUnitMap.put( MACH, "mach" );
      _htmlFormattedUnitMap.put( LIGHTSPEED, "lightspeed" );
      _htmlFormattedUnitMap.put( MILLIMETERS, "mm" );
      _htmlFormattedUnitMap.put( CENTIMETERS, "cm" );
      _htmlFormattedUnitMap.put( METERS, "m" );
      _htmlFormattedUnitMap.put( KILOMETERS, "km" );
      _htmlFormattedUnitMap.put( FEET, "ft" );
      _htmlFormattedUnitMap.put( INCHES, "in" );
      _htmlFormattedUnitMap.put( MILES, "mi" );
      _htmlFormattedUnitMap.put( NAUTICAL_MILES, "nm" );
      _htmlFormattedUnitMap.put( YARDS, "yds" );
      _htmlFormattedUnitMap.put( GOLF_BALLS, "Golf Balls" );
      _htmlFormattedUnitMap.put( CELSIUS, "&deg;C" );
      _htmlFormattedUnitMap.put( FAHRENHEIT, "&deg;F" );
      _htmlFormattedUnitMap.put( KELVIN, "&deg;K" );
      _htmlFormattedUnitMap.put( RANKINE, "&deg;R" );
      _htmlFormattedUnitMap.put( MILLIGRAMS, "mg" );
      _htmlFormattedUnitMap.put( GRAMS, "g" );
      _htmlFormattedUnitMap.put( KILOGRAMS, "kg" );
      _htmlFormattedUnitMap.put( SLUGS, "slugs" );
      _htmlFormattedUnitMap.put( POUNDS, "pounds" );
      _htmlFormattedUnitMap.put( RADIANS, "Radians" );
      _htmlFormattedUnitMap.put( DEGREES, "&deg;" );
      _htmlFormattedUnitMap.put( MILS, "Mils" );
      _htmlFormattedUnitMap.put( LANGLEYS_PER_MINUTE, "Lg/min" );
      _htmlFormattedUnitMap.put( WATTS_PER_METER_SQUARED, "w/m<SUP>2</SUP>" );
      _htmlFormattedUnitMap.put( "percent", "%" );
    }
    public static String getHTMLFormattedUnits( String units )
    {
      return (String) _htmlFormattedUnitMap.get( units );
    }
    public static String getHumanReadableUnits( String units )
    {
      return (String) _humanReadableUnitMap.get( units );
    }


    /**
     * Create a unit converter with these conversion factors
     *
     * @param toFactor The conversion factor to get to the common units
     * @param fromFactor The conversion factor to get from the common units
     */
    private StaticUnitConverter(double[] toFactor, double[] fromFactor)
    {
      this.toFactor   = toFactor;
      this.fromFactor = fromFactor;
    }


    /**
     * The factory method to make an instance of this class
     *
     * @param fromUnits The units of the current data
     * @param toUnits The desired units of the data
     * @return A unit converter upon success, or null upon failure.  A failure will
     *         occur if the unit converter does not know how to convert between the
     *         given units.
     */
    public static StaticUnitConverter makeConverter(String fromUnits, String toUnits)
    {
      try
      {
        String   commonUnits = (String) StaticUnitConverter.class.getField(fromUnits + "_common_units").get(null);
        double[] toFactor    = (double[]) StaticUnitConverter.class.getField(fromUnits + "_to_" + commonUnits).get(null);
        double[] fromFactor  = (double[]) StaticUnitConverter.class.getField(commonUnits + "_to_" + toUnits).get(null);

        StaticUnitConverter converter = new StaticUnitConverter(toFactor, fromFactor);
        converter.fromUnits = fromUnits;
        converter.toUnits = toUnits;
        return converter;
      }
      catch(Throwable t)
      {
        Log.error( "Could not make StaticUnitConverter: " + fromUnits + " to " + toUnits, t );
        return null;
      }
    }

    /**
     *  Get the units to convert from.
     */
    public String getFromUnits()
    {
      return fromUnits;
    }

    /**
     *  Get the units to covert to.
     */
    public String getToUnits()
    {
      return toUnits;
    }

    /**
     *  Set the bad data value.
     */
    public void setBadDataValue( double badDataValue )
    {
      this.badDataValue = badDataValue;
    }

    public Object convert( Object data, double badDataValue )
    {
      setBadDataValue( badDataValue );
      return convert( data );
    }

    /**
     *  Convert some data.
     */
    public Object convert( Object data )
    {
      Object newData = null;

      if( data instanceof double[] )
      {
        newData = convert( (double[])data );
      }
      if( data instanceof double[][] )
      {
        newData = convert( (double[][])data );
      }
      if( data instanceof double[][][] )
      {
        newData = convert( (double[][][])data );
      }
      if( data instanceof float[] )
      {
        newData = convert( (float[])data );
      }
      if( data instanceof int[] )
      {
        newData = convert( (int[])data );
      }
      if( data instanceof int[][] )
      {
        newData = convert( (int[][])data );
      }
      if( data instanceof int[][][] )
      {
        newData = convert( (int[][][])data );
      }
      return newData;
    }

    /**
     * Convert a single double value
     *
     * @param value The value to convert
     * @return The equivalent of value in different units
     */
    public double convert( double value )
    {
      if( value == badDataValue )
      {
        return value;
      }
      double common = blindlyConvert( value, toFactor );
      return blindlyConvert( common, fromFactor );
    }

    /**
     * Convert a single integer value
     *
     * @param value The value to convert
     * @return The equivalent of value in different units
     */
    public int convert( int value )
    {
      double dValue = (double)value;
      if( dValue == badDataValue )
      {
        return value;
      }
      double common = blindlyConvert( dValue, toFactor );
      return (int)blindlyConvert( common, fromFactor );
    }

    /**
     * Convert an array of doubles
     *
     * @param value The array to convert
     * @return The equivalent of value in different units
     */
    public double[] convert(double[] values)
    {
      int I = values.length;
      double[] convertedValues = new double[I];

      for(int i=0; i < I; i++)
      {
        if( values[i] == badDataValue )
        {
          convertedValues[i] = badDataValue;
        }
        else
        {
          double common = blindlyConvert(values[i], toFactor);
          convertedValues[i] = blindlyConvert(common, fromFactor);
        }
      }

      return convertedValues;
    }

    /**
     * Convert an array of floats
     *
     * @param value The array to convert
     * @return The equivalent of value in different units
     */
    public float[] convert(float[] values)
    {
      int I = values.length;
      float[] convertedValues = new float[I];

      for(int i=0; i < I; i++)
      {
        if( values[i] == badDataValue )
        {
          convertedValues[i] = (float)badDataValue;
        }
        else
        {
          float common = (float)blindlyConvert(values[i], toFactor);
          convertedValues[i] = (float)blindlyConvert(common, fromFactor);
        }
      }

      return convertedValues;
    }


    /**
     * Convert an array of integers
     *
     * @param value The array to convert
     * @return The equivalent of value in different units
     */
    public int[] convert(int[] values)
    {
      int I = values.length;
      int[] convertedValues = new int[I];

      for(int i=0; i < I; i++)
      {
        double dValue = (double)values[i];
        if( dValue == badDataValue )
        {
          convertedValues[i] = values[i];
        }
        else
        {
          double common = blindlyConvert(dValue, toFactor);
          convertedValues[i] = (int)blindlyConvert(common, fromFactor);
        }
      }

      return convertedValues;
    }


    /**
     * Convert a 2-d array of doubles
     *
     * @param value The array to convert
     * @return The equivalent of value in different units
     */
    public double[][] convert( double[][] values )
    {
      int I = values.length;
      if( I > 0 )
      {
        int J = values[ I - 1 ].length;
        double[][] convertedValues = new double[ I ][ J ];

        for( int j = 0; j < J; j++ )
        {
          for( int i = 0; i < I; i++ )
          {
            if( values[i][j] == badDataValue )
            {
              convertedValues[i][j] = badDataValue;
            }
            else
            {
              double common = blindlyConvert( values[i][j], toFactor );
              convertedValues[i][j] = blindlyConvert( common, fromFactor );
            }
          }
        }
        values = convertedValues;
      }
      return values;
    }

    /**
     * Convert a 2-d array of integers
     *
     * @param value The array to convert
     * @return The equivalent of value in different units
     */
    public int[][] convert( int[][] values )
    {
      int I = values.length;
      if( I > 0 )
      {
        int J = values[ I - 1 ].length;
        int[][] convertedValues = new int[ I ][ J ];

        for( int j = 0; j < J; j++ )
        {
          for( int i = 0; i < I; i++ )
          {
            double dValue = values[i][j];
            if( dValue == badDataValue )
            {
              convertedValues[i][j] = values[i][j];
            }
            else
            {
              double common = blindlyConvert( dValue, toFactor );
              convertedValues[i][j] = (int)blindlyConvert( common, fromFactor );
            }
          }
        }
        values = convertedValues;
      }

      return values;
    }


    /**
     * Convert a 3-d array of doubles
     *
     * @param value The array to convert
     * @return The equivalent of value in different units
     */
    public double[][][] convert(double[][][] values)
    {
      int I = values.length;
      if( I > 0 )
      {
        int J = values[I-1].length;
        if( J > 0 )
        {
          int K = values[I-1][J-1].length;
          double[][][] convertedValues = new double[I][J][K];

          for(int k=0; k < K; k++)
          {
            for(int j=0; j < J; j++)
            {
              for(int i=0; i < I; i++)
              {
                if( values[i][j][k] == badDataValue )
                {
                  convertedValues[i][j][k] = badDataValue;
                }
                else
                {
                  double common = blindlyConvert(values[i][j][k], toFactor);
                  convertedValues[i][j][k] = blindlyConvert(common, fromFactor);
                }
              }
            }
          }
          values = convertedValues;
        }
      }

      return values;
    }


    /**
     * Convert a 4-d array of doubles
     *
     * @param value The array to convert
     * @return The equivalent of value in different units
     */
    public double[][][][] convert( double[][][][] data )
    {
      double[][][][] convertedData = new double[ data.length ][][][];

      for( int i = 0; i < data.length; i++ )
      {
        convertedData[i] = new double[ data[i].length ][][];

        for( int j = 0; j < data[i].length; j++ )
        {
          convertedData[i][j] = new double[ data[i][j].length ][];

          for( int k = 0; k < data[i][j].length; k++ )
          {
            convertedData[i][j][k] = new double[ data[i][j][k].length ];

            for( int t = 0; t < data[i][j][k].length; t++ )
            {
              if( data[i][j][k][t] == badDataValue )
              {
                convertedData[i][j][k][t] = badDataValue;
              }
              else
              {
                convertedData[i][j][k][t] = this.convert( data[i][j][k][t] );
              }
            }
          }
        }
      }

      return convertedData;
    }


    /**
     * Convert a 3-d array of integer
     *
     * @param value The array to convert
     * @return The equivalent of value in different units
     */
    public int[][][] convert(int[][][] values)
    {
      int I = values.length;
      if( I > 0 )
      {
        int J = values[I-1].length;
        if( J > 0 )
        {
          int K = values[I-1][J-1].length;
          int[][][] convertedValues = new int[I][J][K];

          for(int k=0; k < K; k++)
          {
            for(int j=0; j < J; j++)
            {
              for(int i=0; i < I; i++)
              {
                double dValue = (double)values[i][j][k];
                if( dValue == badDataValue )
                {
                  convertedValues[i][j][k] = values[i][j][k];
                }
                else
                {
                  double common = blindlyConvert(dValue, toFactor);
                  convertedValues[i][j][k] = (int)blindlyConvert(common, fromFactor);
                }
              }
            }
          }
          values = convertedValues;
        }
      }

      return values;
    }


    /**
     * Convert the value with the conversion factor
     *
     * @param value The value to convert
     * @param factors The conversion factors
     * @return The converted value
     */
    private static double blindlyConvert(double value, double[] factors)
    {
      return (value + factors[0]) * factors[1] + factors[2];
    }


    /**
     * Test the functionality of this class.
     *
     * @param args Has no effect
     */
    public static void main( String[] args )
    {
        if(args.length != 3)
        {
            System.out.println("Usage:\n  java edu.ucar.rap.util.StaticUnitConverter [value] [from_units] [to_units]");
            System.exit(0);
        }

        StaticUnitConverter uc = makeConverter(args[1], args[2]);
        double        v  = Double.parseDouble(args[0]);
        System.out.println( v + " " + args[1] + " == " + uc.convert(v) + " " + args[2] );
    }
}


