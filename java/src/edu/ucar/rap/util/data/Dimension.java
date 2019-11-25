// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:44:24 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.data;

import edu.ucar.rap.util.misc.EqualsUtil;
import edu.ucar.rap.util.unit.*;

/**
 * Represents a variable as a dimension: time, altitude, etc.
 * A Dimension has a name ("Height") and a edu.ucar.rap.util.unit.Unit.
 * Note that two dimensions may use the same Unit. For instance, both
 * "Height" and "Length" Dimensions could have the Unit "meters".
 *
 * @author margolis@ucar.edu
 * @see edu.ucar.rap.util.unit.Unit
 */
public class Dimension implements java.io.Serializable
{
  private static final int DEFAULT_SIZE = 1;

  /**
   * Dimension names
   */
  public static final String TIME = "Time";
  public static final String ALTITUDE = "Altitude";
  public static final String LONGITUDE = "Longitude";
  public static final String LATITUDE = "Latitude";

  private String _name;
  private int _size;
  private Unit _unit;

  public Dimension( String name, Unit unit, int size )
  {
    setName( name );
    setSize( size );
    setUnit( unit );
  }

  /**
   * Creates a Dimension of size '1'
   * @param name String
   * @param unit Unit
   */
  public Dimension( String name, Unit unit )
  {
    setName( name );
    setSize( DEFAULT_SIZE );
    setUnit( unit );
  }

  protected Dimension( Dimension other )
  {
    setName( other.getName() );
    setSize( other.getSize() );
    setUnit( (Unit) other.getUnit().clone() );
  }

  public String getName()
  {
    return _name;
  }

  public int getSize()
  {
    return _size;
  }

  public Unit getUnit()
  {
    return _unit;
  }

  public void setName( String name )
  {
    _name = name;
  }

  public void setSize( int size )
  {
    _size = size;
  }

  public void setUnit( Unit unit )
  {
    _unit = unit;
  }

  public Object clone()
  {
    return new Dimension( this );
  }

  /**
   * Returns true if the submitted Dimension has
   * the same name and Unit as this; ignores size.
   *
   * @param otherDim Dimension
   * @return boolean
   */
  public boolean isEquivalent( Dimension otherDim )
  {
    return ( EqualsUtil.nullEquals( getName(), otherDim.getName() ) &&
             EqualsUtil.nullEquals( getUnit(), otherDim.getUnit() ) );
  }

  public boolean equals( Object o )
  {
    if( !(o instanceof Dimension) )
      return false;

    Dimension other = (Dimension) o;

    return ( isEquivalent( other ) &&
             getSize() == other.getSize() );
  }
}


