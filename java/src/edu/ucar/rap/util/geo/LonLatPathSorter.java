// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:51:23 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.geo;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.logging.Logger;

/**
 * <p>Title: UCAR RAL</p>
 * <p>Description: sorts GeoLocation points that
 * define a flight path from origin to destination.  Sorting is achieved by
 * segmenting the flight path based on waypoints.  The waypoints are used
 * to define a segment area in which each GeoLocation is assigned.
 * The GeoLocations in each segment are sorted by projecting each point onto the line
 * defining the segment and calculating their distance from the origin.
 * Dave Albo's cloud algorithm was employed to project the GeoLocations onto the line
 * and calculating the distances.
 * Sorting  algorithm obtained from Dave Albo's cloud algorithm. </p>
 * <p>Company: UCAR/RAL </p>
 *
 * @author Minna Win
 */


public class LonLatPathSorter
{
  //to be used to store two equidistant points in the map to
  //prevent the second point from clobbering the first in the map
  public static final double DISTANCE_OFFSET = 0.0000000001;
  private static Logger _log = Logger.getLogger( LonLatPathSorter.class.getName() );

  /**
   * Default constructor
   */
  public LonLatPathSorter()
  {

  }

  /**
   * Takes a list of unsorted GeoLocations and sorts them from
   * origin to destination in segments (defined by waypoints).  Sorts the points
   * in each segment by calculating the distance from the origin to each point.
   * Data points are projected onto the line defined by the endpoints (startPoint and endPoint)
   * ) of the segment.  Algorithm provided by Dave Albo's cloud algorithm
   * ( refer to code example: line_example_code.cc )
   *
   * @param unsortedList     The List of all GeoLocations in the entire path that are not
   *                         sorted in order of distance from the origin.
   * @param initialWayPoints The waypoints defined by the user.  These points are used
   *                         to determine the endpoints of each path segment.
   * @param path
   * @return segmentsWithSortedPoints  a List of Maps containing sorted GeoLocations from the origin of the
   *         entire path to the final destination
   */


  public List<GeoLocation> sortLonLatPointPath( List<GeoLocation> unsortedList, List<GeoLocation> initialWayPoints, LonLatPath path, float pathWidthInStatuteMiles )
  {
    List<GeoLocation> sortedList = new ArrayList<GeoLocation>();

    //break down the flight path into segments
    //first get the endpoints using the waypoints as
    //preliminary endpoints,  then assign each point in the unsorted list to
    //one and only one segment.  If a point resides in more than one segment, it
    //gets assigned to the segment whose line is closest to the point.

    List<Map<Object,GeoLocation>> segmentsWithSortedPoints = this.getLonLatPathSegments( unsortedList, initialWayPoints, path,pathWidthInStatuteMiles );

    //consolidate all the sorted points in each segment into one list
    for ( Map singleSegmentMap : segmentsWithSortedPoints )
    {
      Collection coll = singleSegmentMap.values();
      for( Object aColl : coll )
      {
        GeoLocation loc = (GeoLocation) aColl;
        sortedList.add( loc );
      }
    }

    //check that all points have been accounted for when assigning to segments
    if( sortedList.size() != unsortedList.size() )
    {
      //this probably happened in assignGeoLocationsToSegments(), but we always want to return
      //SOMETHING valid if we have problems
      _log.warning( "Unsuccessful sorting of points: some unsorted points do not lie within flight path segments "+unsortedList.size()+"->"+sortedList.size() );
      return unsortedList;
    }
    return sortedList;
  }

  /**
   * Create path segments based on path waypoints.  For example, a flightpath
   * of waypoints A-B-C-D-E will have n-1 segments, where n = number
   * of waypoints, and the segments are A-B, B-C, C-D, and D-E.  All the unsorted
   * path points are assigned to a particular segment ( based on whether the points lie within
   * a segment's area ). Address the points that lie in more than one segment due to
   * overlaps in segment regions by placing each point in only one segment.  Criteria
   * is based on which line segment is closest to the point.
   *
   * @param unsortedPathPoints a list of GeoLocations associated with this LonLatPath
   * @param waypoints          A LonLatPath corresponding to the user-requested path
   *                           <p/>
   * @param path
   */
  public List<Map<Object,GeoLocation>> getLonLatPathSegments( List<GeoLocation> unsortedPathPoints, List<GeoLocation> waypoints, LonLatPath path, float pathWidthInStatuteMiles )
  {

    List<GeoLocation[]> pathSegments = new ArrayList<GeoLocation[]>();
    List<Map<Object,GeoLocation>> segmentsWithPoints;

    //create the segments, first define the segment end points, then assign each unsortedPathPoint to
    //one and only one segment

    //the number of segments is the number of sample points
    int numSegments = waypoints.size() - 1;
    //int numSegments =  path.calculateNumSamplePoints( pathWidthInStatuteMiles ) - 1;
    List<GeoLocation[]> segmentEndPoints = this.getSegmentEndPoints( waypoints, numSegments, pathWidthInStatuteMiles );

    //create "new" path segments using the extrapolated endpoints
    for ( GeoLocation[] singleEndPt : segmentEndPoints )
    {
      //add the start and end point of each segment to create an 'empty' segment
      pathSegments.add( singleEndPt );

    }
    //assign each unsorted path point to a segment
    segmentsWithPoints = this.assignGeoLocationsToSegments( unsortedPathPoints, pathSegments, path, pathWidthInStatuteMiles );
    return segmentsWithPoints;
  }

  /**
   * Determine the endpoints for each segment.  Begin with waypoints and
   * extrapolate by the pathwidth and use these extrapolated points as the endpoints.
   * The start point is always associated with the starting waypoint and the extrapolated end point
   * is associated with the ending waypoint.
   *
   * @param numSegments             the number of segments
   * @param segmentWaypoints        the waypoints that comprise this flight path
   * @param pathWidthInStatuteMiles the pathwidth in statute miles
   * @return list of LonLatEndPoints for each segment
   */
  public List<GeoLocation[]> getSegmentEndPoints( List<GeoLocation> segmentWaypoints, int numSegments, float pathWidthInStatuteMiles )
  {
    List<GeoLocation[]> segmentEndPoints = new ArrayList<GeoLocation[]>();
    double distanceInKm = GeoConstants.KM_PER_STATUTE_MILE * pathWidthInStatuteMiles;
    for ( int i = 0; i < numSegments; i++ )
    {
      float startLon = segmentWaypoints.get( i ).getLongitude();
      float startLat = segmentWaypoints.get( i ).getLatitude();
      float endLon = segmentWaypoints.get( i + 1 ).getLongitude();
      float endLat = segmentWaypoints.get( i + 1 ).getLatitude();
      double[] startRTheta = GeoConstants.latLonToRTheta( startLat, startLon, endLat, endLon );
      double[] endRTheta = GeoConstants.latLonToRTheta( endLat, endLon, startLat, startLon );
      double startTheta = startRTheta[1];
      double endTheta = endRTheta[1];
      double [] extrapolatedStart;
      double[] extrapolatedEnd;

      extrapolatedStart = GeoConstants.latLonPlusRTheta( startLat, startLon, distanceInKm, startTheta + 180.0f );
      extrapolatedEnd = GeoConstants.latLonPlusRTheta( endLat, endLon, distanceInKm, endTheta + 180.0f );

      GeoLocation[] endPoints = new LonLatPoint[2];
      endPoints[0] = new LonLatPoint( extrapolatedStart[1], extrapolatedStart[0] );
      endPoints[1] = new LonLatPoint( extrapolatedEnd[1], extrapolatedEnd[0] );
      segmentEndPoints.add( endPoints );
    }

    return segmentEndPoints;
  }


  /**
   * Determines which points reside in each path segment.  A point resides in only one segment.  If a point resides
   * in more than one segment, the distance from the point to the line segment of each segment is calculated and
   * the point is assigned to the segment to which it is closest.
   *
   * @param allGeoLocationsInEntirePath All GeoLocations in the entire path.  All GeoLocations are assumed
   *                                    to reside within the area delineated by the flight path.
   * @param emptyPathSegments           A list of path segments containing only the start and end point. This gets
   *                                    updated with sorted points from allGeoLocationsInEntirePath
   * @param path
   * @return list of path segments (List of GeoLocations) where each point in allGeoLocationsInEntirePath is assigned
   *         to one and only one segment.
   */
  public List<Map<Object,GeoLocation>> assignGeoLocationsToSegments( List<GeoLocation> allGeoLocationsInEntirePath, List<GeoLocation[]> emptyPathSegments, LonLatPath path, float pathWidthInStatuteMiles )
  {

    //use a larger pathDistance for creating the LonLatArea to account for using
    //extrapolated endpoints:
    //each minute of latitude = 1 nautical mile or 1.15 statute miles.
    //if extrapolated points are on the order of 1 degree change (max), then change in statute miles = 69.
    //therefore, add 69 statute miles to pathWidthInStatuteMiles to avoid "losing" unsorted points due to the
    //"squashed" rectangular area defined by the extrapolated end points

    //a data structure to allow us to add points to the corresponding segment as we find them
    List<GeoLocation>[] segmentsWithPoints = new ArrayList[ emptyPathSegments.size() ];
    for ( int i = 0; i < emptyPathSegments.size(); i++ )
    {
      segmentsWithPoints[i] = new ArrayList<GeoLocation>();
    }

    //get the area for each segment
    //and the centroid for each area
    List<LonLatPoint>segmentAreaCentroids = new ArrayList<LonLatPoint>();
    LonLatArea[] areas = path.getAreas();
    for( LonLatArea ar : areas )
    {
      segmentAreaCentroids.add( new LonLatPoint( ar.getLonCentroid(), ar.getLatCentroid() ) );
    }

    //assign points to segments by calculating distance from each point to the segment centroid

    //for every point in the flight path, determine which segment area it resides in and calculate the distance from
    //each segment line if it resides in more than one segment area
   for ( GeoLocation singlePt : allGeoLocationsInEntirePath )
    {

      //store the segment number and the distances; the segment number is the key, the distance is the value
      //each point has its own distanceMap, since a point can reside in more than one segment, the TreeMap will
      //order the distance from the point to each line segment and this can be used to determine which segment
      //the point should reside
      TreeMap<Double,Integer> distanceMap = new TreeMap<Double, Integer>();

      //keep track of the number of segments in which this point resides
      //in a TreeMap.  The tree map sorts in ascending key order, so the shortest
      //distance will be the  first key in the map.

      //Determine which segment(s) in which this point resides.  Keep track
      //of the segment numbers in a list- segmentNumberList.
      //It is assumed that all points will reside in a segment area
      //because the path width used to retrieve the end points
      //and define the segment area are also used for defining
      //the flightpath

      for( LonLatPoint centroidPt : segmentAreaCentroids )
      {
           int segmentNumber = segmentAreaCentroids.indexOf( centroidPt );
           double dist = calcDistanceBetweenTwoLonLatPoints( centroidPt, new LonLatPoint( singlePt.getLongitude(), singlePt.getLatitude() ) );
           if( distanceMap.containsKey( dist ) )
           {
             //if a point is equidistant to more than one centroid, assign it to
             //the centroid corresponding to the lowest numbered segment ie: segment 0
             //over segment 2 and segment4
             dist = dist + .0000001;
           }
           distanceMap.put( dist, segmentNumber );
      }
      //the first key in distanceMap is the centroid closest to this point, and the
      //value is the segment number of this centroid.
      //add this point to the appropriate segment
      double key = distanceMap.firstKey();
      segmentsWithPoints[ distanceMap.get( key ) ].add( singlePt );

    }

    //for each segment, order the points
    int segmentNumber = 0;
    int sortedPointCount = 0;
    List<Map<Object,GeoLocation>> segmentsWithOrderedPoints = new ArrayList<Map<Object,GeoLocation>>();
    for( List<GeoLocation> segmentsWithPoint1 : segmentsWithPoints )
    {
      //each segment corresponds to a map
      Map<Object, GeoLocation> map = this.calculateDistanceAlongPath( segmentsWithPoint1,
          emptyPathSegments.get( segmentNumber ) );

      //create a list of maps, one for each segment
      segmentsWithOrderedPoints.add( map );
      segmentNumber++;
      sortedPointCount = sortedPointCount + map.size();
    }

    return segmentsWithOrderedPoints;
  }



  /**
   * Calculate the distance (squared) from each point in this segment from the
   * segment's starting point.  The distance is the
   * distance from each segment point orthogonally projected onto the line defining the
   * segment. The TreeMap orders the points based on their
   * distance from the origin in O(log n).
   * <p/>
   * The algorithm for calculating the distance was derived from Dave Albo's
   * cloud line algorithm for orthogonally projecting a point onto a line and calculating the
   * distance from the point to the line.  A slight modification was made to calculate
   * the distance from the projected point to the starting point.
   *
   * @param singleSegment A list of the GeoLocations in the path segment
   * @return segmentDistances Points in the segment sorted by their distance
   *         from the segment origin
   */
  public Map<Object,GeoLocation> calculateDistanceAlongPath( List<GeoLocation> singleSegment, GeoLocation[] segmentEndPoints )
  {
    TreeMap<Object,GeoLocation> sortedSegmentPointsMap = new TreeMap<Object, GeoLocation>();
    Double distance;
    double bb;
    double xx, yy; //the x- and y-coordinate of the projected point

    //define the line for this segment- it is the segment end points
    GeoLocation segmentStartPoint = segmentEndPoints[0];
    GeoLocation segmentEndPoint = segmentEndPoints[1];
    Line segmentLine = new Line( ( LonLatPoint ) segmentStartPoint, ( LonLatPoint ) segmentEndPoint );
    double slope = segmentLine.getSlope();
    double yInt = segmentLine.getYIntercept();
    Point2D.Double[] segEndPts = segmentLine.getEndPoints();
    boolean isVertical = segmentLine.isVerticalLine();
    boolean isHorizontal = segmentLine.isHorizontalLine();

    double x0 = segEndPts[0].getX();
    double y0 = segEndPts[0].getY();

    //project each point inside the segment area onto the segment's
    //line and calculate the distance from the segment starting point
    for ( GeoLocation pt : singleSegment )
    {

      double x = (double) pt.getLongitude();
      double y = (double) pt.getLatitude();

      //if the segment line is vertical, the projected point xx,yy is simply
      //xx = x0, yy =y therefore distance = (y-y0) * (y-y0)

      if ( isVertical || yInt == Line.VERTICAL_LINE_Y_INT )
      {
        distance = ( y - y0 ) * ( y - y0 );
      }
      //if the segment line is horizontal, the projected point xx,yy
      //becomes xx= x ,yy=y0 therefore distance = ( x - x0) * ( x - x0 )
      else if ( isHorizontal )
      {
        distance = ( x - x0 ) * ( x - x0 );
      }
      else
      {
        //determine the coordinates (xx,yy) of the projected point on the
        //line using the following equations:
        //yy = (-1/m) * xx + bb
        //yy = m*xx + b
        //    solve for xx via the two equations above:
        //    xx = ( ( ( bb -b )/(m + 1/m) )  * m )  + b
        // bb = y + ( x / m )
        bb = y + ( x / slope );
        xx = ( bb - yInt ) / ( ( slope + ( 1 / slope ) ) );
        yy = xx * slope + yInt;
        distance = ( x0 - xx ) * ( x0 - xx ) + ( y0 - yy ) * ( y0 - yy );
      }

      //if there are points that are equidistant from the segment line,
      //add an offset value to the new point so that it doesn't clobber the
      //existing point
      //use while rather than an if-to accomodate cases where we have 3 or more
      //identical points
      while ( sortedSegmentPointsMap.containsKey( distance ) )
      {
        distance = distance + DISTANCE_OFFSET;
      }
      sortedSegmentPointsMap.put( distance, pt );
    }

    return sortedSegmentPointsMap;
  }

  public double calcDistanceBetweenTwoLonLatPoints( LonLatPoint firstPt, LonLatPoint secondPt )
  {
    double deltaLon = firstPt.getLongitude() - secondPt.getLongitude();
    double deltaLat = firstPt.getLatitude() - secondPt.getLatitude();

    double distance = ( deltaLon * deltaLon ) + ( deltaLat * deltaLat );


    return distance;
  }
}


