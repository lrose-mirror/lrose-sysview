// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:18:20 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

/*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*/

/* CVS info
 *   $Author: gaydos $
 *   $Locker:  $
 *   $Date: 2012/09/05 22:56:12 $
 *   $Id: PjgLc2Calc.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
 *   $Revision: 1.3 $
 *   $State: Exp $
 */
 
/**-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-**/

/************************************************************************
 * PjgLc2Calc.java: Class for calculating transformations using a Lambert
 *                Conformal projection with 2 tangent latitudes.
 *
 * RAP, NCAR, Boulder CO
 *
 * May 2005
 *
 * Translated from C++ by Carl Drews
 *
 ************************************************************************/

package edu.ucar.rap.euclid;

import java.lang.Math;

import edu.ucar.rap.euclid.DoublePoint;
import edu.ucar.rap.euclid.LatlonPoint;
import edu.ucar.rap.euclid.PjgTypes;

import edu.ucar.rap.rapmath.MathMacros;


public class PjgLc2Calc extends PjgCalc implements Cloneable
{
    ///////////////////////
    // Protected members //
    ///////////////////////

    protected double _projOriginLat;
    protected double _projOriginLon;
  
    protected double _lat1;
    protected double _lat2;
  
    protected double _originLonRad;
  
    protected double _n;
    protected double _F;
    protected double _rho;
  

    ////////////////////
    // Public methods //
    ////////////////////

    //////////////////
    // Constructors //
    //////////////////
  
    /******************************
    * Default constructor
    */
    public PjgLc2Calc()
    {
        super();
        _projType = PjgTypes.PROJ_LC2;
    }


    /******************************
    * Constructor with projection parameters.
    * @param origin_lat latitude of Lambert origin
    * @param origin_lon longitude of Lamber origin
    * @param lat1 = first Lambert reference latitude
    * @param lat2 = second Lambert reference latitude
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
    public PjgLc2Calc(double origin_lat, double origin_lon,
        double lat1, double lat2,
	    int nx, int ny, int nz,
	    double dx, double dy, double dz,
	    double minx, double miny, double minz)
        throws LambertException
    {
        super();
        _projType = PjgTypes.PROJ_LC2;

        setOrigin(origin_lat, origin_lon);
        setGridDims(nx, ny, nz);
        setGridDeltas(dx, dy, dz);
        setGridMins(minx, miny, minz);

        double  t1, t2, t0n, t1n;
  
        double tweeked_origin_lat = origin_lat;

        _lat1 = lat1;
        _lat2 = lat2;
  
        // check for illegal values
        if (Math.abs(tweeked_origin_lat - 90.0) < TINY_ANGLE
            || Math.abs(tweeked_origin_lat + 90.0) < TINY_ANGLE)
        {
            // origin lat is at a pole
            if (Math.abs(tweeked_origin_lat - 90.0) < TINY_ANGLE)
                tweeked_origin_lat -= TINY_ANGLE;
            else
                tweeked_origin_lat += TINY_ANGLE;
        }
  
        if (Math.abs(_lat1 - 90.0) < TINY_ANGLE
            || Math.abs(_lat1 + 90.0) < TINY_ANGLE)
        {
            // lat1 is at a pole
            if (Math.abs(_lat1 - 90.0) < TINY_ANGLE)
                _lat1 -= TINY_ANGLE;
            else
                _lat1 += TINY_ANGLE;
        }
  
        if (Math.abs(_lat2 - 90.0) < TINY_ANGLE
            || Math.abs(_lat2 + 90.0) < TINY_ANGLE)
        {
            // lat2 is at a pole
            if (Math.abs(_lat2 - 90.0) < TINY_ANGLE)
                _lat2 -= TINY_ANGLE;
            else
                _lat2 += TINY_ANGLE;
        }

        if (Math.abs(_lat2 - _lat1) <= TINY_ANGLE)
        {
            String msg = "Error in PjgLc2Calc constructor: lat1 == lat2.";
            msg += "  Try using PjgLc1Calc instead.";
            throw new LambertException(msg);

            // The caller should probably use PjgLc1Calc instead.
        }

        double origin_lat_rad = tweeked_origin_lat * MathMacros.RAD_PER_DEG;
        _originLonRad = origin_lon * MathMacros.RAD_PER_DEG;
  
        double lc2_lat1_rad = _lat1 * MathMacros.RAD_PER_DEG;
        double lc2_lat2_rad = _lat2 * MathMacros.RAD_PER_DEG;

        double M_PI_4 = Math.PI / 4.0;
        t1 = Math.tan( M_PI_4 + lc2_lat1_rad / 2);
        t2 = Math.tan( M_PI_4 + lc2_lat2_rad / 2);
        _n = Math.log( Math.cos(lc2_lat1_rad)/Math.cos(lc2_lat2_rad))
            / Math.log(t2/t1);
    
        t1n = Math.pow(t1, _n);
        _F = Math.cos(lc2_lat1_rad) * t1n / _n;
    
        t0n = Math.pow( Math.tan(M_PI_4 + origin_lat_rad/2), _n);
        _rho = MathMacros.EARTH_RADIUS * _F / t0n;
    }

    ////////////////////////////
    // Transformation Methods //
    ////////////////////////////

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


    /**********************************************************************
    * km2x() - Converts the given distance in kilometers to the same
    *          distance in the units appropriate to the projection.
    */
    public double km2x(double km)
    {
        String method_name = "PjgLc2Calc::km2x()";
  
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
        String method_name = "PjgLc2Calc::xGrid2km()";
  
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
        String method_name = "PjgLc2Calc::km2yGrid()";
  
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
        String method_name = "PjgLc2Calc::x2km()";
  
        // We can't throw an exception here because
        // the superclass method does not throw an exception.
        System.out.println("WARNING - " + method_name
            + "  Unsupported proj type");
        
        return -99999.9;
    }


    /**********************************************************************
    * xy2latlon() - Convert the given grid location specified in grid units
    *               to the appropriate lat/lon location.
    */
    public LatlonPoint xy2latlon(DoublePoint xy_point, double z)
    {
        double r, theta, rn, yd;

        yd = (_rho - xy_point.y);
        theta = Math.atan2(xy_point.x, yd);
        r = Math.sqrt(xy_point.x * xy_point.x + yd * yd);
        if (_n < 0.0)
            r *= -1.0;

        double lon = (theta / _n + _originLonRad) * MathMacros.RAD_TO_DEG;
        lon = _range180(lon);

        double lat;
        if (Math.abs(r) < TINY_FLOAT)
        {
            lat = ((_n < 0.0) ? -90.0 : 90.0);
        }
        else
        {
            rn = Math.pow( MathMacros.EARTH_RADIUS * _F / r, 1 / _n);
            lat = (2.0 * Math.atan(rn) - Math.PI / 2.0) * MathMacros.RAD_TO_DEG;
        }

        lat = _range180(lat);
        return new LatlonPoint(lat, lon);
    }


    /**********************************************************************
    * km2xGrid() - Converts the given distance in kilometers to the
    *              appropriate number of grid spaces along the X axis.
    */
    public double km2xGrid(double x_km)
    {
        String method_name = "PjgLc2Calc::km2xGrid()";
  
        // We can't throw an exception here because
        // the superclass method does not throw an exception.
        System.out.println("WARNING - " + method_name
            + "  Unsupported proj type");
        
        return -99999.9;
    }


    /**********************************************************************
    * latlon2xy() - Convert the given lat/lon location to the grid location
    *               in grid units.
    */
    public DoublePoint latlon2xy(LatlonPoint latlon_point)
    {
        double r, theta, tn;
        double lat_rad, lon_rad;
  
        lat_rad = latlon_point.lat * MathMacros.DEG_TO_RAD;
        lon_rad = latlon_point.lon * MathMacros.DEG_TO_RAD;

        theta = _n * (lon_rad - _originLonRad);

        tn = Math.pow( Math.tan(Math.PI / 4.0 + lat_rad / 2), _n);
        r = MathMacros.EARTH_RADIUS * _F / tn;

        double x = r * Math.sin (theta);
        double y = _rho - r * Math.cos(theta);
        return new DoublePoint(x, y);
    }


    ////////////////////
    // Access methods //
    ////////////////////
  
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
    public void setOrigin(double origin_lat,
            double origin_lon)
    {
        _projOriginLat = origin_lat;
        _projOriginLon = origin_lon;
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
    * getLat2() - Retrieve the current value of the projection lat2.  For
    *             projections that don't latitude values in their definitions,
    *             0.0 will be returned.
    */
    public double getLat2()
    {
        return _lat2;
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


