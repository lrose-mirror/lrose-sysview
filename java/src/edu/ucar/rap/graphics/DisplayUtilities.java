// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 20:1:29 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.graphics;

import java.awt.Point;


public class DisplayUtilities
{
  /***********************************
   * Calculates the X,Y index for the grid point with the given lat/lon.
   *
   * @param   lat   latitude of the point.
   * @param   lon   longitude of the point.
   *
   * @return        the X,Y index for the given grid point.
   */

  public static Point latLonToXY(float lat, float lon,
				 float grid_min_lat, float grid_min_lon,
				 float grid_dlat, float grid_dlon)
  {
    int x = (int)((lon - grid_min_lon) / grid_dlon + 0.5);
    int y = (int)((lat - grid_min_lat) / grid_dlat + 0.5);
    
    return new java.awt.Point(x, y);
  }
}
