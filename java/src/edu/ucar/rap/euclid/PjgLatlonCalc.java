// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:18:3 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.euclid;

import java.awt.Point;

import java.lang.Math;

import edu.ucar.rap.euclid.DoublePoint;
import edu.ucar.rap.euclid.LatlonPoint;
import edu.ucar.rap.euclid.PjgTypes;

import edu.ucar.rap.rapmath.MathMacros;



/******************************************************************
 * Class implementing projective geometry calculations
 */

public class PjgLatlonCalc extends PjgCalc implements Cloneable
{
  ////////////////////
  // Public methods //
  ////////////////////

  //////////////////
  // Constructors //
  //////////////////

  /******************************
   * Default constructor
   */

  public PjgLatlonCalc()
  {
    super();
    
    _projType = PjgTypes.PROJ_LATLON;
  }


  /******************************
   * Constructor
   *
   * @param nx
   * @param ny
   * @param nz
   * @param dx
   * @param dy
   * @param dz
   * @param minx
   * @param miny
   * @param minz
   */

  public PjgLatlonCalc(int nx, int ny, int nz,
		       double dx, double dy, double dz,
		       double minx, double miny, double minz)
  {
    super();
    
    _projType = PjgTypes.PROJ_LATLON;
    
    setGridDims(nx, ny, nz);
    setGridDeltas(dx, dy, dz);
    setGridMins(minx, miny, minz);
  }


  ////////////////////////////
  // Transformation methods //
  ////////////////////////////

  /******************************
   * Convert the given lat/lon location to the grid location
   * in grid units.
   *
   * @param latlon_point   The lat/lon of the point.
   *
   * @return The given point in grid units.
   */

  public DoublePoint latlon2xy(LatlonPoint latlon_point)
  {
    return new DoublePoint(latlon_point.lon, latlon_point.lat);
  }
  

  /******************************
   * Convert the given grid location specified in grid units
   * to the appropriate lat/lon location.
   *
   * @param xy_point   The point in grid units.
   * @param z          The vertical location of the point (only used
   *                     for the polar radar projection).
   *
   * @return The lat/lon location of the given point.
   */

  public LatlonPoint xy2latlon(DoublePoint xy_point,
			       double z)
  {
    return new LatlonPoint(xy_point.y, xy_point.x);
  }
  
  
  /******************************
   * Converts the given distance in kilometers to the same distance
   * in the units appropriate to the projection.
   *
   * @param dist_km   The distance in km
   *
   * @return The distance in grid units.
   */
  
  public double km2x(double dist_km)
  {
    return dist_km / MathMacros.KM_PER_DEG_AT_EQ;
  }
  
  
  /******************************
   * Converts the given distance in grid units to kilometers.
   *
   * @param dist_x   The distance in grid units
   *
   * @return The distance in km.
   */

  public double x2km(double dist_x)
  {
    return dist_x * MathMacros.KM_PER_DEG_AT_EQ;
  }
  

  /******************************
   * Converts the given distance in kilometers to the appropriate
   * number of grid spaces along the X axis.
   *
   * @param dist_km   The distance in km
   *
   * @return The distance in number of grid squares in the X direction.
   */

  public double km2xGrid(double dist_km)
  {
    double mid_lat = _miny + _dy * _ny / 2.0;
    double latitude_factor = Math.cos(mid_lat * MathMacros.DEG_TO_RAD);
    
    return (dist_km * MathMacros.DEG_PER_KM_AT_EQ /
	    latitude_factor) / _dx;
  }
  

  /******************************
   * Converts the given distance in kilometers to the appropriate
   * number of grid spaces along the Y axis.
   *
   * @param dist_km   The distance in km
   *
   * @return The distance in number of grid squares in the Y direction.
   */

  public double km2yGrid(double dist_km)
  {
    return (dist_km * MathMacros.DEG_PER_KM_AT_EQ) / _dy;
  }
  
  

  /******************************
   * Converts the given distance in number of grid spaces along the
   * X axis to kilometers.  If y_index is non-negative, the conversion
   * is done at that point in the grid; otherwise, the conversion is
   * done at the center of the grid.
   *
   * @param dist_x_grid   The distance in grid spaces along the X axis.
   * @param y_index       The location in the Y direction where the
   *                        conversion should be done.
   *
   * @return The distance in km.
   */

  public double xGrid2km(double dist_x_grid,
			 int y_index)
  {
    double base_lat;
    
    if (y_index < 0)
      base_lat = _miny + _dy * _ny / 2.0;
    else
      base_lat = _miny + _dy * y_index;
    
    double latitude_factor = Math.cos(base_lat * MathMacros.DEG_TO_RAD);
    
    return (dist_x_grid * MathMacros.KM_PER_DEG_AT_EQ *
	    latitude_factor) * _dx;
  }
  
  

  /******************************
   * Converts the given distance in number of grid spaces along the
   * Y axis to kilometers.
   *
   * @param dist_y_grid   The distance in grid spaces along the Y axis.
   *
   * @return The distance in km.
   */

  public double yGrid2km(double dist_y_grid)
  {
    return (dist_y_grid * MathMacros.KM_PER_DEG_AT_EQ) * _dy;
    
  }
  
  

  ////////////////////
  // Access methods //
  ////////////////////

  /******************************
   * Retrieve the current projection type.
   *
   * @return The current projection type.
   *
   * @see edu.ucar.rap.euclid.PjgTypes#PROJ_INVALID
   * @see edu.ucar.rap.euclid.PjgTypes#PROJ_FLAT
   * @see edu.ucar.rap.euclid.PjgTypes#PROJ_POLAR_RADAR
   * @see edu.ucar.rap.euclid.PjgTypes#PROJ_LC1
   * @see edu.ucar.rap.euclid.PjgTypes#PROJ_LC2
   * @see edu.ucar.rap.euclid.PjgTypes#PROJ_LATLON
   * @see edu.ucar.rap.euclid.PjgTypes#PROJ_STEREOGRAPHIC
   * @see edu.ucar.rap.euclid.PjgTypes#PROJ_MERCATOR
   * @see edu.ucar.rap.euclid.PjgTypes#PROJ_POLAR_STEREO
   * @see edu.ucar.rap.euclid.PjgTypes#PROJ_POLAR_ST_ELLIP
   * @see edu.ucar.rap.euclid.PjgTypes#PROJ_CYL_EQUIDIST
   * @see edu.ucar.rap.euclid.PjgTypes#PROJ_RADIAL
   * @see edu.ucar.rap.euclid.PjgTypes#PROJ_UNKNOWN
   */

  public int getProjType()
  {
    return PjgTypes.PROJ_LATLON;
  }
  

  ///////////////////////
  // Protected members //
  ///////////////////////


  ///////////////////////
  // Protected methods //
  ///////////////////////

  
} // end of class PjgLatlonCalc
