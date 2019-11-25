// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:17:55 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

/*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*/

/* RCS info
 *   $Author: gaydos $
 *   $Locker:  $
 *   $Date: 2012/09/05 22:56:12 $
 *   $Id: PjgLc1Calc.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
 *   $Revision: 1.3 $
 *   $State: Exp $
 */
 
/**-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-**/

/************************************************************************
 * PjgLc1Calc.hh: Class for calculating transformations using a Lambert
 *                Conformal projection with a single latitude.
 *
 * RAL, NCAR, Boulder CO
 *
 * May 2006
 *
 * Translated from C++ by Carl Drews.
 *
 ************************************************************************/

package edu.ucar.rap.euclid;

import edu.ucar.rap.rapmath.MathMacros;


public class PjgLc1Calc extends PjgCalc
{
    ///////////////////////
    // Protected members //
    ///////////////////////

    double _projOriginLat;
    double _projOriginLon;
    
    double _lat1;
    
    double _originLonRad;
    
    double _rho;
    double _tan0;
    double _sin0;


    /******************************
     * Default constructor
     */
     public PjgLc1Calc()
     {
         super();
         _projType = PjgTypes.PROJ_LC1;
     }


     /******************************
      * Constructor with projection parameters.
      * @param origin_lat latitude of Lambert origin
      * @param origin_lon longitude of Lamber origin
      * @param lat1 = the Lambert reference latitude
      * @param nx number of grid points in east-west direction
      * @param ny number of grid points in north-south direction
      * @param nz number of grid points in vertical direction
      * @param dx east-west grid spacing
      * @param dy north-south grid spacing
      * @param dz vertical level spacing
      * @param minx most easterly grid point, in km
      * @param miny most southerly grid point, in km
      * @param minz lowest vertical level
      */
     public PjgLc1Calc(double origin_lat, double origin_lon,
	     double lat1,
	     int nx, int ny, int nz,
	     double dx, double dy, double dz,
	     double minx, double miny, double minz)
     {
         super();
         _projType = PjgTypes.PROJ_LC1;
         
         String method_name = "PjgLc1Calc::Constructor";

         setOrigin(origin_lat, origin_lon);
         setGridDims(nx, ny, nz);
         setGridDeltas(dx, dy, dz);
         setGridMins(minx, miny, minz);

         _lat1 = lat1;

         // check for illegal values
         if (Math.abs(_lat1 - 90.0) < TINY_ANGLE ||
             Math.abs(_lat1 + 90.0) < TINY_ANGLE)
         {
           // lat1 is at a pole
           if (Math.abs(_lat1 - 90.0) < TINY_ANGLE)
             _lat1 -= TINY_ANGLE;
           else
             _lat1 += TINY_ANGLE;
         }

         double lc2_lat1_rad = _lat1 * MathMacros.RAD_PER_DEG;

         double M_PI_4 = Math.PI / 4.0;
         _sin0 = Math.sin(lc2_lat1_rad);
         _tan0 = Math.tan( M_PI_4 - lc2_lat1_rad / 2);
         _rho = MathMacros.EARTH_RADIUS / Math.tan(lc2_lat1_rad);
     }


  //////////////////////
  // Accessor methods //
  //////////////////////
  
  /**********************************************************************
   * getOriginLat() - Retrieve the current value of the latitude of the
   *                  projection origin.  For projections that don't
   *                  support an origin, 0.0 will be returned.
   */
  public double getOriginLat()
  {
      return _projOriginLat;
  }
  
  
  /**********************************************************************
   * getOriginLon() - Retrieve the current value of the longitude of the
   *                  projection origin.  For projections that don't
   *                  support an origin, 0.0 will be returned.
   */
  public double getOriginLon()
  {
    return _projOriginLon;
  }
  
  
  /**********************************************************************
   * setOrigin() - Sets the projection origin for the projection, if the
   *               projection uses an origin.  Does nothing for projections
   *               that don't use an origin.
   */
  public void setOrigin(double origin_lat, double origin_lon)
  {
    String method_name = "PjgLc1Calc::setOrigin()";
    
    double tweeked_origin_lat = origin_lat;
  
    // check for illegal values
    if (Math.abs(tweeked_origin_lat - 90.0) < TINY_ANGLE ||
            Math.abs(tweeked_origin_lat + 90.0) < TINY_ANGLE)
    {
      //  origin lat is at a pole
      if (Math.abs(tweeked_origin_lat - 90.0) < TINY_ANGLE)
          tweeked_origin_lat -= TINY_ANGLE;
      else
          tweeked_origin_lat += TINY_ANGLE;
    }
  
    _projOriginLat = tweeked_origin_lat;
    
    _projOriginLon = origin_lon;
    _originLonRad = origin_lon * MathMacros.RAD_PER_DEG;
  
  }
  
  
  /**********************************************************************
   * getLat1() - Retrieve the current value of the projection lat1.  For
   *             projections that don't latitude values in their definitions,
   *             0.0 will be returned.
   */
  public double getLat1()
  {
    return _lat1;
  }
  
  
  /**********************************************************************
   * getLat2() - Retrieve the current value of the projection lat1.  For
   *             projections that don't latitude values in their definitions,
   *             0.0 will be returned.
   */
  public double getLat2()
  {
    return _lat1;
  }
  
  
  /////////////////////
  // Virtual methods //
  /////////////////////

  /**********************************************************************
   * latlon2xy() - Convert the given lat/lon location to the grid location
   *               in grid units.
   */
  public DoublePoint latlon2xy(LatlonPoint latlon_point)
  {
      double del_lon, f1, tan_phi;
      double sin_lon, cos_lon;
      double lat_rad, lon_rad;

      lat_rad = latlon_point.lat * MathMacros.DEG_TO_RAD;
      lon_rad = latlon_point.lon * MathMacros.DEG_TO_RAD;

      tan_phi = Math.tan(Math.PI / 4.0 - lat_rad / 2);
      f1 = Math.pow((tan_phi/_tan0), _sin0);
      del_lon = lon_rad - _originLonRad;
      sin_lon = Math.sin(del_lon * _sin0);
      cos_lon = Math.cos(del_lon * _sin0);

      double x = _rho * f1 * sin_lon;
      double y = _rho * (1 - f1 * cos_lon);
      return new DoublePoint(x, y);
  }

  
  /**********************************************************************
   * xy2latlon() - Convert the given grid location specified in grid units
   *               to the appropriate lat/lon location.
   */
  public LatlonPoint xy2latlon(DoublePoint xy_point, double z)
  {
      double del_lon, sin_lon, f1, r;
      double inv_sin0, to_sin0, loc_x;

      loc_x = xy_point.x;

      inv_sin0 = 1/_sin0;

      if (Math.abs(loc_x) < TINY_FLOAT)
        loc_x = 0.001;

      del_lon = inv_sin0 * Math.atan2(loc_x,(_rho - xy_point.y));

      double lon = _originLonRad + del_lon;

      sin_lon = Math.sin(del_lon * _sin0);
      r = _rho * sin_lon;
      to_sin0 = Math.pow((loc_x/r), inv_sin0);
      f1 = 2 * Math.atan(_tan0 * to_sin0);

      lon = _range180((lon * MathMacros.RAD_TO_DEG));

      double lat = (Math.PI / 2.0 - f1) * MathMacros.RAD_TO_DEG;
      lat = _range180(lat);
      return new LatlonPoint(lat, lon);
  }

  
  /**********************************************************************
   * km2x() - Converts the given distance in kilometers to the same
   *          distance in the units appropriate to the projection.
   */
  public double km2x(double km)
  {
      String method_name = "PjgLc1Calc::km2x()";
      
      // We can't throw an exception here because
      // the superclass method does not throw an exception.
      System.out.println("WARNING - " + method_name
          + "  Unsupported proj type");
      
      return -99999.9;      
  }

  
  /**********************************************************************
   * x2km() - Converts the given distance to kilometers.  The distance
   *          is assumed to be in the units appropriate to the projection.
   */
  public double x2km(double x)
  {
      String method_name = "PjgLc1Calc::x2km()";
      
      // We can't throw an exception here because
      // the superclass method does not throw an exception.
      System.out.println("WARNING - " + method_name
          + "  Unsupported proj type");
      
      return -99999.9;  
  }

  
  /**********************************************************************
   * km2xGrid() - Converts the given distance in kilometers to the
   *              appropriate number of grid spaces along the X axis.
   */
  public double km2xGrid(double x_km)
  {
      String method_name = "PjgLc1Calc::km2xGrid()";
      
      // We can't throw an exception here because
      // the superclass method does not throw an exception.
      System.out.println("WARNING - " + method_name
          + "  Unsupported proj type");
      
      return -99999.9; 
  }

  
  /**********************************************************************
   * km2yGrid() - Converts the given distance in kilometers to the
   *              appropriate number of grid spaces along the Y axis.
   */
  public double km2yGrid(double y_km)
  {
      String method_name = "PjgLc1Calc::km2yGrid()";
      
      // We can't throw an exception here because
      // the superclass method does not throw an exception.
      System.out.println("WARNING - " + method_name
          + "  Unsupported proj type");
      
      return -99999.9;      
  }

  
  /**********************************************************************
   * xGrid2km() - Converts the given distance in number of grid spaces
   *              along the X axis to kilometers.  If y_index is non-negative,
   *              the conversion is done at that point in the grid;
   *              otherwise, the conversion is done at the center of the
   *              grid.
   */
  public double xGrid2km(double x_grid, int y_index)
  {
      String method_name = "PjgLc1Calc::xGrid2km()";
      
      // We can't throw an exception here because
      // the superclass method does not throw an exception.
      System.out.println("WARNING - " + method_name
          + "  Unsupported proj type");
      
      return -99999.9;      
  }

  
  /**********************************************************************
   * yGrid2km() - Converts the given distance in number of grid spaces
   *              along the Y axis to kilometers.
   */

  public double yGrid2km(double y_grid)
  {
      String method_name = "PjgLc2Calc::yGrid2km()";

      // We can't throw an exception here because
      // the superclass method does not throw an exception.
      System.out.println("WARNING - " + method_name
          + "  Unsupported proj type");
      
      return -99999.9;      
  }

  
  ///////////////////////
  // Protected methods //
  ///////////////////////

  static double _range180( double a)
  {
      while (a < -180.)
          a += 360.;
      while (a > 180.)
          a -= 360.;
      return a;
  }

}


