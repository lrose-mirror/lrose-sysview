// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:46:13 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.unit;

import edu.ucar.rap.util.formula.FormulaStruct;
import edu.ucar.rap.util.formula.FormulaStructFactory;

/**
 * Generates UnitFormulaStructs which contain the specified UnitManager.
 * <p>
 * TODO: This class imports classes from a different util package (util.formula).
 * This is bad form and should be fixed ... somehow.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class UnitFormulaStructFactory implements FormulaStructFactory
{
  private UnitManager _unitMgr;

  /**
   * Creates a factory which will return UnitFormulaStructs containing the submitted UnitManager
   *
   * @param um UnitManager
   */
  public UnitFormulaStructFactory( UnitManager um )
  {
    setUnitManager( um );
  }

  /**
   * Creates and returns a new UnitFormulaStruct
   *
   * @return FormulaStruct : a new UnitFormulaStruct containing a UnitManager
   */
  public FormulaStruct newStruct()
  {
    return new UnitFormulaStruct(_unitMgr);
  }

  /**
   * Sets UnitManager with which to construct the UnitFormulaStruct this class creates.
   *
   * @param UnitManager
   */
  public void setUnitManager( UnitManager um )
  {
    _unitMgr = um;
  }
}


