// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:46:8 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.unit;

/**
 * Converts between distance and pressure values, and vice versa.
 *
 * @author margolis@ucar.edu
 */
public class AltitudeConversion extends AffineConversion
{
  // IcaoStdAtmos contains pressure-to-distance (and vice-versa) conversion algorithms
  private IcaoStdAtmos _icaoConverter = new IcaoStdAtmos();

  private Conversion _fromConversion;
  private Conversion _toConversion;

  // Distance-to-pressure conversion, or vice-versa?
  private boolean _distanceToPressure = true;

  /**
   * The first arg is an inverted "from" conversion:  it will convert from the original Unit
   * to the relevant base Unit.  The second arg is a "to" conversion: it will convert from the
   * relevant base Unit to the target Unit.  The final arg indicates conversion direction: from
   * distance to pressure (true) or from pressure to distance (false).  The AltitudeConversion
   * class will insert the appropriate "type" conversion (distance to pressure or vice versa)
   * between the "from" and "to" conversions.
   * <p/>
   * The base Unit for distance is meters: "m". The base Unit for pressure is Pascals: "kg/(m * s^2)".
   *
   * <pre>
   *   fromConversion        toConversion
   *   (orig to base)      (base to target)  distanceToPressure
   *   --------------      ----------------  ------------------
   *   "km" to "m"         "mb" to "Pa"      true
   *   "Pa" to "mb"        "m" to "km"       false
   * </pre>
   *
   * @param fromConversion AffineConversion
   * @param toConversion AffineConversion
   * @param distanceToPressure boolean
   */
  public AltitudeConversion( Conversion fromConversion, Conversion toConversion, boolean distanceToPressure )
  {
    super();

    _fromConversion = fromConversion;
    _toConversion = toConversion;
    _distanceToPressure = distanceToPressure;
  }

  public double getMultiplier() throws Exception
  {
    throw new Exception( "AltitudeUnitConverter.AltitudeConversion.getMultiplier(): this converter does "+
                         "not apply conversions of the form y = m*(multiplier) + b; no multiplier available." );
  }
  public double getAddend() throws Exception
  {
    throw new Exception( "AltitudeUnitConverter.AltitudeConversion.getAddend(): this converter does "+
                         "not apply conversions of the form y = mx + (addend); no addend available." );
  }

  public double convert( double value )
  {
    // Original value to base value
    value = _fromConversion.convert( value );

    // Base value to base value of different type
    // (distance -> pressure or pressure -> distance)
    if( _distanceToPressure )
      value = _icaoConverter.ht2pascals( value );
    else
      value = _icaoConverter.pascals2ht( value );

    // New base value to final value
    value = _toConversion.convert( value );

    return value;
  }

  public double unconvert( double value )
  {
    // UNCONVERT: do the 'to' conversion first
    value = _toConversion.unconvert( value );

    // Base value to base value of different type
    // (distance -> pressure or pressure -> distance)
    if( _distanceToPressure )
      value = _icaoConverter.pascals2ht( value ); // UNCONVERT
    else
      value = _icaoConverter.ht2pascals( value ); // UNCONVERT

    // UNCONVERT: do the 'from' conversion last
    value = _fromConversion.unconvert( value );

    return value;
  }
}


