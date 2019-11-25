// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:46:6 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.unit;

/**
 * For converting between distance and pressure values.  This will also convert distance
 * to distance or pressure to pressure by calling superclass methods; specialized functions
 * in this class will only be invoked if the conversion is between distance and pressure.
*
 * @author margolis@ucar.edu
 */
public class AltitudeUnitConverter extends UnitConverter
{
  protected AltitudeUnitConverter( Unit from, Unit to )
  throws ConversionException
  {
    super( from, to );
  }

  protected Conversion generateConversion( Unit from, Unit to )
  throws ConversionException
  {
    // Converting between Units of the same UnitType
    // (i.e. distance to distance, or pressure to pressure).
    if( from.getUnitType().equals( to.getUnitType() ) )
      return super.generateConversion( from, to );

    // Get clones of 'from' and 'to' Conversions
    Conversion fromClone = (Conversion) from.getConversion().clone();
    Conversion toClone   = (Conversion) to.getConversion().clone();

    // Invert the fromClone: we want to convert from Unit to base, not from
    // base to Unit (e.g. we want to convert from km to m, not from m to km).
    fromClone.invert();

    // DO NOT concatenate the conversions; our AltitudeConversion
    // must insert an IcaoStdAtmos conversion between these two.
//    toClone.concat( fromClone );

    // Determine if we are converting from length to pressure, pressure to length, or trying to
    // do a conversion that can't be done using IcaoStdAtmos, such as radar angle to height.
    if( Unit.KILOMETERS_UNIT.equalTypes( from ) && Unit.PASCALS_UNIT.equalTypes( to ) ) {
      return new AltitudeConversion( fromClone, toClone, true );
    } else if( Unit.KILOMETERS_UNIT.equalTypes( to ) && Unit.PASCALS_UNIT.equalTypes( from ) ) {
      return new AltitudeConversion( fromClone, toClone, false );
    } else {
      throw new ConversionException( getClass().getName() + ": cannot convert Unit " +
          from.getSymbol() + " to Unit " + to.getSymbol() );
    }
  }
}


