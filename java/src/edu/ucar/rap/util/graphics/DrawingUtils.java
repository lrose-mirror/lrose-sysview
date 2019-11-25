// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
// ** Copyright UCAR (c) 1992 - 2012
// ** University Corporation for Atmospheric Research(UCAR)
// ** National Center for Atmospheric Research(NCAR)
// ** Research Applications Laboratory(RAL)
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
// ** 2012/9/24 15:2:15
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
package edu.ucar.rap.util.graphics;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

/**
 * Drawing utilities.  Partially taken from edu.ucar.rap.jade.view.util.DrawingUtils.
 *
 * @author Aaron Braeckel
 *
 */

public class DrawingUtils {

  /************************************
   * Draws a line of the given thickness to the graphic.
   *
   * @param g           the graphic to use for drawing.
   * @param startX     X coordinate of line starting position.
   * @param startY     Y coordinate of line starting position.
   * @param endX       X coordinate of line ending position.
   * @param endY       Y coordinate of line ending position.
   * @param lineWidth  line width in pixels.
   */
  public static void drawThickLine(Graphics g,
                                   int startX, int startY,
                                   int endX, int endY,
                                   int lineWidth)
  {
    // Draw the line

    g.drawLine(startX, startY, endX, endY);

    // Draw surrounding lines to match the desired line width

    int lines_to_add = lineWidth - 1;
    int current_thickness = 1;

    while (lines_to_add > 0)
    {
      // Draw line to upper right in both X and Y directions

      g.drawLine(startX + current_thickness, startY,
                 endX + current_thickness, endY);
      g.drawLine(startX, startY + current_thickness,
                 endX, endY + current_thickness);

      lines_to_add--;

      if (lines_to_add > 0)
      {
        // Draw line to lower left in both X and Y directions

        g.drawLine(startX - current_thickness, startY,
                   endX - current_thickness, endY);
        g.drawLine(startX, startY - current_thickness,
                   endX, endY - current_thickness);
      }

      lines_to_add--;
      current_thickness++;

    } /* endwhile - lines_to_add > 0 */

  }

  /**
   * Draw the given text centered on the given Graphics using the Font set on
   * the Graphics
   * @return
   */
  public static void drawCenteredText( Graphics g, int width, int height, String text )
  {
    FontMetrics metrics = g.getFontMetrics(  );
    int textWidth = metrics.stringWidth( text );
    int descent = metrics.getDescent(  );

    int xoffset = ( width - textWidth ) / 2;
    int yoffset = (height + descent ) / 2;

    g.drawString( text, xoffset, yoffset );
  }

  /**
   * Sets linear tick interval and tick number for an axis,
   * given the mimumum and maximum values, and the
   * approximate number of ticks desired.
   *
   * Ticks are always at 1eX, 2eX or 5eX, where X varies
   * according to the data range
   *
   * Converted from GLinearTicks.c
   * Mike Dixon RAP, NCAR, Boulder, Colorado, November 1990
   * @return an array of 3 doubles.  Elements are the calculated nTicks, tickMinimum, and tickDelta (in that order)
   */
  public static double[] calculateTicks( double min, double max, long approx_nticks ) {
    double approx_interval;
    double log_interval;
    double fract_part, rem;
    double int_part;
    double base;

    approx_interval = ( max - min ) / (double)( approx_nticks + 1 );
    log_interval = Math.log10( Math.abs( approx_interval ) );
    //drop the fraction for the integer portion
    int_part = (int)log_interval;
    //find the fraction portion (remainder after we remove the integer portion)
    fract_part = log_interval - int_part;

    if( fract_part < 0 ) {
      fract_part += 1.0;
      int_part -= 1.0;
    }

    rem = Math.pow( 10.0, fract_part );

    if( rem > 7.5 ) {
      base = 10.0;
    } else if( rem > 3.5 ) {
      base = 5.0;
    } else if( rem > 1.5 ) {
      base = 2.0;
    } else {
      base = 1.0;
    }

    double delta_tick = ( base * Math.pow( 10.0, int_part ) );
    double tickmin = Math.floor( ( min/* + *delta_tick */ ) / delta_tick ) * delta_tick;

    double nticks = (long)( ( max - tickmin ) / delta_tick ) + 1;
    return new double[]{ nticks, tickmin, delta_tick };
  }

  /**
   * Draw a shaded polyline.  This adds a subtle shadow below the provided polyline.  This method uses the current Color
   * set on the Graphics object to render the polyline.  No other settings (Stroke, anti-aliasing, etc.) are modified, what
   * is set on the Graphics object will be used
   *
   * @param g
   * @param xs
   * @param ys
   */
  public static void drawShadowedPolyLine( Graphics2D g, int[] xs, int[] ys ){
    Color oldColor = g.getColor();

    //mostly transparent black - appears a very faint gray due to the transparency
    g.setColor( new Color( 0, 0, 0, 30 ) );
    int yOffset = -2;  //the shadow is below the original line just slightly

    //offset the ys
    int[] offsetYs = new int[ys.length];
    for( int i = 0; i < offsetYs.length; i++){
      offsetYs[i] = ys[i] - yOffset;
    }

    g.drawPolyline( xs, offsetYs, xs.length );

    g.setColor( oldColor );
    g.drawPolyline( xs, ys, xs.length );
  }

  /**
   * Draw a shaded line.  This adds a subtle shadow below the provided line.  This method uses the current Color
   * set on the Graphics object to render the line.  No other settings (Stroke, anti-aliasing, etc.) are modified, what
   * is set on the Graphics object will be used
   *
   * @param g
   * @param x1
   * @param y1
   * @param x2
   * @param y2
   */
  public static void drawShadowedLine( Graphics2D g, int x1, int y1, int x2, int y2 ){
    int[] xs = new int[]{ x1, x2 };
    int[] ys = new int[]{ y1, y2 };
    drawShadowedPolyLine( g, xs, ys );
  }

  /**
   * Returns the complementary color to the given color. The complimentary color is the one who's hue is shifted 180
   * from the hue of the given color.
   *
   * @param colorToInvert  the Color who's complement to find
   * @return the complimentary Color
   */
  public static Color getComplementaryColor(Color colorToInvert) {
    float[] hsb = Color.RGBtoHSB(colorToInvert.getRed(), colorToInvert.getGreen(), colorToInvert.getBlue(), null);
    hsb[0] = (hsb[0] + 180) % 360;
    hsb[1] = ( hsb[2] == 0 ) ? 0 : 1.0f - hsb[1];
    hsb[2] = ( hsb[1] == 0 ) ? 1 : 1.0f - hsb[2];
    return new Color( Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]) );
  }
}
