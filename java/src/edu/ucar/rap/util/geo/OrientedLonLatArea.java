// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:51:45 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * LonLatArea
 *
 */
package edu.ucar.rap.util.geo;

import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import edu.ucar.rap.util.log.RapLogLevel;


/**
 * An area described by a Lon/Lat perimeter with an additional set of four Lon/Lat
 * points that provide an orientation for the perimeter in view space.
 *
 * The perimeter is assumed to be closed, so there is no need to set end point =
 * start point. Perimeter points start in the lower left corner of the source
 * view area, and wrap around the area in counterclockwise direction.
 *
 * Adapted from edu.ucar.util.geo.LatLonArea, which has no view-orientation info
 */
public class OrientedLonLatArea implements Cloneable, Serializable, GeoArea
{
  // Edge finding definitions
  public static final int NO_EDGE = 0;
  public static final int N_EDGE = 1;
  public static final int E_EDGE = 2;
  public static final int S_EDGE = 3;
  public static final int W_EDGE = 4;

  protected Point2D.Double _worldLL;
  protected Point2D.Double _worldUL;
  protected Point2D.Double _worldUR;
  protected Point2D.Double _worldLR;

  protected String _name = "";

  protected boolean _isRectangular = false;

  /**
   * The perimeter points, starting in the lower left, wrapping counterclockwise.
   */
  private ArrayList<LonLatPoint> _perimeter = new ArrayList<LonLatPoint>();

  private static final Logger _log = Logger.getLogger( OrientedLonLatArea.class.getName(  ) );

  public OrientedLonLatArea()
  {
    _perimeter.clear();
  }

  //
  // Constructors
  //
  public OrientedLonLatArea( Point2D.Double[] corners, Point2D.Double[] points )
  {
    this( corners, LonLatPoint.convert( points ) );
  }

  public OrientedLonLatArea( Point2D.Double[] corners, LonLatPoint[] points )
  {
    setCorners( corners );
    setPerimeter( points );
  }

  public OrientedLonLatArea( Rectangle2D.Double cornersRect, Point2D.Double[] points )
  {
    Point2D.Double[] cornersArray = new Point2D.Double[4];
    cornersArray[0] = new Point2D.Double(cornersRect.getX(), cornersRect.getY());
    cornersArray[1] = new Point2D.Double(cornersRect.getX(), cornersRect.getY() + cornersRect.getHeight());
    cornersArray[2] = new Point2D.Double(cornersRect.getX() + cornersRect.getWidth(), cornersRect.getY() + cornersRect.getHeight());
    cornersArray[3] = new Point2D.Double(cornersRect.getX() + cornersRect.getWidth(), cornersRect.getY());
    setCorners( cornersArray );
    setPerimeter( points );
  }

  public OrientedLonLatArea( Rectangle2D.Double cornersRect, LonLatPoint[] points )
  {
    this( cornersRect, LonLatPoint.convert( points ) );
  }

  public OrientedLonLatArea(LonLatArea area)
  {
    this( new Point2D.Double[] {area.getSWcorner(), area.getNWcorner(), area.getNEcorner(), area.getSEcorner()},
          area.getLonLatPoints());
  }

  protected OrientedLonLatArea( OrientedLonLatArea area )
  {
    super(  );

    _worldLL = (Point2D.Double) area._worldLL.clone();
    _worldUL = (Point2D.Double) area._worldUL.clone();
    _worldUR = (Point2D.Double) area._worldUR.clone();
    _worldLR = (Point2D.Double) area._worldLR.clone();

    _name = area._name;
    _isRectangular = area._isRectangular;
    _perimeter = new ArrayList<LonLatPoint>(area._perimeter);

  }

  public Object clone(  )
  {
    return new OrientedLonLatArea( this );
  }

  /**
   * Gets a new OrientedLonLatArea that is the the same as this one, but limited to be between
   * -180 and 180 in longitude and between -90 and 90 in latitude.
   *
   * @return a new OrientedLonLatArea that can actually be mapped
   */
  public OrientedLonLatArea getBounded() {
    List<LonLatPoint> boundedPoints = new ArrayList<LonLatPoint>();
    for( LonLatPoint point : _perimeter) {
      boundedPoints.add( new LonLatPoint( Math.min( Math.max( point.getLongitude(), -180.0 ), 180.0 ),
          Math.min( Math.max( point.getLatitude(), -90.0 ), 90.0 ) ) );
    }
    Point2D.Double worldLL = new Point2D.Double( Math.min( Math.max( _worldLL.getX(), -180.0 ), 180.0 ),
              Math.min( Math.max( _worldLL.getY(), -90.0 ), 90.0 ) );
    Point2D.Double worldUL = new Point2D.Double( Math.min( Math.max( _worldUL.getX(), -180.0 ), 180.0 ),
              Math.min( Math.max( _worldUL.getY(), -90.0 ), 90.0 ) );
    Point2D.Double worldUR = new Point2D.Double( Math.min( Math.max( _worldUR.getX(), -180.0 ), 180.0 ),
              Math.min( Math.max( _worldUR.getY(), -90.0 ), 90.0 ) );
    Point2D.Double worldLR = new Point2D.Double( Math.min( Math.max( _worldLR.getX(), -180.0 ), 180.0 ),
              Math.min( Math.max( _worldLR.getY(), -90.0 ), 90.0 ) );

    return new OrientedLonLatArea( new Point2D.Double[] { worldLL, worldUL, worldUR, worldLR },
        boundedPoints.toArray(new LonLatPoint[boundedPoints.size()]) );
  }

  /*
   * Determine whether the given point is inside this area
   * Converted from EG_inside_poly() in libs/euclid/src/geometry/inside_poly.c
   *
   * Note: This method will not work if the poly includes a pole, and may not work
   *       in other cases as well.
   */
  public boolean contains( GeoLocation point )
  {
    // // Will not always work in spherical coordinate system.
    // throw(new RuntimeException("Do not use this method. Use VscUtil.isPointInsidePolyInViewCoords()," +
    //                            " since it does the comparison in view coordinates."));

    return contains( point.getLongitude(  ), point.getLatitude(  ) );
  }

  /*
   * Determine whether the given point is inside this area
   * Converted from EG_inside_poly() in libs/euclid/src/geometry/inside_poly.c
   *
   * Note: This method will not work if the poly includes a pole, and may not work
   *       in other cases as well.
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
   *
   * Note: This method will not work if the poly includes a pole, and may not work
   *       in other cases as well.
   *
   * @param polyArea
   * @return boolean
   */
  public boolean contains( OrientedLonLatArea polyArea )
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
   *
  // Todo: This should be ported to do this operation in VIEW coordinates
  // Todo:   This sort of geometrical operation doesn't work on a sphere
  // Todo:   in polar coordinates.
   *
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
    Point2D.Double[] points = getPerimeterArray(  );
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

      radius = 1;

      /*return NO_EDGE;*/
      // throw new RuntimeException( "LonLatArea.intersects() radius must be between 0 and 1. Got: " + radius );
    }

    // Todo: This is meaningless if not somewhat-rectangular perimeter, not over pole.
    Rectangle2D.Double bounds = getBounds();
    Point2D.Double min = new Point2D.Double(bounds.x, bounds.y);
    Point2D.Double max = new Point2D.Double(bounds.x + bounds.width, bounds.y + bounds.height);

    // double rad = Math.abs( max.x - min.x ) * radius;
    double rad = Math.abs( getWorldLR().getX() - getWorldLL().getX() ) * radius;
    q.x = point.getLongitude(  );
    q.y = point.getLatitude(  );

    // Todo: This assumes that we don't cross pole (I.e. the top edge is further north.)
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
        // Todo: This fails near the poles in Lambert due to converging logitudinal lines...
        // Todo: (Results in top/bottom drag cursor when near sides of box)
        if( Math.abs( points[ i ].x - points[ i2 ].x ) > Math.abs( points[ i ].y -
              points[ i2 ].y ) )
        {
          // horizontal edge
          if( Math.abs( max.y - q.y ) < Math.abs( min.y - q.y ) )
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
          if( Math.abs( max.x - q.x ) < Math.abs( min.x - q.x ) )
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
  // Todo: This should be ported to do this operation in VIEW coordinates
  // Todo:   This sort of geometrical operation doesn't work on a sphere
  // Todo:   in polar coordinates.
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
   * @param area The other area to test for intersection
   * @return Whether the two areas intersect
   *
   */
  public boolean edgesIntersect( OrientedLonLatArea area )
  {
    int intersectingLineCount = 0;
    double X;
    double Y;

    //let the invoking LonLatArea be poly1
    //get the points that make up each polygon
    Point2D.Double[] pointsPoly1 = this.getPerimeterArray(  );
    Point2D.Double[] pointsPoly2 = area.getPerimeterArray(  );

    //if necessary, add the end point to close the polygon
    Point2D.Double[] allPtsPoly1 = closePolygon( pointsPoly1.length, pointsPoly1 );
    Point2D.Double[] allPtsPoly2 = closePolygon( pointsPoly2.length, pointsPoly2 );

    //create the lines, calculate slopes and intersections
    //and keep track of intersections as they are found
    List <Line>poly1Lines = new ArrayList<Line>(  );
    List <Line>poly2Lines = new ArrayList<Line>(  );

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
    for (Line poly1Line : poly1Lines) {
      for (Line poly2Line : poly2Lines) {
        double b1 = poly1Line.getYIntercept();
        double b2 = poly2Line.getYIntercept();
        double m1 = poly1Line.getSlope();
        double m2 = poly2Line.getSlope();

        Line line1 = poly1Line;
        Line line2 = poly2Line;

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
  public boolean intersects( OrientedLonLatArea area )
  {
    if ( edgesIntersect( area )) return true;
    if ( this.contains( area )) return true;
    return( area.contains( this ) );
  }

  public boolean hasNaNPoints()
  {
    if ( Double.isNaN( _worldLL.getX() ) ||
         Double.isNaN( _worldLL.getY() ) ||
         Double.isNaN( _worldUL.getX() ) ||
         Double.isNaN( _worldUL.getY() ) ||
         Double.isNaN( _worldUR.getX() ) ||
         Double.isNaN( _worldUR.getY() ) ||
         Double.isNaN( _worldLR.getX() ) ||
         Double.isNaN( _worldLR.getY() ) ) return true;

    for(LonLatPoint myPt : _perimeter ) {
      if ( Double.isNaN( myPt.getLongitude() ) || Double.isNaN( myPt.getLatitude()) ) return true;
    }

    return false;
  }

  public static Point2D.Double[] closePolygon( int numPoints, Point2D.Double[] points )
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


  ////////////////////
  // Access Methods //
  ////////////////////

  /**
   * Returns an array of LonLatPoints which define the area.
   * @return a list of Lon Lat Points
   */
  public LonLatPoint[] getLonLatPoints()
  {
    return (LonLatPoint[]) _perimeter.toArray(  );
  }

  private void setCorners( Point2D.Double[] corners )
  {
    if (corners.length != 4)
      throw new RuntimeException( "OrientedLonLatArea needs exactly four corners (Got " + corners.length + ")");

    setWorldLL((Point2D.Double)corners[0].clone());
    setWorldUL((Point2D.Double)corners[1].clone());
    setWorldUR((Point2D.Double)corners[2].clone());
    setWorldLR((Point2D.Double)corners[3].clone());

    // check for rectangularity and set the flag
    if( getWorldLL().getY() == getWorldLR().getY() && getWorldUL().getY() == getWorldUR().getY() &&
        getWorldLL().getX() == getWorldUL().getX() && getWorldLR().getX() == getWorldUR().getX() ) {
      setIsRectangular( true );
    } else {
      setIsRectangular( false );
    }
  }

  protected void setCorners( Point2D.Double ll, Point2D.Double ul,
                             Point2D.Double ur, Point2D.Double lr)
  {
    setWorldLL((Point2D.Double) ll.clone());
    setWorldUL((Point2D.Double) ul.clone());
    setWorldUR((Point2D.Double) ur.clone());
    setWorldLR((Point2D.Double) lr.clone());

    // check for rectangularity and set the flag
    if( getWorldLL().getY() == getWorldLR().getY() && getWorldUL().getY() == getWorldUR().getY() &&
        getWorldLL().getX() == getWorldUL().getX() && getWorldLR().getX() == getWorldUR().getX() ) {
      setIsRectangular( true );
    } else {
      setIsRectangular( false );
    }
  }

  /**
   * Set the points that describe this area
   * @param points
   */
  private void setPoints( LonLatPoint[] points )
  {
    _perimeter.clear();
    for( int i = 0; i < points.length; i++ )
      _perimeter.add(points[i]);
  }

  protected void setPerimeter( Point2D.Double[] points )
  {
    setPoints( LonLatPoint.convert( points ) );
  }

  private void setPerimeter( LonLatPoint[] points )
  {
    setPoints( points );
  }

  public Point2D.Double[] getPerimeterArray() {
    return LonLatPoint.convert( _perimeter.toArray( new LonLatPoint[_perimeter.size()] ) );
  }

  public List<GeoLocation> getPerimeter() {
    return getPoints();
  }

  public List<GeoLocation> getPoints() {
    List<GeoLocation> pointsCopy = new ArrayList<GeoLocation>();

    for (LonLatPoint point : _perimeter )
    {
     pointsCopy.add((LonLatPoint)(point.clone()));
    }
    return pointsCopy;
  }

  /**
   * Get a POTENTIALLY MEANINGLESS bounding rect. If this area is over the pole,
   * this rectangle will provide no useful information. Use getPerimeter() instead.
   * @return A potentially meaningless bounding rectangle
   */
  public Rectangle2D.Double getBounds() {
    double minX = _perimeter.get( 0 ).getLongitude(),
           maxX = _perimeter.get( 0 ).getLongitude(),
           minY = _perimeter.get( 0 ).getLatitude(),
           maxY = _perimeter.get( 0 ).getLatitude();

    for(LonLatPoint myPt : _perimeter ) {
      if (myPt.getLongitude() < minX) minX = myPt.getLongitude();
      if (myPt.getLongitude() > maxX) maxX = myPt.getLongitude();
      if (myPt.getLatitude() < minY) minY = myPt.getLatitude();
      if (myPt.getLatitude() > maxY) maxY = myPt.getLatitude();
    }

    Rectangle2D.Double bounds = new Rectangle2D.Double(minX, minY, maxX-minX, maxY-minY);
    return bounds;
  }

  /**
   * Get a POTENTIALLY MEANINGLESS centroid. If this area is over the pole, this
   * centroid may not even be within the area. Use getPerimeter() instead
   * @return A potentially meaningless centroid (center of bounding rectangle)
   */
  public GeoLocation getCentroid() {
    Rectangle2D.Double bounds = getBounds();
    return new LonLatPoint(bounds.getCenterX(), bounds.getCenterY());
  }

  public Point2D.Double getWorldLL()
    {
     return _worldLL;
    }

  public void setWorldLL(Point2D.Double ll)
    {
      _worldLL = (Point2D.Double) ll.clone();
    }

  public Point2D.Double getWorldUL()
    {
     return _worldUL;
    }

  public void setWorldUL(Point2D.Double ul)
  {
    if (ul == null) {
      _log.severe("Cannot setWorldUL to null");
    }
    _worldUL = (Point2D.Double) ul.clone();
  }

  public Point2D.Double getWorldUR()
  {
   return _worldUR;
  }

  public void setWorldUR(Point2D.Double ur)
  {
    _worldUR = (Point2D.Double) ur.clone();
  }

  public Point2D.Double getWorldLR()
  {
   return _worldLR;
  }

  public void setWorldLR(Point2D.Double lr)
  {
    _worldLR = (Point2D.Double) lr.clone();
  }

  public boolean getIsRectangular()
  {
    return _isRectangular;
  }

  public void setIsRectangular( boolean is )
  {
    _isRectangular = is;
  }

  public String getName() {
    return _name;
  }

  public void setName (String nm) {
    if( nm == null )
      _name = "";
    else
      _name = nm;
  }

  /**
   * Returns an array of Point2D.Double which define this Area.
   *
   * @return An array of Point2D.Double
   */
  private Point2D.Double[] getPointsArray(  )
  {
    int i = 0;
    Point2D.Double[] pointsCopy = new Point2D.Double[_perimeter.size()];
    for( LonLatPoint pt : _perimeter )
    {
      pointsCopy[i++] = LonLatPoint.convert( pt );
    }

    return pointsCopy;
  }

  public boolean equals(Object o)
  {
    if (o == this)
      return true;

    if ( !(o instanceof OrientedLonLatArea) )
      return false;

    OrientedLonLatArea other = (OrientedLonLatArea) o;
    if ( Math.abs(_worldLL.x - other._worldLL.x) > 0.0000001 ) return false;
    if ( Math.abs(_worldLL.y - other._worldLL.y) > 0.0000001 ) return false;
    if ( Math.abs(_worldUL.x - other._worldUL.x) > 0.0000001 ) return false;
    if ( Math.abs(_worldUL.y - other._worldUL.y) > 0.0000001 ) return false;
    if ( Math.abs(_worldUR.x - other._worldUR.x) > 0.0000001 ) return false;
    if ( Math.abs(_worldUR.y - other._worldUR.y) > 0.0000001 ) return false;
    if ( Math.abs(_worldLR.x - other._worldLR.x) > 0.0000001 ) return false;
    if ( Math.abs(_worldLR.y - other._worldLR.y) > 0.0000001 ) return false;
    if ( !_name.equals(other._name) ) return false;
    if ( _isRectangular != other._isRectangular ) return false;
    if ( _perimeter.size() != other._perimeter.size() ) return false;

    int count = 0;
    for(LonLatPoint myPt : _perimeter ) {
      LonLatPoint otherPt = other._perimeter.get( count );
      if ( myPt.getLongitude() != otherPt.getLongitude() ) return false;
      if ( myPt.getLatitude() != otherPt.getLatitude() ) return false;
      count ++;
    }

    return true;
  }

  public String toString()
  {
    return "\nOrientedLonLatArea:\n"
           + _worldUL.getX() + " : " + _worldUL.getY() + "\t\t\t\t" + _worldUR.getX() + " : " + _worldUR.getY() + "\n"
           + _worldLL.getX() + " : " + _worldLL.getY() + "\t\t\t\t" + _worldLR.getX() + " : " + _worldLR.getY()
           + "\nPerimeter: " + _perimeter.size() + " : " + getBounds();
  }
}


