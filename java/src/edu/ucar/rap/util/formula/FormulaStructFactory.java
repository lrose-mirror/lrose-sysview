// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:58:38 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.formula;

/**
 * Generates FormulaStruct implementations
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public interface FormulaStructFactory
{
  /**
   * Creates and returns a new FormulaStruct of the appropriate implementation
   *
   * @return FormulaStruct
   */
  public FormulaStruct newStruct();
}


