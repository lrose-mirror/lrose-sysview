// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:50:34 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/**
 * Line
 *
 */
package edu.ucar.rap.util.geo;

import java.awt.geom.Line2D;
import java.awt.geom.Point2D;


/**
 *
 * Line is based on equation y = mx + b
 * and defined by two points.
 *
 */
public class Line
{
    public static final int NUM_POINTS = 2;

    //assign some value to indicate that the line is vertical
    public static double VERTICAL_LINE_SLOPE = 999999999;
    public static double VERTICAL_LINE_Y_INT = 999999999;
    private Point2D.Double[] _endPoints;
    private double _slope;
    private double _yIntercept;


    /**
     * default constructor
     */
    public Line(  )
    {
    }

    /**
     * Constructor taking Point2D.Double as the line's endpoints
     * @param point1  The first endpoint of the line
     * @param point2  The second endpoint of the line
     */
    public Line( Point2D.Double point1, Point2D.Double point2 )
    {
        _endPoints = setEndPoints( point1, point2 );
        boolean isVertical = isVerticalLine();
        _slope = computeSlope( _endPoints );
        if( !isVertical )
        {
            _yIntercept = computeYIntercept( _endPoints, _slope );
        }
        else{
            _yIntercept = VERTICAL_LINE_Y_INT;
        }

    }

    /**
     * Constructor that takes in the endpoints as LonLatPoint
     *
     * @param point1  First LonLatPoint endpoint defining the line
     * @param point2  Second LonLatPoint endpoint defining the line
     */
    public Line( LonLatPoint point1, LonLatPoint point2 )
    {
        //convert LonLatPoints to Point2D.Double
        Point2D.Double first = new Point2D.Double( point1.getLongitude(), point1.getLatitude() );
        Point2D.Double second = new Point2D.Double( point2.getLongitude(), point2.getLatitude() );
        _endPoints = setEndPoints( first, second );
        boolean isVertical = isVerticalLine();
        _slope = computeSlope( _endPoints );
        if( !isVertical )
        {
            _yIntercept = computeYIntercept( _endPoints, _slope );

        }
        else
        {
            _yIntercept = VERTICAL_LINE_Y_INT;
        }

    }


    public double getSlope(  )
    {
        return _slope;
    }

    public double getYIntercept(  )
    {
        return _yIntercept;
    }


    public Point2D.Double[] getEndPoints(  )
    {
        return _endPoints;
    }

    public Point2D.Double[] setEndPoints( Point2D.Double pt1, Point2D.Double pt2 )
    {
        Point2D.Double[] endPoints = new Point2D.Double[ 2 ];

        endPoints[ 0 ] = pt1;
        endPoints[ 1 ] = pt2;

        return endPoints;
    }

    /**
     *
     * @param points two points as doubles
     * @return slope of this line
     */
    public double computeSlope( Point2D.Double[] points )
    {
        double slope;
        double denominator = points[ 0 ].getX(  ) - points[ 1 ].getX(  );
        boolean isVertical = this.isVerticalLine();
        if( isVertical )
        {
            slope = VERTICAL_LINE_SLOPE;
        }
        else
        {
            slope = ( points[ 0 ].getY(  ) - points[ 1 ].getY(  ) ) / denominator;
        }

        return slope;
    }

    /**
     * Checks if the line is vertical.  A vertical line has x0 = x1
     * @return  true/false  True if line is vertical, false otherwise
     */
    public boolean isVerticalLine(  )
    {
        Point2D.Double[] endPts = this.getEndPoints(  );

        if( endPts[ 0 ].getX(  ) ==  endPts[ 1 ].getX(  ) )
        {
            return true;
        }
        else
        {
            return false;
        }
    }

    /**
     * Checks if the line is horizontal, a line is horizontal if y0 = y1
     * @return   true if line is horizontal, false otherwise
     */
    public boolean isHorizontalLine()
    {
       Point2D.Double[] endPts = this.getEndPoints();

        if( endPts[0].getY() == endPts[1].getY() )
        {
            return true;
        }
        else
        {
            return false;
        }
    }
    /**
     *Calculate the y-intercept of the line.  Checks for vertical line.
     *
     * @param points two points making up the line
     * @param slope the slope of this line
     * @return y-intercept of this line using formula b = y - mx
     */
    public double computeYIntercept( Point2D.Double[] points, double slope )
    {
        double yIntercept;
        boolean isVertical = this.isVerticalLine();
        //use the formula : b = y - mx
        //if the line is vertical, then the y-intercept is
        if( isVertical )
        {
            //don't bother to compute the y-intercept for a vertical line
            yIntercept = VERTICAL_LINE_Y_INT;
        }
        else
        {
            yIntercept = points[ 0 ].getY(  ) - ( points[ 0 ].getX(  ) * slope );
        }

        return yIntercept;
    }

    /**
     *
     * Determines the max x-value of these points
     * @param points  The endpoints of the line
     * @return  The max x-value
     */
    public double getMaxX( Point2D.Double[] points )
    {
        if( points[ 0 ].getX(  ) >= points[ 1 ].getX(  ) )
        {
            return points[ 0 ].getX(  );
        }
        else
        {
            return points[ 1 ].getX(  );
        }
    }


    /**
     * Determines the min x-value of these points
     * @param points  The endpoints of the line
     * @return The min x-value
     */
    public double getMinX( Point2D.Double[] points )
    {
        if( points[ 0 ].getX(  ) <= points[ 1 ].getX(  ) )
        {
            return points[ 0 ].getX(  );
        }
        else
        {
            return points[ 1 ].getX(  );
        }
    }


    /**
     * Determines the max y-value of these points
     * @param points  The endpoints of the line
     * @return  The max y-value
     */
    public double getMaxY( Point2D.Double[] points )
    {
        if( points[ 0 ].getY(  ) >= points[ 1 ].getY(  ) )
        {
            return points[ 0 ].getY(  );
        }
        else
        {
            return points[ 1 ].getY(  );
        }
    }
    /**
     * Determines the min y-value of these points
     * @param points  The endpoints of the line
     * @return  The min y-value
     */
    public double getMinY( Point2D.Double[] points )
    {
        if( points[ 0 ].getY(  ) <= points[ 1 ].getY(  ) )
        {
            return points[ 0 ].getY(  );
        }
        else
        {
            return points[ 1 ].getY(  );
        }
    }


    /**
     * Determines the min x-value of the line's endpoints
     *
     * @return  The min x-value
     */
    public double getMinX(  )
    {
        Point2D.Double[] endPts = this.getEndPoints(  );
        double x1 = endPts[ 0 ].getX(  );
        double x2 = endPts[ 1 ].getX(  );

        if( x1 <= x2 )
        {
            return x1;
        }
        else
        {
            return x2;
        }
    }

    /**
     * Determine the max x-value of the line's endpoints
     * @return The max x-value
     */
    public double getMaxX(  )
    {
        Point2D.Double[] endPts = this.getEndPoints(  );
        double x1 = endPts[ 0 ].getX(  );
        double x2 = endPts[ 1 ].getX(  );

        if( x1 >= x2 )
        {
            return x1;
        }
        else
        {
            return x2;
        }
    }

    /**
     * Determine the min y-value of the line's endpoints
     * @return The min y-value
     */
    public double getMinY(  )
    {
        Point2D.Double[] endPts = this.getEndPoints(  );
        double y1 = endPts[ 0 ].getY(  );
        double y2 = endPts[ 1 ].getY(  );

        if( y1 <= y2 )
        {
            return y1;
        }
        else
        {
            return y2;
        }
    }

    /**
     * Determine the max y-value of the line's endpoints
     * @return The max y-value
     */
    public double getMaxY(  )
    {
        Point2D.Double[] endPts = this.getEndPoints(  );
        double y1 = endPts[ 0 ].getY(  );
        double y2 = endPts[ 1 ].getY(  );

        if( y1 >= y2 )
        {
            return y1;
        }
        else
        {
            return y2;
        }
    }

    /**
     * Determines if a point falls between the min and max x and y values
     * of the point in question
     */
    public static boolean isBetweenEndPoints( Point2D.Double singlePoint,
                                              Line line )
    {
        //get the min/max X,Y  of the endpoints and see if the x,y
        //values of the single point falls inside the min/max
        if( ( singlePoint.getX(  ) >= line.getMinX(  ) ) &&
                ( singlePoint.getX(  ) <= line.getMaxX(  ) ) &&
                ( singlePoint.getY(  ) >= line.getMinY(  ) ) &&
                ( singlePoint.getY(  ) <= line.getMaxY(  ) ) )
        {
            return true;
        }
        else
        {
            return false;
        }
    }

    /**
     * Checks if two lines intersect.
     *
     * @param line2  The line which is being checked against this line for any
     *               interception
     * @return true/false True if the lines intersect, false otherwise
     */
    public boolean isOverlap( Line line2 )
    {
        int overlapCounter = 0;

        //check that at least one of the endpoint of this line lies
        // within line2's boundary
        //if this occurs, increment the overlapCounter and exit, otherwise
        //continue checking until at least one of line2's endpoints are
        //checked within this line's
        //boundaries
        Point2D.Double[] endPts1 = this.getEndPoints(  );
        Point2D.Double[] endPts2 = line2.getEndPoints(  );

        for( int i = 0; i < NUM_POINTS; i++ )
        {
            //check if line1's end points lie inside line2's endpoints
            if( ( endPts1[ i ].getX(  ) >= line2.getMinX(  ) ) &&
                    ( endPts1[ i ].getX(  ) <= line2.getMaxX(  ) ) )
            {
                return true;
            }
            else if( ( endPts1[ i ].getY(  ) >= line2.getMinY(  ) ) &&
                    ( endPts1[ i ].getY(  ) <= line2.getMaxY(  ) ) )
            {
                return true;
            }

            //check if line2's end points lie inside line2's endpoints
            else if( ( endPts2[ i ].getX(  ) >= this.getMinX(  ) ) &&
                    ( endPts2[ i ].getX(  ) <= this.getMaxX(  ) ) )
            {
                return true;
            }
            else if( ( endPts2[ i ].getY(  ) >= this.getMinY(  ) ) &&
                    ( endPts2[ i ].getY(  ) <= this.getMaxY(  ) ) )
            {
                return true;
            }
        }

        //if you get here, you didn't find any overlap
        return false;
    }

  public Point2D.Double pointOfIntersection( Line other )
  {
    if( !Line2D.linesIntersect( getEndPoints()[0].getX(), getEndPoints()[0].getY(),
                               getEndPoints()[1].getX(), getEndPoints()[1].getY(),
                               other.getEndPoints()[0].getX(), other.getEndPoints()[0].getY(),
                               other.getEndPoints()[1].getX(), other.getEndPoints()[1].getY() ) )
    {
      return null;
    }
    Point2D.Double intersection = new Point2D.Double();

    double  x1 = getEndPoints()[0].getX(), y1 = getEndPoints()[0].getY(),
            x2 = getEndPoints()[1].getX(), y2 = getEndPoints()[1].getY(),
            x3 = other.getEndPoints()[0].getX(), y3 = other.getEndPoints()[0].getY(),
            x4 = other.getEndPoints()[1].getX(), y4 = other.getEndPoints()[1].getY();

    intersection.x = det(det(x1, y1, x2, y2), x1 - x2,
                         det(x3, y3, x4, y4), x3 - x4)/
                         det(x1 - x2, y1 - y2, x3 - x4, y3 - y4);

    intersection.y = det(det(x1, y1, x2, y2), y1 - y2,
                         det(x3, y3, x4, y4), y3 - y4)/
                         det(x1 - x2, y1 - y2, x3 - x4, y3 - y4);

    return intersection;
  }

  static double det(double a, double b, double c, double d)
  {
    return a * d - b * c;
  }
}


