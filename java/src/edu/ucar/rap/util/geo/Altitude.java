// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:50:57 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/**
 * Created by dumont on Apr 3, 2008
 */
package edu.ucar.rap.util.geo;

import edu.ucar.rap.util.unit.Unit;

/**
 * Interface for classes which have some notion of an altitude. It could be argued that Altitude
 * should be a component of GeoLocation, but the altitude may not always be known to a GeoLocation.
 * As such, GeoLocations which know their altitudes may additionally implement this interface.
 */
public interface Altitude {

  /**
   * Gets the altitude of this location.  May return null if it has not been set or is unknown
   *
   * @return a value indicating the altitude. Must be interpreted in the Unit of getAltitudeUnit().
   */
  public Float getAltitude();

  /**
   * Gets the unit of measure for the altitude of this location.
   *
   * @return the Unit to associate with the value returned by the getAltitude() method
   */
  public Unit getAltitudeUnit();
}


