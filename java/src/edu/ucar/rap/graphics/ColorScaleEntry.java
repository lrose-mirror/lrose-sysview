// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 20:0:57 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.graphics;


/********************************************************************
 * Class representing a color scale entry.
 *
 * @author Nancy Rehak
 *
 * @see edu.ucar.rap.graphics.ColorScale
 */

public class ColorScaleEntry
{
  ///////////////////////
  // Public attributes //
  ///////////////////////

  /**
   * Minimum value to use for color.
   */

  public double min_value;
  
  /**
   * Maximum value to use for color.
   */

  public double max_value;
  
  /**
   * Color to use for data in range.
   */

  public int color;
  
  /**
   * Label for this color.
   */

  public String label;
  

  //////////////////
  // Constructors //
  //////////////////

  /*****************
   * Constructor
   *
   * @param min_value  Minimum value to use for color.
   * @param max_value  Maximum value to use for color.
   * @param color      Color to use for data range.
   */

  public ColorScaleEntry(double min_value, double max_value,
			 int color)
  {
    this(min_value, max_value, color, "" + min_value);
  }
  
  /*****************
   * Constructor
   *
   * @param min_value  Minimum value to use for color.
   * @param max_value  Maximum value to use for color.
   * @param color      Color to use for data range.
   * @param label      The label to use for this color.
   */

  public ColorScaleEntry(double min_value, double max_value,
			 int color, String label)
  {
    this.min_value = min_value;
    this.max_value = max_value;
    this.color = color;

    this.label = label;
  }
  
}
