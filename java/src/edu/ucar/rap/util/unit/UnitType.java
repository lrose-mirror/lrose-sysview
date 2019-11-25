// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:45:54 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.unit;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A composite of AtomicUnitTypes.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class UnitType implements java.io.Serializable
{
  private List _auTypes = new ArrayList();

  public UnitType() {}

  /**
   * Construct a UnitType with the given AtomicUnitTypes
   *
   * @param atomicTypes
   */
  public UnitType( AtomicUnitType[] atomicTypes )
  {
    setAtomicTypes( atomicTypes );
  }

  /**
   * Adds an AtomicUnitType.
   *
   * @param type
   */
  public void addAtomicType( AtomicUnitType aut )
  {
    _auTypes.add( aut );
  }

  /**
   * Gets the AtomicUnitTypes comprising this UnitType.
   *
   * @return AtomicUnitType[]
   */
  public AtomicUnitType[] getAtomicTypes()
  {
    return (AtomicUnitType[]) _auTypes.toArray( new AtomicUnitType[0] );
  }

  /**
   * Sets the AtomicUnitTypes comprising this UnitType.
   * This will replace any existing AtomicUnitTypes
   *
   * @param types
   */
  public void setAtomicTypes(AtomicUnitType[] types)
  {
    _auTypes.clear();
    _auTypes.addAll( Arrays.asList(types) );
  }

  public int hashCode()
  {
    return _auTypes.size();
  }

  public boolean equals(Object other)
  {
    if(! (other instanceof UnitType) )
      return false;

    // Standard Set comparison doesn't work here because
    // we may be comparing clones of AtomicUnitTypes.
    AtomicUnitType[] otherAUTs = ( (UnitType) other ).getAtomicTypes();

    if( _auTypes.size() != otherAUTs.length )
      return false;

    for (int i = 0; i < otherAUTs.length; i++)
    {
      if( !_auTypes.contains(otherAUTs[i]) )
        return false;
    }

    return true;
  }

  public String toString()
  {
    StringBuffer retBuf = new StringBuffer( "UnitType: AtomicUnitTypes=[" );

    AtomicUnitType[] auts = getAtomicTypes();
    for( int i=0; i < auts.length; i++ )
    {
      retBuf.append( "\n"+auts[i].toString() );
    }

    retBuf.append( "]" );

    return retBuf.toString();
  }
}


