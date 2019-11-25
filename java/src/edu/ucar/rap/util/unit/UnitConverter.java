// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:45:53 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.unit;

import java.util.List;
import java.util.logging.Logger;

/**
 * Given a 'from' Unit or Conversion, and a 'to' Unit or Conversion,
 * this class allows values to be converted in either direction.
 * For instance, given a Newtons as the 'from' Unit and Pounds as
 * the 'to' Unit, this class allows a value in Newtons to be converted
 * to Pounds, and a value in Pounds to be converted to Newtons.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class UnitConverter
{
  private static final Logger _log = Logger.getLogger( UnitConverter.class.getName() );

  private Conversion _concatenatedConversion;

  /**
   * Returns the multiplier 'x' in the conversion y = mx + b,
   * or Double.NaN if the conversion is not of that form.
   * @return double
   */
  public double getMultiplier()
  {
    double ret = Double.NaN;

    try
    {
      ret = _concatenatedConversion.getMultiplier();
    }
    catch( Exception exc )
    {
      _log.warning( exc.getMessage() );
    }

    return ret;
  }

  /**
   * Returns the addend 'b' in the conversion y = mx + b,
   * or Double.NaN if the conversion is not of that form.
   * @return double
   */
  public double getAddend()
  {
    double ret = Double.NaN;

    try
    {
      ret = _concatenatedConversion.getAddend();
    }
    catch( Exception exc )
    {
      _log.warning( exc.getMessage() );
    }

    return ret;
  }

  /**
   * Returns a new UnitConverter which can perform conversion between
   * the 'from' and the 'to' Units.
   *
   * @param from Unit
   * @param to Unit
   * @return UnitConverter
   */
  public static UnitConverter createConverter( Unit from, Unit to )
  throws ConversionException
  {
    if( !from.getUnitType().equals( to.getUnitType() ) )
    {
      /*** Altitude conversions: pressure <--> distance ***/
      List altitudeTypes = java.util.Arrays.asList( UnitCategory.ALTITUDE.getTypes() );
      if( altitudeTypes.contains( from.getUnitType() ) &&
          altitudeTypes.contains( to.getUnitType() )
        )
      {
        return new AltitudeUnitConverter( from, to );
      }
      else
        throw new ConversionException( "UnitConverter.createConverter: cannot convert Unit "+
                                       from.getSymbol()+" to Unit "+to.getSymbol() );
    }

    return new UnitConverter( from, to );
  }

  protected UnitConverter( Unit from, Unit to )
  throws ConversionException
  {
    _concatenatedConversion = generateConversion( from, to );
  }

  /**
   * Convert the submitted value to the returned value.
   *
   * @param value to convert
   * @return result of conversion
   */
  public double convert( double value )
  {
    return _concatenatedConversion.convert(value);
  }

  /**
   * Convert the submitted values to the returned values.
   *
   * @param values to convert
   * @return results of conversion
   */
  public double[] convert( double[] values )
  {
    return _concatenatedConversion.convert(values);
  }

  /**
   * Unconvert the submitted value to the returned value.
   * For instance, if the 'from' Conversion is defined as Newtons
   * and the 'to' Conversion is defined as Pounds, then unconversion
   * converts this value from Pounds to Newtons rather than from
   * Newtons to Pounds.
   *
   * @param value to convert
   * @return result of conversion
   */
  public double unconvert( double value )
  {
    return _concatenatedConversion.unconvert(value);
  }

  /**
   * Unconvert the submitted values to the returned value.
   * For instance, if the 'from' Conversion is defined as Newtons
   * and the 'to' Conversion is defined as Pounds, then unconversion
   * converts this value from Pounds to Newtons rather than from
   * Newtons to Pounds.
   *
   * @param values to convert
   * @return results of conversion
   */
  public double[] unconvert( double[] values )
  {
    return _concatenatedConversion.unconvert(values);
  }

  protected Conversion generateConversion( Unit from, Unit to )
  throws ConversionException
  {
    // Get a clones of from and to Conversions
    Conversion fromClone = (Conversion) from.getConversion().clone();
    Conversion toClone   = (Conversion) to.getConversion().clone();

    // Invert the fromClone: we want to convert from Unit to base, not from
    // base to Unit (e.g. we want to convert from km to m, not from m to km).
    fromClone.invert();

    // The concatenation will perform the (inverted) 'from'
    // conversion first, and then the 'to' conversion.
    toClone.concat( fromClone );

    return toClone;
  }
}


