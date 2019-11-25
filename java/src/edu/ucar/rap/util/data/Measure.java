/*
 // *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
 // ** Copyright UCAR (c) 1992 - 2012
 // ** University Corporation for Atmospheric Research(UCAR)
 // ** National Center for Atmospheric Research(NCAR)
 // ** Research Applications Laboratory(RAL)
 // ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
 // ** 2012/9/11 14:16:41
 // *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
 */
package edu.ucar.rap.util.data;

import edu.ucar.rap.util.unit.ConversionException;
import edu.ucar.rap.util.unit.Unit;
import edu.ucar.rap.util.unit.UnitConverter;

import java.text.DecimalFormat;

/**
 * A class representing a measured value and a unit.
 */
public class Measure {
  private double _value;
  private Unit _unit;

  public Measure( double value, Unit unit ){
    setValue( value );
    setUnit( unit );
  }

  public Unit getUnit() {
    return _unit;
  }

  public double getValue() {
    return _value;
  }

  /**
   * Intentionally private to allow for immutable use
   * @param unit
   */
  private void setUnit(Unit unit) {
    if( unit == null ){
      throw new NullPointerException( "Unit may not be null" );
    }
    _unit = unit;
  }

  /**
   * Intentionally private to allow for immutable use
   * @param value
   */
  private void setValue(Double value) {
    _value = value;
  }

  /**
   * Return a new Measure instance that has been converted into a new Unit
   * @param newUnit
   * @return
   */
  public Measure to(Unit newUnit) throws ConversionException {
    UnitConverter converter = UnitConverter.createConverter( getUnit(), newUnit );
    return new Measure( converter.convert( getValue() ), newUnit );
  }

  public String toString(){
    return new DecimalFormat( "####.####" ).format( getValue() )+" "+getUnit().getSymbol();
  }
}
