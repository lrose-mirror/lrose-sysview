// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 20:0:37 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.graphics;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.FontMetrics;
import java.awt.Font;

import java.awt.image.ColorModel;
import java.awt.image.IndexColorModel;


/********************************************************************
 * Class representing a color scale used for converting data values to
 * color values.
 *
 * @author Nancy Rehak
 *
 * @see edu.ucar.rap.graphics.ColorScaleEntry
 */

public class ColorScale
{
  /**
   * The maximum number of colors allowed in a color scale.  This is
   * limited so that we can use an index color model.
   */

  public static final int MAX_COLORS = 255;
  

  /**
   * Color scale entries.
   */

  private ColorScaleEntry[] _colors;
  

  //////////////////
  // Constructors //
  //////////////////

  /***********************************
   * Create the color scale table.
   *
   * @param color_table The color table to use.  Note that transparent
   *                      colors will be returned for data values not
   *                      within the table.  Note also that this table
   *                      cannot contain more than MAX_COLORS entries so that
   *                      we can support an index color model.
   *
   * @see edu.ucar.rap.graphics.ColorScale#MAX_COLORS
   */

  public ColorScale(ColorScaleEntry[] color_table)
  {
    // Check for too many colors.

    if (color_table.length > MAX_COLORS)
      throw(new IllegalArgumentException("color_table has " +
					 color_table.length +
					 " entries, cannot have more than MAX_COLORS"));
    
    // Save the color information

    _colors = color_table;
  }


  ///////////////////////
  // Rendering methods //
  ///////////////////////

  /*****************
   * Draws the color scale using the given graphics object and dimensions.
   *
   * @param g                  Graphics object to use for rendering.
   * @param width              Width of color scale.
   * @param height             Height of color scale.
   * @param background_color   The background color to use for drawing
   *                             boxes behind the labels.
   * @param font               The font to use for the labels.
   */

  public void draw(Graphics g, int width, int height,
		   Color background_color, Font font)
  {
    draw(g, width, height, 0, background_color, font);
  }

  /*****************
   * Draws the color scale using the given graphics object and dimensions.
   *
   * @param g                  Graphics object to use for rendering.
   * @param width              Width of color scale.
   * @param height             Height of color scale.
   * @param border_size        The size of the border surrounding the color
   *                             scale, in pixels.
   * @param background_color   The background color to use for drawing
   *                             boxes behind the labels.
   * @param font               The font to use for the labels.
   */

  public void draw(Graphics g, int width, int height, int border_size,
		   Color background_color, Font font)
  {
    if (width > height)
      _drawHorizontal(g, width, height, border_size,
		      background_color, font);
    else
      _drawVertical(g, width, height, border_size,
		    background_color, font);
  }

  /*****************
   * Draws the color scale horizontally using the given graphics object
   * and dimensions.
   *
   * @param g                  Graphics object to use for rendering.
   * @param width              Width of color scale.
   * @param height             Height of color scale.
   * @param border_size        The size of the border surrounding the color
   *                             scale, in pixels.
   * @param background_color   The background color to use for drawing
   *                             boxes behind the labels.
   * @param font               The font to use for the labels.
   */

  private void _drawHorizontal(Graphics g, int width, int height,
			       int border_size,
			       Color background_color, Font font)
  {
    int color_width = (width - (2 * border_size)) / _colors.length;

    int color_x_offset = border_size;
    
    for (int i = 0; i < _colors.length; i++)
    {
      // Draw the color rectangle

      g.setColor(new Color(_colors[i].color));
      g.fillRect(color_x_offset, 0, color_width, height);
      
      // Draw the label

      FontMetrics metrics = g.getFontMetrics();
      
      int label_x_offset = color_x_offset +
	(color_width - metrics.stringWidth(_colors[i].label)) / 2;
      int label_y_offset = ((height + metrics.getHeight()) / 2);
      
      g.setColor(background_color);
      
      g.fillRect(label_x_offset, label_y_offset - metrics.getHeight(),
		 metrics.stringWidth(_colors[i].label), metrics.getHeight());
      
      g.setColor(Color.white);
      g.setFont(font);
      
      g.drawString(_colors[i].label,
		   label_x_offset, label_y_offset - metrics.getDescent());
      
      // Update the color offset

      color_x_offset += color_width;
    }
    
    // Draw a border around the color scale

    g.setColor(Color.black);
    g.drawRect(0, 0, width - 1, height - 1);
    
  }

  /*****************
   * Draws the color scale vertically using the given graphics object
   * and dimensions.
   *
   * @param g                  Graphics object to use for rendering.
   * @param width              Width of color scale.
   * @param height             Height of color scale.
   * @param border_size        The size of the border surrounding the color
   *                             scale, in pixels.
   * @param background_color   The background color to use for drawing
   *                             boxes behind the labels.
   * @param font               The font to use for the labels.
   */

  private void _drawVertical(Graphics g, int width, int height,
			     int border_size,
			     Color background_color, Font font)
  {
    int color_height = (height - (2 * border_size)) / _colors.length;

    int color_y_offset = border_size;
    
    for (int i = _colors.length -1; i >= 0; i--)
    {
      // Draw the color rectangle

      g.setColor(new Color(_colors[i].color));
      g.fillRect(0, color_y_offset, width, color_height);
      
      // Draw the label

      FontMetrics metrics = g.getFontMetrics();
      
      int label_x_offset = (width - metrics.stringWidth(_colors[i].label)) / 2;
      int label_y_offset = color_y_offset +
	((color_height + metrics.getHeight()) / 2);
      
      g.setColor(background_color);
      
      g.fillRect(label_x_offset, label_y_offset - metrics.getHeight(),
		 metrics.stringWidth(_colors[i].label), metrics.getHeight());
      
      g.setColor(Color.white);
      g.setFont(font);
      
      g.drawString(_colors[i].label,
		   label_x_offset, label_y_offset - metrics.getDescent());
      
      // Update the color offset

      color_y_offset += color_height;
    }
    
    // Draw a border around the color scale

    g.setColor(Color.black);
    g.drawRect(0, 0, width - 1, height - 1);
    
  }


  ////////////////////
  // Access methods //
  ////////////////////

  /*****************
   * Returns the color associated with the given data value.
   *
   * @param   value  the data value to use.
   *
   * @return         the associated color value.
   */

  public int getColor(double value)
  {
    for (int i = 0; i < _colors.length; i++)
    {
      if (value > _colors[i].min_value &&
	  value <= _colors[i].max_value)
	return _colors[i].color;
    }
    
    return 0x00000000;
  }

  /*****************
   * Returns the color index associated with the given data value.
   *
   * @param   value  the data value to use.
   *
   * @return         the associated color index value.
   */

  public byte getColorIndex(double value)
  {
    for (int i = 0; i < _colors.length; i++)
    {
      if (value > _colors[i].min_value &&
	  value <= _colors[i].max_value)
	return (byte)(i + 1);
    }
    
    return 0;
  }

  
  ////////////////////////
  // ColorModel methods //
  ////////////////////////

  /*****************
   * Creates an IndexColorModel object from the color scale information.
   *
   * @return         the created IndexColorModel object.
   */

  public IndexColorModel createIndexColorModel()
  {
    // Create the color map array.  The first color is completely
    // transparent so that we can handle data values which haven't
    // been assigned a color.

    byte[] alpha_map = new byte[_colors.length + 1];
    byte[] red_map = new byte[_colors.length + 1];
    byte[] green_map = new byte[_colors.length + 1];
    byte[] blue_map = new byte[_colors.length + 1];
    
    // Set the initial transparent value

    alpha_map[0] = 0;
    red_map[0] = 0;
    green_map[0] = 0;
    blue_map[0] = 0;
    
    // Set the defined color map colors

    for (int i = 1; i <= _colors.length; i++)
    {
      int color = _colors[i-1].color;
      
      // Assign the RGBA byte values.  Note that the integer color
      // is stored as 0xAARRGGBB while the byte array has the bytes
      // in RR GG BB AA order.

      alpha_map[i] = (byte)(color >>> 24);
      red_map[i] = (byte)((color >>> 16) & 0x000000ff);
      green_map[i] = (byte)((color >>> 8) & 0x000000ff);
      blue_map[i] = (byte)(color & 0x000000ff);

    }
    
    // Convert from signed byte to unsigned byte

    for (int i = 0; i < alpha_map.length; i++)
    {
      System.out.println("color[" + i + "] = " +
			 alpha_map[i] + " " + red_map[i] + " " +
			 green_map[i] + " " + blue_map[i]);
    }
    
    return new IndexColorModel(8, alpha_map.length,
			       red_map, green_map, blue_map, alpha_map);
    
  }

}
