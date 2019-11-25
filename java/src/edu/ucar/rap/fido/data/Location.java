// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:33:46 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  Location
//
//  $Id: Location.java,v 1.4 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data;

/**
 *  This class represents a site location.  A location is described
 *  by latitude, longitude and elevation.
 */
public class Location
{
  private double latitude = 0.0;

  private double longitude = 0.0;

  private int elevation = 0;

  public Location( double latitude, double longitude )
  {
    this.latitude = latitude;
    this.longitude = longitude;
  }

  public Location( double latitude, double longitude, int elevation )
  {
    this.latitude = latitude;
    this.longitude = longitude;
    this.elevation = elevation;
  }

  public void setLatitude( double latitude )
  {
    this.latitude = latitude;
  }

  public double getLatitude()
  {
    return latitude;
  }

  public void setLongitude( double longitude )
  {
    this.longitude = longitude;
  }

  public double getLongitude()
  {
    return longitude;
  }

  public void setElevation( int elevation )
  {
    this.elevation = elevation;
  }

  public int getElevation()
  {
    return elevation;
  }

  public String toString()
  {
    return "(" + getLatitude() + ", " + getLongitude() + ", " + getElevation() + ")";
  }
}


