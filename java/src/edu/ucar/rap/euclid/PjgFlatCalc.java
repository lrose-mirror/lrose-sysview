// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:17:57 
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

public class PjgFlatCalc extends PjgCalc implements Cloneable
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

  public PjgFlatCalc()
  {
    super();
    
    _projType = PjgTypes.PROJ_FLAT;
    
    _rotation = 0.0;
    _rotationRad = 0.0;
    
    setOrigin(0.0, 0.0);
    setGridDims(1, 1, 1);
    setGridDeltas(1.0, 1.0, 1.0);
    setGridMins(0.0, 0.0, 0.0);
  }


  /******************************
   * Constructor
   *
   * @param origin_lat
   * @param origin_lon
   * @param rotation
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

  public PjgFlatCalc(double origin_lat, double origin_lon, double rotation,
		     int nx, int ny, int nz,
		     double dx, double dy, double dz,
		     double minx, double miny, double minz)
  {
    super();
    
    _projType = PjgTypes.PROJ_FLAT;
    
    _rotation = rotation;
    _rotationRad = rotation * MathMacros.RAD_PER_DEG;
    
    setOrigin(origin_lat, origin_lon);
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
    RTheta arc = _latlon2RTheta(_originColat,
				_cosOriginColat,
				_sinOriginColat,
				_projOriginLon,
				latlon_point.lat, latlon_point.lon);
    
    double grid_theta = arc.theta - _rotationRad;
    
    return new DoublePoint(arc.r * Math.sin(grid_theta),
			   arc.r * Math.cos(grid_theta));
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
    double r = Math.sqrt(xy_point.x * xy_point.x +
			 xy_point.y * xy_point.y);
    
    double theta_rad;
    
    if (xy_point.x == 0.0 && xy_point.y == 0.0)
      theta_rad = _rotationRad;
    else
      theta_rad = Math.atan2(xy_point.x, xy_point.y) + _rotationRad;
    
    return _latlonPlusRTheta(_cosOriginColat,
			     _sinOriginColat,
			     _projOriginLonRad,
			     r, theta_rad);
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
    return dist_km;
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
    return dist_x;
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
    return dist_km / _dx;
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
    return dist_km / _dy;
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
    return dist_x_grid * _dx;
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
    return dist_y_grid * _dy;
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
    return PjgTypes.PROJ_FLAT;
  }
  

  /******************************
   * Retrieve the current value of the latitude of the projection
   * origin.  For projections that don't support an origin, 0.0 will
   * be returned.
   *
   * @return   The latitude of the projection origin.
   */

  public double getOriginLat()
  {
    return _projOriginLat;
  }
  

  /******************************
   * Retrieve the current value of the longitude of the projection
   * origin.  For projections that don't support an origin, 0.0 will
   * be returned.
   *
   * @return   The longitude of the projection origin.
   */

  public double getOriginLon()
  {
    return _projOriginLon;
  }
  

  /******************************
   * Sets the projection origin for the projection, if the projection
   * uses an origin.  Does nothing for projections that don't use an origin.
   *
   * @param origin_lat   The latitude of the origin.
   * @param origin_lon   The longitude of the origin.
   */

  public void setOrigin(double origin_lat, double origin_lon)
  {
    _projOriginLat = origin_lat;
    _projOriginLon = origin_lon;
    
    _projOriginLatRad = _projOriginLat * MathMacros.RAD_PER_DEG;
    _projOriginLonRad = _projOriginLon * MathMacros.RAD_PER_DEG;
    
    _originColat = (90.0 - _projOriginLat) * MathMacros.RAD_PER_DEG;
    
    _sinOriginColat = Math.sin(_originColat);
    _cosOriginColat = Math.cos(_originColat);
  }
  

  /******************************
   * Retrieve the current value of the projection rotation.  For
   * projections that don't support a rotation value, 0.0 will be returned.
   *
   * @return   The projection rotation.
   */

  public double getRotation()
  {
    return _rotation;
  }
  

  ///////////////////////
  // Protected members //
  ///////////////////////

  protected double _projOriginLat;
  protected double _projOriginLon;
  protected double _rotation;
  
  protected double _projOriginLatRad;
  protected double _projOriginLonRad;
  protected double _rotationRad;
  
  protected double _originColat;
  protected double _sinOriginColat;
  protected double _cosOriginColat;
  

  ///////////////////////
  // Protected methods //
  ///////////////////////

  
} // end of class PjgFlatCalc
