// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:45:57 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.unit;

/**
 * Represents a basic unit type, usually a dimension.  Examples are: time, length, mass.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class AtomicUnitType implements java.io.Serializable
{
  public static final String MASS = "mass";
  public static final String INTENSITY = "intensity";
  public static final String LENGTH = "length";
  public static final String TIME = "time";
  public static final String TEMP = "temperature";
  public static final String MOLECULAR_WEIGHT = "mole";
  public static final String RATIO = "ratio";
  public static final String COMPASS_DEGREES = "degrees true";
  public static final String GEOG_DEGREES = "degrees geographic";
  public static final String CHARGE = "electrical charge";
  public static final String UNITLESS = "unitless";

  /**
   * Default AtomicUnitTypes
   */
  public static final AtomicUnitType MASS_AUT = new AtomicUnitType(MASS);
  public static final AtomicUnitType INTENSITY_AUT = new AtomicUnitType(INTENSITY);
  public static final AtomicUnitType LENGTH_AUT = new AtomicUnitType(LENGTH);
  public static final AtomicUnitType TIME_AUT = new AtomicUnitType(TIME);
  public static final AtomicUnitType TEMP_AUT = new AtomicUnitType(TEMP);
  public static final AtomicUnitType MOLECULAR_WEIGHT_AUT = new AtomicUnitType(MOLECULAR_WEIGHT);
  public static final AtomicUnitType RATIO_AUT = new AtomicUnitType(RATIO);
  public static final AtomicUnitType COMPASS_DEGREES_AUT = new AtomicUnitType(COMPASS_DEGREES);
  public static final AtomicUnitType GEOG_DEGREES_AUT = new AtomicUnitType(GEOG_DEGREES);
  public static final AtomicUnitType CHARGE_AUT = new AtomicUnitType(CHARGE);
  public static final AtomicUnitType UNITLESS_AUT = new AtomicUnitType(UNITLESS);

  private String _typeName;
  private int _power = 1;

  /**
   * Creates an AtomicUnitType with the given name and a power of '1'
   *
   * @param name
   */
  public AtomicUnitType(String name)
  {
    setTypeName(name);
  }

  /**
   * Creates an AtomicUnitType with the given name and power
   *
   * @param name
   * @param power
   */
  public AtomicUnitType(String name, int power)
  {
    setTypeName(name);
    setPower(power);
  }

  /**
   * Get this AtomicUnitType's power
   *
   * @return power
   */
  public int getPower()
  {
    return _power;
  }

  /**
   * Get this AtomicUnitType's name - e.g. "length", "mass"
   *
   * @return name
   */
  public String getTypeName()
  {
    return (null == _typeName) ? "" : _typeName;
  }

  /**
   * Set this AtomicUnitType's power
   *
   * @param power
   */
  public void setPower(int p)
  {
    _power = p;
  }

  /**
   * Set this AtomicUnitType's name - e.g. "length", "mass"
   *
   * @param name
   */
  public void setTypeName(String t)
  {
    _typeName = t;
  }

  /**
   * Clone the object
   *
   * @return clone
   */
  public Object clone()
  {
    return new AtomicUnitType( getTypeName(), getPower() );
  }

  public int hashCode()
  {
    return getPower();
  }

  public boolean equals( Object other )
  {
    if( !(other instanceof AtomicUnitType) )
    {
      return false;
    }

    AtomicUnitType otherType = (AtomicUnitType) other;

    return( getPower() == otherType.getPower() &&
            getTypeName().equals( otherType.getTypeName() )
          );
  }

  /**
   * Get string representation of the object
   *
   * @return string
   */
  public String toString()
  {
    return "AtomicUnitType: " +
           "name="+getTypeName()+
           ", power="+getPower();
  }
}


