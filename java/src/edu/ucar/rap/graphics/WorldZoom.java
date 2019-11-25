// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 20:0:48 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.graphics;

import java.awt.Dimension;

import java.io.PrintStream;

import edu.ucar.rap.rapmath.MathMacros;


/********************************************************************
 * Class representing a zoom boundary in world space.
 *
 * @author Nancy Rehak
 */

public class WorldZoom implements Cloneable
{
  ////////////////
  // Attributes //
  ////////////////

  /**
   * Minimum latitude of zoom.
   */

  protected float _minLat;
  
  /**
   * Maximum latitude of zoom.
   */

  protected float _maxLat;
  
  /**
   * Minimum longitude of zoom.
   */

  protected float _minLon;

  /**
   * Maximum longitude of zoom.
   */

  protected float _maxLon;

  /**
   * The canvas dimensions.
   */

  protected Dimension _canvasSize;

  
  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * Creates a zoom with the given values.
   *
   * @param min_lat    minimum latitude of zoom.
   * @param max_lat    maximum latitude of zoom.
   * @param min_lon    minimum longitude of zoom.
   * @param max_lon    maximum longitude of zoom.
   * @param width      canvas width, in pixels.
   * @param height     canvas height, in pixels.
   */

  public WorldZoom(float min_lat, float max_lat,
		   float min_lon, float max_lon,
		   int width, int height)
  {
    setMinLat(min_lat);
    setMaxLat(max_lat);
    setMinLon(min_lon);
    setMaxLon(max_lon);

    _canvasSize = new Dimension(width, height);
  }


  //////////////////////////////
  // Cloneable implementation //
  //////////////////////////////

  /************************************
   * Creates a zoom that is a copy of the internal zoom.
   *
   * @return a copy of this WorldZoom.
   */

  public Object clone()
  {
    try
    {
      return super.clone();
    }
    catch (CloneNotSupportedException exc)
    {
      throw(new IllegalStateException("Error cloning WorldZoom object"));
    }
  }


  ////////////////////
  // Output methods //
  ////////////////////

  /************************************
   * Converts the object to String format for printing.
   *
   * @return  the object in String format.
   */

  public String toString()
  {
    return "WorldZoom: min_lat = " + _minLat + ", max_lat = " + _maxLat +
      ", min_lon = " + _minLon + ", max_lon = " + _maxLon;
  }
  
  /************************************
   * Prints the object information to the given stream.
   *
   * @param stream   the stream to use for printing.
   */

  public void print(PrintStream stream)
  {
    stream.println("WorldZoom:");
    stream.println("   min_lat = " + _minLat);
    stream.println("   max_lat = " + _maxLat);
    stream.println("   min_lon = " + _minLon);
    stream.println("   max_lon = " + _maxLon);
  }
  

  ////////////////////////
  // Conversion methods //
  ////////////////////////

  /************************************
   * Converts an X value in the display canvas to the currently corresponding
   * longitude value.
   *
   * @param x    X value to be converted.
   *
   * @return     corresponding current longitude value.
   */

  public float xToLon(int x)
  {
    return ((float)x / (float)_canvasSize.width * getLonRange()) + _minLon;
  }
  
  /************************************
   * Converts a Y value in the display canvas to the currently corresponding
   * latitude value.
   *
   * @param y    Y value to be converted.
   *
   * @return     corresponding current latitude value.
   */

  public float yToLat(int y)
  {
    return ((float)(_canvasSize.height - y) / (float)_canvasSize.height
	    * getLatRange()) + _minLat;
  }

  /************************************
   * Converts a longitude value to the currently corresponding X value
   * in the display canvas.
   *
   * @param lon  longitude value to be converted.
   *
   * @return     corresponding current X value.
   */

  public int lonToX(float lon)
  {
    return (int)(((lon - _minLon) / getLonRange()) *
		 (float)_canvasSize.width + 0.5);
  }

  /************************************
   * Converts a latitude value to the currently corresponding Y value
   * in the display canvas.
   *
   * @param lat  latitude value to be converted.
   *
   * @return     corresponding current Y value.
   */

  public int latToY(float lat)
  {
    return _canvasSize.height -
      (int)(((lat - _minLat) / getLatRange()) *
	    (float)_canvasSize.height + 0.5);
  }
  

  /////////////////////
  // Utility methods //
  /////////////////////

  /************************************
   * Constrains the zoom limits to have the internal aspect ratio.
   */

  public void constrain()
  {
    float ratio = (float)_canvasSize.width / (float)_canvasSize.height;
    
    float lat_range = (float)getLatRange();
    float lon_range = (float)getLonRange();
    
    float aspect_ratio = lon_range / lat_range;
    
    // See if the current aspect ratio is okay

    if (aspect_ratio > ratio - MathMacros.EPSILON &&
	aspect_ratio < ratio + MathMacros.EPSILON)
      return;
    
    // Calculate the desired lat/lon ranges to give us the desired
    // aspect ratio.

    float desired_lat_range = lon_range / ratio;
    float desired_lon_range = lat_range * ratio;
    
    // Change the dimension that would cause the least absolute difference
    // in the range

    float lat_range_diff = lat_range - desired_lat_range;
    float lon_range_diff = lon_range - desired_lon_range;
    
    if (Math.abs(lat_range_diff) < Math.abs(lon_range_diff))
    {
      // Change the latitude values to get the desired aspect ratio

      _minLat += lat_range_diff / 2.0F;
      _maxLat -= lat_range_diff / 2.0F;
    }
    else
    {
      // Change the longitude values to get the desired aspect ratio

      _minLon += lon_range_diff / 2.0F;
      _maxLon -= lon_range_diff / 2.0F;
    }
    
  }
  
  /************************************
   * Updates the zoom information to match the zoom limits of the given zoom.
   *
   * @return true if the zoom information changed, false otherwise.
   */

  public boolean update(WorldZoom zoom)
  {
    boolean values_changed = false;
    
    if (_minLat != zoom._minLat)
    {
      _minLat = zoom._minLat;
      values_changed = true;
    }
    
    if (_minLon != zoom._minLon)
    {
      _minLon = zoom._minLon;
      values_changed = true;
    }
    
    if (_maxLat != zoom._maxLat)
    {
      _maxLat = zoom._maxLat;
      values_changed = true;
    }
    
    if (_maxLon != zoom._maxLon)
    {
      _maxLon = zoom._maxLon;
      values_changed = true;
    }
    
    return values_changed;
  }
  
  ////////////////////
  // Access methods //
  ////////////////////

  /************************************
   * Sets the minimum latitude to the given value.
   *
   * @param min_lat     minimum latitude of point.
   */

  public void setMinLat(float min_lat)
  {
    _minLat = min_lat;
  }
  
  /************************************
   * Retrieves the current minimum latitude.
   *
   * @return  the current minimum latitude.
   */

  public float getMinLat()
  {
    return _minLat;
  }
  
  /************************************
   * Sets the maximum latitude to the given value.
   *
   * @param max_lat     maximum latitude of point.
   */

  public void setMaxLat(float max_lat)
  {
    _maxLat = max_lat;
  }
  
  /************************************
   * Retrieves the current maximum latitude.
   *
   * @return  the current maximum latitude.
   */

  public float getMaxLat()
  {
    return _maxLat;
  }
  
  /************************************
   * Sets the minimum longitude to the given value.
   *
   * @param min_lon     minimum longitude of point.
   */

  public void setMinLon(float min_lon)
  {
    _minLon = min_lon;
  }
  
  /************************************
   * Retrieves the current minimum longitude.
   *
   * @return  the current minimum longitude.
   */

  public float getMinLon()
  {
    return _minLon;
  }
  
  /************************************
   * Sets the maximum longitude to the given value.
   *
   * @param max_lon     maximum longitude of point.
   */

  public void setMaxLon(float max_lon)
  {
    _maxLon = max_lon;
  }
  
  /************************************
   * Retrieves the current maximum longitude.
   *
   * @return  the current maximum longitude.
   */

  public float getMaxLon()
  {
    return _maxLon;
  }
  
  /************************************
   * Retrieves the range of latitude values within the zoom.  This is the
   * maximum latitude minus the minimum latitude.
   *
   * @return  the latitude range.
   */

  public float getLatRange()
  {
    return _maxLat - _minLat;
  }
  
  /************************************
   * Retrieves the range of longitude values within the zoom.  This is the
   * maximum longitude minus the minimum longitude.
   *
   * @return  the longitude range.
   */

  public float getLonRange()
  {
    return _maxLon - _minLon;
  }
  
  /************************************
   * Sets the canvas size to the given dimensions.
   *
   * @param dims   the new canvas dimensions.
   */

  public void setCanvasSize(Dimension dims)
  {
    _canvasSize = new Dimension(dims);
  }
  
  /************************************
   * Retrieves the current canvas size.
   *
   * @return  the current canvas size.
   */

  public Dimension getCanvasSize()
  {
    return _canvasSize;
  }
  
  /************************************
   * Retrieves the current canvas width.
   *
   * @return  the current canvas width in pixels.
   */

  public int getWidth()
  {
    return _canvasSize.width;
  }
  
  /************************************
   * Retrieves the current canvas height.
   *
   * @return  the current canvas height in pixels.
   */

  public int getHeight()
  {
    return _canvasSize.height;
  }
  
}
