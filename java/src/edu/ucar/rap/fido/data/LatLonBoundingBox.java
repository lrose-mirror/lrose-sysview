// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:33:59 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  LatLonBoundingBox
//
//  $Id: LatLonBoundingBox.java,v 1.5 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data;

import java.io.*;

/**
 *  This class represents a bounding box defined by a minimum latitude, maximum latitude,
 *  minimum longitude and maximum longitude.
 */
public class LatLonBoundingBox implements Serializable, Cloneable
{
  private double minLatitude;
  private double maxLatitude;
  private double minLongitude;
  private double maxLongitude;

  /**
   *  Create a new LatLonBoundingBox instance.
   */
  public LatLonBoundingBox( double minLatitude, double maxLatitude, double minLongitude, double maxLongitude )
  {
    this.minLatitude = minLatitude;
    this.maxLatitude = maxLatitude;
    this.minLongitude = minLongitude;
    this.maxLongitude = maxLongitude;
  }

  private LatLonBoundingBox( LatLonBoundingBox box )
  {
    setMinLatitude( box.getMinLatitude() );
    setMinLongitude( box.getMinLongitude() );
    setMaxLatitude( box.getMaxLatitude() );
    setMaxLongitude( box.getMaxLongitude() );
  }

  public Object clone()
  {
    return new LatLonBoundingBox( this );
  }

  /** Get the minimum latitude. */
  public double getMinLatitude()
  {
    return minLatitude;
  }

  /** Get the minimum longitude. */
  public double getMinLongitude()
  {
    return minLongitude;
  }

  /** Get the maximum latitude. */
  public double getMaxLatitude()
  {
    return maxLatitude;
  }

  /** Get the maximum longitude. */
  public double getMaxLongitude()
  {
    return maxLongitude;
  }

  /** Set the maximum latitude. */
  public void setMaxLatitude(double newMaxLatitude)
  {
    maxLatitude = newMaxLatitude;
  }

  /** Set the maximum longitude. */
  public void setMaxLongitude(double newMaxLongitude)
  {
    maxLongitude = newMaxLongitude;
  }

  /** Set the minimum latitude. */
  public void setMinLatitude(double newMinLatitude)
  {
    minLatitude = newMinLatitude;
  }

  /** Set the minimum longitude. */
  public void setMinLongitude(double newMinLongitude)
  {
    minLongitude = newMinLongitude;
  }
}


