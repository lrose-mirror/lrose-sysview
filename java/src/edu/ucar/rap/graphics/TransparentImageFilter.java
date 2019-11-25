// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 20:0:43 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.graphics;

import java.awt.Color;

import java.awt.image.*;

/********************************************************************
 * Class which sets the alpha bits for every pixel in an image so that
 * the image is transparent.
 *
 * @author Nancy Rehak
 */

public class TransparentImageFilter extends RGBImageFilter
{
  private static final int MAX_RGB_DIFF = 10;
  
  /**
   * Percentage of transparency to give to the pixels.
   */

  private float _alphaPercent;

  /**
   * Foreground color.
   */

  private int _foregroundColor;
  private int _foregroundRed;
  private int _foregroundGreen;
  private int _foregroundBlue;
  
  /**
   * Flag indicating whether to filter all colors or only non-foreground
   * colors.
   */

  private boolean _filterAllColors;
  
  
  /************************************
   * Constructor
   */

  public TransparentImageFilter()
  {
    this(0.75f);
  }
  

  /************************************
   * Constructor
   *
   * @param alpha_percent   Percentage decrease for the alpha component.
   */

  public TransparentImageFilter(float alpha_percent)
    throws IllegalArgumentException
  {
    if ((alpha_percent < 0.0) || (alpha_percent > 1.0))
      throw new IllegalArgumentException();
    
    _alphaPercent = alpha_percent;
    
    _filterAllColors = true;
    
    canFilterIndexColorModel = true;
  }
  

  /************************************
   * Constructor
   *
   * @param alpha_percent   Percentage decrease for the alpha component.
   * @param fgnd_color      Foreground color -- the only color to not be
   *                          made transparent.
   */

  public TransparentImageFilter(float alpha_percent, Color fgnd_color)
    throws IllegalArgumentException
  {
    this(alpha_percent);
    
    _foregroundColor = fgnd_color.getRGB();
    _foregroundRed = (_foregroundColor >> 16) & 0xff;
    _foregroundGreen = (_foregroundColor >> 8) & 0xff;
    _foregroundBlue = _foregroundColor & 0xff;
    
    _filterAllColors = false;

  }
  

  /************************************
   * Filters the image.
   *
   * @param x      X coordinate of the pixel to filter.
   * @param y      Y coordinate of the pixel to filter.
   * @param rgb    Original RGB color of the pixel.
   */

  public int filterRGB(int x, int y, int rgb)
  {
    // Determine if we need to filter this color.  This is a workaround
    // to a problem I found with creating images from canvases.  When the
    // foreground color has a value other than 0xff for its red, green or
    // blue component, Java seems to estimate the color when it creates
    // a foreground image for rendering.  Otherwise, I was going to use
    // the following conditional:
    // for determining whether a color should be filtered.

    if (_filterAllColors ||
	((rgb & 0x00ffffff) != (_foregroundColor & 0x00ffffff)))
    {
      int a = (rgb >> 24) & 0xff;
    
      a *= _alphaPercent;
    
      return ((rgb & 0x00ffffff) | (a << 24));
    }
    
    return rgb;
  }
}
