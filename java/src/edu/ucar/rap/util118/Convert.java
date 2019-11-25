// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:4:13 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util118;


/******************************************************************
 * Class containing general conversion functions.
 */

public final class Convert
{
  //
  // No Constructor
  //

  /*********************************
   * Converts a Java byte value (which is always signed) to an
   * unsigned value.  The result is stored in an integer since
   * a byte cannot, by definition, store the converted value.
   *
   * @param byte_value   byte value to be converted.
   *
   * @return             the "unsigned value" of the byte.
   */

  public static int toUnsigned(byte byte_value)
  {
    return byte_value & 0xff;
  }

  public static int shortToUnsigned(short short_value)
  {
    return short_value & 0xffff;
  }
} // end of class Convert
