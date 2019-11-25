// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:46:9 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.unit;

/**
 * For exceptions generated while converting units or manipulating unit Conversion objects
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */

 public class ConversionException extends Exception
 {
   public ConversionException(String msg)
   {
     super(msg);
   }

  public ConversionException( String msg, Throwable cause )
  {
    super( msg, cause );
  }

  public ConversionException( Throwable cause )
  {
    super( cause );
  }
 }


