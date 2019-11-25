// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:18:0 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.euclid;

import java.awt.Point;


/******************************************************************
 * Class implementing projective geometry calculations
 */

public class Pjg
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

  public Pjg()
  {
    _calculator = new PjgLatlonCalc();
  }


  /******************************
   * Copy constructor
   */

  public Pjg(Pjg rhs)
  {
    try
    {
      _calculator = (PjgCalc)rhs.clone();
    }
    catch (CloneNotSupportedException exc)
    {
      _calculator = null;
    }
    
    if (_calculator == null)
      _calculator = new PjgLatlonCalc();
  }


  ////////////////////////////
  // Initialization methods //
  ////////////////////////////

  /******************************
   * Initialize flat earth projection.
   *
   * @param origin_lat    Latitude of projection origin
   * @param origin_lon    Longitude of projection origin
   * @param rotation      Projection rotation.
   * @param nx            Number of elements in the X direction
   * @param ny            Number of elements in the Y direction
   * @param nz            Number of elements in the Z direction
   * @param dx            Grid spacing in the X direction in km
   * @param dy            Grid spacing in the Y direction in km
   * @param dz            Grid spacing in the Z direction
   * @param minx          Minimum X value in the grid in km
   * @param miny          Minimum Y value in the grid in km
   * @param minz          Minimum Z value in the grid
   */

  public void initFlat(double origin_lat, double origin_lon, double rotation,
		       int nx, int ny, int nz,
		       double dx, double dy, double dz,
		       double minx, double miny, double minz)
  {
    _calculator = new PjgFlatCalc(origin_lat, origin_lon, rotation,
				  nx, ny, nz,
				  dx, dy, dz,
				  minx, miny, minz);
  }


  /******************************
   * Initialize latlon projection.
   *
   * @param nx            Number of elements in the X direction
   * @param ny            Number of elements in the Y direction
   * @param nz            Number of elements in the Z direction
   * @param dx            Grid spacing in the X direction in deg
   * @param dy            Grid spacing in the Y direction in deg
   * @param dz            Grid spacing in the Z direction
   * @param minx          Minimum X value in the grid in deg
   * @param miny          Minimum Y value in the grid in deg
   * @param minz          Minimum Z value in the grid
   */

  public void initLatlon(int nx, int ny, int nz,
			 double dx, double dy, double dz,
			 double minx, double miny, double minz)
  {
    _calculator = new PjgLatlonCalc(nx, ny, nz,
				    dx, dy, dz,
				    minx, miny, minz);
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
    return _calculator.getProjType();
  }


  /******************************
   * Set the current grid dimensions.
   *
   * @param nx
   * @param ny
   * @param nz
   */

  public void setGridDims(int nx, int ny, int nz)
  {
    _calculator.setGridDims(nx, ny, nz);
  }


  /******************************
   * Retrieve the current value of nx.
   *
   * @return the current value of nx.
   */

  public int getNx()
  {
    return _calculator.getNx();
  }


  /******************************
   * Retrieve the current value of ny.
   *
   * @return the current value of ny.
   */

  public int getNy()
  {
    return _calculator.getNy();
  }


  /******************************
   * Retrieve the current value of nz.
   *
   * @return the current value of nz.
   */

  public int getNz()
  {
    return _calculator.getNz();
  }


  /******************************
   * Set the current grid deltas.
   *
   * @param dx
   * @param dy
   * @param dz
   */

  public void setGridDeltas(double dx, double dy, double dz)
  {
    _calculator.setGridDeltas(dx, dy, dz);
  }


  /******************************
   * Retrieve the current value of dx.
   *
   * @return the current value of dx.
   */

  public double getDx()
  {
    return _calculator.getDx();
  }


  /******************************
   * Retrieve the current value of dy.
   *
   * @return the current value of dy.
   */

  public double getDy()
  {
    return _calculator.getDy();
  }


  /******************************
   * Retrieve the current value of dz.
   *
   * @return the current value of dz.
   */

  public double getDz()
  {
    return _calculator.getDz();
  }


  /******************************
   * Set the current grid minimums
   *
   * @param minx
   * @param miny
   * @param minz
   */

  public void setGridMins(double minx, double miny, double minz)
  {
    _calculator.setGridMins(minx, miny, minz);
  }


  /******************************
   * Retrieve the current value of minx.
   *
   * @return the current value of minx.
   */

  public double getMinx()
  {
    return _calculator.getMinx();
  }


  /******************************
   * Retrieve the current value of miny.
   *
   * @return the current value of miny.
   */

  public double getMiny()
  {
    return _calculator.getMiny();
  }


  /******************************
   * Retrieve the current value of minz.
   *
   * @return the current value of minz.
   */

  public double getMinz()
  {
    return _calculator.getMinz();
  }


  /******************************
   * Retrieve the current value of the latitude of the projection
   * origin.  For projections that don't support an origin, 0.0 will
   * be returned.
   *
   * @return the latitude of the projection origin.
   */

  public double getOriginLat()
  {
    return _calculator.getOriginLat();
  }


  /******************************
   * Retrieve the current value of the longitude of the projection
   * origin.  For projections that don't support an origin, 0.0 will
   * be returned.
   *
   * @return the longitude of the projection origin.
   */

  public double getOriginLon()
  {
    return _calculator.getOriginLon();
  }


  /******************************
   * Sets the projection origin for the projection, if the projection
   * uses an origin.  Does nothing for projections that don't use
   * an origin.
   *
   * @param origin_lat
   * @param origin_lon
   */

  public void setOrigin(double origin_lat, double origin_lon)
  {
    _calculator.setOrigin(origin_lat, origin_lon);
  }


  /******************************
   * Retrieve the current value of the projection rotation.  For
   * projections that don't support a rotation value, 0.0 will
   * be returned.
   *
   * @return the projection rotation.
   */

  public double getRotation()
  {
    return _calculator.getRotation();
  }


  /******************************
   * Retrieve the current value of the projection lat1.  For
   * projections that don't latitude values in their definitions,
   * 0.0 will be returned.
   *
   * @return the current value of lat1.
   */

  public double getLat1()
  {
    return _calculator.getLat1();
  }


  /******************************
   * Retrieve the current value of the projection lat2.  For
   * projections that don't latitude values in their definitions,
   * 0.0 will be returned.
   *
   * @return the current value of lat2.
   */

  public double getLat2()
  {
    return _calculator.getLat2();
  }


  ///////////////////////////////////////////////
  // Generic coordinate transformation methods //
  ///////////////////////////////////////////////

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
    return _calculator.latlon2RTheta(lat1, lon1, lat2, lon2);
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
    return _calculator.latlon2RTheta(point1, point2);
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
    return _calculator.latlonPlusRTheta(start_point, arc);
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
    return _calculator.latlon2xyIndex(latlon_point);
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
    return _calculator.latlon2array(latlon_point);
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
    return _calculator.xyIndex2latlon(xy_indices);
  }
  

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
    return _calculator.latlon2xy(latlon_point);
  }
  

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
    return _calculator.xy2latlon(xy_point);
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
    return _calculator.xy2latlon(xy_point, z);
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
    return _calculator.km2x(dist_km);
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
    return _calculator.x2km(dist_x);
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
    return _calculator.km2xGrid(dist_km);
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
    return _calculator.km2yGrid(dist_km);
  }
  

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
    return _calculator.xGrid2km(dist_x_grid);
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
    return _calculator.xGrid2km(dist_x_grid, y_index);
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
    return _calculator.yGrid2km(dist_y_grid);
  }
  

  /////////////////////
  // Private members //
  /////////////////////

  private PjgCalc _calculator = null;
  

} // end of class Pjg
