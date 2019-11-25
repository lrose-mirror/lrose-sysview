// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:51:29 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * LonLatArea
 *
 */
package edu.ucar.rap.util.geo;

import edu.ucar.rap.util.log.RapLogLevel;

import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;


/**
 * The Area is assumed to be closed, so there is no need to set end point =
 * start point.
 *
 * Adapted from edu.ucar.rap.datacanvas.LatLonAreaData
 */
public class LonLatArea implements Cloneable, Serializable, GeoArea
{
  private static final Logger _log = Logger.getLogger( LonLatArea.class.getName(  ) );

  // Edge finding definitions
  public static final int NO_EDGE = 0;
  public static final int N_EDGE = 1;
  public static final int E_EDGE = 2;
  public static final int S_EDGE = 3;
  public static final int W_EDGE = 4;

  //invalid value used to define slope of a vertical line
  public static final double VERTICAL_LINE_SLOPE = 99999;
  private LonLatPoint[] _points;
  private Point2D.Double _min;
  private Point2D.Double _max;
  private GeoLocation _centroid;
  private Point2D.Double _NWcorner;
  private Point2D.Double _NEcorner;
  private Point2D.Double _SWcorner;
  private Point2D.Double _SEcorner;
  private Rectangle2D.Double _bounds;
  protected boolean _cornersCalculated = false;

  public LonLatArea()
  {
    //this doesn't technically need to be here, but it helps ensure that the constructor
    //is creating the same state as a call to setPoints() with an empty array
    setPoints( new Point2D.Double[0] );
  }

  /**
   * Basic constructor
   */
  public LonLatArea( int numPoints, Point2D.Double[] points )
  {
    super(  );

    setPoints( points );
  }

  public LonLatArea( int numPoints, LonLatPoint[] points )
  {
    this( numPoints, LonLatPoint.convert( points ) );
  }

  protected LonLatArea( LonLatArea area )
  {
    super(  );

    _points = area.getLonLatPoints();
    _min = area.getMin(  );
    _max = area.getMax(  );
    _centroid = area.getCentroid(  );
    _NWcorner = area.getNWcorner(  );
    _NEcorner = area.getNEcorner(  );
    _SWcorner = area.getSWcorner(  );
    _SEcorner = area.getSEcorner(  );
    _cornersCalculated = area._cornersCalculated;
  }

  public Object clone(  )
  {
    return new LonLatArea( this );
  }

  /*
   * Determine whether the given point is inside this area
   * Converted from EG_inside_poly() in libs/euclid/src/geometry/inside_poly.c
   */
  public boolean contains( GeoLocation point )
  {
    return contains( point.getLongitude(  ), point.getLatitude(  ) );
  }

  /*
   * Determine whether the given point is inside this area
   * Converted from EG_inside_poly() in libs/euclid/src/geometry/inside_poly.c
   */
  public boolean contains( float lon, float lat )
  {
    Point2D.Double[] points = getPointsArray(  );
    int n = points.length;  /* point index; i1 = i-1 mod n */
    int i;  /* point index; i1 = i-1 mod n */
    int i1;  /* point index; i1 = i-1 mod n */
    double x;  /* x intersection of e with ray */
    int crossings = 0;  /* number of edge/ray crossings */
    Point2D.Double q = new Point2D.Double(  );

    q.x = lon;
    q.y = lat;

    /* For each edge e=(i-1,i), see if crosses ray. */
    for( i = 0; i < n; i++ )
    {
      i1 = ( ( i + n ) - 1 ) % n;

      /* if e straddles the x-axis... */
      if( ( ( points[ i ].y > q.y ) && ( points[ i1 ].y <= q.y ) ) ||
          ( ( points[ i1 ].y > q.y ) && ( points[ i ].y <= q.y ) ) )
      {
        /* e straddles ray, so compute intersection with ray. */
        x = points[ i1 ].x +
          (
            ( ( q.y - points[ i1 ].y ) * ( points[ i ].x - points[ i1 ].x ) ) / (
              points[ i ].y - points[ i1 ].y
             )
           );

        /* crosses ray if strictly positive intersection. */
        if( x > q.x )
        {
          crossings++;
        }
      }
    }

    /* q inside if an odd number of crossings. */
    return ( crossings % 2 ) == 1;
  }

  /**
   * Determines if one LonLatArea is wholly contained within another
   * LonLatArea, calls contains( float lon, float lat )
   * @param polyArea
   * @return boolean
   */
  public boolean contains( LonLatArea polyArea )
  {
    boolean contains = false;
    int numPointsContained = 0;

    //obtain the lon and lat for each point in the polyArea
    Point2D.Double[] polyPoints = polyArea.getPointsArray(  );
    LonLatPoint[] llPoints = LonLatPoint.convert( polyPoints );

    for( int i = 0; i < llPoints.length; i++ )
    {
      if( this.contains( llPoints[ i ].getLongitude(  ),
            llPoints[ i ].getLatitude(  ) ) )
      {
        numPointsContained++;
      }
    }

   //if all of the points that make up this polygon lie inside the other
   //then numPointsContained should be == number of points that
   //make up this polygon
   //change this criteria if checking for partial containment
   if( numPointsContained == llPoints.length )
   {
     return true;
   }
   else
   {
     return false;
   }
  }

  /**
   * Determines which edge of the area the given point lies over, if at all. The
   * radius to check must be given as a decimal percentage of the width of the
   * area, between 0 and 1. The algorithm detects when the given point is near one
   * of the segments of the area, then attempts to determine which "edge" the point
   * is on by comparing it to the min and max lat and lon. Irregularly shaped areas
   * may not behave properly.
   * @param point   the LonLatPoint to be checked
   * @param radius  the double radius within which to check, as a proportion of
   *                the area width, scaled from 0 to 1. 0.01 is a good default.
   * @return  an integer representing the edge over which the point lies, one of<br>
   *          edu.ucar.rap.jade.util.geo.LonLatArea.NO_EDGE, <br>
   *          edu.ucar.rap.jade.util.geo.LonLatArea.N_EDGE, <br>
   *          edu.ucar.rap.jade.util.geo.LonLatArea.E_EDGE, <br>
   *          edu.ucar.rap.jade.util.geo.LonLatArea.S_EDGE, or<br>
   *          edu.ucar.rap.jade.util.geo.LonLatArea.W_EDGE <br>
   *          returns NO_EDGE if the radius is not between 0 and 1.
   */
  public int intersects( LonLatPoint point, double radius )
  {
    Point2D.Double[] points = getPointsArray(  );
    int n = points.length;  // point index; i1 = i-1 mod n
    int i2;
    double x;  // x intersection of e with ray
    int crossings = 0;  // number of edge/ray crossings
    Point2D.Double q = new Point2D.Double(  );

    // compute the radius
    if( ( radius > 1 ) || ( radius < 0 ) )
    {
      _log.log( RapLogLevel.DVLPR_WARNING,
        "LonLatArea.intersects() radius: " + radius +
        " must be between 0 and 1!" );

      /*return NO_EDGE;*/
      throw new RuntimeException( "LonLatArea.intersects() radius must be between 0 and 1" );
    }

    double rad = Math.abs( _max.x - _min.x ) * radius;
    q.x = point.getLongitude(  );
    q.y = point.getLatitude(  );

    // For each edge e=(i-1,i), see if crosses ray
    for( int i = 0; i < n; i++ )
    {
      i2 = ( ( ( i + n ) - 1 ) % n );

      // If the point straddles the x and y axis
      if( (
            (
              ( ( points[ i ].y + rad ) > q.y ) &&
              ( ( points[ i2 ].y - rad ) <= q.y )
             ) ||
            (
              ( ( points[ i2 ].y + rad ) > q.y ) &&
              ( ( points[ i ].y - rad ) <= q.y )
             )
           ) &&
          (
            (
              ( ( points[ i ].x + rad ) > q.x ) &&
              ( ( points[ i2 ].x - rad ) <= q.x )
             ) ||
            (
              ( ( points[ i2 ].x + rad ) > q.x ) &&
              ( ( points[ i ].x - rad ) <= q.x )
             )
           ) )
      {
        // Figure out the segment's orientation and which side we are on
        if( Math.abs( points[ i ].x - points[ i2 ].x ) > Math.abs( points[ i ].y -
              points[ i2 ].y ) )
        {
          // horizontal edge
          if( Math.abs( _max.y - q.y ) < Math.abs( _min.y - q.y ) )
          {
            return N_EDGE;
          }
          else
          {
            return S_EDGE;
          }

          // vertical edge
        }
        else
        {
          if( Math.abs( _max.x - q.x ) < Math.abs( _min.x - q.x ) )
          {
            return E_EDGE;
          }
          else
          {
            return W_EDGE;
          }
        }
      }
    }

    return NO_EDGE;
  }

  /**
   *  Determines if there is overlap between the edges of this
   *  polygon and the edges of another. Overlap occurs
   *  when the line of one polygon intersects
   *  with the line of another polygon.
   *
   *
   *  Starting with the equation for a line:
   *      y = mx + b
   *     any point (x,y) on line1 satisfies y1 = m1x + b1, therefore the intersection
   *        point also satisfies line2's equation: y2 = m2x + b2
   *           m1x + b1 = m2x + b2, solve for x:
   *            ( b2 - b1 )/( m1 - m2 ) = x
   *
   *    for each polygon, do the following for each line:
   *     a) capture the endpoints as Point2D.Double : ( x1, y1) , ( x2, y2 )
   *     b) obtain m: ( y2 - y1 ) / ( x2 - x1 )
   *     c) obtain y-intercept:  b = y - mx
   *
   *  use the above to determine if the lines from one polygon intersect those of another polygon
   *  the following special cases are checked:
   *     a) check for vertical lines ( divide by zero in calculation of slope)
   *     b) check for parallel lines: m1 = m2
   *     c) check for collinear lines: m1 = m2 AND b1 = b2, treat this as an intersection
   *
   *
   */
  public boolean edgesIntersect( LonLatArea area )
  {
    int intersectingLineCount = 0;
    double X;
    double Y;

    //let the invoking LonLatArea be poly1
    //get the points that make up each polygon
    Point2D.Double[] pointsPoly1 = this.getPointsArray(  );
    Point2D.Double[] pointsPoly2 = area.getPointsArray(  );

    //if necessary, add the end point to close the polygon
    Point2D.Double[] allPtsPoly1 = closePolygon( pointsPoly1.length, pointsPoly1 );
    Point2D.Double[] allPtsPoly2 = closePolygon( pointsPoly2.length, pointsPoly2 );

    //create the lines, calculate slopes and intersections
    //and keep track of intersections as they are found
    List poly1Lines = new ArrayList(  );
    List poly2Lines = new ArrayList(  );

    for( int i = 0; i < ( allPtsPoly1.length - 1 ); i++ )
    {
      poly1Lines.add( new Line( allPtsPoly1[ i ], allPtsPoly1[ i + 1 ] ) );
    }

    for( int j = 0; j < ( allPtsPoly2.length - 1 ); j++ )
    {
      poly2Lines.add( new Line( allPtsPoly2[ j ], allPtsPoly2[ j + 1 ] ) );
    }



    //  now solve for X to determine if an intercept occurs:
    //  x = ( b2 - b1 )/ ( m1 - m2 )
    //  NOTE:  it is assumed that the polygon consists of at least three points
    //         so that the following condition applies:
    //         number of *unique* points = number of lines = number of
    //         slopes = number of y-intercepts
    for (Object poly1Line : poly1Lines) {
      for (Object poly2Line : poly2Lines) {
        double b1 = ((Line) poly1Line).getYIntercept();
        double b2 = ((Line) poly2Line).getYIntercept();
        double m1 = ((Line) poly1Line).getSlope();
        double m2 = ((Line) poly2Line).getSlope();

        Line line1 = (Line) poly1Line;
        Line line2 = (Line) poly2Line;

        /*Some special cases to consider:
           1) two vertical lines
           2) one vertical line
           3) parallel, non-vertical lines
         */

        //two vertical lines
        if (line1.isVerticalLine() && line2.isVerticalLine()) {
          //if X of line1 = X line2 and at least one line has an
          //endpoint that lies within the other line, there is an
          //intersection
          Point2D.Double[] ptsL1 = line1.getEndPoints();
          Point2D.Double[] ptsL2 = line2.getEndPoints();

          if (ptsL1[0].getX() == ptsL2[0].getX()) {
            if (line1.isOverlap(line2)) {
              intersectingLineCount++;
            }
          }
        }

        //one vertical line
        else if ((line1.isVerticalLine() && !line2.isVerticalLine()) ||
            (!line1.isVerticalLine() && line2.isVerticalLine())) {
          //equation for vertical line is X = m , substitute X into
          //other line's equation to obtain Y, if point X,Y lies
          //on both lines, then there is an intersection
          Point2D.Double[] ptsL1 = line1.getEndPoints();
          Point2D.Double[] ptsL2 = line2.getEndPoints();
          Point2D.Double point;

          if (line1.isVerticalLine()) {
            //solve for Y in line 2 Y = m2x + b2
            Y = (ptsL1[0].getX() * line2.getSlope()) + line2.getYIntercept();

            point = new Point2D.Double(ptsL1[0].getX(), Y);
          } else
          //line2 is the vertical line
          {
            //solve for Y in line 1 Y = m2x + b2
            Y = (ptsL2[0].getX() * line1.getSlope()) + line1.getYIntercept();

            point = new Point2D.Double(ptsL2[0].getX(), Y);
          }

          //if this point falls inside of both line1 and line2,
          //then this is a valid intersection
          if (Line.isBetweenEndPoints(point, line1) && Line.isBetweenEndPoints(point, line2)) {
            intersectingLineCount++;
          }
        } else {
          //check for parallel lines: m1 = m2
          if (m1 == m2) {
            //check if collinear: m1 = m2 and b1 = b2, treat as intersecting
            if (b1 == b2) {
              //check that there is overlap between these collinear lines, if
              //there is, then consider it an intersection
              if (((Line) poly1Line).isOverlap(((Line) poly2Line))) {
                intersectingLineCount++;
              }
            }
          } else
          //proceed with calculations without fear of dividing by zero
          //after you obtain X, then use y= m1x + b1 to get Y
          {
            X = (b2 - b1) / (m1 - m2);
            Y = (m1 * X) + b1;

            //check that this falls between the endpoints for both lines, if
            //this does, then we have an intersection
            Point2D.Double intersectingPoint = new Point2D.Double(X, Y);

            if (Line.isBetweenEndPoints(intersectingPoint, (Line) poly1Line) &&
                Line.isBetweenEndPoints(intersectingPoint, (Line) poly2Line)) {
              intersectingLineCount++;
            }
          }
        }
      }
    }

    return intersectingLineCount > 0;
  }

  /**
   * Tests for topological intersection between two areas, i.e. whether any area
   * or edge is shared.
   * @param area The other area for which to test intersection
   * @return true if there is a topological intersection between the two areas
   */
  public boolean intersects( LonLatArea area )
  {
    if ( edgesIntersect( area )) return true;
    if ( this.contains( area )) return true;
    return( area.contains( this ) );
  }

  public Point2D.Double[] closePolygon( int numPoints, Point2D.Double[] points )
  {
    // Make room for a closing point to close the polygon
    // if the end point does not equal start point.
    if( !points[ 0 ].equals( points[ numPoints - 1 ] ) )
    {
      numPoints = numPoints + 1;
    }

    Point2D.Double[] closedPolyPoints = new Point2D.Double[ numPoints ];
    System.arraycopy( points, 0, closedPolyPoints, 0, numPoints - 1 );
    closedPolyPoints[ numPoints - 1 ] = new Point2D.Double( closedPolyPoints[ 0 ].getX(  ),
        closedPolyPoints[ 0 ].getY(  ) );

    return closedPolyPoints;
  }

  /**
   * Calculates the four corner points of the area, if the area has a generally
   * rectangular shape. The corners are defined as the four points which form
   * angles with their surrounding points of less than 120 degrees. If exactly
   * four such points can be determined, they are set in the corner point member
   * variables. If exactly four such points cannot be determined, the corner point
   * member variables are set to null. This method only performs the search once.
   */
  // Todo: Fix this so determines directionality from the *VIEW* -- not based on Lon/Lat values!
  private void calcCorners(  )
  {
    // Don't redo this, if we have already done it
    if( _cornersCalculated )
    {
      return;
    }

    // Iterate over the points
    Point2D.Double pVertex = null;
    Point2D.Double pRay1 = null;
    Point2D.Double pRay2 = null;
    java.util.List corners = new ArrayList(  );

    //    Point2D.Double[] corners = new Point2D.Double[4];
    double x1;

    //    Point2D.Double[] corners = new Point2D.Double[4];
    double theta1;

    //    Point2D.Double[] corners = new Point2D.Double[4];
    double x2;

    //    Point2D.Double[] corners = new Point2D.Double[4];
    double theta2;

    //    Point2D.Double[] corners = new Point2D.Double[4];
    double angle;
    double target = Math.PI / 2;
    double threshold = ( Math.PI / 2 ) - ( Math.PI / 12 );
    int n = _points.length;
    if( _points[0].equals( _points[ _points.length-1 ] ) ) {
      n--;
    }
    int numCorners = 0;

    for( int i = 0; i < n; i++ )
    {
      pVertex = LonLatPoint.convert( _points[ i ] );
      pRay1 = LonLatPoint.convert(
          _points[ ( ( ( i + n ) - 1 ) % n ) ] );
      pRay2 = LonLatPoint.convert(
          _points[ ( ( i + n + 1 ) % n ) ] );

      // Calculate the slopes of the two rays
      x1 = ( pRay1.x - pVertex.x );

      if( x1 == 0 )
      {
        x1 = 0.0000001;
      }

      theta1 = Math.atan( ( pRay1.y - pVertex.y ) / x1 );
      x2 = ( pRay2.x - pVertex.x );

      if( x2 == 0 )
      {
        x2 = 0.0000001;
      }

      theta2 = Math.atan( ( pRay2.y - pVertex.y ) / x2 );

      // Calculate the angle between the slopes
      angle = theta1 - theta2;

      if( Math.abs( Math.abs( angle ) - target ) < threshold )
      {
        // Add this corner to our list
        corners.add( pVertex );
        numCorners++;
      }
    }

    // If we found 4 corners, order them
    if( numCorners == 4 )
    {
      Point2D.Double corner = null;
      Point2D.Double otherCorner = null;

      for( int i = 0; i < 4; i++ )
      {
        corner = (Point2D.Double) corners.get( i );

        int xRating = 0;
        int yRating = 0;

        for( int j = 0; j < 4; j++ )
        {
          if( i == j )
          {
            continue;
          }

          otherCorner = (Point2D.Double) corners.get( j );

          if( corner.x < otherCorner.x )
          {
            xRating--;
          }
          else
          {
            xRating++;
          }

          if( corner.y < otherCorner.y )
          {
            yRating--;
          }
          else
          {
            yRating++;
          }
        }

        if( ( xRating > 0 ) && ( yRating > 0 ) )
        {
          _NEcorner = corner;
        }
        else if( ( xRating > 0 ) && ( yRating < 0 ) )
        {
          _SEcorner = corner;
        }
        else if( ( xRating < 0 ) && ( yRating > 0 ) )
        {
          _NWcorner = corner;
        }
        else if( ( xRating < 0 ) && ( yRating < 0 ) )
        {
          _SWcorner = corner;
        }
      }
    }

       // This method has not been verified/tested
       //if there are more than 4 corners (or they can't be calculated using this method)
       //then try to derive them another way.  Find the distance from the "perfect"
       //corner points, and use the point that is closest to those perfect points
       //as the corner point
       else if( numCorners > 4 )
       {
         Point2D.Double bestNWCorner = new Point2D.Double( -179.999, 89.999 );
         Point2D.Double bestSWCorner = new Point2D.Double( -179.999, -89.999 );
         Point2D.Double bestNECorner = new Point2D.Double( 179.999, 89.999 );
         Point2D.Double bestSECorner = new Point2D.Double( 179.999, -89.999 );
         Point2D.Double nwCorner = null,swCorner = null,neCorner = null ,seCorner = null,curPoint;
         double nwCornerDist = Double.MAX_VALUE,
           swCornerDist = Double.MAX_VALUE,
           neCornerDist = Double.MAX_VALUE,
           seCornerDist = Double.MAX_VALUE,
           curDist;
       //find the closest point to each corner
         for( int i = 0; i < _points.length; i++ )
         {
           curPoint = new Point2D.Double( _points[i].getLongitude(), _points[i].getLatitude() );
       //NW
           curDist = curPoint.distanceSq( bestNWCorner );
           if( nwCorner == null ||
               curDist < nwCornerDist )
           {
             nwCornerDist = curDist;
             nwCorner = curPoint;
           }
       //NE
           curDist = curPoint.distanceSq( bestNECorner );
           if( neCorner == null ||
               curDist < neCornerDist )
           {
             neCornerDist = curDist;
             neCorner = curPoint;
           }
       //SE
           curDist = curPoint.distanceSq( bestSECorner );
           if( seCorner == null ||
               curDist < seCornerDist )
           {
             seCornerDist = curDist;
             seCorner = curPoint;
           }
       //SW
           curDist = curPoint.distanceSq( bestSWCorner );
           if( swCorner == null ||
               curDist < swCornerDist )
           {
             swCornerDist = curDist;
             swCorner = curPoint;
           }
         }
         _NEcorner = neCorner;
         _SEcorner = seCorner;
         _NWcorner = nwCorner;
         _SWcorner = swCorner;
       }
    _cornersCalculated = true;
  }

  ////////////////////
  // Access Methods //
  ////////////////////

  /**
   * Gets the entire centroid
   * @return the center point of this area
   */
  public GeoLocation getCentroid(  )
  {
    return _centroid;
  }

  /**
   * Gets the latitude of the centroid point of the area.
   */
  public double getLatCentroid(  )
  {
    return _centroid.getLatitude();
  }

  /**
   * Gets the longitude of the centroid point of the area.
   */
  public double getLonCentroid(  )
  {
    return _centroid.getLongitude(  );
  }

  /**
   * Gets the minimum latitude and longitude of the area. This defines a point
   * which would be at the lower left corner of the area's bounding box.
   *
   * @return a Point2D.Double containing the minimum lat and lon
   */
  public Point2D.Double getMin(  )
  {
    return _min;
  }

  /**
   * Gets the maximum latitude and longitude of the area. This defines a point
   * which would be at the upper right corner of the area's bounding box.
   *
   * @return a Point2D.Double containing the maximum lat and lon
   */
  public Point2D.Double getMax(  )
  {
    return _max;
  }

  /**
   * Gets the point which forms a corner in the upper right part of this area.
   * The point is defined as the upper-right-most of four points which are at the
   * vertices of angles of less than 120 degrees. If the shape is such that no
   * such points can be found, the corner points are all null.
   *
   * @return a Point2D.Double containing the NorthEast-most Point, or null
   */
  public Point2D.Double getNEcorner(  )
  {
    calcCorners(  );

    if (_NEcorner == null) _log.severe("Returning null NEcorner for LatLonArea:" + this);

    return _NEcorner;
  }

  public void setNEcorner(Point2D.Double corn)
  {
    _NEcorner = corn;
  }

  /**
   * Gets the point which forms a corner in the upper left part of this area.
   * The point is defined as the upper-left-most of four points which are at the
   * vertices of angles of less than 120 degrees. If the shape is such that no
   * such points can be found, the corner points are all null.
   *
   * @return a Point2D.Double containing the NorthWest-most Point, or null
   */
  public Point2D.Double getNWcorner(  )
  {
    calcCorners(  );

    if (_NWcorner == null)
    {
      _log.severe("Returning null NWcorner for LatLonArea:" + this);
    }

    return _NWcorner;
  }

  public void setNWcorner(Point2D.Double corn)
  {
    _NWcorner = corn;
  }

  /**
   * Gets the point which forms a corner in the lower right part of this area.
   * The point is defined as the lower-right-most of four points which are at the
   * vertices of angles of less than 120 degrees. If the shape is such that no
   * such points can be found, the corner points are all null.
   *
   * @return a Point2D.Double containing the SouthEast-most Point, or null
   */
  public Point2D.Double getSEcorner(  )
  {
    calcCorners(  );

    if (_SEcorner == null) _log.severe("Returning null SEcorner for LatLonArea:" + this);

    return _SEcorner;
  }

  public void setSEcorner(Point2D.Double corn)
  {
    _SEcorner = corn;
  }

  /**
   * Gets the point which forms a corner in the lower left part of this area.
   * The point is defined as the lower-left-most of four points which are at the
   * vertices of angles of less than 120 degrees. If the shape is such that no
   * such points can be found, the corner points are all null.
   *
   * @return a Point2D.Double containing the SouthWest-most Point, or null
   */
  public Point2D.Double getSWcorner(  )
  {
    calcCorners(  );

    if (_SWcorner == null) _log.severe("Returning null SWcorner for LatLonArea:" + this);

    return _SWcorner;
  }

  public void setSWcorner(Point2D.Double corn)
  {
    _SWcorner = corn;
  }

  /**
   * Returns a copy of the vector of Points which define this Area.
   *
   * @return a Vector of Points
   */
  public Point2D.Double[] getPointsArray(  )
  {
    Point2D.Double[] pointsCopy = new Point2D.Double[_points.length];
    for(  int i = 0; i < pointsCopy.length; i++ )
    {
      LonLatPoint point = _points[i];
      pointsCopy[i] = LonLatPoint.convert( point );
    }
    return pointsCopy;
  }


  /**
   * Does the same as getPointsArray except...
   * @return a List of GeoLocations which are lon/lat points
   */
  public List<GeoLocation> getPoints()
  {
    List<GeoLocation> pointsCopy = new ArrayList<GeoLocation>();

    for (LonLatPoint point : _points)
    {
     pointsCopy.add((LonLatPoint)(point.clone()));

    }
    return pointsCopy;
  }
  /**
   * Returns an array of LonLatPoints which define the area.
   * @return a list of Lon Lat Points
   */
  public LonLatPoint[] getLonLatPoints()
  {
    return _points;
  }

  /**
   * Set the points that describe this area
   * @param points
   */
  public void setPoints( LonLatPoint[] points )
  {
    int numPoints = points.length;

    // Make room for a closing point, if end point does not equal start point.
    if( points.length > 1 &&
        !points[ 0 ].equals( points[ numPoints - 1 ] ) )
    {
      numPoints = numPoints + 1;
    }

    /*
    if( !points[ 0 ].equals( points[ numPoints - 1 ] ) )
    {
      numPoints = numPoints + 1;
    }

    _points = new Point2D.Double[ numPoints ];
    System.arraycopy( points, 0, _points, 0, numPoints - 1 );
    _points[ numPoints - 1 ] = new Point2D.Double( _points[ 0 ].getX(  ),
        _points[ 0 ].getY(  ) );
     */

    _points = new LonLatPoint[ numPoints ];

    //if we are an actual area, calculate min/max/centroid
    if( points.length > 1 )
    {
      System.arraycopy( points, 0, _points, 0, numPoints - 1 );
      _points[ numPoints - 1 ] = new LonLatPoint( _points[ 0 ].getLongitude(),
         _points[ 0 ].getLatitude() );
      // Get the extent and centroid
      Point2D.Double p;
      _max = new Point2D.Double( Integer.MIN_VALUE, Integer.MIN_VALUE );
      _min = new Point2D.Double( Integer.MAX_VALUE, Integer.MAX_VALUE );

      double sumLat = 0;
      double sumLon = 0;

      for( int i = 0; i < ( _points.length - 1 ); i++ )
      {
        p = LonLatPoint.convert( _points[ i ] );

        if( p.getX(  ) < _min.getX(  ) )
        {
          _min.setLocation( p.getX(  ), _min.getY(  ) );
        }

        if( p.getX(  ) > _max.getX(  ) )
        {
          _max.setLocation( p.getX(  ), _max.getY(  ) );
        }

        if( p.getY(  ) < _min.getY(  ) )
        {
          _min.setLocation( _min.getX(  ), p.getY(  ) );
        }

        if( p.getY(  ) > _max.getY(  ) )
        {
          _max.setLocation( _max.getX(  ), p.getY(  ) );
        }

        sumLon += p.getX(  );
        sumLat += p.getY(  );
      }

      //this is WRONG - this weights the midpoint by the number of points in certain areas.  Therefore, for areas of
      //high point densities along the edge, they will get disproportionate weight in calculating the centroid
//      _centroid =  new LonLatPoint( sumLon / (
//            (double) ( _points.length - 1 )
//           ), sumLat / ( (double) ( _points.length - 1 ) ) );

      double avgLon = (_min.getX() + _max.getX()) / 2.0;
      double avgLat = (_min.getY() + _max.getY()) / 2.0;
      //here we are calculating a mindpoint by finding the average long and lat - this is not perfect, but is better than
      //the technique above
      _centroid = new LonLatPoint( avgLon, avgLat );
      _bounds = new Rectangle2D.Double(_min.getX(), _min.getY(), (_max.getX() - _min.getX()), (_max.getY() - _min.getY()) );
    }
    //there are less than two points.  Come up with good defaults
    else
    {
      _max = null;
      _min = null;
      _centroid = null;
      System.arraycopy( points, 0, _points, 0, numPoints );
    }
  }

  public void setPoints( Point2D.Double[] points )
  {
    setPoints( LonLatPoint.convert( points ) );
  }

  public Rectangle2D.Double getBounds() {
    return _bounds;
  }

  @Override
  public boolean equals( final Object o ){
    if( this == o ){
      return true;
    }
    if( !( o instanceof LonLatArea ) ){
      return false;
    }

    LonLatArea that = (LonLatArea)o;

    return Arrays.equals( _points, that._points );
  }

  @Override
  public int hashCode(){
    return Arrays.hashCode( _points );
  }
}


