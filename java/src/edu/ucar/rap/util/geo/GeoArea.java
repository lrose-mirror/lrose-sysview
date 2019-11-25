// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:51:4 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.geo;

import java.awt.geom.Rectangle2D;
import java.util.List;

/**
 * Created by IntelliJ IDEA.
 * User: sknight
 * Date: Apr 18, 2007
 * Time: 9:55:04 AM
 * An interface describing the contract for an object having lat/lon bounds.
 */
public interface GeoArea {

  /**
   * Returns a list of points defining the area
   *
   * @return a list of lon lat points
   */
  List<GeoLocation> getPoints();

  /**
   * Gets the minimum latitude and longitude of the area. This defines a point
   * which would be at the lower left corner of the area's bounding box.
   *
   * @return the bounds of the area covered in the report;
   */
  Rectangle2D.Double getBounds();

  /**
   * Gets the entire centroid
   *
   * @return the center point of this area
   */
  GeoLocation getCentroid();

}



