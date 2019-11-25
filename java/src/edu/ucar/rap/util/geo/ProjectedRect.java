// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:51:35 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.geo;

import java.awt.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;

public class ProjectedRect extends LonLatArea
{
  private List<Point> _points = new ArrayList<Point>();

  /**
   * No args constructor. Creates a projected rectangle with no information.
   */
  public ProjectedRect() {
  }

  /**
   * Creates a projected rectangle object with the given points. The area defined is that which lies
   * on the right hand side of the points, moving along the points in iteration order. The points
   * may be defined in any cartesian coordinate units: lat/lon, meters, grid indecies, etc.
   * @param points
   */
  public ProjectedRect( List<Point2D.Double> points ) {
    super();
    Point2D.Double[] pointArray = new Point2D.Double[ points.size() ];
    points.toArray( pointArray );
    setPoints( LonLatPoint.convert( pointArray ) );
  }
}
