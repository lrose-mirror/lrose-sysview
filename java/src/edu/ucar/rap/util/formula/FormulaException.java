// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:58:41 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.formula;

/**
 * For exceptions generated while constructing, parsing, or manipulating formulas
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */

 public class FormulaException extends Exception
 {
   public FormulaException(String msg)
   {
     super(msg);
   }

  public FormulaException( String msg, Throwable cause )
  {
    super( msg, cause );
  }

  public FormulaException( Throwable cause )
  {
    super( cause );
  }
 }


