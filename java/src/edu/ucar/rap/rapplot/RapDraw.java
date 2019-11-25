// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/20 16:2:19 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.rapplot;

import java.awt.Graphics;
import java.awt.Point;

import edu.ucar.rap.rapmath.MathMacros;


/******************************************************************
 * Class containing general drawing utility functions.
 */

public final class RapDraw
{
  //
  // No Constructor
  //

  /******************************
   * Draws an arrow from the given start point to the given end point,
   * using the given head angle and head length.
   *
   * @param g            Graphics object used for drawing.
   * @param start        Starting point of arrow.
   * @param end          Ending point of arrow.
   * @param head_angle   Arrow head angle in degrees.
   * @param head_length  Arrow head length.
   */

  public static void drawArrow(Graphics g, Point start, Point end,
                               double head_angle, double head_length)
  {
    // Draw in the line

    g.drawLine(start.x, start.y, end.x, end.y);

    // Calculate the arrow slope in radians

    double arrow_slope = getLineSlope(start, end);

    // Get the points for drawing the arrowhead

    int [] poly_x = new int [3];
    int [] poly_y = new int [3];

    getArrowheadPoints(head_length, head_angle, arrow_slope,
                       end, poly_x, poly_y);

    g.drawPolyline(poly_x, poly_y, 3);

  }  // end of drawArrow()


  /******************************
   * Draws an arrow from the given start point to the given end point,
   * using the given head angle and head length.  In this case the
   * arrowhead is filled.
   *
   * @param g            Graphics object used for drawing.
   * @param start        Starting point of arrow.
   * @param end          Ending point of arrow.
   * @param head_angle   Arrow head angle in degrees.
   * @param head_length  Arrow head length.
   */

  public static void fillArrow(Graphics g, Point start, Point end,
                               double head_angle, double head_length)
  {
    // Draw in the line

    g.drawLine(start.x, start.y, end.x, end.y);

    // Calculate the arrow slope in radians

    double arrow_slope = getLineSlope(start, end);

    // Calculate the points for the arrowhead

    int [] poly_x = new int [3];
    int [] poly_y = new int [3];

    getArrowheadPoints(head_length, head_angle, arrow_slope,
                       end, poly_x, poly_y);

    g.fillPolygon(poly_x, poly_y, 3);

  }  // end of fillArrow()


  /*********************
   * Gets the slope of a line.
   *
   * @param start     the starting point of the line.
   * @param end       the ending point of the line.
   *
   * @return          the slope of the line.
   */

  private static double getLineSlope(Point start, Point end)
  {
    double line_slope;

    if (start.x == end.x && start.y == end.y)
      line_slope = 0.0;
    else
      line_slope = Math.atan2((double)(start.y - end.y),
                              (double)(start.x - end.x));

    return(line_slope);
  }


  /**************************
   * Gets the points for the polyine/polygon used for the arrowhead.
   *
   * @param head_length    the length of each side of the arrowhead.
   * @param head_angle     the angle between each side of the arrowhead
   *                         and the arrow shaft.
   * @param arrow_slope    the arrow shaft angle.
   * @param end            the end point of the arrow.
   * @param poly_x         returned -- the X points of the arrowhead (the
   *                         array must have at least 3 elements).
   * @param poly_y         returned -- the Y points of the arrowhead (the
   *                         array must have at least 3 elements).
   */

  private static void getArrowheadPoints(double head_length,
                                         double head_angle,
                                         double arrow_slope,
                                         Point end,
                                         int [] poly_x,
                                         int [] poly_y)
  {
    double head_slope;

    head_slope = arrow_slope + (head_angle * MathMacros.DEG_TO_RAD);
    poly_x[0] = end.x + (int)(head_length * Math.cos(head_slope));
    poly_y[0] = end.y + (int)(head_length * Math.sin(head_slope));

    poly_x[1] = end.x;
    poly_y[1] = end.y;

    head_slope = arrow_slope - (head_angle * MathMacros.DEG_TO_RAD);
    poly_x[2] = end.x + (int)(head_length * Math.cos(head_slope));
    poly_y[2] = end.y + (int)(head_length * Math.sin(head_slope));

  }

} // end of class RapDraw
