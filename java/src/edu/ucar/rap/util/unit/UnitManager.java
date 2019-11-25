// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:46:43 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/**
 * Originally created by Tom Margolis in 2006
 */

package edu.ucar.rap.util.unit;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import java.util.logging.Logger;

import edu.ucar.rap.util.formula.FormulaException;
import edu.ucar.rap.util.log.RapLogLevel;

/**
 * Manages Units and associated objects: AtomicUnits, [Atomic]UnitTypes, UnitCategories.
 * This class introduces the concept of "exclusive" and "inclusive" associations of Units with
 * UnitCategories.  A Unit that is "inclusively" associated with a UnitCategory can be retrieved
 * by calls to getUnits(UnitCategory) and getUnits(UnitType) - it can be retrieved by category or
 * type.  A Unit that is "exclusively" associated with a UnitCategory can ONLY be retrieved by
 * category, exclusively.
 * <p/>
 * Note that Units can always be retrieved by symbol: getUnit( unitSymbol ).
 * <pre>
                        Association with
        Unit		UnitCategory.ALTITUDE
        ------		---------------------
        Meters		inclusive
        Millibars	inclusive
        Flight Level	exclusive

        Method called				Units returned
        -------------				--------------
        getUnit( UnitCategory.ALTITUDE )	Meters, Millibars, Flight Level

        getUnit( UnitType = "meters" )		Meters			... Flight Level not returned!
        getUnit( UnitType = "kg/(m*s^2)" )	Millibars		... Flight Level not returned!

 * </pre>
 * Because "Flight Level" is exclusively associated with the UnitCategory.ALTITUDE, it is treated as an
 * ALTITUDE Unit only - it cannot be retrieved by UnitType.  The "Meters" and "Millibars" Units, by contrast,
 * are inclusively associated with UnitCategory.ALTITUDE, and so can be retrieved by category or by type.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class UnitManager
{
  private static final Logger _log = Logger.getLogger( UnitManager.class.getName() );

  /**
   * Defines "scope" of assocation between a Unit and its category
   */
  public static final String INCLUSIVE_SCOPE = "inclusive";
  public static final String EXCLUSIVE_SCOPE = "exclusive";

  /**
   * Key = UnitCategory symbol (String); value = UnitCategory
   */
  private Map _unitCategories = new HashMap();

  /**
   * Key = UnitCategory symbol (String); value = List of Units exclusively
   * associated with the keyed UnitCategory.  Such Units can ONLY be retrieved
   * by a call to getUnits(UnitCategory) or getUnit(unitSymbol).  They are
   * "excluded" from calls to getUnits(UnitType).
   */
  private Map _categToUnitsExclusive = new HashMap();

  /**
   * Key = UnitCategory symbol (String); value = List of Units inclusively
   * associated with the keyed UnitCategory.  Such Units can be retrieved by
   * a call to getUnits(UnitCategory), getUnits(UnitType), or getUnit(unitSymbol).
   * They are "included" in calls to getUnits(UnitType).
   */
  private Map _categToUnitsInclusive = new HashMap();

  /**
   * Set of UnitTypes
   */
  private Set _unitTypes = new HashSet();

  /**
   * Key = AtomicUnit symbol; value = AtomicUnit
   */
  private Map _atomicUnits = new HashMap();

  /**
   * Key = AtomicUnitType; value = AtomicUnit with this type
   */
  private Map _atomicUnitTypes = new HashMap();

  /**
   * Key = Unit symbol; value = Unit
   */
  private Map _units = new HashMap();

  /**
   * Key = alternate Unit symbol; value = primary Unit symbol
   */
  private Map _unitSymbols = new HashMap();

  /**
   * Singleton, for those who need a static UnitManager
   */
  private static UnitManager _singletonInstance = null;

  /**
   * Obtains the static instance (to facilitate access when multiple classes need to do unit conversions).
   * USE WITH CAUTION. If used, be aware that the class IS NOT thread-safe. Generally, most unsafe
   * operations are part of the initial configuration, so if nothing else is going on then, you
   * *should* be OK. If you add/remove/modify any of the configuration, be very careful.
   *
   * @return the UnitManager static instance, after creating it, if necessary.
   */
  public static UnitManager getInstance()
  {
    if( _singletonInstance == null )
      _singletonInstance = new UnitManager();

    return _singletonInstance;
  }

  /**
   * Default constructor creates pre-set AtomicUnits, Units, and UnitCategories
   */
  public UnitManager()
  {

    for( Iterator i = AtomicUnit.getDefaults().iterator(); i.hasNext(); )
    {
      addAtomicUnit( (AtomicUnit) i.next() );
    }

    for( Iterator i = Unit.getDefaults().iterator(); i.hasNext(); )
    {
      addUnit( (Unit) i.next() );
    }

    for( Iterator i = UnitCategory.getDefaults().iterator(); i.hasNext(); )
    {
      addUnitCategory( (UnitCategory) i.next() );
    }

    // Add this UnitManager as a singleton, if there is not yet one, otherwise warn and replace
    if( _singletonInstance != null ) {
      _log.log( RapLogLevel.DVLPR_WARNING, "Replacing singleton UnitManager with a new one from XML." );
    }
    _singletonInstance = this;
  }

  /**
   * Add an alternate symbol (second arg) to be associated with the same Unit as
   * the primary symbol (first arg).  For instance: "m" is the primary symbol,
   * "meters" could be an alternate symbol.
   *
   * @param primarySymbol
   * @param alternateSymbol
   */
  public void addAlternateUnitSymbol( String primarySymbol, String alternateSymbol )
  {
    _unitSymbols.put( alternateSymbol, primarySymbol );
  }

  /**
   * Adds an AtomicUnit, and its AtomicUnitType.
   *
   * @param au
   */
  public void addAtomicUnit( AtomicUnit au )
  {
    if( _atomicUnits.containsKey(au.getSymbol()) )
    {
      _log.log(RapLogLevel.METHOD_DETAIL, "UnitManager.addAtomicUnit: AtomicUnit with symbol '"+au.getSymbol()+"' is already managed as AtomicUnit '"+au.getName()+"'.");
      return;
    }

    _atomicUnits.put( au.getSymbol(), au );
    _atomicUnitTypes.put( au.getType(), au );

    Unit unit = new Unit(au);
    addUnit( unit );
  }

  /**
   * Adds a Unit, and its UnitType(s).
   *
   * @param u
   */
  public void addUnit( Unit u )
  {
    if( _units.containsKey(u.getSymbol()) )
    {
      _log.log(RapLogLevel.METHOD_DETAIL, "UnitManager.addUnit: Unit with symbol '"+u.getSymbol()+"' is already managed as Unit '"+u.getName()+"'.");
      return;
    }

    _units.put( u.getSymbol(), u );
    _unitTypes.add( u.getUnitType() );
  }

  /**
   * Adds a UnitCategory
   *
   * @param uc
   */
  public void addUnitCategory( UnitCategory uc )
  {
    if( _unitCategories.containsKey(uc.getSymbol()) )
    {
      _log.log(RapLogLevel.METHOD_DETAIL, "UnitManager.addUnitCategory: UnitCategory with symbol '"+uc.getSymbol()+"' is already managed as UnitCategory '"+uc.getName()+"'.");
      return;
    }

    _unitCategories.put( uc.getSymbol(), uc );
  }

  /**
   * Get the alternate symbols which refer to the
   * same Unit as the  submitted primary symbol.
   *
   * @param primarySymbol
   * @param alternateSymbol
   */
  public List getAlternateUnitSymbols( String primarySymbol )
  {
    List retList = new ArrayList();

    Map.Entry a = null;
    for( Iterator i = _unitSymbols.entrySet().iterator(); i.hasNext(); )
    {
      a = (Map.Entry) i.next();
      if( ( (String) a .getValue() ).equals( primarySymbol ) )
        retList.add( (String) a.getKey() );
    }

    return retList;
  }

  /**
   * Explicitly associate the submitted Unit with the UnitCategory represented
   * by the submitted unitCategorySymbol.  Only such explicitly-associated Units
   * will be returned by a call to getUnits( UnitCategory ).  The boolean arg
   * determines whether this association is inclusive (true) or exclusive (false).
   * A Unit that is associated "inclusively" can be retrieved BOTH by calls to
   * getUnits( UnitCategory ) and getUnits( UnitType ).  An "exclusively" associated
   * Unit can ONLY be retrieved by calls to getUnits( UnitCategory ).
   * <p/>
   * All Units, regardless of association, can be retrieved by a call to getUnit(unitSymbol).
   *
   * @param unit
   * @param unitCategoryId
   * @param isInclusive
   * @return true if association was made, false otherwise
   */
  public boolean associate( Unit unit, String unitCategorySymbol, boolean isInclusive )
  {
    if( null == getUnitCategory(unitCategorySymbol) )
    {
      _log.log( RapLogLevel.DVLPR_WARNING, "UnitManager.associate: no UnitCategory exists with symbol "+unitCategorySymbol );
      return false;
    }

    Map appropriateMap = ( isInclusive ) ? _categToUnitsInclusive : _categToUnitsExclusive;

    List unitsList = (List) appropriateMap.get( unitCategorySymbol );
    if( null == unitsList )
      unitsList = new ArrayList();

    unitsList.add( unit );
    appropriateMap.put( unitCategorySymbol, unitsList );

    return true;
  }

  /**
   * Get Units that are associated with the submitted Unit.  If the submitted Unit is
   * EXCLUSIVELY associated with a UnitCategory, then only other Units that are in this
   * UnitCategory are returned.  If the submitted Unit is INCLUSIVELY associated with
   * a UnitCategory, then Units that are in this UnitCategory, and Units that share the
   * same UnitType as the submission, are returned.  If the submitted Unit is not associated
   * with a UnitCategory, then Units that share the UnitType as the submission are returned.
   *
   * <pre>
   *                                    SUBMITTED UNIT HAS:
   *                  exclusive UnitCategory     inclusive UnitCategory       no UnitCategory
   *                  -----------------------    -----------------------    -------------------
   * return Units:    must share UnitCategory    must share UnitCategory    must share UnitType
   *                                                or UnitType
   * </pre>
   *
   * NOTE: The returned array includes the submitted Unit.
   *
   * @param unit Unit
   * @return Unit[] : may be empty
   */
  public Unit[] getAssociatedUnits( Unit unit )
  {
    Set associatedUnits = new HashSet();

    // Get units that share this layerUnit's UnitType
    Unit[] sharedTypeUnits = getUnits( unit.getUnitType() );
    associatedUnits.addAll( Arrays.asList( sharedTypeUnits ) );

    // Get units that share the submitted Unit's UnitCategory
    UnitCategory category = getUnitCategory( unit );
    if( category != null )
    {
      Unit[] sharedCategUnits = getUnits( category );

      // If  the submitted Unit has an EXCLUSIVE UnitCategory, it should only be associated with
      // units that share its UnitCategory. If  the submitted Unit has an INCLUSIVE UnitCategory,
      // it should be associated with units that share its UnitCategory and UnitType.
      if( isExclusive( unit, category ) )
        associatedUnits.clear(); // remove sharedTypeUnits from the associatedUnits Set

      associatedUnits.addAll( Arrays.asList( sharedCategUnits ) );
    }

    return (Unit[]) associatedUnits.toArray( new Unit[0] );
  }

  /**
   * Gets the AtomicUnit which has the submitted symbol.
   *
   * @param symbol
   * @return AtomicUnit
   */
  public AtomicUnit getAtomicUnit(String symbol)
  {
    // May return null
    return (AtomicUnit) _atomicUnits.get( symbol );
  }

  /**
   * Gets all AtomicUnits managed by this UnitManager.
   *
   * @return AtomicUnit[]
   */
  public AtomicUnit[] getAtomicUnits()
  {
    return (AtomicUnit[]) _atomicUnits.values().toArray( new AtomicUnit[0] );
  }

  /**
   * Gets AtomicUnitTypes of all AtomicUnits managed by this UnitManager.
   *
   * @return AtomicUnitType[]
   */
  public AtomicUnitType[] getAtomicUnitTypes()
  {
    return (AtomicUnitType[]) _atomicUnitTypes.keySet().toArray( new AtomicUnitType[0] );
  }

  /**
   * Gets all Units managed by this UnitManager.
   *
   * @return Unit[]
   */
  public Unit[] getUnits()
  {
    return (Unit[]) _units.values().toArray( new Unit[0] );
  }

  /**
   * Gets all Units that are explicitly associated with the submitted UnitCategory. This
   * association must be established by calling associate(Unit, unitCategorySymbol, isInclusive)
   *
   * @param uc
   * @return Unit[]
   */
  public Unit[] getUnits(UnitCategory uc)
  {
    if( uc == null )
    {
      _log.warning( "UnitManager.getUnits(UnitCategory) received a null UnitCategory; returning Unit[0]." );
      return new Unit[0];
    }

    List retUnits = new ArrayList();

    // All Units explicitly associated with this UnitCategory will be returned.
    List inclusiveList = (List) _categToUnitsInclusive.get( uc.getSymbol() );
    List exclusiveList = (List) _categToUnitsExclusive.get( uc.getSymbol() );

    if( null != inclusiveList )
      retUnits.addAll( inclusiveList );
    if( null != exclusiveList )
      retUnits.addAll( exclusiveList );

    return (Unit[]) retUnits.toArray( new Unit[0] );
  }

  /**
   * Gets all Units which have the submitted UnitType.  If the submitted type is null,
   * returns Unit[0].
   * <p/>
   * NOTE: If a Unit is "exclusively" associated with a UnitCategory, it can only be
   * retrieved by a call to getUnits(UnitCategory) or getUnit(unitSymbol); it will *not*
   * be returned here. If a Unit is "inclusively" associated with a UnitCategory, it can
   * be retrieved by a call to this method, to getUnits(UnitCategory), or to getUnit(unitSymbol).
   * A Unit that is not explicitly associated with a UnitCategory can still be returned by a call
   * to this method.
   *
   * @param uc
   * @return Unit[]
   */
  public Unit[] getUnits(UnitType unitType)
  {
    if( unitType == null )
    {
      _log.warning( "UnitManager.getUnits(UnitType) received a null UnitType; returning Unit[0]." );
      return new Unit[0];
    }

    List retUnits = new ArrayList();
    Map.Entry a = null;
    for( Iterator i = _units.entrySet().iterator(); i.hasNext(); )
    {
        a = (Map.Entry) i.next();
        Unit unit = (Unit) a.getValue();

        if( unit.getUnitType().equals( unitType ) )
          retUnits.add( unit );
    }

    // Remove those Units which are "exclusively" associated with a UnitCategory
    // of the submitted UnitType.  In other words, if "flight level" is exclusively
    // associated with UnitCategory.ALTITUDE, it should NOT be returned by a call
    // to this method with UnitType "distance".
    UnitCategory[] typedCategories = getUnitCategories( unitType );
    List excludedUnits = new ArrayList();
    for( int i=0; i < typedCategories.length; i++ )
    {
      List theseExcludedUnits = (List) _categToUnitsExclusive.get( typedCategories[i].getSymbol() );
      if( null != theseExcludedUnits )
        excludedUnits.addAll( theseExcludedUnits );
    }

    if( !excludedUnits.isEmpty() )
      retUnits.removeAll( excludedUnits );

    return (Unit[]) retUnits.toArray( new Unit[0] );
  }

  /**
   * Gets the Unit which has the submitted symbol.
   *
   * @param symbol
   * @return Unit
   */
  public Unit getUnit(String symbol)
  {
    // If the submitted String is an alternate symbol,
    // retrieve and use the primary symbol.
    if( _unitSymbols.containsKey( symbol ) )
      symbol = (String) _unitSymbols.get( symbol );

    // May return null
    return (Unit) _units.get( symbol );
  }

  /**
   * Gets all UnitCategory with the submitted symbol
   *
   * @param categorySymbol String
   * @return UnitCategory (may be null)
   */
  public UnitCategory getUnitCategory( String categorySymbol )
  {
    return (UnitCategory) _unitCategories.get( categorySymbol );
  }

  /**
   * Gets all UnitCategories managed by this UnitManager
   *
   * @return UnitCategory[]
   */
  public UnitCategory[] getUnitCategories()
  {
    return (UnitCategory[]) _unitCategories.values().toArray( new UnitCategory[0] );
  }

  /**
   * Return UnitCategories that include the submitted UnitType.
   * @return UnitCategory[]
   */
  public UnitCategory[] getUnitCategories( UnitType unitType )
  {
    List retList = new ArrayList();

    for( Iterator i = _unitCategories.values().iterator(); i.hasNext(); )
    {
      UnitCategory thisCategory = (UnitCategory) i.next();
      List categTypes = Arrays.asList( thisCategory.getTypes() );

      if( categTypes.contains( unitType ) )
        retList.add( thisCategory );
    }

    return (UnitCategory[]) retList.toArray( new UnitCategory[0] );
  }

  /**
   * Return UnitCategory that the submitted Unit is associated with, or null.
   *
   * @return UnitCategory
   */
  public UnitCategory getUnitCategory( Unit unit )
  {
    Map.Entry a = null;

    for( Iterator i = _categToUnitsInclusive.entrySet().iterator(); i.hasNext(); )
    {
      a = (Map.Entry) i.next();
      String categSymbol = (String) a.getKey();
      List units = (List) a.getValue();

      if( units.contains( unit ) )
        return getUnitCategory( categSymbol );
    }

    for( Iterator i = _categToUnitsExclusive.entrySet().iterator(); i.hasNext(); )
    {
      a = (Map.Entry) i.next();
      String categSymbol = (String) a.getKey();
      List units = (List) a.getValue();

      if( units.contains( unit ) )
        return getUnitCategory( categSymbol );
    }

    return null;
  }

  /**
   * Gets UnitTypes of all Units managed by this UnitManager
   *
   * @return UnitType[]
   */
  public UnitType[] getUnitTypes()
  {
    return (UnitType[]) _unitTypes.toArray( new UnitType[0] );
  }

  /**
   * Is the submitted Unit associated exclusively with the submitted UnitCategory?
   * Returns false if the unit is associated inclusively, or not at all; true otherwise.
   *
   * @param unitSymbol String
   * @param category UnitCategory
   * @return boolean
   */
  public boolean isExclusive( Unit unit, UnitCategory category )
  {
    List exclusiveUnits = (List) _categToUnitsExclusive.get( category.getSymbol() );
    return exclusiveUnits.contains( unit );
  }
}


