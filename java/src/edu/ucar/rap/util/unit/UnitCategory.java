// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:46:12 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.unit;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import edu.ucar.rap.util.formula.FormulaException;
import edu.ucar.rap.util.formula.FormulaParser;
import edu.ucar.rap.util.misc.EqualsUtil;

/**
 * Defines a category for Units - such as speed, force, pressure.
 * A UnitCategory is determined by its UnitType.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class UnitCategory
{
  /**
   * Default UnitCategories
   */
  public static final UnitCategory MOLECULAR_WEIGHT = new UnitCategory();
  public static final UnitCategory DISTANCE = new UnitCategory();
  public static final UnitCategory MASS = new UnitCategory();
  public static final UnitCategory TIME = new UnitCategory();
  public static final UnitCategory TEMP = new UnitCategory();
  public static final UnitCategory SPEED = new UnitCategory();
  public static final UnitCategory ACCEL = new UnitCategory();
  public static final UnitCategory FORCE = new UnitCategory();
  public static final UnitCategory ENERGY = new UnitCategory();
  public static final UnitCategory POWER = new UnitCategory();
  public static final UnitCategory ALTITUDE = new UnitCategory();
  public static final UnitCategory VOLUME_RATIO = new UnitCategory();
  public static final UnitCategory MASS_RATIO = new UnitCategory();
  public static final UnitCategory GEOPT_HEIGHT = new UnitCategory();
  public static final UnitCategory INTENSITY = new UnitCategory();

  static
  {
    INTENSITY.setName("Intensity");
    INTENSITY.setSymbol("intensity");
    INTENSITY.addType( new UnitType(
                                   new AtomicUnitType[] {
                                                         AtomicUnitType.INTENSITY_AUT
                                                        }
                                  )
                    );

    MOLECULAR_WEIGHT.setName("Mole");
    MOLECULAR_WEIGHT.setSymbol("mol. weight");
    MOLECULAR_WEIGHT.addType( new UnitType(
                                   new AtomicUnitType[] {
                                                         AtomicUnitType.MOLECULAR_WEIGHT_AUT
                                                        }
                                  )
                    );

    DISTANCE.setName("Distance");
    DISTANCE.setSymbol("dist");
    DISTANCE.addType( new UnitType(
                                   new AtomicUnitType[] {
                                                         AtomicUnitType.LENGTH_AUT
                                                        }
                                  )
                    );

    MASS.setName("Mass");
    MASS.setSymbol("mass");
    MASS.addType( new UnitType(
                                   new AtomicUnitType[] {
                                                         AtomicUnitType.MASS_AUT
                                                        }
                                  )
                    );

    TIME.setName("Time");
    TIME.setSymbol("time");
    TIME.addType( new UnitType(
                                   new AtomicUnitType[] {
                                                         AtomicUnitType.TIME_AUT
                                                        }
                                  )
                    );

    TEMP.setName("Temperature");
    TEMP.setSymbol("temp");
    TEMP.addType( new UnitType(
                                   new AtomicUnitType[] {
                                                         AtomicUnitType.TEMP_AUT
                                                        }
                                  )
                    );

    SPEED.setName("Speed");
    SPEED.setSymbol("speed");
    AtomicUnitType timeNegOne = (AtomicUnitType) AtomicUnitType.TIME_AUT.clone();
    timeNegOne.setPower(-1);
    SPEED.addType( new UnitType(
                                   new AtomicUnitType[] {
                                                         AtomicUnitType.LENGTH_AUT,
                                                         timeNegOne
                                                        }
                                  )
                 );

    ACCEL.setName("Acceleration");
    ACCEL.setSymbol("a");
    AtomicUnitType timeNegTwo = (AtomicUnitType) AtomicUnitType.TIME_AUT.clone();
    timeNegTwo.setPower(-2);
    ACCEL.addType( new UnitType(
                                   new AtomicUnitType[] {
                                                         AtomicUnitType.LENGTH_AUT,
                                                         timeNegTwo
                                                        }
                                  )
                 );

    FORCE.setName("Force");
    FORCE.setSymbol("F");
    FORCE.addType( new UnitType(
                                   new AtomicUnitType[] {
                                                         AtomicUnitType.MASS_AUT,
                                                         AtomicUnitType.LENGTH_AUT,
                                                         timeNegTwo
                                                        }
                                  )
                 );

    ENERGY.setName("Energy");
    ENERGY.setSymbol("E");
    AtomicUnitType lenSquared = (AtomicUnitType) AtomicUnitType.LENGTH_AUT.clone();
    lenSquared.setPower(2);
    ENERGY.addType( new UnitType(
                                   new AtomicUnitType[] {
                                                         AtomicUnitType.MASS_AUT,
                                                         lenSquared,
                                                         timeNegTwo
                                                        }
                                  )
                 );

    POWER.setName("Power");
    POWER.setSymbol("P");
    AtomicUnitType timeNegThree = (AtomicUnitType) AtomicUnitType.TIME_AUT.clone();
    timeNegThree.setPower(-3);
    POWER.addType( new UnitType(
                                   new AtomicUnitType[] {
                                                         AtomicUnitType.MASS_AUT,
                                                         lenSquared,
                                                         timeNegThree
                                                        }
                                  )
                 );

    ALTITUDE.setName("Altitude");
    ALTITUDE.setSymbol("altitude");
    AtomicUnitType lenNegOne = (AtomicUnitType) AtomicUnitType.LENGTH_AUT.clone();
    lenNegOne.setPower(-1);
    // Altitude as length
    ALTITUDE.addType( new UnitType( new AtomicUnitType[] { AtomicUnitType.LENGTH_AUT } ) );
    // Altitude as pressure
    ALTITUDE.addType( new UnitType(
                                   new AtomicUnitType[] {
                                                         AtomicUnitType.MASS_AUT,
                                                         lenNegOne,
                                                         timeNegTwo
                                                        }
                                  )
                    );
    // Altitude as unitless (such as ETA, Sigma, or z-level indecies)
    ALTITUDE.addType( new UnitType( new AtomicUnitType[] { AtomicUnitType.UNITLESS_AUT } ) );
    // Altitude as angle (such as radar inclination)
    ALTITUDE.addType( new UnitType( new AtomicUnitType[] { AtomicUnitType.COMPASS_DEGREES_AUT } ) );

    VOLUME_RATIO.setName("Volume Ratio");
    VOLUME_RATIO.setSymbol("volume ratio");
    AtomicUnitType lengthCubed = (AtomicUnitType) AtomicUnitType.LENGTH_AUT.clone();
    lengthCubed.setPower(3);
    AtomicUnitType lengthNegThree = (AtomicUnitType) AtomicUnitType.LENGTH_AUT.clone();
    lengthNegThree.setPower(-3);
    VOLUME_RATIO.addType( new UnitType(
                                   new AtomicUnitType[] {
                                                         lengthCubed,
                                                         lengthNegThree
                                                        }
                                  )
                    );

    MASS_RATIO.setName("Mass Ratio");
    MASS_RATIO.setSymbol("mass ratio");
    AtomicUnitType massCubed = (AtomicUnitType) AtomicUnitType.MASS_AUT.clone();
    massCubed.setPower(3);
    AtomicUnitType massNegThree = (AtomicUnitType) AtomicUnitType.MASS_AUT.clone();
    massNegThree.setPower(-3);
    MASS_RATIO.addType( new UnitType(
                                   new AtomicUnitType[] {
                                                         massCubed,
                                                         massNegThree
                                                        }
                                  )
                    );

    GEOPT_HEIGHT.setName("Geopotential Height");
    GEOPT_HEIGHT.setSymbol("geopt height");
    GEOPT_HEIGHT.addType( new UnitType( new AtomicUnitType[] { AtomicUnitType.LENGTH_AUT } ) );
  }

  /**
   * List of default UnitCategories
   */
  public static List _defaultUCs = new ArrayList();
  static
  {
    _defaultUCs.add(INTENSITY);
    _defaultUCs.add(MOLECULAR_WEIGHT);
    _defaultUCs.add(DISTANCE);
    _defaultUCs.add(MASS);
    _defaultUCs.add(TIME);
    _defaultUCs.add(TEMP);
    _defaultUCs.add(SPEED);
    _defaultUCs.add(ACCEL);
    _defaultUCs.add(FORCE);
    _defaultUCs.add(ENERGY);
    _defaultUCs.add(POWER);
    _defaultUCs.add(ALTITUDE);
    _defaultUCs.add(VOLUME_RATIO);
    _defaultUCs.add(MASS_RATIO);
    _defaultUCs.add(GEOPT_HEIGHT);
  }

  private String _name;
  private String _symbol;
  private List _types = new ArrayList();

  /**
   * Default c'tor
   */
  public UnitCategory() {}

  /**
   * Constructs a UnitCategory with the submitted attributes
   *
   * @param name
   * @param symbol
   * @param type
   * @return String
   */
  public UnitCategory( String name, String symbol, UnitType[] types )
  {
    setName(name);
    setSymbol(symbol);
    setTypes(types);
  }

  /**
   * Add a UnitType
   *
   * @param UnitType
   */
  public void addType(UnitType type)
  {
    _types.add( type );
  }

  /**
   * Get all default UnitCategories
   *
   * @return list of default UnitCategories
   */
  public static List getDefaults()
  {
    return _defaultUCs;
  }

  /**
   * Get UnitCategory name - e.g. speed, pressure.
   *
   * @return name
   */
  public String getName()
  {
    return _name ;
  }

  /**
   * Get UnitCategory symbol - e.g. sp, pr.
   *
   * @return symbol
   */
  public String getSymbol()
  {
    return _symbol;
  }

  /**
   * Get UnitCategory's UnitTypes
   *
   * @return UnitTypes
   */
  public UnitType[] getTypes()
  {
    return (UnitType[]) _types.toArray( new UnitType[0] );
  }

  /**
   * Set UnitCategory name - e.g. speed, pressure.
   *
   * @param name
   */
  public void setName(String n)
  {
    _name = n;
  }

  /**
   * Set UnitCategory symbol - e.g. sp, pr.
   *
   * @param symbol
   */
  public void setSymbol(String s)
  {
    _symbol = s;
  }

  /**
   * Set UnitCategory's UnitTypes
   *
   * @param UnitType[]
   */
  public void setTypes(UnitType[] types)
  {
    _types = Arrays.asList( types );
  }

  /**
   * Create a UnitCategory in the given UnitManager, and return the Unit created.
   *
   * @param name     String name of the UnitCategory
   * @param symbol   String symbol of the UnitCategory
   * @param formula  String containing the formula defining the UnitCategory
   * @param manager      the UnitManager to initialize with the contents of that URL
   * @return Unit created
   * @throws edu.ucar.rap.util.formula.FormulaException if the formula cannot be parsed
   */
  public static final UnitCategory createUnitCategory( String name, String symbol, String formula, UnitManager manager  )
  throws FormulaException {
    // Create a parser to interpret the formula
    FormulaParser parser = new FormulaParser( new UnitFormulaStructFactory( manager ) );
    UnitFormulaStruct fStruct = ( UnitFormulaStruct ) parser.parse( formula );

    Unit result = (Unit) fStruct.resolve(null);

    UnitCategory category = new UnitCategory( name, symbol, new UnitType[] {result.getUnitType()} );

    manager.addUnitCategory( category );
    return category;
  }

  /**
   * Get string representation of the object
   *
   * @return string
   */
  public String toString()
  {
    return "UnitCategory: " +
           "symbol="+getSymbol()+
           ", name="+getName()+
           ", types={"+getTypes()+"}";
  }

  public int hashCode()
  {
    return getSymbol().hashCode();
  }

  public boolean equals( Object other )
  {
    if( !(other instanceof UnitCategory) )
    {
      return false;
    }

    UnitCategory otherCateg = (UnitCategory) other;

    return ( getName().equals(otherCateg.getName()) &&
             getSymbol().equals(otherCateg.getSymbol()) &&
             EqualsUtil.unorderedEquals( getTypes(), otherCateg.getTypes() )
           );
  }
}


