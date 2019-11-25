// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:0:59 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.misc;

import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.geom.Rectangle2D;

/**
 * Static font utilities
 *
 */

public class FontUtils {
  /**
   * Based on the desired width and height and the maximum number of characters expected,
   * return a Font with the same characteristics as the fontToBeSized except with
   * a size that will fit well into the width and height given
   * @param fontToBeSized the Font to be used.  All attributes except the point size
   *   will be present in the resulting Font
   * @param g the Graphics context in which this Font will be drawn
   * @param width the width that the Font must fit into
   * @param height the height that the Font must fit into
   * @param maxCharsExpected the maximum number of characters that are expected
   *   to be displayed using this Font in the given width and height
   * @param testString a String that will be used to find the average width of
   *   the characters in the given Font.  This should contain characters that
   *   have average or above-average widths
   */
  public static Font getFontForSize(
      Font fontToBeSized,
      Graphics g,
      int width,
      int height,
      int maxCharsExpected,
      String testString) {
    if (g == null) {
      return fontToBeSized;
    }
    FontMetrics metrics = g.getFontMetrics(fontToBeSized);
    int curPointSize = fontToBeSized.getSize();

    Rectangle2D testStringBounds = metrics.getStringBounds(testString, g);

    //calculate the optimum width point size
    int averageCharWidth =
        (int) Math.round(testStringBounds.getWidth() / testString.length());
    if( averageCharWidth == 0 )
    {
      averageCharWidth = 1;
    }
    double idealCharWidth = ((double) width) / (double) maxCharsExpected;
    double widthFactor = idealCharWidth / (double) averageCharWidth;
    int bestWidthSize = (int) Math.round(widthFactor * curPointSize);

    //calculate the optimum height point size
    double heightFactor = height / testStringBounds.getHeight();
    int bestHeightSize = (int) Math.round(heightFactor * curPointSize);

    //take the smaller of the font sizes
    int size = bestHeightSize;
    if (bestWidthSize < bestHeightSize) {
      size = bestWidthSize;
    }

    //always return a Font with at least 1 size.  If we do not do this, we can get
    //into eternal loops where the font size is zero so the averageCharWidth is
    //0.  Trying to figure out how to go from 0 to the ideal (ideal/0) is
    //undefined and leads us to an eternal 0-size Font
    if( size == 0 )
    {
//      System.out.println( "0-size font!");
      size = 1;
    }
    return new Font(fontToBeSized.getName(), fontToBeSized.getStyle(), size);
  }

  /**
   * Convert a Font to a new instance with a new style
   * @param origFont
   * @param newFontStyle
   */
  public static Font convertFontToStyle( Font origFont, int newFontStyle )
  {
    return new Font( origFont.getName(), newFontStyle, origFont.getSize() );
  }

  /**
   * Convert a Font to a new instance with a new size
   * @param origFont
   * @param newFontSize
   */
  public static Font convertFontToSize( Font origFont, int newFontSize )
  {
    return new Font( origFont.getName(), origFont.getStyle(), newFontSize );
  }
}
