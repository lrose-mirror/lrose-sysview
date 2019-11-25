// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:45:50 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.unit;

/**
 * Defines behaviors for objects which can convert units.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public interface Conversion
{
  /**
   * Clone the object
   *
   * @return clone
   */
  public Object clone();

  /**
   * Returns the multiplier used in this conversion;
   * throws an Exception if multiplication cannot be applied.
   * @return double
   * @throws Exception
   */
  public double getMultiplier() throws Exception;

  /**
   * Returns the addend used in this conversion;
   * throws an Exception if adding cannot be applied.
   * @return double
   * @throws Exception
   */
  public double getAddend() throws Exception;

  /**
   * Concatenate this Conversion C with the submitted Conversion C' to yield C'', such that
   * C''.convert(p) = C.convert( C'.convert(p) ).
   */
  public void concat(Conversion c) throws ConversionException;

  /**
   * Divide this Conversion C by the submitted Conversion C' to yield C'', such that
   * C''.convert(p) = [INVERSE-C'].convert( C.convert(p) )
   */
  public void dividedBy(Conversion c) throws ConversionException;

  /**
   * Divide this Conversion C by the submitted number n to yield C'', such that
   * C''.convert(p) = C.convert(p) / n
   */
  public void dividedBy(double d) throws ConversionException;

  /**
   * Subtract the submitted Conversion C' from this Conversion C to yield C'', such that
   * C''.convert(p) = C.convert(p) - C'.convert(p)
   */
  public void minus(Conversion c) throws ConversionException;

  /**
   * Subtract the submitted number n from this Conversion C to yield C'', such that
   * C''.convert(p) = C.convert(p) - n
   */
  public void minus(double d) throws ConversionException;

  /**
   * Add the submitted Conversion C' to this Conversion C to yield C'', such that
   * C''.convert(p) = C.convert(p) + C'.convert(p)
   */
  public void plus(Conversion c) throws ConversionException;

  /**
   * Add the submitted number n to this Conversion C to yield C'', such that
   * C''.convert(p) = C.convert(p) + n
   */
  public void plus(double d) throws ConversionException;

  /**
   * Multiply this Conversion C by the submitted Conversion C' to yield C'', such that
   * C''.convert(p) = C'.convert( C.convert(p) )
   */
  public void times(Conversion c) throws ConversionException;

  /**
   * Multiply this Conversion C by the submitted number n to yield C'', such that
   * C''.convert(p) = C.convert(p) * n
   */
  public void times(double d) throws ConversionException;

  /**
   * Convert the submitted number by applying this Conversion
   *
   * @param value
   * @return result
   */
  public double convert( double value );

  /**
   * Convert all submitted numbers by applying this Conversion
   *
   * @param value[]
   * @return result[]
   */
  public double[] convert( double[] values );

  /**
   * Unconvert the submitted number by applying the inverse of this Conversion
   *
   * @param value
   * @return result
   */
  public double unconvert( double value );

  /**
   * Unconvert all submitted numbers by applying the inverse of this Conversion
   *
   * @param value[]
   * @return result[]
   */
  public double[] unconvert( double[] values );

  /**
   *  Returns true if this Conversion performs linear conversions.
   *
   *  @return true if this Conversion performs linear conversions, false otherwise
   */
  public boolean isLinear();

  /**
   * Inverts this Conversion such that the inverse Conversion C' of this Conversion C maps coordinates
   * transformed by C back to their original coordinates: C'.convert(C.convert(p)) = p = C.convert(C'.convert(p)).
   */
  public void invert() throws ConversionException;

  /**
  *  Returns true if the submitted Conversion is an inverse of this Conversion.  Conversion C' is the
  *  inverse of Conversion C if C'.convert(C.convert(p)) = p = C.convert(C'.convert(p)).
  *
  *  @return true if submitted Conversion is the inverse of this one, false otherwise
  */
  boolean isInverse(Conversion other);
}


