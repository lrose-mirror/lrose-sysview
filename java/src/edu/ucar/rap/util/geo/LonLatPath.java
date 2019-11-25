// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
// ** Copyright UCAR (c) 1992 - 2012
// ** University Corporation for Atmospheric Research(UCAR)
// ** National Center for Atmospheric Research(NCAR)
// ** Research Applications Laboratory(RAL)
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
// ** 2012/9/24 14:50:50
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
package edu.ucar.rap.util.geo;

import edu.ucar.rap.util.greatCircle.GreatCircleRoute;

/**
 * A path across the world, made up of 2 or more lon/lat points
 * @author braeckel
 * Date: Dec 23, 2005
 * Time: 1:42:23 PM
 */
public class LonLatPath
{
  private LonLatPoint[] _pathPoints;
  private float _pathWidthInStatuteMiles;
  private GreatCircleRoute _greatCircleRoute = null;

  /**
   * Create a LonLatPath with the given points and distance.  The points along this path
   * are not resampled to simulate great circle curvature.  Do not use this constructor unless
   * you are totally sure you will not need great circle distance calculations!
   * @param pathPoints points defining the path
   * @param pathWidthInStatuteMiles width of the path
   */
  public LonLatPath( LonLatPoint[] pathPoints, float pathWidthInStatuteMiles )
  {
    setPathPoints( pathPoints );
    setPathWidthInStatuteMiles(  pathWidthInStatuteMiles );
  }

  /**
   * Create a LonLatPath with the given points and distance.  The points along this path
   * are resampled evenly using the number of points specified.
   *
   * @param pathPoints the points that describe the path
   * @param pathWidthInStatuteMiles the width around the path in statute miles
   * @param numSamplePoints the number of sample points to use when resampling the path
   * along the great circle
   */
  public LonLatPath( LonLatPoint[] pathPoints, float pathWidthInStatuteMiles, int numSamplePoints )
  {
    this( pathPoints, pathWidthInStatuteMiles );

    resample( numSamplePoints );
  }

  /**
   * Create a LonLatPath with the given points and distance.  The points along this path
   * are resampled at the given sample distance along the path to simulate great circle
   * curvature.  A longer path (in miles distance) will have more sample points than a
   * shorter one with the same sample distance because there is more length to be resampled.
   * The number of sample points is derived from this distance, if the total length of the
   * path is 4001 miles and the sample distance is 100 miles, 401 sample points would be
   * used to ensure that the maximum distance between sample points is less than or equal
   * to the sample distance.
   *
   * @param pathPoints the points that describe the path
   * @param pathWidthInStatuteMiles the width around the path in statute miles
   * @param sampleDistanceInStatuteMiles the maximum distance between each point along the
   * path when resampling.
   */
  public LonLatPath( LonLatPoint[] pathPoints, float pathWidthInStatuteMiles, float sampleDistanceInStatuteMiles )
  {
    this( pathPoints, pathWidthInStatuteMiles );

    //RESAMPLE ALONG THE PATH, FIRST FIND AN APPROPRIATE NUMBER OF SAMPLE POINTS
    int numDesiredPoints = calculateNumSamplePoints( sampleDistanceInStatuteMiles );

    resample( numDesiredPoints );
  }

  private LonLatPath( LonLatPath other )
  {
    LonLatPoint[] otherPoints = other.getPathPoints();
    LonLatPoint[] points = new LonLatPoint[ otherPoints.length ];
    for( int i = 0; i < otherPoints.length; i++ )
    {
      points[i] = (LonLatPoint) otherPoints[i].clone();
    }
    setPathPoints( points );

    setPathWidthInStatuteMiles(  other.getPathWidthInStatuteMiles() );
  }

  public Object clone()
  {
    return new LonLatPath( this );
  }

  public boolean equals( Object obj )
  {
    if( super.equals( obj ) )
    {
      return true;
    }
    if( obj instanceof LonLatPath )
    {
      LonLatPath other = (LonLatPath)obj;
      if( getPathWidthInStatuteMiles() == other.getPathWidthInStatuteMiles() )
      {
        if( getPathPoints().length == other.getPathPoints().length )
        {
          LonLatPoint[] points = getPathPoints();

          for( int i = 0; i < points.length; i++ )
          {
            //fail if any points are not equal
            if( !points[i].equals( other.getPathPoints()[i] ) )
            {
              return false;
            }
          }
          return true;
        }
      }
    }
    return false;
  }

  /**
   * Return the number of sample points necessary to have points at most
   * sampleDistanceInMiles apart.
   *
   * <b>NOTE:</b> this method uses getTotalPathDistanceInStatuteMiles(), which will return
   * different results depending on how many path points are currently set on this object.
   * A path with only the start and end point will return several percent difference in
   * total distance than 100 points describing the great circle route between the points.
   * It is unknown whether this is because of accululated error or some other factor, but
   * a couple percent is not bad as these calculations go
   *
   * @param sampleDistanceInStatuteMiles
   * @return the number of sample points necessary
   */
  protected int calculateNumSamplePoints( float sampleDistanceInStatuteMiles )
  {
    //find out how many distances lie within the complete path
    double totalDistanceSM = getTotalPathDistanceInStatuteMiles();

    //number of middle points that would cover the distance
    //int casting drops any decimals, add one to cover leftover fractional distance
    int numDesiredPoints = (int)( totalDistanceSM / sampleDistanceInStatuteMiles ) + 1;

    //add in the end point
    numDesiredPoints+=1;

//    System.out.println( "Needed "+ numDesiredPoints + " sample points (max "+
//        sampleDistanceInStatuteMiles+" mi apart) to cover "+ totalDistanceSM+" statute miles" );

    return numDesiredPoints;
  }

  /**
   * Resample using GreatCircleRoute with the given number of sample points and set the
   * path to be the new route
   * @param numSamplePoints
   */
  protected void resample( int numSamplePoints )
  {
    GreatCircleRoute route = new GreatCircleRoute();
    route.setNSamplePoints( numSamplePoints );
    for( int i = 0; i < getPathPoints().length; i++ )
    {
      route.addWayPoint( getPathPoints()[i] );
    }
    route.computeSamplePoints();
    LonLatPoint[] samplePoints = route.getSamplePoints();

    setPathPoints( samplePoints );
    _greatCircleRoute = route;
  }

  public void setPathPoints( LonLatPoint[] points )
  {
    if( points == null )
    {
      throw new NullPointerException( );
    }
    _pathPoints = points;
  }

  public void setPathWidthInStatuteMiles( float pathWidthInStatuteMiles )
  {
    if( pathWidthInStatuteMiles <= 0.0f )
    {
      throw new IllegalArgumentException( "Distance must be positive" );
    }
    _pathWidthInStatuteMiles = pathWidthInStatuteMiles;
  }

  public LonLatPoint[] getPathPoints()
  {
    return _pathPoints;
  }

  public GreatCircleRoute getGreatCircleRoute() {
    return _greatCircleRoute;
  }

  public float getPathWidthInStatuteMiles()
  {
    return _pathWidthInStatuteMiles;
  }

  /**
   * Calculate the total distance of the path in great circle distance in statute miles.
   *
   * <b>NOTE<b>: this method's results will vary depending on how many points are currently
   * set on this path.  Two points describing the route from KDEN to KSFO will currently
   * return less distance than 1000 points describing the great circle route along that path.
   * This could be due to error accumulation with the current algorithm
   *
   * @return the total distance in statute miles
   */
  public double getTotalPathDistanceInStatuteMiles()
  {
    LonLatPoint lastPoint = null;
    double totalDistanceKm = 0;
    for( int i = 0; i < getPathPoints().length; i++ )
    {
      LonLatPoint curPoint = getPathPoints()[i];
      if( i == 0)
      {
        lastPoint = curPoint;
        continue;
      }
      double[] rTheta = GeoConstants.latLonToRTheta(
          lastPoint.getLatitude(), lastPoint.getLongitude(),
          curPoint.getLatitude(), curPoint.getLongitude() );
      totalDistanceKm += rTheta[0];
      lastPoint = curPoint;
    }
    return totalDistanceKm / GeoConstants.KM_PER_STATUTE_MILE;
  }

  /**
   * Return a set of LonLatAreas that represents the path including the
   * distance around the path, one for each segment.
   *
   * @return a LonLatArea representing the area this path describes
   */
  public LonLatArea[] getAreas()
  {
    LonLatArea[] areas = new LonLatArea[ _pathPoints.length - 1];
    LonLatPoint lastPoint = null;
    for( int i = 0; i < _pathPoints.length; i++ )
    {
      LonLatPoint curPoint = _pathPoints[i];
      if( i == 0 )
      {
        lastPoint = curPoint;
        continue;
      }
      areas[i-1] = getAreaForSegment( lastPoint, curPoint, _pathWidthInStatuteMiles );
      lastPoint = curPoint;
    }
    return areas;
  }

  /**
   * Return a LonLatArea that surrounds the given segment by the current path width
   *
   * @param startPoint the start point of the segment
   * @param endPoint the end point of the segment
   * @return a LonLatArea that describes the given segment with the path width around it
   */
  public static LonLatArea getAreaForSegment( LonLatPoint startPoint, LonLatPoint endPoint, float pathWidthInStatuteMiles )
  {
    double pathWidthInKm = pathWidthInStatuteMiles * GeoConstants.KM_PER_STATUTE_MILE;
    double[] startRTheta = GeoConstants.latLonToRTheta(
        startPoint.getLatitude(), startPoint.getLongitude(),
        endPoint.getLatitude(), endPoint.getLongitude() );
    double startTheta = startRTheta[1];

    //find out the points "behind" the start point (the start point minus the
    //distance).  Comes back as lat,lon in the array
    //this point is the distance in the opposite direction of the flight path
    double[] s1Points = GeoConstants.latLonPlusRTheta(
        startPoint.getLatitude(), startPoint.getLongitude(),
        pathWidthInKm,
        startTheta + 180 );
    LonLatPoint s1 = new LonLatPoint( s1Points[1], s1Points[0] );

    //this point is the point at -90 degrees to the last point + the path width
    double[] s2Points = GeoConstants.latLonPlusRTheta(
        s1.getLatitude(), s1.getLongitude(),
        pathWidthInKm,
        startTheta - 90 );
    LonLatPoint s2 = new LonLatPoint( s2Points[1], s2Points[0] );

    //this point is the point at +90 degrees to the last point + the path width
    double[] s3Points = GeoConstants.latLonPlusRTheta(
        s1.getLatitude(), s1.getLongitude(),
        pathWidthInKm,
        startTheta + 90 );
    LonLatPoint s3 = new LonLatPoint( s3Points[1], s3Points[0] );

    //END POINTS
    double[] endRTheta = GeoConstants.latLonToRTheta(
        endPoint.getLatitude(), endPoint.getLongitude(),
        startPoint.getLatitude(), startPoint.getLongitude() );
    double endTheta = endRTheta[1];

    //this point is the distance in the opposite direction of the flight path
    double[] e1Points = GeoConstants.latLonPlusRTheta(
        endPoint.getLatitude(), endPoint.getLongitude(),
        pathWidthInKm,
        endTheta + 180 );
    LonLatPoint e1 = new LonLatPoint( e1Points[1], e1Points[0] );

    //this point is the point at -90 degrees to the last point + the path width
    double[] e2Points = GeoConstants.latLonPlusRTheta(
        e1.getLatitude(), e1.getLongitude(),
        pathWidthInKm,
        endTheta + 90 );
    LonLatPoint e2 = new LonLatPoint( e2Points[1], e2Points[0] );

    //this point is the point at -90 degrees to the last point + the path width
    double[] e3Points = GeoConstants.latLonPlusRTheta(
        e1.getLatitude(), e1.getLongitude(),
        pathWidthInKm,
        endTheta - 90 );
    LonLatPoint e3 = new LonLatPoint( e3Points[1], e3Points[0] );

    LonLatPoint[] area = new LonLatPoint[]{
      s2,
      e2,
      e1,
      e3,
      s3,
      s1
    };

    return new LonLatArea( area.length, area );
  }
}
