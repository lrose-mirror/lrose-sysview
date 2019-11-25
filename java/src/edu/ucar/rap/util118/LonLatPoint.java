// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:3:9 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * LonLatPoint
 *
 * Version 1.0
 *
 * 21 Jan 2003
 *
 */

package edu.ucar.rap.util118;

/*
 * LonLatPoint is a double representation of a lon/lat point.
 */

public class LonLatPoint {

  protected double _lon;
  protected double _lat;

  public LonLatPoint() {
    _lon = 0.0;
    _lat = 0.0;
  }

  public LonLatPoint(double lon, double lat) {
    _lon = lon;
    _lat = lat;
  }

  /**
   * Calculates the distance between two points using the great circle
   * @param point the other LonLatPoint
   * @return the distance in miles from the given point
   */
  public double distanceInMiles( LonLatPoint point ){
    return distanceInMiles( point.getLon(), point.getLat() );
  }

  /**
   * Calculates the distance between two points using the great circle
   * @param point the other LonLatPoint
   * @return the distance in miles from the given point
   */
  public double distanceInMiles( double lon, double lat ){
    // trig functions use radians, so convert
    double lat1 = getLat(),
          lat2 = lat,
          lon1 = getLon(),
          lon2 = lon;
    lat1 = lat1 * GeoConstants.DEGREES_TO_RADIANS;
    lat2 = lat2 * GeoConstants.DEGREES_TO_RADIANS;
    lon1 = lon1 * GeoConstants.DEGREES_TO_RADIANS;
    lon2 = lon2 * GeoConstants.DEGREES_TO_RADIANS;

    // calculate angle subtending the points
    //d=acos(sin(lat1)*sin(lat2)+cos(lat1)*cos(lat2)*cos(lon1-lon2))
    double distance = Math.acos( Math.sin( lat1 ) * Math.sin( lat2 ) +
                             Math.cos( lon1 - lon2 ) * Math.cos( lat1 ) * Math.cos( lat2 ) );

    //A mathematically equivalent formula, which is less subject to rounding error at short distances is:
    //d=2*asin(sqrt((sin((lat1-lat2)/2))^2 + cos(lat1)*cos(lat2)*(sin((lon1-lon2)/2))^2 ))
    //double distance = 2*Math.asin( Math.sqrt((Math.sin((lat1-lat2)/2))^2 + Math.cos(lat1)*Math.cos(lat2)*(Math.sin((lon1-lon2)/2))^2 ));

    // find great circle distance using angle
    return GeoConstants.EARTH_RADIUS_IN_MILES * distance;
  }

  public double getLat() {
    return _lat;
  }

  public double getLon() {
    return _lon;
  }

  /**
   * Sets the longitude
   *
   * @param lon the double value of longitude to set
   */
  public void setLon(double lon) {
    _lon = lon;
  }

  /**
   * Sets the latitude
   *
   * @param lat the double value of latitude to set
   */
  public void setLat(double lat) {
    _lat = lat;
  }

  public String toString() {
    return "LonLatPoint lon: " + _lon + " lat: " + _lat;
  }

  public boolean equals( Object o )
  {
    if( o == null || ! ( o instanceof LonLatPoint ) )
      return false;

    if( o == this )
      return true;

    LonLatPoint other = (LonLatPoint) o;
    if( other._lon == _lon && other._lat == _lat )
      return true;

    return false;
  }

  public int hashCode()
  {
    return toString().hashCode();
  }
}



