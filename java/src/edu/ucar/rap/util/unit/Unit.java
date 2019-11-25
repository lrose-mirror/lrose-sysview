// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
// ** Copyright UCAR (c) 1992 - 2012
// ** University Corporation for Atmospheric Research(UCAR)
// ** National Center for Atmospheric Research(NCAR)
// ** Research Applications Laboratory(RAL)
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
// ** 2012/9/24 14:45:53
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
package edu.ucar.rap.util.unit;

import edu.ucar.rap.util.formula.FormulaException;
import edu.ucar.rap.util.formula.FormulaParser;
import edu.ucar.rap.util.misc.EqualsUtil;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Represents a Unit, such as "meter", "Pascal".
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class Unit implements java.io.Serializable
{
  /**
   * Some default Units.
   */
  public static List _defaultUnits = new ArrayList();
  public static Unit PASCALS_UNIT;
  public static Unit MILLIBARS_UNIT;
  public static Unit FLIGHT_LEVEL_UNIT;
  public static Unit KILOMETERS_UNIT;
  public static Unit FEET_UNIT;
  public static Unit AGL_UNIT;
  public static Unit AMPERES_UNIT;
  public static Unit COMPASS_DEGREES_UNIT;
  public static Unit UNITLESS_UNIT;

  static
  {
    AtomicUnitType lenNegOne = (AtomicUnitType) AtomicUnitType.LENGTH_AUT.clone();
    lenNegOne.setPower(-1);

    AtomicUnitType timeNegOne = (AtomicUnitType) AtomicUnitType.TIME_AUT.clone();
    timeNegOne.setPower(-1);

    AtomicUnitType timeNegTwo = (AtomicUnitType) AtomicUnitType.TIME_AUT.clone();
    timeNegTwo.setPower(-2);

    AtomicUnit metersNegOne = new AtomicUnit();
    metersNegOne.setName("Meters Neg. One");
    metersNegOne.setSymbol("m-1");
    metersNegOne.setType( lenNegOne );

    AtomicUnit secNegOne = new AtomicUnit();
    secNegOne.setName("Seconds Neg. One");
    secNegOne.setSymbol("s-1");
    secNegOne.setType( timeNegOne );

    AtomicUnit secNegTwo = new AtomicUnit();
    secNegTwo.setName("Seconds Neg. Two");
    secNegTwo.setSymbol("s-2");
    secNegTwo.setType( timeNegTwo );

    // Pascal: kg / (m * s^2), with an "identity" conversion
    PASCALS_UNIT = new Unit( new AtomicUnit[] { AtomicUnit.KILOGRAM, metersNegOne, secNegTwo },
                             new AffineConversion() );
    PASCALS_UNIT.setName("Pascals");
    PASCALS_UNIT.setSymbol("Pa");
    _defaultUnits.add( PASCALS_UNIT );

    // mb = Pa / 100
    MILLIBARS_UNIT = (Unit) PASCALS_UNIT.clone();
    MILLIBARS_UNIT.setName("Millibars");
    MILLIBARS_UNIT.setSymbol("mb");
    MILLIBARS_UNIT.setConversion( new AffineConversion( 0.01, 0 ) );
    _defaultUnits.add( MILLIBARS_UNIT );

    // flt = 0.03280839895013 * m
    FLIGHT_LEVEL_UNIT = new Unit( AtomicUnit.METER, new AffineConversion( 0.03280839895013, 0 ) );
    FLIGHT_LEVEL_UNIT.setName("Flight level");
    FLIGHT_LEVEL_UNIT.setSymbol("FL");
    _defaultUnits.add( FLIGHT_LEVEL_UNIT );

    // km = m / 1000
    KILOMETERS_UNIT = new Unit( AtomicUnit.METER, new AffineConversion( 0.001, 0 ) );
    KILOMETERS_UNIT.setName("Kilometers");
    KILOMETERS_UNIT.setSymbol("km");
    _defaultUnits.add( KILOMETERS_UNIT );

    // feet = m * 3.280839895013
    FEET_UNIT = new Unit( AtomicUnit.METER, new AffineConversion( 3.280839895013, 0 ) );
    FEET_UNIT.setName("Feet");
    FEET_UNIT.setSymbol("ft");
    _defaultUnits.add( FEET_UNIT );

    // feet above ground = m * 3.280839895013
    AGL_UNIT = new Unit( AtomicUnit.METER, new AffineConversion( 3.280839895013, 0 ));
    AGL_UNIT.setName("Feet AGL");
    AGL_UNIT.setSymbol("ft agl");
    _defaultUnits.add( AGL_UNIT );


    // kA = ( 1000 * c ) / s, where c = coulombs
    AMPERES_UNIT = new Unit( new AtomicUnit[] { AtomicUnit.COULOMB, secNegOne },
                             new AffineConversion(1000, 0) );
    AMPERES_UNIT.setName("Kiloamperes");
    AMPERES_UNIT.setSymbol("kA");

    _defaultUnits.add( AMPERES_UNIT );

    COMPASS_DEGREES_UNIT = new Unit(  AtomicUnit.COMPASS_DEGREES );
    COMPASS_DEGREES_UNIT.setName( AtomicUnit.COMPASS_DEGREES.getName() );
    COMPASS_DEGREES_UNIT.setSymbol( AtomicUnit.COMPASS_DEGREES.getSymbol() );
    _defaultUnits.add( COMPASS_DEGREES_UNIT );

    //this is provided as a convenience to represent cases where units are not known
    UNITLESS_UNIT = new Unit( AtomicUnit.UNITLESS );
    UNITLESS_UNIT.setName( "unitless" );
    UNITLESS_UNIT.setSymbol( "unitless" );
    _defaultUnits.add( UNITLESS_UNIT );
  }
  public static final Logger _log = Logger.getLogger( Unit.class.getName() );

  /**
   * Display name for this unit.  For example:
   * "meters"; "seconds"; "meters per (second^2)";
   */
  private String _name;

  /**
   * UnitType for this Unit.
   */
  private UnitType _unitType = new UnitType();

  /**
   * @link aggregation
   * @supplierCardinality 1
   */
  private Conversion _conversion;

  /**
   * For example: "m", "s", "m / (s^2)"
   */
  private String _symbol;

  /**
   * Set of AtomicUnits in this Unit
   */
  private List _atomicUnits = new ArrayList();

  private Unit() {}

  /**
   * Construct a Unit representing this AtomicUnit - e.g. "meter"
   *
   * @param au
   */
  public Unit( AtomicUnit au )
  {
    setAtomicUnit( au );
    setName( au.getName() );
    setSymbol( au.getSymbol() );

    // A Unit representing a single AtomicUnit has the identity conversion
    setConversion( new AffineConversion() );
  }

  /**
   * Construct a Unit representing this AtomicUnit - e.g. "meter" -
   * with the given Conversion.
   *
   * @param au
   * @param c
   */
  public Unit( AtomicUnit au, Conversion c )
  {
    setAtomicUnit( au );
    setName( au.getName() );
    setSymbol( au.getSymbol() );

    setConversion( c );
  }

  /**
   * Construct a Unit comprising the given AtomicUnits - e.g. "kg", "meter", and "seconds-squared" -
   * with the given Conversion.
   *
   * @param aus  an Array of AtomicUnits
   * @param c    the Conversion
   */
  public Unit( AtomicUnit[] aus, Conversion c )
  {
    setAtomicUnits( aus );
    setConversion( c );
  }

  /**
   * Used by the clone method
   */
  private Unit( Unit other )
  {
    this( other.getAtomicUnits(), (Conversion) other.getConversion().clone() );
    setName( other.getName() );
    setSymbol( other.getSymbol() );
  }

  public static List getDefaults()
  {
    return _defaultUnits;
  }

  private void addAtomicUnit(AtomicUnit au)
  {
    _atomicUnits.add( au );
    _unitType.addAtomicType( au.getType() );
  }

  /**
   * Get this Unit's AtomicUnits
   *
   * @return AtomicUnit[]
   */
  public AtomicUnit[] getAtomicUnits()
  {
    return (AtomicUnit[]) _atomicUnits.toArray( new AtomicUnit[0] );
  }

  /**
   * Get this Unit's Conversion
   *
   * @return Conversion
   */
  public Conversion getConversion()
  {
    return _conversion;
  }

  /**
   * Get this Unit's name - e.g. "Newton"
   *
   * @return name
   */
  public String getName()
  {
    return _name;
  }

  /**
   * Get this Unit's symbol - e.g. "N"
   *
   * @return symbol
   */
  public String getSymbol()
  {
    return _symbol;
  }

  /**
   * Get this Unit's UnitType, which is comprised of the AtomicUnitTypes
   * of its AtomicUnits.
   *
   * @return UnitType
   */
  public UnitType getUnitType()
  {
    return _unitType;
  }

  /**
   * Set this Unit's sole AtomicUnit.
   *
   * @param au
   */
  public void setAtomicUnit(AtomicUnit au)
  {
    setAtomicUnits( new AtomicUnit[] {au} );
  }

  /**
   * Set this Unit's AtomicUnits.
   *
   * @param aus  an Array of AtomicUnits
   */
  public void setAtomicUnits(AtomicUnit[] aus)
  {
    _atomicUnits.clear();

    AtomicUnitType[] auTypes = new AtomicUnitType[ aus.length ];
    for( int i=0; i < aus.length; i++ )
    {
      addAtomicUnit( aus[i] );
      auTypes[i] = aus[i].getType();
    }

    _unitType.setAtomicTypes( auTypes );
  }

  /**
   * Set this Unit's Conversion.
   *
   * @param c the Conversion
   */
  public void setConversion(Conversion c)
  {
    _conversion = c;
  }

  /**
   * Set this Unit's name - e.g. "Newtons".
   *
   * @param n  the String name
   */
  public void setName(String n)
  {
    _name = n;
  }

  /**
   * Set this Unit's symbol - e.g. "N".
   *
   * @param s  the String for the symbol
   */
  public void setSymbol(String s)
  {
    _symbol = s;
  }

  /**
   * Create a Unit in the given UnitManager, and return the Unit created.
   *
   * @param name                      the String name of the Unit
   * @param primarySymbol             the String symbol used to represent the Unit
   * @param formula                   the String containing the formula which defines the Unit
   * @param conversionClassName       optional String name of the class needed for conversion
   * @param alternateSymbols          optional List of alternate symbols
   * @param assocCategoriesAndScopes  optional Map of associated UnitCategory symbols and their scopes
   * @param manager                   the UnitManager to initialize with the contents of that URL
   * @return Unit created
   * @throws edu.ucar.rap.util.formula.FormulaException if the formula cannot be parsed
   */
  public static Unit createUnit(String name, String primarySymbol, String formula,
                                String conversionClassName, List<String> alternateSymbols,
                                Map<String,String> assocCategoriesAndScopes, UnitManager manager )
      throws FormulaException {
    Unit unit = null;

    // Define a custom Conversion class for this Unit
    Conversion customConversion = null;
    if( null != conversionClassName && conversionClassName.trim().length() > 0 ) {
      try {
        Class conversionClass = Class.forName( conversionClassName );
        Constructor conversionCtor = conversionClass.getConstructor( new Class[0] );
        customConversion = ( Conversion ) conversionCtor.newInstance( new Object[0] );
      }
      catch( Exception e ) {
        _log.warning(
            "UnitManager.createUnit: exception assigning custom Conversion class to Unit " +
                primarySymbol + ": " + e );
      }
    }

    /*** PRE-EXISTING UNIT ***/
    // Are we redefining a pre-existing Unit that was auto-generated from an AtomicUnit?
    unit = manager.getUnit( primarySymbol );
    if( unit != null ) {
      if( customConversion != null )
        unit.setConversion( customConversion );
    }

    /*** NEW UNIT ***/
    // Are we defining a new Unit?
    else {
      // Create a parser to interpret the formula
      FormulaParser parser = new FormulaParser( new UnitFormulaStructFactory( manager ) );
      UnitFormulaStruct fStruct = ( UnitFormulaStruct ) parser.parse( formula );
      if( null != customConversion )
        fStruct.setConversion( customConversion );

      unit = ( Unit ) fStruct.resolve( null );
      // This may return an existing unit, if the formula resolves to an already existing unit's formula!!! If so,
      // we need to operate on a clone instead of the returned unit, so we don't clober the original.
      if( manager.getUnit(unit.getSymbol()) != null ) {
        unit = (Unit) (unit.clone());
      }

      if( name != null ) {
        unit.setName(name);
      } else {
        unit.setName("");
      }

      unit.setSymbol( primarySymbol );
      manager.addUnit( unit );
    }

    // Define alternate symbols for this Unit
    if( alternateSymbols != null ) {
      for( String alternateSymbol : alternateSymbols ) {
        manager.addAlternateUnitSymbol( primarySymbol, alternateSymbol );
      }
    }

    // Associate Unit with UnitCategories
    if( assocCategoriesAndScopes != null ) {
      for(Map.Entry<String,String> assocCategoryAndScope : assocCategoriesAndScopes.entrySet() ) {
        manager.associate( unit, assocCategoryAndScope.getKey(), UnitManager.INCLUSIVE_SCOPE.equals(assocCategoryAndScope.getValue()) );
      }
    }

    return unit;
  }

  public int hashCode()
  {
    return getSymbol().hashCode();
  }

  /**
   * Return true if all attributes of the submitted Unit
   * match this Unit's attributes, false otherwise.
   *
   * @return is equal
   */
  public boolean equals( Object o )
  {
    if(! (o instanceof Unit) )
    {
      return false;
    }

    Unit other = (Unit) o;

    // First compare UnitType
    if( !equalTypes( other ) )
      return false;

    // Now compare names and symbols
    return ( getName().equals(other.getName()) &&
             getSymbol().equals(other.getSymbol())
           );
  }

  /**
   * Return true if the submitted Unit's UnitTypes
   * match this Unit's; false otherwise.
   *
   * @return UnitTypes are equal
   */
  public boolean equalTypes( Unit other )
  {
    return EqualsUtil.nullEquals( getUnitType(), other.getUnitType() );
  }

  /**
   * Return true if the submitted AtomicUnit's UnitTypes
   * match this Unit's; false otherwise.
   *
   * @return UnitTypes are equal
   */
  public boolean equalTypes( AtomicUnit other )
  {
    return EqualsUtil.nullEquals( getUnitType(), other.getType() );
  }

  public Object clone()
  {
    return new Unit( this );
  }

  /**
   * Get string representation of the object
   *
   * @return string
   */
  public String toString()
  {
    StringBuffer retBuf = new StringBuffer( "Unit: " +
                                            "symbol="+getSymbol()+
                                            ", name="+getName()+
                                            ", Conversion="+getConversion()+
                                            "AtomicUnits=[" );

    AtomicUnit[] aus = getAtomicUnits();
    for( int i=0; i < aus.length; i++ )
    {
      retBuf.append( "\n   " + aus[i].toString() );
    }

    retBuf.append("\n  ]");

    return retBuf.toString();
  }
}


