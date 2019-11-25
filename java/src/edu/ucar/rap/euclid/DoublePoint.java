// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:17:34 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.euclid;


/********************************************************************
 * Class representing a lat/lon location
 *
 * @author Nancy Rehak
 */

public class DoublePoint
{
  ////////////////////
  // Public members //
  ////////////////////

  /**
   * Point X location
   */

  public double x;

  /**
   * Point Y location
   */

  public double y;


  //////////////////
  // Constructors //
  //////////////////

  /***********************************
   * Constructor
   *
   * @param x     Point X location
   * @param y     Point Y location
   */

  public DoublePoint(double x, double y)
  {
    this.x = x;
    this.y = y;
  }
  

  //////////////////////////
  // Input/Output methods //
  //////////////////////////

  /***********************************
   * Converts the object to a string value
   *
   * @return  the String equivalent of the object for printing.
   */

  public String toString()
  {
    return "edu.ucar.rap.euclid.DoublePoint[x=" + x + ",y=" + y + "]";
  }
  
}
