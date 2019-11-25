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

import edu.ucar.rap.rapmath.MathMacros;



/******************************************************************
 * Class implementing projective geometry calculations
 */

public abstract class PjgCalc implements Cloneable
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

  public PjgCalc()
  {
    _projType = PjgTypes.PROJ_UNKNOWN;
    
    _nx = 1;
    _ny = 1;
    _nz = 1;
    _dx = 1.0;
    _dy = 1.0;
    _dz = 1.0;
    _minx = 0.0;
    _miny = 0.0;
    _minz = 0.0;
  }


  ////////////////////////////////////
  // Generic Transformation Methods //
  ////////////////////////////////////

  /******************************
   * Calculate the distance and angle between two lat/lon points.
   *
   * @param lat1    Latitude of first point
   * @param lon1    Longitude of first point
   * @param lat2    Latitude of second point
   * @param lon2    Longitude of second point
   *
   * @return an RTheta object containg the distance and angle
   *         between the two given points.
   */

  public RTheta latlon2RTheta(double lat1, double lon1,
			      double lat2, double lon2)
  {
    LatlonPoint point1 = new LatlonPoint(lat1, lon1);
    LatlonPoint point2 = new LatlonPoint(lat2, lon2);
    
    return latlon2RTheta(point1, point2);
  }
  

  /******************************
   * Calculate the distance and angle between two lat/lon points.
   *
   * @param point1    Lat/lon of first point
   * @param point2    Lat/lon of second point
   *
   * @return an RTheta object containg the distance and angle
   *         between the two given points.
   */

  public RTheta latlon2RTheta(LatlonPoint point1,
			      LatlonPoint point2)
  {
    double colat1 = (90.0 - point1.lat) * MathMacros.DEG_TO_RAD;
    double colat2 = (90.0 - point2.lat) * MathMacros.DEG_TO_RAD;
    double delon = (point2.lon - point1.lon) * MathMacros.DEG_TO_RAD;
    
    if (delon < -Math.PI)
      delon += 2.0 * Math.PI;
    
    if (delon > Math.PI)
      delon -= 2.0 * Math.PI;
    
    double xx = Math.cos(colat1) * Math.cos(colat2) +
      Math.sin(colat1) * Math.sin(colat2) * Math.cos(delon);

    if (xx < -1.0)
      xx = -1.0;
    if (xx > 1.0)
      xx = 1.0;
    
    double darc = Math.acos(xx);
    
    double r = darc * MathMacros.EARTH_RADIUS;
    
    double denom = Math.sin(colat1) * Math.sin(darc);
    
    double therad;
    
    if ((Math.abs(colat1) <= TINY_ANGLE) || (Math.abs(denom) <= TINY_FLOAT))
    {
      therad = 0.0;
    }
    else
    {
      xx = (Math.cos(colat2) - Math.cos(colat1) * Math.cos(darc)) / denom;
      if (xx < -1.0)
	xx = -1.0;
      if (xx > 1.0)
	xx = 1.0;
      therad = Math.acos(xx);
    }
    
    if ((delon < 0.0) || (delon > Math.PI))
      therad *= -1.0;
    
    double theta = therad * MathMacros.RAD_TO_DEG;
    
    return new RTheta(r, theta);
  }

  
  /******************************
   * Starting from a given lat/lon, draw an arc (part of a great
   * circle) of length r which makes an angle of theta from true North.
   * Theta is positive if east of North, negative (or > PI) if west
   * of North, 0 = North
   *
   * @param start_point    Starting point in degrees (lat N+, lon E+)
   * @param arc            Direction and length of travel
   *
   * @return The ending point.
   */

  public LatlonPoint latlonPlusRTheta(LatlonPoint start_point,
				      RTheta arc)
  {
    double darc = arc.r / MathMacros.EARTH_RADIUS;
    double therad = arc.theta * MathMacros.DEG_TO_RAD;
    double cost = Math.cos(therad);
    
    double colat1 = (90.0 - start_point.lat) * MathMacros.DEG_TO_RAD;
    
    double xx = Math.cos(colat1) * Math.cos(darc) +
      Math.sin(colat1) * Math.sin(darc) * cost;
    if (xx < -1.0)
      xx = -1.0;
    if (xx > 1.0)
      xx = 1.0;
    double colat2 = Math.acos(xx);
    double lat2 = 90.0 - colat2 * MathMacros.RAD_TO_DEG;
    
    double delta_lon;
    double denom = Math.sin(colat1) * Math.sin(colat2);
    if (Math.abs(denom) <= TINY_FLOAT)
    {
      delta_lon = 0.0;
    }
    else
    {
      xx = (Math.cos(darc) - Math.cos(colat1) * Math.cos(colat2)) / denom;
      if (xx < -1.0)
	xx = -1.0;
      if (xx > 1.0)
	xx = 1.0;
      delta_lon = Math.acos(xx);
    }
   
    // Reverse sign if theta is west

    if (Math.sin(therad) < 0.0)
      delta_lon *= -1.0;
    
    double lon2 = start_point.lon + (delta_lon * MathMacros.RAD_TO_DEG);
    
    if (lon2 < -180.0)
      lon2 += 360.0;
    if (lon2 > 180.0)
      lon2 -= 360.0;
    
    return new LatlonPoint(lat2, lon2);
  }
  

  /******************************
   * Computes the data x, y indices for the given lat/lon location
   *
   * @param latlon_point   Lat/lon location
   *
   * @return The x, y indices of this location in the grid
   *
   * @throws PointOutsideGridException
   *       if the given point is outside of the defined grid.
   */

  public Point latlon2xyIndex(LatlonPoint latlon_point)
    throws PointOutsideGridException
  {
    DoublePoint xy_point = latlon2xy(latlon_point);
    
    int x_index = (int)((xy_point.x - _minx) / _dx + 0.5);
    int y_index = (int)((xy_point.y - _miny) / _dy + 0.5);
    
    if (x_index < 0 || x_index >= _nx ||
	y_index < 0 || y_index >= _ny)
    {
      throw new PointOutsideGridException(new Point(x_index, y_index));
    }
    
    return new Point(x_index, y_index);
  }
  

  /******************************
   * Computes the index into the data array.
   *
   * @param latlon_point   Lat/lon location
   *
   * @return The index of this location in the data grid
   *
   * @throws PointOutsideGridException
   *       if the given point is outside of the defined grid.
   */

  public int latlon2array(LatlonPoint latlon_point)
    throws PointOutsideGridException
  {
    Point xy_index = latlon2xyIndex(latlon_point);

    return (_nx * xy_index.y) + xy_index.x;
  }
  

  /******************************
   * Computes the lat/lon location of a point in the grid.
   *
   * @param xy_indices   The point in the grid.
   *
   * @return The lat/lon of this location
   */

  public LatlonPoint xyIndex2latlon(Point xy_indices)
  {
    DoublePoint xy_point = new DoublePoint(_minx + xy_indices.x * _dx,
					   _miny + xy_indices.y * _dy);
    
    return xy2latlon(xy_point);
  }
  

  /////////////////////////////////////
  // Abstract transformation methods //
  /////////////////////////////////////

  /******************************
   * Convert the given lat/lon location to the grid location
   * in grid units.
   *
   * @param latlon_point   The lat/lon of the point.
   *
   * @return The given point in grid units.
   */

  public abstract DoublePoint latlon2xy(LatlonPoint latlon_point);
  

  /******************************
   * Convert the given grid location specified in grid units
   * to the appropriate lat/lon location.
   *
   * @param xy_point   The point in grid units.
   *
   * @return The lat/lon location of the given point.
   */

  public LatlonPoint xy2latlon(DoublePoint xy_point)
  {
    return xy2latlon(xy_point, -9999.0);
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

  public abstract LatlonPoint xy2latlon(DoublePoint xy_point,
					double z);
  

  /******************************
   * Converts the given distance in kilometers to the same distance
   * in the units appropriate to the projection.
   *
   * @param dist_km   The distance in km
   *
   * @return The distance in grid units.
   */

  public abstract double km2x(double dist_km);
  

  /******************************
   * Converts the given distance in grid units to kilometers.
   *
   * @param dist_x   The distance in grid units
   *
   * @return The distance in km.
   */

  public abstract double x2km(double dist_x);
  

  /******************************
   * Converts the given distance in kilometers to the appropriate
   * number of grid spaces along the X axis.
   *
   * @param dist_km   The distance in km
   *
   * @return The distance in number of grid squares in the X direction.
   */

  public abstract double km2xGrid(double dist_km);
  

  /******************************
   * Converts the given distance in kilometers to the appropriate
   * number of grid spaces along the Y axis.
   *
   * @param dist_km   The distance in km
   *
   * @return The distance in number of grid squares in the Y direction.
   */

  public abstract double km2yGrid(double dist_km);
  

  /******************************
   * Converts the given distance in number of grid spaces along the
   * X axis to kilometers.  The conversion is done at the center
   * of the grid.
   *
   * @param dist_x_grid   The distance in grid spaces along the X axis.
   *
   * @return The distance in km.
   */

  public double xGrid2km(double dist_x_grid)
  {
    return xGrid2km(dist_x_grid, -1);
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

  public abstract double xGrid2km(double dist_x_grid,
				  int y_index);
  

  /******************************
   * Converts the given distance in number of grid spaces along the
   * Y axis to kilometers.
   *
   * @param dist_y_grid   The distance in grid spaces along the Y axis.
   *
   * @return The distance in km.
   */

  public abstract double yGrid2km(double dist_y_grid);
  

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
    return _projType;
  }
  

  /******************************
   * Set the grid dimensions.
   *
   * @param nx  Grid dimension in the X direction.
   * @param ny  Grid dimension in the Y direction.
   * @param nz  Grid dimension in the Z direction.
   */

  public void setGridDims(int nx, int ny, int nz)
  {
    _nx = nx;
    _ny = ny;
    _nz = nz;
  }
  

  /******************************
   * Retrieve the current value of nx.
   *
   * @return   The current value of nx.
   */

  public int getNx()
  {
    return _nx;
  }
  

  /******************************
   * Retrieve the current value of ny.
   *
   * @return   The current value of ny.
   */

  public int getNy()
  {
    return _ny;
  }
  

  /******************************
   * Retrieve the current value of nz.
   *
   * @return   The current value of nz.
   */

  public int getNz()
  {
    return _nz;
  }
  

  /******************************
   * Set the grid deltas.
   *
   * @param dx   Grid size in the x direction.
   * @param dy   Grid size in the y direction.
   * @param dz   Grid size in the z direction.
   */

  public void setGridDeltas(double dx, double dy, double dz)
  {
    _dx = dx;
    _dy = dy;
    _dz = dz;
  }
  

  /******************************
   * Retrieve the current value of dx.
   *
   * @return   The current value of dx.
   */

  public double getDx()
  {
    return _dx;
  }
  

  /******************************
   * Retrieve the current value of dy.
   *
   * @return   The current value of dy.
   */

  public double getDy()
  {
    return _dy;
  }
  

  /******************************
   * Retrieve the current value of dz.
   *
   * @return   The current value of dz.
   */

  public double getDz()
  {
    return _dz;
  }
  

  /******************************
   * Set the grid minimums.
   *
   * @param minx   The minimum grid value in the X direction
   * @param miny   The minimum grid value in the Y direction
   * @param minz   The minimum grid value in the Z direction
   */

  public void setGridMins(double minx, double miny, double minz)
  {
    _minx = minx;
    _miny = miny;
    _minz = minz;
  }
  

  /******************************
   * Retrieve the current value of minx.
   *
   * @return   The current value of minx.
   */

  public double getMinx()
  {
    return _minx;
  }
  

  /******************************
   * Retrieve the current value of miny.
   *
   * @return   The current value of miny.
   */

  public double getMiny()
  {
    return _miny;
  }
  

  /******************************
   * Retrieve the current value of minz.
   *
   * @return   The current value of minz.
   */

  public double getMinz()
  {
    return _minz;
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
    return 0.0;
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
    return 0.0;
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
    // Do nothing by default
  }
  

  /******************************
   * Retrieve the current value of the projection rotation.  For
   * projections that don't support a rotation value, 0.0 will be returned.
   *
   * @return   The projection rotation.
   */

  public double getRotation()
  {
    return 0.0;
  }
  

  /******************************
   * Retrieve the current value of the projection lat1.  For projections
   * that don't latitude values in their definitions, 0.0 will be returned.
   *
   * @return   The projection lat1.
   */

  public double getLat1()
  {
    return 0.0;
  }
  

  /******************************
   * Retrieve the current value of the projection lat2.  For projections
   * that don't latitude values in their definitions, 0.0 will be returned.
   *
   * @return   The projection lat2.
   */

  public double getLat2()
  {
    return 0.0;
  }
  

    /**************************************
    * 
    * getEdgeExtrema()
    *
    * Get the maximum and minimum lat, lon by going
    * around the edge of the grid. Computationally expensive
    * in some cases. Niles Oien November 2004.
    * 
    * Translated from MdvxProj.cc to Java by Carl Drews - April 2005
    * 
    * This calculation is not invincible.  There are certain cases,
    * such as where the bounding rectangle is squarely over the North Pole,
    * that will produce incorrect results for the maximum latitude.
    * 
    * @param minimum = minimum latitude and longitude
    * @param maximum = maximum latitude and longitude
    */
    public void getEdgeExtrema(LatlonPoint minimum,
                  LatlonPoint maximum)
    {
        // Initialize.
        LatlonPoint llPoint = xyIndex2latlon(new Point(0, 0));
        minimum.lat = maximum.lat = llPoint.lat;
        minimum.lon = maximum.lon = llPoint.lon;

        // Go around all four sides.

        // First, the sides defined by ix=0 and ix=Nx-1.

        for (int iy = 0; iy < _ny; iy++){
            //
            llPoint = xyIndex2latlon(new Point(0, iy));
            if (llPoint.lon < minimum.lon) minimum.lon = llPoint.lon;
            if (llPoint.lon > maximum.lon) maximum.lon = llPoint.lon;
            if (llPoint.lat < minimum.lat) minimum.lat = llPoint.lat;
            if (llPoint.lat > maximum.lat) maximum.lat = llPoint.lat;
            //
            llPoint = xyIndex2latlon(new Point(_nx - 1, iy));
            if (llPoint.lon < minimum.lon) minimum.lon = llPoint.lon;
            if (llPoint.lon > maximum.lon) maximum.lon = llPoint.lon;
            if (llPoint.lat < minimum.lat) minimum.lat = llPoint.lat;
            if (llPoint.lat > maximum.lat) maximum.lat = llPoint.lat;
        }

        // Then, the sides defined by iy=0 and iy=Ny-1.

        for (int ix = 0; ix < _nx; ix++){
            //
            llPoint = xyIndex2latlon(new Point(ix, 0));
            if (llPoint.lon < minimum.lon) minimum.lon = llPoint.lon;
            if (llPoint.lon > maximum.lon) maximum.lon = llPoint.lon;
            if (llPoint.lat < minimum.lat) minimum.lat = llPoint.lat;
            if (llPoint.lat > maximum.lat) maximum.lat = llPoint.lat;
            //
            llPoint = xyIndex2latlon(new Point(ix, _ny-1));
            if (llPoint.lon < minimum.lon) minimum.lon = llPoint.lon;
            if (llPoint.lon > maximum.lon) maximum.lon = llPoint.lon;
            if (llPoint.lat < minimum.lat) minimum.lat = llPoint.lat;
            if (llPoint.lat > maximum.lat) maximum.lat = llPoint.lat;
        }

    return;
    }

  ///////////////////////
  // Protected members //
  ///////////////////////

  protected static final double TINY_ANGLE = 1.e-4;
  protected static final double TINY_DIST = 1.e-2;
  protected static final double TINY_FLOAT = 1.e-10;
  
  /**
   * The underlying projection type.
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

  protected int _projType;
  
  /**
   * Number of grid elements in the given direction
   */

  protected int _nx;
  protected int _ny;
  protected int _nz;
  
  /**
   * Grid spacing in the given direction
   */

  protected double _dx;
  protected double _dy;
  protected double _dz;
  
  /**
   * Minimum grid value in the given direction
   */

  protected double _minx;
  protected double _miny;
  protected double _minz;
  

  ///////////////////////
  // Protected methods //
  ///////////////////////

  /******************************
   * Starting from a given lat/lon, draw an arc (part of a great
   * circle) of length r which makes an angle of theta from true North.
   * Theta is positive if east of North, negative (or > PI) if west
   * of North, 0 = North
   *
   * @param cos_colat1
   * @param sin_colat1
   * @param lon1_rad
   * @param r
   * @param theta_rad
   *
   * @return The ending point.
   */

  protected LatlonPoint _latlonPlusRTheta(double cos_colat1,
					  double sin_colat1,
					  double lon1_rad,
					  double r,
					  double theta_rad)
  {
    double darc = r / MathMacros.EARTH_RADIUS;
    double cos_theta = Math.cos(theta_rad);
    
    double xx = cos_colat1 * Math.cos(darc) +
      sin_colat1 * Math.sin(darc) * cos_theta;
    if (xx < -1.0) xx = -1.0;
    if (xx > 1.0) xx = 1.0;
    double colat2 = Math.acos(xx);
    double cos_colat2 = Math.cos(colat2);
    double sin_colat2 = Math.sin(colat2);
    double lat2 = 90.0 - colat2 * MathMacros.RAD_TO_DEG;
    
    double denom = sin_colat1 * sin_colat2;
    
    double delta_lon;
    if (Math.abs(denom) <= TINY_FLOAT)
    {
      delta_lon = 0.0;
    }
    else
    {
      xx = (Math.cos(darc) - cos_colat1 * cos_colat2) / denom;
      if (xx < -1.0) xx = -1.0;
      if (xx > 1.0) xx = 1.0;
      delta_lon = Math.acos(xx);
    }
    
    // Reverse sign if theta is west

    if (Math.sin(theta_rad) < 0.0)
      delta_lon *= -1.0;
    
    double lon2 = (lon1_rad + delta_lon) * MathMacros.RAD_TO_DEG;
    
    if (lon2 < -180.0)
      lon2 += 360.0;
    if (lon2 > 180.0)
      lon2 -= 360.0;
    
    return new LatlonPoint(lat2, lon2);
  }
  
  /******************************
   * Calculate the distance and angle between two lat/lon points.
   *
   * @param colat1
   * @param cos_colat1
   * @param sin_colat1
   * @param lon1
   * @param lat2
   * @param lon2
   *
   * @return an RTheta object containg the distance and angle
   *         between the two given points.
   */

  protected RTheta _latlon2RTheta(double colat1,
				  double cos_colat1,
				  double sin_colat1,
				  double lon1,
				  double lat2,
				  double lon2)
  {
    double colat2 = (90.0 - lat2) * MathMacros.DEG_TO_RAD;
    
    double cos_colat2 = Math.cos(colat2);
    double sin_colat2 = Math.sin(colat2);
    
    double delon = (lon2 - lon1) * MathMacros.DEG_TO_RAD;
    
    if (delon < -Math.PI)
      delon += 2.0 * Math.PI;
    if (delon > Math.PI)
      delon -= 2.0 * Math.PI;
    
    double xx = cos_colat1 * cos_colat2 +
      sin_colat1 * sin_colat2 * Math.cos(delon);
    if (xx < -1.0) xx = -1.0;
    if (xx > 1.0) xx = 1.0;
    double darc = Math.acos(xx);
    
    double r = darc * MathMacros.EARTH_RADIUS;
    
    double denom = sin_colat1 * Math.sin(darc);
    
    double therad;
    if ((Math.abs(colat1) <= TINY_ANGLE) || (Math.abs(denom) <= TINY_FLOAT))
    {
      therad = 0.0;
    }
    else
    {
      xx = (cos_colat2 - cos_colat1 * Math.cos(darc)) / denom;
      if (xx < -1.0) xx = -1.0;
      if (xx > 1.0) xx = 1.0;
      therad = Math.acos(xx);
    }
    
    if ((delon < 0.0) || (delon > Math.PI))
      therad *= -1.0;
    
    return new RTheta(r, therad);
  }

} // end of class PjgCalc
