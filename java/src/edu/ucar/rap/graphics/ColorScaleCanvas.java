// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 20:0:41 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.graphics;

import java.awt.Canvas;
import java.awt.Dimension;
import java.awt.Graphics;


/********************************************************************
 * Class representing a canvas containing a rendered color scale.
 *
 * @author Nancy Rehak
 *
 * @see edu.ucar.rap.graphics.ColorScale
 */

public class ColorScaleCanvas extends Canvas
{
  /**
   * The color scale to render.
   */

  private ColorScale _colorScale;
  
  /**
   * The size of the border to use around the color scale.
   */

  private int _borderSize;
  

  //////////////////
  // Constructors //
  //////////////////

  /***********************************
   * Create the color scale canvas.
   *
   * @param color_scale  The color scale to render in the canvas.
   */

  public ColorScaleCanvas(ColorScale color_scale)
  {
    this(color_scale, 0);
  }

  /***********************************
   * Create the color scale canvas.
   *
   * @param color_scale  The color scale to render in the canvas.
   * @param border_size  The border size in pixels.
   */

  public ColorScaleCanvas(ColorScale color_scale, int border_size)
  {
    // Save the information

    _colorScale = color_scale;
    _borderSize = border_size;
  }


  ////////////////////
  // Access methods //
  ////////////////////

  /*****************
   * Sets the color scale to render in the canvas.
   *
   * @param color_scale   the color scale to render in the canvas.
   */

  public void setColorScale(ColorScale color_scale)
  {
    _colorScale = color_scale;

    repaint();
  }
  

  ///////////////////////
  // Rendering methods //
  ///////////////////////

  /*****************
   * Paints the color scale using the given graphics object.
   *
   * @param g        Graphics object to use for rendering.
   */

  public void paint(Graphics g)
  {
    if (_colorScale != null)
    {
      Dimension canvas_size = getSize();
    
      _colorScale.draw(g, canvas_size.width, canvas_size.height,
		       _borderSize, getBackground(), getFont());
    }
    
  }

}
