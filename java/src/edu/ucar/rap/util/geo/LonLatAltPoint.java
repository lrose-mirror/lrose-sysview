// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:51:35 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * LonLatAltPoint
 *
 * Version 1.0
 *
 * 21 Jan 2003
 *
 */

package edu.ucar.rap.util.geo;

import java.awt.geom.Point2D;

import edu.ucar.rap.util.unit.Unit;

/*
 * LonLatAltPoint is a float representation of a lon/lat/alt point.  An
 * extension of a (not so good implementation) LonLatPoint.
 */

public class LonLatAltPoint extends LonLatPoint implements Altitude
{
  private float _alt = 0.0f;
  private Unit _altUnit = Unit.KILOMETERS_UNIT;

  public LonLatAltPoint()
  {
    super();
    _alt = 0.0f;
  }

  public LonLatAltPoint( double lon, double lat, double alt )
  {
    super( lon, lat );
    _alt = (float) alt;
  }

  public LonLatAltPoint( float lon, float lat, float alt )
  {
    super( lon, lat );
    _alt = alt;
  }

  public static Point2D.Double[] convert( LonLatAltPoint[] points )
  {
    throw new UnsupportedOperationException( "Cannot convert 3D points to 2D" );
  }

  public static Point2D.Double convert( LonLatAltPoint point )
  {
    throw new UnsupportedOperationException( "Cannot convert 3D points to 2D" );
  }

  public static LonLatAltPoint[] convert( Point2D.Double[] points )
  {
    LonLatAltPoint[] pointsConverted = new LonLatAltPoint[points.length];
    for( int i = 0; i < points.length; i++ )
    {
      Point2D.Double point = points[ i ];
      pointsConverted[ i ] = LonLatAltPoint.convert( point );
    }
    return pointsConverted;
  }

  public static LonLatAltPoint convert( Point2D.Double point )
  {
    return new LonLatAltPoint( point.x, point.y, 0.0f );
  }

  public Float getAltitude()
  {
    return _alt;
  }

  public void setAltitude( float alt )
  {
    _alt = alt;
  }

  public Unit getAltitudeUnit()
  {
    return _altUnit;
  }

  public void setAltitudeUnit( Unit unit )
  {
    if( unit != null )
    {
      _altUnit = unit;
    }
  }

  public void set( LonLatAltPoint llPoint )
  {
    setLatitude( llPoint.getLatitude() );
    setLongitude( llPoint.getLongitude() );
    setAltitude( llPoint.getAltitude() );
    setAltitudeUnit( llPoint.getAltitudeUnit() );
  }

  public void set( float longitude, float latitude, float alt )
  {
    setLongitude( longitude );
    setLatitude( latitude );
    setAltitude( alt );
  }

  public Object clone()
  {
    return new LonLatAltPoint( getLongitude(), getLatitude(), getAltitude() );
  }

  public int hashCode()
  {
    int result = 17;
    result = 37 * result + Float.floatToIntBits( getLongitude() );
    result = 37 * result + Float.floatToIntBits( getLatitude() );
    result = 37 * result + Float.floatToIntBits( getAltitude() );
    result = 37 * result + getAltitudeUnit().hashCode();
    return result;
  }

  public String toString()
  {
    return "lon: " + getLongitude() + " lat: " + getLatitude() + " alt: " + getAltitude() + " altUnits: " +
           getAltitudeUnit().getSymbol();
  }

  public boolean equals( Object o )
  {
    if( o == null || !( o instanceof LonLatAltPoint ) )
    {
      return false;
    }

    if( o == this )
    {
      return true;
    }

    LonLatAltPoint other = (LonLatAltPoint) o;
    return other.getLongitude() == getLongitude() && other.getLatitude() == getLatitude() &&
           other.getAltitude() == getAltitude() && other.getAltitudeUnit() != null &&
           other.getAltitudeUnit().equals( getAltitudeUnit() );
  }
}


