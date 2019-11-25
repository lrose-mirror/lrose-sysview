/**=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
 ** Copyright UCAR (c) 2005 - 2006
 ** University Corporation for Atmospheric Research(UCAR)
 ** National Center for Atmospheric Research(NCAR)
 ** Research Applications Laboratory(RAL)
 ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
 *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
 * Created by braeckel on Feb 1, 2008
 */
package edu.ucar.rap.geometry;

import java.awt.geom.Line2D;
import java.awt.geom.Point2D;


/**
 * Line geometry algorithms.  Where possible, this class uses core Java geometric classes to do
 * calculations (such as Point2D)
 */
public class Line
{

  /**
   * Calculate the point of intersection of two lines.  Null is returned if the lines do not intersect
   * @param line1
   * @param line2
   * @return
   */
  public static Point2D intersection( Line2D line1, Line2D line2 )
  {
    Point2D.Double intersection = new Point2D.Double();

    double denom = ((line2.getP2().getY() - line2.getP1().getY())*(line1.getP2().getX() - line1.getP1().getX())) -
                   ((line2.getP2().getX() - line2.getP1().getX())*(line1.getP2().getY() - line1.getP1().getY()));

    double nume_a = ((line2.getP2().getX() - line2.getP1().getX())*(line1.getP1().getY() - line2.getP1().getY())) -
                    ((line2.getP2().getY() - line2.getP1().getY())*(line1.getP1().getX() - line2.getP1().getX()));

    double nume_b = ((line1.getP2().getX() - line1.getP1().getX())*(line1.getP1().getY() - line2.getP1().getY())) -
                    ((line1.getP2().getY() - line1.getP1().getY())*(line1.getP1().getX() - line2.getP1().getX()));

    if(denom == 0.0f)
    {
      if(nume_a == 0.0f && nume_b == 0.0f)
      {
        //COINCIDENT
        return null;
      }
      //PARALLEL
      return null;
    }

    double ua = nume_a / denom;
    double ub = nume_b / denom;

    if(ua >= 0.0f && ua <= 1.0f && ub >= 0.0f && ub <= 1.0f)
    {
      // Get the intersection point.
      intersection.x = line1.getP1().getX() + ua*(line1.getP2().getX() - line1.getP1().getX());
      intersection.y = line1.getP1().getY() + ua*(line1.getP2().getY() - line1.getP1().getY());

      //INTERSECTING
      return intersection;
    }

    //NOT INTERESECTING
    return null;
  }
}
