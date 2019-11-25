// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:59:8 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * RouteSegment
 *
 * Version 1.0
 *
 * 21 Jan 2003
 */

package edu.ucar.rap.util.greatCircle;

/*
 * RouteSegment is a double representation of a lon/lat point.
 * The point has an optional ID associated with it.
 */

public class RouteSegment {

    protected int _id;
    protected double _lon1;
    protected double _lat1;
    protected double _lon2;
    protected double _lat2;
    protected double _length;
    protected double _heading;

    private int _numSamplePoints = 0;
    private double _samplePointInterval = 0;

    public RouteSegment(double lon1, double lat1,
      double lon2, double lat2,
      int id) {

  _lon1 = lon1;
  _lat1 = lat1;
  _lon2 = lon2;
  _lat2 = lat2;
  _id = id;

  // compute length and heading

  RangeBearing rb =
      GreatCircle.lonLat2RangeBearing(lon1, lat1, lon2, lat2);

  _length = rb.getRange();
  _heading = rb.getBearing();

    }

    public double getLon1() {
  return _lon1;
    }

    public double getLat1() {
  return _lat1;
    }

    public double getLon2() {
  return _lon2;
    }

    public double getLat2() {
  return _lat2;
    }

    public int getId() {
  return _id;
    }

    public double getLength() {
  return _length;
    }

    public double getHeading() {
  return _heading;
    }

    public int getNumSamplePoints()
    {
      return _numSamplePoints;
    }
    public void setNumSamplePoints( int numSamplePoints )
    {
      _numSamplePoints = numSamplePoints;
    }

    public double getSamplePointInterval()
    {
      return _samplePointInterval;
    }
    public void setSamplePointInterval( double samplePointInterval )
    {
      _samplePointInterval = samplePointInterval;
    }

    public String toString() {
  return "Segment, ID: " + _id + "\n" +
       "  lon1: " + _lon1 + "\n" +
       "  lat1: " + _lat1 + "\n" +
       "  lon2: " + _lon2 + "\n" +
       "  lat2: " + _lat2 + "\n" +
       "  length: " + _length + "\n" +
       "  # sample points: " + _numSamplePoints + "\n" +
       "  sample point interval (km): " + _samplePointInterval + "\n" +
       "  heading: " + _heading + "\n";
    }

}


