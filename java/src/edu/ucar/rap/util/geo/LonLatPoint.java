// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:50:41 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * LonLatPoint
 *
 * Version 1.0
 *
 * 21 Jan 2003
 *
 */

package edu.ucar.rap.util.geo;

import java.awt.geom.Point2D;
import java.io.Serializable;

/*
 * LonLatPoint is a double representation of a lon/lat point.
 */

public class LonLatPoint implements Serializable, Comparable, GeoLocation {

  private float _lon;
  private float _lat;

  public LonLatPoint() {
    _lon = 0.0f;
    _lat = 0.0f;
  }

  public LonLatPoint(double lon, double lat) {
    _lon = (float)lon;
    _lat = (float)lat;
  }

  public LonLatPoint ( float lon, float lat )
  {
    _lon = lon;
    _lat = lat;
  }

  /**
   * Calculates the distance in STATUTE MILES between two points using the great
   * circle
   * @param point the other LonLatPoint
   * @return the distance in miles from the given point
   */
  public double distanceInMiles( LonLatPoint point ){
    return distanceInMiles( point.getLongitude(), point.getLatitude() );
  }

  /**
   * Calculates the distance in STATUTE MILES between two points using the
   * great circle
   * @param lon the longitude
   * @param lat the latitude
   * @return the distance in miles from the given point
   */
  public double distanceInMiles( double lon, double lat ){
    //Taken from http://williams.best.vwh.net/avform.htm#GCF
    double lat1 = getLatitude(),
          lat2 = lat,
          lon1 = getLongitude(),
          lon2 = lon;
    lat1 = lat1 * GeoConstants.DEGREES_TO_RADIANS;
    lat2 = lat2 * GeoConstants.DEGREES_TO_RADIANS;
    lon1 = lon1 * GeoConstants.DEGREES_TO_RADIANS;
    lon2 = lon2 * GeoConstants.DEGREES_TO_RADIANS;

    // calculate angle subtending the points
    //d=acos(sin(lat1)*sin(lat2)+cos(lat1)*cos(lat2)*cos(lon1-lon2))
    double acosVal = Math.sin( lat1 ) * Math.sin( lat2 ) +
                     Math.cos( lon1 - lon2 ) * Math.cos( lat1 ) * Math.cos( lat2 );
    //make sure that our value we pass into acos does not suffer from rounding errors, or we could
    //get a NaN as the distance.  This fixes a bug where a value similar to 1.0000000000000002 is
    //passed in and monkeys it up.  :)
    if( acosVal > 1 ) acosVal = 1;
    if( acosVal < -1 ) acosVal = -1;
    double distance = Math.acos( acosVal );

    //A mathematically equivalent formula, which is less subject to rounding error at short distances is:
    //d=2*asin(sqrt((sin((lat1-lat2)/2))^2 + cos(lat1)*cos(lat2)*(sin((lon1-lon2)/2))^2 ))
    //double distance = 2*Math.asin( Math.sqrt((Math.sin((lat1-lat2)/2))^2 + Math.cos(lat1)*Math.cos(lat2)*(Math.sin((lon1-lon2)/2))^2 ));

    // find great circle distance using angle
    return GeoConstants.EARTH_RADIUS_IN_MILES * distance;
  }

  /**
   * Calculate the destination point in lat/lon based on a starting lat/lon,
   * heading, and distance.  Formula taken from www.movable-type.co.uk/scripts/latlong.html
   *
   * @param heading double Direction traveling in degrees (0=north 90=east 180=south 270=west)
   * @param distanceInKm double Distance in kilometers
   * @return LonLatPoint
   */
  public LonLatPoint getDestinationPoint( double heading, double distanceInKm )
  {
    double lat1 = getLatitude() * Math.PI / 180.0;
    double lon1 = getLongitude() * Math.PI / 180.0;

    /* convert heading from degrees to radians */
    heading = heading * Math.PI / 180.0;

    /* calculate destination points */
    double lat2 = Math.asin( Math.sin( lat1 )* Math.cos( distanceInKm / GeoConstants.EARTH_RADIUS ) + Math.cos( lat1 ) * Math.sin( distanceInKm / GeoConstants.EARTH_RADIUS ) * Math.cos( heading ) );
    double lon2 = lon1 + Math.atan2( Math.sin( heading ) * Math.sin( distanceInKm / GeoConstants.EARTH_RADIUS ) * Math.cos( lat1 ), Math.cos( distanceInKm / GeoConstants.EARTH_RADIUS ) - Math.sin( lat1 ) * Math.sin( lat2 ) );

    return new LonLatPoint( lon2 * 180.0 / Math.PI, lat2 * 180.0 / Math.PI );
  }

  /**
   * Calculate the bearing from 'this' LonLatPoint to another LonLatPoint.
   * Formula taken from www.movable-type.co.uk/scripts/latlong.html
   *
   * @param destinationPoint LonLatPoint Find the bearing to here
   * @return double The bearing in degrees (0=north 90=east 180=south 270=west)
   */
  public double getBearing( LonLatPoint destinationPoint )
  {
    double lat1 = getLatitude() * Math.PI / 180.0;
    double lat2 = destinationPoint.getLatitude() * Math.PI / 180.0;

    double dLon = ( destinationPoint.getLongitude() - getLongitude() ) * Math.PI / 180.0;

    double y = Math.sin( dLon ) * Math.cos( lat2 );
    double x = Math.cos( lat1 ) * Math.sin( lat2 ) - Math.sin( lat1 ) * Math.cos( lat2 ) * Math.cos( dLon );

    return Math.atan2( y, x ) * 180.0 / Math.PI;
  }

  /**
   * Calculates and returns the distance, in kilometers, between this
   * LonLat point and the submitted point, using the Haversine formula.
   *
   * @param point LonLatPoint
   * @return double
   */
  public double haversineDistance( LonLatPoint point )
  {
    return haversineDistance( point.getLongitude(), point.getLatitude() );
  }

  /**
   * Calculates and returns the distance, in kilometers, between this
   * LonLat point and the submitted point, using the Haversine formula.
   *
   * @param lon double
   * @param lat double
   * @return double
   */
  public double haversineDistance( double lon, double lat )
  {
    double lat1 = Math.toRadians( getLatitude() );
    double lon1 = Math.toRadians( getLongitude() );
    double lat2 = Math.toRadians( lat );
    double lon2 = Math.toRadians( lon );

    //  Haversine formula:
    double dlat = lat2 - lat1;
    double dlon = lon2 - lon1;
    double a = Math.abs( Math.pow( ( Math.sin( dlat / 2.0 ) ), 2 ) +
                         Math.cos( lat1 ) * Math.cos( lon2 ) * Math.pow( Math.sin( dlon / 2.0 ), 2 ) );
    double c = 2.0 * Math.asin( Math.min( 1.0, Math.sqrt( a ) ) );

    // EARTH_RADIUS is the radius of the Earth in kilometers
    return GeoConstants.EARTH_RADIUS * c;
  }

  public static Point2D.Double[] convert( LonLatPoint[] points )
  {
    Point2D.Double[] pointsDouble = new Point2D.Double[ points.length ];
    for( int i = 0; i < points.length; i++ )
    {
      LonLatPoint point = points[i];
      pointsDouble[i] = convert( point );
    }
    return pointsDouble;
  }

  public static Point2D.Double convert( LonLatPoint point )
  {
    return new Point2D.Double( point.getLongitude(), point.getLatitude() );
  }

  public static LonLatPoint[] convert( Point2D.Double[] points )
  {
    LonLatPoint[] pointsConverted = new LonLatPoint[ points.length ];
    for( int i = 0; i < points.length; i++ )
    {
      Point2D.Double point = points[i];
      pointsConverted[i] = convert( point );
    }
    return pointsConverted;
  }

  public static LonLatPoint convert( Point2D.Double point )
  {
    return new LonLatPoint( point.x, point.y );
  }

  /**
   * Fits the given longitude to a world space with the given longitude origin.  For example, if
   * the origin longitude is -30, this method will return a longitude that lies within the range
   * -30 to 330
   * @param longitude the longitude to be fitted to the world space
   * @param longitudeOrigin the longitude of the origin of the world space
   * @return
   */
  public static float fit2World( float longitude, float longitudeOrigin ){
    float newLongitude = longitude;

    // Normalize the longitudes to fall within the window frame
    if ( newLongitude >= -720.0f && newLongitude < 720.0f ) {
      while ( newLongitude < longitudeOrigin ) {
        newLongitude += 360.0f;
      }
      while (newLongitude >= longitudeOrigin + 360.0f) {
        newLongitude -= 360.0f;
      }
    }
    return newLongitude;
  }

  public float getLatitude() {
    return _lat;
  }

  public float getLongitude() {
    return _lon;
  }

  /**
   * Sets the longitude
   *
   * @param lon the double value of longitude to set
   */
  public void setLongitude(double lon) {
    _lon = (float)lon;
  }

  /**
   * Sets the latitude
   *
   * @param lat the double value of latitude to set
   */
  public void setLatitude(double lat) {
    _lat = (float)lat;
  }

  /**
   * Sets the latitude
   *
   * @param lat the double value of latitude to set
   */
  public void setLatitude(float lat) {
    _lat = lat;
  }

  public void set( LonLatPoint llPoint )
  {
    setLatitude( llPoint.getLatitude() );
    setLongitude( llPoint.getLongitude() );
  }

  public void set( float longitude, float latitude )
  {
    setLongitude( longitude );
    setLatitude( latitude );
  }

  public Object clone()
  {
    return new LonLatPoint( getLongitude(), getLatitude() );
  }

  public int hashCode()
  {
    return toString().hashCode();
  }

  public String toString() {
    return "[" + _lon + ", " + _lat + "]";
  }

  public boolean equals( Object o )
  {
    if( o == null || ! ( o instanceof LonLatPoint ) )
      return false;

    if( o == this )
      return true;

    LonLatPoint other = (LonLatPoint) o;
    return other._lon == _lon && other._lat == _lat;
  }

  public int compareTo( Object c )
  {
    //scale the differences up to ints
    int scale = 1000;
    LonLatPoint other = (LonLatPoint)c;
    int compare = Float.compare( other.getLongitude(), getLongitude() );
    if( compare != 0 )
    {
      return compare;
    }
    return Float.compare( other.getLatitude(), getLatitude() );
  }

  /**
   * Take the given longitude and scale it into the -180 to 180 longitude range.
   *
   * For example, given -200, this method would scale it into the -180 to 180 range with a result of
   * 160
   *
   * @param lon
   * @return
   */
  public static double scaleLongitude( double lon )
  {
    if( lon > 180 )
    {
      lon = (lon + 180 );
      lon = lon % 360;
      lon = lon - 180;
    }
    //this implementation leaves something to be desired (see the weird neg variable), but it works
    //in all the test cases
    else if( lon < -180 )
    {
      lon = (lon + 180 );
      boolean neg = lon < 0;
      //convert to a positive number so the remainder will work as expected
      if( neg )
      {
        lon *= -1;
      }
      lon = lon % 360;
      lon = lon - 180;
      //if we converted for remainder purposes, convert it back
      if( neg )
      {
        lon *= -1;
      }
    }
    return lon;
  }
}


