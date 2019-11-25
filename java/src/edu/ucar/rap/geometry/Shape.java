/**=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
 ** Copyright UCAR (c) 2008
 ** University Corporation for Atmospheric Research(UCAR)
 ** National Center for Atmospheric Research(NCAR)
 ** Research Applications Laboratory(RAL)
 ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
 *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
 * Created by dumont on Feb 4, 2008 
 */
package edu.ucar.rap.geometry;

import edu.ucar.rap.util.geo.GeoArea;
import edu.ucar.rap.util.geo.GeoLocation;

import java.awt.geom.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.logging.Logger;

public class Shape {

  public static final Logger _log = Logger.getLogger( Shape.class.getName() );

  /**
   * Determines whether the given point lies within the given distance of one of the edges of the
   * given shape. The shape must be comprised of linear path segments.
   *
   * @param shape     the Shape who's edges to test
   * @param point     the Point we are testing overlap with
   * @param distance  the double maximum distance, inclusive, that the point can be from the edge
   * @return true if the point is within the given distance from any of the edges, false otherwise
   */
  public static boolean intersects( java.awt.Shape shape, Point2D point, double distance ) {

    // First test whether the point is even within the minimum distance of the shape's bounding box
    Rectangle bounds = shape.getBounds();
    if( point.getX() < bounds.x - distance || point.getX() > bounds.x + bounds.width + distance ||
        point.getY() < bounds.y - distance || point.getY() > bounds.y + bounds.height + distance ) {
      return false;
    }

    double[] currentSegment = new double[6];
    int segmentType;
    double startX = Double.NaN, startY = Double.NaN, endX = Double.NaN, endY = Double.NaN;
    double pathOriginX = Double.NaN, pathOriginY = Double.NaN;
    double distSquared = Math.pow( distance, 2 );
    for( PathIterator pathIterator =
        shape.getPathIterator( null ); !pathIterator.isDone(); pathIterator.next() ) {

      // Get the current segment's info and initialize the points
      segmentType = pathIterator.currentSegment( currentSegment );

      // Based on the type of this point, determine how it relates to the previous points
      if(  segmentType == PathIterator.SEG_MOVETO ) {
        pathOriginX = endX = currentSegment[0];
        pathOriginY = endY = currentSegment[1];
        continue;
      } else if( segmentType == PathIterator.SEG_LINETO ) {
        startX = endX;
        startY = endY;
        endX = currentSegment[0];
        endY = currentSegment[1];
      } else if( segmentType == PathIterator.SEG_CLOSE ) {
        startX = endX;
        startY = endY;
        endX = pathOriginX;
        endY = pathOriginY;
      }  else {
        _log.warning( "Cannot determine the intersection of a Point with a Shape defined by a non-linear path! Returning false.");
        return false;
      }

      // Test for proximity within the given distance
      if( Line2D.ptSegDistSq( startX, startY, endX, endY, point.getX(), point.getY()) <= distSquared ) {
      return true;
    }
    }
    return false;
  }

  /**
   * Creates a new AWT Path2D.Double Shape from the given GeoArea. This is useful for performing
   * geometric operations on the Shape that couldn't be performed on a GeoArea (like intersections).
   * @param area  a GeoArea to convert
   * @return  a new Path2D.Double Shape of the given GeoArea
   */
  public static Path2D.Double geoArea2AwtShape( GeoArea area ) {
    List<GeoLocation> points = area.getPoints();
    Path2D.Double shape = new Path2D.Double();
    GeoLocation point = points.get( 0 );
    shape.moveTo( point.getLongitude(), point.getLatitude() );
    for( int i=1; i<points.size(); i++ ) {
      point = points.get( i );
      shape.lineTo( point.getLongitude(), point.getLatitude() );
    }
    return shape;
  }


}
