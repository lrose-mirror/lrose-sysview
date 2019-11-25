// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 20:0:44 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.graphics;

import java.awt.Color;

import java.awt.image.*;

/********************************************************************
 * Class which sets the alpha bits for every background pixel in an
 * image so that the background is transparent.
 *
 * @author Nancy Rehak
 */

public class TransparentBkgndImageFilter extends RGBImageFilter
{
  private static final int MAX_RGB_DIFF = 10;
  
  /**
   * Percentage of transparency to give to the pixels.
   */

  private float _alphaPercent;

  /**
   * Background color.
   */

  private int _backgroundColor;
  private int _backgroundRed;
  private int _backgroundGreen;
  private int _backgroundBlue;
  
  
  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * Constructor
   *
   * @param alpha_percent   Percentage decrease for the alpha component.
   * @param bgnd_color      Background color -- the only color to be
   *                          made transparent.
   */

  public TransparentBkgndImageFilter(float alpha_percent, Color bgnd_color)
    throws IllegalArgumentException
  {
    if ((alpha_percent < 0.0) || (alpha_percent > 1.0))
      throw new IllegalArgumentException();
    
    _alphaPercent = alpha_percent;
    
    canFilterIndexColorModel = true;
    
    _backgroundColor = bgnd_color.getRGB();
    _backgroundRed = (_backgroundColor >> 16) & 0xff;
    _backgroundGreen = (_backgroundColor >> 8) & 0xff;
    _backgroundBlue = _backgroundColor & 0xff;
    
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
    // background color has a value other than 0xff for its red, green or
    // blue component, Java seems to estimate the color when it creates
    // a background image for rendering.  Otherwise, I was going to use
    // the following conditional:
    //     if (_filterAllColors ||
    //       ((rgb & 0x00ffffff) == (_backgroundColor & 0x00ffffff)))
    // for determining whether a color should be filtered.

    int rgb_red = (rgb >> 16) & 0xff;
    int rgb_green = (rgb >> 8) & 0xff;
    int rgb_blue = rgb & 0xff;
      
    if (Math.abs(rgb_red - _backgroundRed) < MAX_RGB_DIFF &&
	Math.abs(rgb_green - _backgroundGreen) < MAX_RGB_DIFF &&
	Math.abs(rgb_blue - _backgroundBlue) < MAX_RGB_DIFF)
    {
      int a = (rgb >> 24) & 0xff;
    
      a *= _alphaPercent;
    
      return ((rgb & 0x00ffffff) | (a << 24));
    }
    
    return rgb;
  }
}
