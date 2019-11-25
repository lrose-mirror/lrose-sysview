// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:17:59 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.euclid;

import java.awt.Point;


/********************************************************************
 * Class representing an exception that is thrown when a point is
 * found to be outside of the defined grid.
 *
 * @author Nancy Rehak
 */

public class PointOutsideGridException extends Exception
{
  /***********************************
   * "Null" constructor.
   */

  public PointOutsideGridException()
  {
    super("Point outside of given grid");
  }
  
  /***********************************
   * Error message constructor.
   *
   * @param msg  error message for the exception.
   */

  public PointOutsideGridException(String msg)
  {
    super("Point outside of given grid: " + msg);
  }
  
  /***********************************
   * XY point constructor.
   */

  public PointOutsideGridException(Point xy_point)
  {
    super("Point outside of given grid");

    _xyPoint = xy_point;
  }
  

  ////////////////////
  // Access methods //
  ////////////////////

  /***********************************
   * Retrieve the XY point that is outside of the grid.
   *
   * @return the XY point that is outside of the grid.
   */

  public Point getXYPoint()
  {
    return _xyPoint;
  }
  

  /////////////////////
  // Private members //
  /////////////////////

  private Point _xyPoint = null;
  
}
