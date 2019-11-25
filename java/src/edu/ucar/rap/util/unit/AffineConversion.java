// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:45:56 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.unit;

import java.awt.geom.*;

import java.util.logging.Logger;

import edu.ucar.rap.util.log.RapLogLevel;

/**
 * Facilitates conversion of data values from one unit to another, using matrices.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class AffineConversion implements Conversion, java.io.Serializable
{
  private static final Logger _log = Logger.getLogger( AffineConversion.class.getName(  ) );

  /**
   * The AffineTransform representing the concatenation of all transforms
   * to be performed by this AffineConversion, in order.
   */
  private AffineTransform _tx = new AffineTransform();

  /**
   * The AffineTransform representing the inverse of the concatenation of
   * all transforms to be performed by this AffineConversion, in order.
   */
  private AffineTransform _inverseTx = null;

  /**
   * Constructs an AffineConversion containing an identity AffineTransform
   */
  public AffineConversion()
  {
        setToIdentity();
  }

  /**
   * Constructs an AffineConversion which will transform data according to the following equation:
   * <pre>
   * targetValue = ( multiplier * sourceValue ) + addend
   * </pre>
   *
   * @param multiplier : 'm' in the equation y = mx + a
   * @param addend : 'a' in the equation y = mx + a
   */
  public AffineConversion( double multiplier, double addend )
  {
    setTransform( new AffineTransform(multiplier, 0, 0, 1, addend, 0) );
  }

  /**
   * Constructor which creates a copy of the submitted AffineConversion
   *
   * @param copy : AffineConversion to copy
   */
  public AffineConversion(AffineConversion copy)
  {
    setTransform( (AffineTransform) copy.getTransform().clone() );
  }

  private void concat(AffineTransform nextTx)
  {
    getTransform().concatenate( nextTx );
    setInverseTransform();
  }

  public double getMultiplier() throws Exception
  {
    return getTransform().getScaleX();
  }

  /**
   * Returns the addend used in this conversion;
   * throws an Exception if adding cannot be applied.
   * @return double
   * @throws Exception
   */
  public double getAddend() throws Exception
  {
    return getTransform().getTranslateX();
  }

  /**
   * Concatenates the AffineTransform in the submitted AffineConversion onto the AffineTransform
   * in the existing AffineConversion. Given this conversion C with equation q = ms + a, and the
   * submitted conversion C' with the equation r = m's' + a', C.concat(C') will yield:
   * <pre>
   * q = m*(m's' + a') + a
   *
   * ... or:
   *
   * q = (m * m')s' + ((m * a') + a)
   * </pre>
   */
  public void concat(Conversion nextConversion)
  throws ConversionException
  {
    if(! (nextConversion instanceof AffineConversion) )
    {
      throw new ConversionException("Conversion to be concatenated is not an AffineConversion.");
    }

    concat( (AffineTransform) ( (AffineConversion)nextConversion ).getTransform().clone() );
  }

  /**
   * Multiplies this AffineConversion by the submitted AffineConversion. This can only be
   * performed if this or the other AffineConversion has no translation.
   * Multiplying Conversions is NOT the same as concatenation.  Given this conversion C
   * with equation q = ms + a, and the submitted conversion C' with the equation r = m's,
   * C.multiply(C') will yield:
   * <pre>
   * q = (ms + a) * (m's) = m' * (ms + a) = m'*(ms) + m'*(a)
   * </pre>
   * @param other
   */
  public void times(Conversion other)
  throws ConversionException
  {
    if(! (other instanceof AffineConversion) )
    {
      throw new ConversionException("Conversion to be multiplied is not an AffineConversion.");
    }

    AffineConversion otherConv = (AffineConversion) other;

    double addend = getTransform().getTranslateX();
    double otherAddend = otherConv.getTransform().getTranslateX();

    if( addend > 0 && otherAddend > 0 )
    {
      _log.log( RapLogLevel.DVLPR_WARNING, "AffineConversion.times - Cannot multiply two conversions when each contains a translation");
      throw new ConversionException("AffineConversion.times - Cannot multiply two conversions when each contains a translation");
    }

    // We want to perform [scalar conversion only].concat( [scalar+translation conversion] ).
    if( addend == 0 )
    {
      concat(otherConv);
    }
    else
    {
      AffineConversion newConv = (AffineConversion) otherConv.clone();
      newConv.concat(this);

      setTransform( newConv.getTransform() );
    }
  }

  /**
   * Multiplies this AffineConversion by the submitted number. Given this conversion C
   * with equation q = ms + a, and the submitted number n, C.multiply(n) will yield:
   * <pre>
   * q = n * (ms + a) = n*(ms) + n*(a)
   * </pre>
   * @param d
   */
  public void times(double d)
  throws ConversionException
  {
    times( new AffineConversion(d, 0) );
  }

  /**
   * Divides this AffineConversion by the submitted AffineConversion. This can only be
   * performed if this or the other AffineConversion has no translation.
   * Dividing Conversions is NOT the same as concatenation.  Given this conversion C
   * with equation q = ms + a, and the submitted conversion C' with the equation r = m's,
   * C.dividedBy(C') will yield:
   * <pre>
   * q = (ms + a) / (m's) = (ms + a) / m' = (m/m')s + a/m'
   * </pre>
   * @param other
   */
  public void dividedBy(Conversion other)
  throws ConversionException
  {
    if(! (other instanceof AffineConversion) )
    {
      throw new ConversionException("Conversion to be dividedBy is not an AffineConversion.");
    }

    AffineConversion otherConv = (AffineConversion) other;

    // We can only divide by a Conversion which has only a scalar transform.
    // We can perform (14x-2)/8, but not 8/(14x-2).

    if( otherConv.getTransform().getTranslateX() != 0 )
    {
      _log.log( RapLogLevel.DVLPR_WARNING, "AffineConversion.dividedBy - Cannot divide by a conversion which contains a translation");
      throw new ConversionException("AffineConversion.dividedBy - Cannot divide by a conversion which contains a translation");
    }

    AffineConversion otherClone = (AffineConversion) otherConv.clone();
    otherClone.invert();

    times( otherClone );
  }

  /**
   * Divides this AffineConversion by the submitted number. Given this conversion C
   * with equation q = ms + a, and the submitted number n, C.dividedBy(n) will yield:
   * <pre>
   * q = (ms + a) / n = (ms + a) / n = (m/n)s + a/n
   * </pre>
   * @param d
   */
  public void dividedBy(double d)
  throws ConversionException
  {
    dividedBy( new AffineConversion(d, 0) );
  }

  /**
   * Adds the submitted AffineConversion to this AffineConversion. Given this conversion C
   * with equation q = ms + a, and the submitted Conversion C' with equation q = m's + a',
   * C.plus(C') will yield:
   * <pre>
   * q = (ms + a) + (m's + a') = (m + m')s + (a + a')
   * </pre>
   * @param other
   */
  public void plus(Conversion other)
  throws ConversionException
  {
    plusOrMinus(other, 1);
  }

  /**
   * Adds the submitted number to this AffineConversion. Given this conversion C
   * with equation q = ms + a, and the submitted number n, C.plus(n) will yield:
   * <pre>
   * q = (ms + a) + n = ms + (a + n)
   * </pre>
   * @param d
   */
  public void plus(double d)
  {
    translate(d);
  }

  /**
   * Subtracts the submitted AffineConversion from this AffineConversion. Given this conversion C
   * with equation q = ms + a, and the submitted Conversion C' with equation q = m's + a',
   * C.minus(C') will yield:
   * <pre>
   * q = (ms + a) - (m's + a') = (m - m')s + (a - a')
   * </pre>
   * @param other
   */
  public void minus(Conversion other)
  throws ConversionException
  {
    plusOrMinus(other, -1);
  }

  /**
   * Subtracts the submitted number from this AffineConversion. Given this conversion C
   * with equation q = ms + a, and the submitted number n, C.minus(n) will yield:
   * <pre>
   * q = (ms + a) - n = ms + (a - n)
   * </pre>
   * @param d
   */
  public void minus(double d)
  {
    translate( (-1 * d) );
  }

  private void plusOrMinus(Conversion other, int inverter)
  throws ConversionException
  {
    if(! (other instanceof AffineConversion) )
    {
      throw new ConversionException("Conversion to be subtracted is not an AffineConversion.");
    }

    AffineConversion otherConv = (AffineConversion) other;

    // Add the scalars, and add the translations. For instance: (4x-2) + (3x+7) = (7x+5).
    // ... OR ...
    // Subtract the scalars, and subtract the translations. For instance: (4x-2) - (3x+7) = (1x-9).
    double newMultiplier = getTransform().getScaleX() + ( inverter * otherConv.getTransform().getScaleX() );
    double newAddend =  getTransform().getTranslateX() + ( inverter * otherConv.getTransform().getTranslateX() );

    setTransform( new AffineTransform(newMultiplier, 0, 0, 1, newAddend, 0) );
  }

  /**
   * Convert the given value according to this AffineConversion's transformation matrix
   *
   * @return converted value
   */
  public double convert( double value )
  {
    return ( value * getTransform().getScaleX() ) + getTransform().getTranslateX();
  }

  /**
   * Convert the given values according to this AffineConversion's transformation matrix
   *
   * @return converted values
   */
  public double[] convert( double[] values )
  {
    double[] ret = new double[values.length];

    for( int i=0; i < values.length; i++ )
    {
      ret[i] = convert( values[i] );
    }

    return ret;
  }

  /**
   * Convert the given value according to this AffineConversion's *inverse* transformation matrix
   *
   * @return unconverted value
   */
  public double unconvert( double value )
  {
    return ( value * getInverseTransform().getScaleX() ) + getInverseTransform().getTranslateX();
  }

  /**
   * Convert the given values according to this AffineConversion's *inverse* transformation matrix
   *
   * @return unconverted values
   */
  public double[] unconvert( double[] values )
  {
    double[] ret = new double[values.length];

    for( int i=0; i < values.length; i++ )
    {
      ret[i] = unconvert( values[i] );
    }

    return ret;
  }

  /**
   * Gets the inverse AffineTransform for this AffineConversion
   *
   * @return inverse AffineTransform for this AffineConversion
   */
  public AffineTransform getInverseTransform()
  {
    if( null == _inverseTx )
    {
      setInverseTransform();
    }

    return _inverseTx;
  }

  /**
   * Gets the AffineTransform for this AffineConversion
   *
   * @return AffineTransform for this AffineConversion
   */
  public AffineTransform getTransform()
  {
    return _tx;
  }

  /**
   * Inverts this Conversion such that the inverse Conversion C' of this Conversion C maps coordinates
   * transformed by C back to their original coordinates: C'.convert(C.convert(p)) = p = C.convert(C'.convert(p)).
   */
  public void invert()
  throws ConversionException
  {
    try
    {
      setTransform(getTransform().createInverse());
    }
    catch( NoninvertibleTransformException e )
    {
      throw new ConversionException(e);
    }
    setInverseTransform();
  }

  /**
  *  Returns true if the submitted Conversion is an inverse of this Conversion.  Conversion C' is the
  *  inverse of Conversion C if C'.convert(C.convert(p)) = p = C.convert(C'.convert(p)).
  *
  *  @return true if submitted Conversion is the inverse of this one, false otherwise
  */
  public boolean isInverse(Conversion other)
  {
    if(! (other instanceof AffineConversion) )
    {
      return false;
    }

    try
    {
      if( ( (AffineConversion)other ).getTransform().createInverse().equals(this.getTransform()) )
      {
        return true;
      }
    }
    catch( NoninvertibleTransformException e )
    {
      _log.log( RapLogLevel.DVLPR_WARNING, "AffineConversion.isInverse - Could not invert submitted AffineConversion: "+e);
    }

    return false;
  }

  /**
   *  Returns true if this Conversion performs linear conversions. AffineConversion is linear.
   *
   *  @return true
   */
  public boolean isLinear()
  {
    return true;
  }

  private void setInverseTransform()
  {
    try
    {
      _inverseTx = getTransform().createInverse();
    }
    catch( NoninvertibleTransformException e )
    {
      _log.log( RapLogLevel.WARNING, "AffineConversion.setInverseTransform - Could not invert: "+e);
    }
  }

  /**
   *  Sets this Conversion to an identity Conversion.
   */
  public void setToIdentity()
  {
    getTransform().setToIdentity();
    setInverseTransform();
  }

  /**
   * Sets the AffineTransform, and its inverse, for this Conversion
   *
   * @param tx
   */
  protected void setTransform(AffineTransform tx)
  {
    _tx = tx;
    setInverseTransform();
  }

  /**
   * Concatenates the specified scaling to this Conversion
   */
  public void scale( double value )
  {
    concat( AffineTransform.getScaleInstance(value, 1) );
  }

  /**
   * Concatenates the specified translation to this Conversion
   */
  public void translate( double value )
  {
    AffineTransform thisTf = getTransform();
    setTransform( AffineTransform.getTranslateInstance(value, 0) );
    concat( thisTf );
  }

  /**
   *  Gets a string representation of the object.
   */
  public String toString()
  {
    return "AffineConversion: " +
           "AffineTransform="+getTransform();
  }

  /**
   *  Clones the object.
   */
  public Object clone()
  {
    return new AffineConversion( this );
  }
}


