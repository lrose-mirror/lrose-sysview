// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:18:21 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.euclid;

import java.awt.Point;

import edu.ucar.rap.euclid.Vector;


/******************************************************************
 * Class containing general Euclidean geometry functions.
 */

public final class Geometry
{
  /**
   * Machine epsilon to be used in calculations.
   */

  private static final double MACHINE_EPSILON = 0.000000001;

  //
  // No Constructor
  //

  /*********************************
   * Finds the distance between two Points.
   *
   * @param pt1    first point.
   * @param pt2    second point.
   *
   * @return       the distance between the two points in pixels.
   */

  public static double pointDistance(Point pt1, Point pt2)
  {
    double x_diff = (double)(pt1.x - pt2.x);
    double y_diff = (double)(pt1.y - pt2.y);

    double distance = Math.sqrt((x_diff * x_diff) + (y_diff * y_diff));

    return(distance);
  }


  /*********************************
   * Finds the projection of a point to a line.
   *
   * @param line_pt1    first point defining line.
   * @param line_pt2    second point defining line.
   * @param proj_pt     point to be projected onto the line
   *
   * @return            the point as projected onto the line, or
   *                      null if the points defining the line are
   *                      equal.
   */

  public static Vector perpProjection(Point line_pt1, Point line_pt2,
                                      Point proj_pt)
  {
    // Make sure the points defining the line are different

    if (line_pt1.x == line_pt2.x &&
        line_pt1.y == line_pt2.y)
      return(null);

    // Calculate the unit vector from line_pt1 to line_pt2

    Vector line = new Vector(line_pt2);
    line.subtract(line_pt1);

    Vector line_unit = new Vector(line);
    line_unit.toUnit();

    // Determine the components of the vector from line_pt1 to proj_pt

    Vector pt1_proj = new Vector(proj_pt);
    pt1_proj.subtract(line_pt1);

    // Calculate the dot product of pt1_proj and line_unit

    double dot_product = pt1_proj.dotProduct(line_unit);

    // Calculate the return point

    double point_x = (double)line_pt1.x + dot_product * line_unit.x;
    double point_y = (double)line_pt1.y + dot_product * line_unit.y;

    return new Vector(point_x, point_y);
  }


  /******************************
   * Determines if the given point lies on the given line segment.
   * This is all done as vectors because we need double precision.
   *
   * @param pt         point to check.
   * @param line_pt1   beginning of line segment.
   * @param line_pt2   end of line segment.
   *
   * return            true if the point lies on the line segment,
   *                     false otherwise.
   */

  public static boolean pointOnSegment(Vector pt,
                                       Vector line_pt1, Vector line_pt2)
  {
    // Calculate the vector components

    double dx1 = pt.x - line_pt1.x;
    double dy1 = pt.y - line_pt1.y;

    double dx2 = line_pt2.x - line_pt1.x;
    double dy2 = line_pt2.y - line_pt1.y;

    // Calculate the cross product to determine whether the point
    // is even on the line containing the segment.

    double cross_product = (dx1 * dy2) - (dy1 * dx2);

    if (Math.abs(dx1 * dy2 - dy1 * dx2) < MACHINE_EPSILON)
    {
      // Check that the point is on the same side of line_pt1 as line_pt2
      if (dx1 * dx2 + dy1 * dy2 >= -MACHINE_EPSILON)
      {
        if ((dx2 * dx2 + dy2 * dy2 - (dx1 * dx1 + dy1 * dy1)) >=
             -MACHINE_EPSILON)
          return(true);
        else
          return(false);
      }
      else
      {
        return(false);
      }
    }
    else
    {
      return(false);
    }

  }


  /******************************
   * Returns the second point constrained to a 90 degree line.  This is
   * used by drawing programs when constraining line drawing using the
   * shift key.
   *
   * @param line_begin    the first point on the constraining line.
   * @param line_end      the last point on the constraining line.
   * @param angle         the constraining angle in radians.
   *
   * return               the line end point constrained to the given angle.
   */

  public static Point constrainPointOnLine(Point line_begin,
                                           Point line_end)
  {
    return(constrainPointOnLine(line_begin.x, line_begin.y,
                                line_end.x, line_end.y));
  }


  /******************************
   * Returns the second point constrained to a 90 degree line.  This is
   * used by drawing programs when constraining line drawing using the
   * shift key.
   *
   * @param line_begin_x  the X coordinate of the first point on the
   *                        constraining line.
   * @param line_begin_y  the Y coordinate of the first point on the
   *                        constraining line.
   * @param line_end      the last point on the constraining line.
   *
   * return               the line end point constrained to the given angle.
   */

  public static Point constrainPointOnLine(int line_begin_x,
                                           int line_begin_y,
                                           Point line_end)
  {
    return(constrainPointOnLine(line_begin_x, line_begin_y,
                                line_end.x, line_end.y));
  }


  /******************************
   * Returns the second point constrained to a 90 degree line.  This is
   * used by drawing programs when constraining line drawing using the
   * shift key.
   *
   * @param line_begin    the first point on the constraining line.
   * @param line_end_x    the X coordinate of the last point on the
   *                        constraining line.
   * @param line_end_y    the Y coordinate of the last point on the
   *                        constraining line.
   *
   * return               the line end point constrained to the given angle.
   */

  public static Point constrainPointOnLine(Point line_begin,
                                           int line_end_x,
                                           int line_end_y)
  {
    return(constrainPointOnLine(line_begin.x, line_begin.y,
                                line_end_x, line_end_y));
  }


  /******************************
   * Returns the second point constrained to a 90 degree line.  This is
   * used by drawing programs when constraining line drawing using the
   * shift key.
   *
   * @param line_begin_x  the X coordinate of the first point on the
   *                        constraining line.
   * @param line_begin_y  the Y coordinate of the first point on the
   *                        constraining line.
   * @param line_end_x    the X coordinate of the last point on the
   *                        constraining line.
   * @param line_end_y    the Y coordinate of the last point on the
   *                        constraining line.
   *
   * return               the line end point constrained to the given angle.
   */

  public static Point constrainPointOnLine(int line_begin_x,
                                           int line_begin_y,
                                           int line_end_x,
                                           int line_end_y)
  {
    Point return_pt = new Point();

    int x_diff = line_end_x - line_begin_x;
    int y_diff = line_end_y - line_begin_y;

    if (Math.abs(x_diff) > Math.abs(y_diff))
    {
      return_pt.x = line_end_x;
      return_pt.y = line_begin_y;
    }
    else
    {
      return_pt.x = line_begin_x;
      return_pt.y = line_end_y;
    }

    return(return_pt);
  }


} // end of class Geometry
