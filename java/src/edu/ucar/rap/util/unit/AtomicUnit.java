// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:45:48 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.unit;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a unit upon which all other units are based. For example:
 * a "second" could be an AtomicUnit upon which all time units are based.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class AtomicUnit implements java.io.Serializable
{
  /**
   * Default AtomicUnits
   */
  public static final AtomicUnit DECIBEL = new AtomicUnit();
  public static final AtomicUnit BYTE = new AtomicUnit();
  public static final AtomicUnit COULOMB = new AtomicUnit();
  public static final AtomicUnit KILOGRAM = new AtomicUnit();
  public static final AtomicUnit METER = new AtomicUnit();
  public static final AtomicUnit SECOND = new AtomicUnit();
  public static final AtomicUnit DEGREE_C = new AtomicUnit();
  public static final AtomicUnit MOLECULAR_WEIGHT = new AtomicUnit();
  public static final AtomicUnit RATIO = new AtomicUnit();
  public static final AtomicUnit COMPASS_DEGREES = new AtomicUnit();
  public static final AtomicUnit GEOG_DEGREES = new AtomicUnit(); // degrees longitude, latitude
  public static final AtomicUnit UNITLESS = new AtomicUnit();

  static
  {
    DECIBEL.setName("Decibels");
    DECIBEL.setSymbol("dB");
    DECIBEL.setType( AtomicUnitType.INTENSITY_AUT );

    BYTE.setName("Bytes");
    BYTE.setSymbol("B");
    BYTE.setType( AtomicUnitType.UNITLESS_AUT );

    COULOMB.setName("Coulombs");
    COULOMB.setSymbol("c");
    COULOMB.setType( AtomicUnitType.CHARGE_AUT );

    KILOGRAM.setName("Kilograms");
    KILOGRAM.setSymbol("kg");
    KILOGRAM.setType( AtomicUnitType.MASS_AUT );

    METER.setName("Meters");
    METER.setSymbol("m");
    METER.setType( AtomicUnitType.LENGTH_AUT );

    SECOND.setName("Seconds");
    SECOND.setSymbol("s");
    SECOND.setType( AtomicUnitType.TIME_AUT );

    DEGREE_C.setName("Celsius");
    DEGREE_C.setSymbol("C");
    DEGREE_C.setType( AtomicUnitType.TEMP_AUT );

    MOLECULAR_WEIGHT.setName("Moles");
    MOLECULAR_WEIGHT.setSymbol("mol");
    MOLECULAR_WEIGHT.setType( AtomicUnitType.MOLECULAR_WEIGHT_AUT );

    RATIO.setName("Ratio");
    RATIO.setSymbol("ratio");
    RATIO.setType( AtomicUnitType.RATIO_AUT );

    COMPASS_DEGREES.setName("Degrees True");
    COMPASS_DEGREES.setSymbol("deg");
    COMPASS_DEGREES.setType( AtomicUnitType.COMPASS_DEGREES_AUT );

    GEOG_DEGREES.setName("Degrees Geographic");
    GEOG_DEGREES.setSymbol("degrees");
    GEOG_DEGREES.setType( AtomicUnitType.GEOG_DEGREES_AUT );

    UNITLESS.setName("Unitless");
    UNITLESS.setSymbol("unitless");
    UNITLESS.setType( AtomicUnitType.UNITLESS_AUT );
  }

  /**
   * List of default AtomicUnits
   */
  public static List _defaultAUs = new ArrayList();
  static
  {
    _defaultAUs.add( DECIBEL );
    _defaultAUs.add( BYTE );
    _defaultAUs.add( COULOMB );
    _defaultAUs.add( KILOGRAM );
    _defaultAUs.add( METER );
    _defaultAUs.add( SECOND );
    _defaultAUs.add( DEGREE_C );
    _defaultAUs.add( MOLECULAR_WEIGHT );
    _defaultAUs.add( RATIO );
    _defaultAUs.add( COMPASS_DEGREES );
    _defaultAUs.add( GEOG_DEGREES );
    _defaultAUs.add( UNITLESS );
  }

  /**
   * Display name for this unit.  For example: "meter", "second"
   */
  private String _name;

  /**
   * AtomicUnitType for this AtomicUnit.
   */
  private AtomicUnitType _auType;

  /**
   * For example: "m" for meter, "s" for second
   */
  private String _symbol;

  public AtomicUnit() {}

  /**
   * @param symbol
   * @param name
   * @param type
   */
  public AtomicUnit( String symbol, String name, AtomicUnitType type)
  {
    setSymbol(symbol);
    setName(name);
    setType(type);
  }

  /**
   * Get all default AtomicUnits
   *
   * @return list of default AtomicUnits
   */
  public static List getDefaults()
  {
    return _defaultAUs;
  }

  /**
   * Get AtomicUnit's name - e.g. "meter", "second".
   *
   * @return name
   */
  public String getName()
  {
    return _name ;
  }

  /**
   * Get AtomicUnit's symbol - e.g. "m" for meter, "s" for second.
   *
   * @return symbol
   */
  public String getSymbol()
  {
    return _symbol;
  }

  /**
   * Get AtomicUnit's AtomicUnitType
   *
   * @return AtomicUnitType
   */
  public AtomicUnitType getType()
  {
    return _auType;
  }

  /**
   * Set AtomicUnit's name - e.g. "meter", "second".
   *
   * @param name
   */
  public void setName(String n)
  {
    _name = n;
  }

  /**
   * Set AtomicUnit's symbol - e.g. "m" for meter, "s" for second.
   *
   * @param symbol
   */
  public void setSymbol(String s)
  {
    _symbol = s;
  }

  /**
   * Set AtomicUnit's AtomicUnitType
   *
   * @param AtomicUnitType
   */
  public void setType(AtomicUnitType t)
  {
    _auType = t;
  }

  /**
   * Clone the object
   *
   * @return clone
   */
  public Object clone()
  {
    return new AtomicUnit( getSymbol(), getName(), (AtomicUnitType) getType().clone() );
  }

  /**
   * Get string representation of the object
   *
   * @return string
   */
  public String toString()
  {
    return "AtomicUnit: " +
           "symbol="+getSymbol()+
           ", name="+getName()+
           ", type={"+getType()+"}";
  }

  public boolean equals(Object o)
  {
    if( !(o instanceof AtomicUnit) )
    {
      return false;
    }

    AtomicUnit other = (AtomicUnit) o;

    return( getSymbol().equals( other.getSymbol() ) &&
            getName().equals( other.getName() ) &&
            getType().equals( other.getType() )
          );
  }
}


