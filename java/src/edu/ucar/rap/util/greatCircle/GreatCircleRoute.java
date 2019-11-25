// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:58:57 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * GreatCircleRoute
 *
 * Version 1.0
 *
 * 21 Jan 2003
 *
 */

package edu.ucar.rap.util.greatCircle;
import edu.ucar.rap.util.geo.LonLatPoint;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


/**
 * GreatCircleRoute is utility class for great circle computations
 * NOTE: Because LonLatPoint stores values as floats rather than doubles,
 * waypoints in this class lose precision: the double lon/lat values of
 * the waypoints become (imprecise) float values in the LonLatPoints.
 */
public class GreatCircleRoute {

    private int _nSamplePoints = 500;
    private ArrayList<LonLatPoint> _wayPointList = new ArrayList();
    private double _dxKm;
    private double _totalLength;
    private LonLatPoint[] _samples = new LonLatPoint[0];
    private RouteSegment[] _segments = new RouteSegment[0];

    // set way points

    public void clearWayPoints() {
        _wayPointList.clear();
    }

    public void addWayPoint(double lon, double lat) {
        LonLatPoint point = new LonLatPoint(lon, lat);
        _wayPointList.add(point);
    }

    public void addWayPoint(LonLatPoint point) {
        _wayPointList.add(point);
    }

    /** set the number of sample points */
    public void setNSamplePoints(int nSamplePoints) {
        _nSamplePoints = Math.max(nSamplePoints, 1);
    }

    /**
     * Compute the sample points, and create the RouteSegments,
     * for the current set of way points.
     *
     *@return 0 on success, -1 on failure
     */
    public int computeSamplePoints()
    {
      return computeSamplePoints( false );
    }
    /**
     * Compute the sample points, and create the RouteSegments, for the current set of way points.
     * If alignedWithWayPoints is true, sample points will be distributed among RouteSegments such
     * that the start and end points of each RouteSegment align with a sample point; thus sample
     * points within each RouteSegment will be distributed evenly, but the interval between sample
     * points in a RouteSegment may differ from the interval in another segment.  Note that the first
     * sample point and the last sample point will align with the first and last way point, for both
     * alignedWithWayPoints=true and alignedWithWayPoints=false:
     *
     * <pre>
     *    RouteSegment A         R.S. B         R.S. C
     *   |---------------|--------------------|-------|
     *   *   *   *   *   *  *  *  *  *  *  *  *   *   *  <- alignedWithWayPoints=true
     *   *    *    *    *    *    *    *    *    *    *  <- alignedWithWayPoints=false
     * </pre>
     *
     * @param alignedWithWayPoints boolean
     * @return int
     */
    public int computeSamplePoints( boolean alignedWithWayPoints )
    {
        // error case - no way points

        if (_wayPointList.size() < 1) {
            _nSamplePoints = 0;
            _dxKm = 0.0;
            _totalLength = 0.0;
            _samples = new LonLatPoint[0];
            _segments = new RouteSegment[0];
            return -1;
        }

        // trivial case - 1 way point

        if (_wayPointList.size() == 1) {
            _nSamplePoints = 1;
            _dxKm = 0.0;
            _totalLength = 0.0;
            LonLatPoint wpt = (LonLatPoint) _wayPointList.get(0);
            _samples = new LonLatPoint[1];
            _samples[0] = new LonLatPoint(wpt.getLongitude(), wpt.getLatitude());
            _segments = new RouteSegment[0];
            return 0;
        }

        // set up segments, compute total distance

        _segments = new RouteSegment[_wayPointList.size() - 1];
        _totalLength = 0.0;
        for (int  i = 0; i < _wayPointList.size() - 1; i++) {
            LonLatPoint start = (LonLatPoint) _wayPointList.get(i);
            LonLatPoint end = (LonLatPoint) _wayPointList.get(i+1);
            _segments[i] = new RouteSegment(start.getLongitude(), start.getLatitude(),
                                            end.getLongitude(), end.getLatitude(), i);
            _totalLength += _segments[i].getLength();
        }

        // compute dkm from length and number of sampling points
        _dxKm = ( _nSamplePoints > 1 ) ?
                 _totalLength / (_nSamplePoints-1) :
                 _totalLength;

        // load up the sample point data
        if( alignedWithWayPoints )
          loadAlignedSamplePoints();
        else
          loadUnalignedSamplePoints();

        return 0;
    }

    private void loadUnalignedSamplePoints()
    {
      _samples = new LonLatPoint[_nSamplePoints];

      double distAlongSegment = 0;
      int nn = 0;
      for (int i = 0; i < _segments.length; i++)
      {
        LonLatPoint start = (LonLatPoint) _wayPointList.get(i);
        int segNumSamplePts = 0;
        while( distAlongSegment <= _segments[i].getLength() )
        {
          LonLatPoint pt2 = GreatCircle.lonLatPlusRangeBearing( start.getLongitude(),
                                                                start.getLatitude(),
                                                                distAlongSegment,
                                                                _segments[i].getHeading() );

          _samples[nn] = new LonLatPoint(pt2.getLongitude(), pt2.getLatitude());
          segNumSamplePts++;
//          _samples[nn].setId(i);
          nn++;
          distAlongSegment += _dxKm;
        }

        _segments[i].setNumSamplePoints( segNumSamplePts );
        _segments[i].setSamplePointInterval( _dxKm );
        distAlongSegment -= _segments[i].getLength();
      }

      // Add the final segment's end point to the list of sample points
      RouteSegment finalSegment = _segments[ _segments.length-1 ];
      _samples[ _nSamplePoints - 1 ] = new LonLatPoint(finalSegment.getLon2(),finalSegment.getLat2());
    }

    private void loadAlignedSamplePoints()
    {
      List<LonLatPoint> samplePointList = new ArrayList();

      int numRemainingPts = _nSamplePoints;
      double remainingLen = _totalLength;
      for( int s=0; s < _segments.length; s++ )
      {
        RouteSegment segment = _segments[s];

        double segmentShare = segment.getLength() / remainingLen;

        int numPtsInSegment = (int) Math.floor( segmentShare * numRemainingPts );
        if( s == _segments.length-1 )
          numPtsInSegment = numRemainingPts; // Final segment uses the rest of the points

        // Every segment has a start and end point
        if( numPtsInSegment < 2 )
          numPtsInSegment = 2;

        segment.setNumSamplePoints( numPtsInSegment );

        // Divide length by number of intervals between points, not by number of points
        segment.setSamplePointInterval( segment.getLength() / numPtsInSegment-1 );

        // Adjustment for next iteration
        remainingLen -= segment.getLength();
        numRemainingPts -= numPtsInSegment-1; // -1: This segment's last point == next segment's first point

        LonLatPoint samplePoint = null;
        for( int i=0; i < numPtsInSegment; i++ )
        {
          // The last point must correspond to the segment's endpoint
          if( i == numPtsInSegment-1 )
            samplePoint = new LonLatPoint( segment.getLon2(), segment.getLat2() );
          else
          {
            samplePoint = GreatCircle.lonLatPlusRangeBearing( segment.getLon1(),
                                                              segment.getLat1(),
                                                              segment.getSamplePointInterval() * i,
                                                              segment.getHeading() );
          }

          // Don't add a sample point that overlaps the last one in the list
          if( samplePointList.isEmpty() ||
              !samplePointList.get(samplePointList.size()-1).equals(samplePoint) )
          {
            samplePointList.add( samplePoint );
          }
        }
      }

      _samples = samplePointList.toArray( new LonLatPoint[0] );
    }

  /**
   * A convenience method to calculate the distance in km between the two given points
   * @param theStartPoint
   * @param theEndPoint
   * @param numSamplePoints the # of points to use in between the start and end point when calculating
   * the great circle route
   */
  public static double getGreatCircleDistanceInKm( LonLatPoint theStartPoint, LonLatPoint theEndPoint, int numSamplePoints )
  {
    GreatCircleRoute route = new GreatCircleRoute();
    route.setNSamplePoints( numSamplePoints );
    route.addWayPoint( theStartPoint.getLongitude(), theStartPoint.getLatitude() );
    route.addWayPoint( theEndPoint.getLongitude(), theEndPoint.getLatitude() );
    route.computeSamplePoints();
    return route.getTotalLength();
  }

    // get methods

    public int getNSamplePoints() {
        return _nSamplePoints;
    }

    public double getDxKm() {
        return _dxKm;
    }

    /** Km */
    public double getTotalLength() {
        return _totalLength;
    }

    public LonLatPoint[] getSamplePoints() {
        return _samples;
    }

    public RouteSegment[] getRouteSegments() {
        return _segments;
    }

    public List getWayPoints()
    {
      return Collections.unmodifiableList( _wayPointList );
    }
}



