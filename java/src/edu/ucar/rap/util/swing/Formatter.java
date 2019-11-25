// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
// ** Copyright UCAR (c) 1992 - 2012
// ** University Corporation for Atmospheric Research(UCAR)
// ** National Center for Atmospheric Research(NCAR)
// ** Research Applications Laboratory(RAL)
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
// ** 2012/9/24 14:48:10
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
/*
 * Formatter
 *
 *
 * NCAR (National Center for Atmospheric Research)
 * RAP (Research Applications Program)
 * 3450 Mitchell Ln
 * Boulder, CO 80301
 * USA
 */
package edu.ucar.rap.util.swing;

import edu.ucar.rap.util.math.Rounding;

import java.awt.*;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.Vector;
import java.util.logging.Logger;

public final class Formatter {

  private static Logger log =
    Logger.getLogger( Formatter.class.getName() );

  private static String[] blanks = {"",
                                    " ",
                                    "  ",
                                    "   ",
                                    "    ",
                                    "     ",
                                    "      ",
                                    "       ",
                                    "        ",
                                    "         ",
                                    "          "};

  /**
   * Gets a string representing the given date, formatted according to the
   * specified format.
   *
   * @param date    the Date to interpret
   * @param timezone the timezone to use for formatting
   * @param locale  the locale to use for formatting
   * @param pattern  the String representing the date format to use
   * @see SimpleDateFormat for legal pattern combinations
   * @return a formatted String representation of the date
   */
  public static String toString( Date date, String timezone, Locale locale, String pattern) {
    // Apply the given pattern
    DateFormat formatter = new SimpleDateFormat( pattern, locale );
    formatter.setTimeZone( TimeZone.getTimeZone( timezone ) );

    // Format the Date according to the format
    return formatter.format( date );
  }

  /**
   * Gets a string representing the given date, formatted according to the
   * specified format. Assumes the default TimeZone and Locale.
   *
   * @param date    the Date to interpret
   * @param pattern  the String representing the date format to use
   * @see SimpleDateFormat for legal pattern combinations
   * @return a formatted String representation of the date
   */
  public static String toString( Date date, String pattern) {
    DateFormat formatter = new SimpleDateFormat( pattern );
    return formatter.format( date );
  }

  //////////////////////////////////////////
  // Number and String Formatting Methods //
  //////////////////////////////////////////

  public static int atoi(String string) {

    int result=0;
    try {
      result = Integer.parseInt(string);
    } catch (NumberFormatException e) {}

    return result;
  }

  public static float atof(String string) {

    float result=0;
    try {
      result = Float.valueOf(string).floatValue();
    } catch (NumberFormatException e) {}

    return result;
  }

  public static float DegMinToFloat(int degMin) {
    int deg = 0;
    int min = 0;
    float result = 0f;

    min = degMin%100;
    deg = (degMin - min) / 100;

    result = (float) deg;
    result += ((float) min) / 60f;
    return result;
  }

  public static double goodRound(double f,
                                 double min_value, double max_value,
                                 int bad_value,int decimal) {

    if (f < min_value || f > max_value) {
        return (bad_value);
    }
    else
    {
      return Rounding.roundDecimal( f, decimal );
        //round to the decimal point implied by decimal
//        double factor = Math.pow(10,decimal);
//         int top = (int)Math.round(f*factor);
//        double g = top/factor;
        //log.finest("f= "+f+", top= "+top+", g= "+g);
//        return g;
    }
  }

  public static String goodRoundString(double f,
                                       double min_value, double max_value,
                                       String bad, int decimal) {

    double i = goodRound(f, min_value, max_value, -99999, decimal);
    if (i == -99999) {
        return bad;
    } else {
        if(decimal == 0) {
            return ""+(int)i;
        } else {
            return ""+i;
        }
    }
  }

  public static String goodRoundString(double f,
                                       double min_value, double max_value,
                                       String bad, int decimal, int width) {

    String out = goodRoundString(f, min_value, max_value, bad, decimal);
    int leading=0;
    if(out.length() >= width ) {
        return out;
    } else {
        leading = Math.min(width - out.length(), blanks.length-1);
        return blanks[leading] + out;
    }
  }

  ////////////////////////////
  // String Drawing Methods //
  ////////////////////////////

  /**
   * Draws the given string in the given graphics. No background is created.
   *
   * @param  string      the String to draw
   * @param  graphics    the Graphics context into which to draw
   * @param  font        the Font to use for rendering the string
   * @param  x           the x coordinate at which to center the string
   * @param  y           the y coordinate at which to center the string
   * @param  alignment   the horizontal location of the center, from the point
   *                     of view of the string, a value between 0 and 1.
   * @param  foreground  the Color to use for rendering the string
   */
  public static void drawString(String string, Graphics graphics,
                                Font font, int x, int y,
                                double alignment, Color foreground) {
    FontMetrics fm = graphics.getFontMetrics(font);
    int height = fm.getHeight();
    int width = fm.stringWidth(string);
    graphics.setFont(font);
    x = x - (int)(alignment * width);
    graphics.setColor(foreground);
    graphics.drawString(string, x, y);
  }

  /**
   * Draws the given string in the given graphics, surrounded by blocks of
   * background color. Each line's background may be of a different width.  This differs from
   * drawCleanString() only in that it looks for newlines in the text and renders them indented
   *
   * @param string the text to draw
   * @param g the Graphics object in which to draw
   * @param f the Font to use when drawing
   * @param x the x text origin
   * @param y the y text origin.  The first line of text's baseline.  Subsequent lines are drawn
   *   below this location
   * @param xAlignment the horizontal location of the center, from the point
   *                     of view of the string, a value between 0 and 1.
   * @param foreground the foreground color
   * @param background the background color
   * @param newlineXIndent the number of pixels to indent newlines
   * @param renderRectangularBackground if true, the background is rendered around the max extents
   * of the text, rather than fit to each line.  Therefore, the background is an actual rectangle and
   * renders over more space than when this option is false.  When this option is false the background
   * is only drawn under areas where text is rendered.  The cases in which this option will draw
   * differently are when the lengths of each line of text is different
   */
  public static void drawCleanNewlineString( String string, Graphics g, Font f, int x, int y,
      double xAlignment, Color foreground, Color background, int newlineXIndent, boolean renderRectangularBackground )
  {
    int xOffset;
    int yOffset = 0;
    int fontHeight = g.getFontMetrics().getHeight();
    FontMetrics fm = g.getFontMetrics( f );

    if( renderRectangularBackground && background != null )
    {
      g.setColor( background );
      Dimension bounds = getRenderingBounds( string, g, newlineXIndent );
      //take the xAlignment into account when drawing the bg
      int adjustedX = x - (int)(xAlignment *bounds.getWidth());

      //add pixels to fit to the rendered text
      g.fillRect( adjustedX, y-(int)(0.8*fontHeight), (int)bounds.getWidth() + 6, (int)bounds.getHeight() );

      //if we're doing the background painting in this method, disable the background rendering for
      //calls to drawCleanString() for efficiency
      background = null;
    }

    // Get the size needed to render this tooltip
    // Get a buffered reader to handle the lines of text to draw
    if( string == null ||
        string.trim().equals( "" ) )
    {
      return;
    }
    String[] lines = string.split( "\n" );
    boolean firstLine = true;
    for( String thisLine : lines)
    {
      // Skip empty lines
      if( thisLine.trim().equals("") )
      {
        continue;
      }

      // Pick the color to use as a background
      if( firstLine )
      {
        firstLine = false;
        xOffset = 0;
      }
      else
      {
        xOffset = newlineXIndent;
      }

      // account for background by shifting text +3 to the right
      Formatter.drawCleanString( thisLine, g, f,
          x + xOffset + 3, y + yOffset,
          xAlignment, foreground, background );

      // Increase the y offset first, so first line gets drawn
      //  below the reference point.
      yOffset += fontHeight;
    }
  }

  /**
   * Get the width and height of the rendered string, using the current Font set on the given
   * Graphics object.  This method is newline-sensitive, in that if newlines exist in the text then
   * their lines are indented in the x direction by xNewlineIndent.  One application of this method
   * is calculating background sizes for text
   *
   * @param string
   * @param graphics
   * @param xNewlineIndent
   * @return
   */
  public static Dimension getRenderingBounds( String string, Graphics graphics, int xNewlineIndent )
  {
    FontMetrics metrics = graphics.getFontMetrics();

    int fontHeight = metrics.getHeight();
    int maxWidth = 0;
    int numLines = 0;

    if( string == null )
      return new Dimension( 0, 0 );

    String[] lines = string.split( "\n" );

    // Iterate through the text lines and find the longest one.
    boolean firstLine = true;
    for( String thisLine : lines ){
      // Skip empty lines
      if( thisLine.trim().equals( "") ) {
        continue;
      }

      int thisWidth = metrics.stringWidth( thisLine );
      if ( firstLine ) {
        firstLine = false;  // we don't use a newline indent on the first line
      } else {
        thisWidth += xNewlineIndent;
      }

      if (thisWidth > maxWidth) {
        maxWidth = thisWidth;
      }

      numLines++;
    }

    // Return the required dimensions
    return new Dimension( maxWidth, numLines * fontHeight );
  }

  /**
   * Draws the given string in the given graphics, surrounded by blocks of
   * background color. Each line's background may be of a different width.
   *
   * Note that this method has the side-effect of changing the current
   * color in the Graphics object to foreground.
   *
   * @param  val         the String to draw
   * @param  g           the Graphics context into which to draw
   * @param  f           the Font to use for rendering the string
   * @param  x           the x coordinate at which to center the string
   * @param  y           the y coordinate at which to center the string
   * @param  xAlignment   the horizontal location of the center, from the point
   *                     of view of the string, a value between 0 and 1.
   * @param  foreground  the Color to use for rendering the string
   * @param  background  the Color to use as a background to the string.  null is ok.
   */
  public static void drawCleanString(String val, Graphics g, Font f,
                                     int x, int y,
                                     double xAlignment,
                                     Color foreground, Color background) {
    Font oldFont = g.getFont();
    FontMetrics fm = g.getFontMetrics(f);
    int val_height = fm.getHeight();
    int val_width = fm.stringWidth(val);
    g.setFont(f);
    x = x - (int)(xAlignment *val_width);
    if( background != null )
    {
      g.setColor(background);
      g.fillRect(x-3,y-(int)(0.8*val_height),val_width+6,val_height);
    }
    g.setColor(foreground);
    g.drawString(val,x,y);
    g.setFont( oldFont );
  }

  /**
   * Draws the given string in the given graphics, surrounded by blocks of
   * background color. Each line's background may be of a different width.
   *
   * Note that this method has the side-effect of changing the current
   * color in the Graphics object to foreground.
   *
   * @param  val         the String to draw
   * @param  g           the Graphics context into which to draw
   * @param  f           the Font to use for rendering the string
   * @param  x           the x coordinate at which to center the string
   * @param  y           the y coordinate at which to center the string
   * @param  xAlignment   the horizontal location of the center, from the point
   *                     of view of the string, a value between 0 and 1.
   * @param  yAlignment   the vertical location of the center, from the point
   *                     of view of the string, a value between 0 and 1.
   * @param  foreground  the Color to use for rendering the string
   * @param  background  the Color to use as a background to the string.  null is ok.
   */
  public static void drawCleanString(String val, Graphics g, Font f,
                                     int x, int y,
                                     double xAlignment,
                                     double yAlignment,
                                     Color foreground, Color background) {
    Font oldFont = g.getFont();
    FontMetrics fm = g.getFontMetrics(f);
    int val_height = fm.getHeight();
    int val_ascent = fm.getAscent();
    int val_width = fm.stringWidth(val);
    g.setFont(f);
    x -= (int)(xAlignment * val_width);
    y += (int)(yAlignment * val_ascent);
    if( background != null )
    {
      g.setColor(background);
      g.fillRect(x-3,y-val_ascent,val_width+6,val_height);
    }
    g.setColor(foreground);
    g.drawString(val,x,y);
    g.setFont( oldFont );
  }

  /**
   * Formats long text into multiple lines and prints them using the
   * drawCleanString method. Each line's background block may be of a different
   * width.
   *
   * @param  val        a String to format
   * @param  g          the Graphics context into which to draw the string
   * @param  f          the Font to use when formatting and drawing the string
   * @param  x          the integer x coordinate at which to center the text
   * @param  y          the integer y coordinate of the baseline of the text
   * @param  alignment  the fraction (0-1) of the width at which to place text
   * @param  maxWidth   the integer number of pixels of available width
   * @param  foreground the Color to render the text
   * @param  background the Color to render the text's background
   */
  public static void drawMultilineCleanString(String val, Graphics g, Font f,
                                              int x, int y, double alignment,
                                              double maxWidth, Color foreground,
                                              Color background) {

    FontMetrics fm = g.getFontMetrics(f);
    g.setFont(f);
    int height = fm.getHeight();
    Vector lines = new Vector();

    // split the text into lines of manageable length
    while (val.length() > 0) {
      int split = 1;
      while (split < val.length() &&
             fm.stringWidth(val.substring(0,split)) < maxWidth) {
        split++;
      }
      if (split != val.length()) {
        split = val.substring(0,split).lastIndexOf(" ");
        lines.addElement(val.substring(0, split));
        val = val.substring(split + 1);
      } else {
        lines.addElement(val);
        val = "";
      }
    }

    // draw each line of text
    int size = lines.size();
    for (int i=0; i < size; i++)
    {
      int lineY = y - (size - i) * height;
      String lineVal = (String)lines.elementAt(i);
      drawCleanString(lineVal, g, f, x, lineY, alignment, foreground,
                        background);
    }
  }

  /**
   * Draws the given string in the given graphics, surrounded by a halo of
   * background color of the given thickness.
   *
   * @param  string      the String to draw
   * @param  graphics    the Graphics context into which to draw
   * @param  font        the Font to use for rendering the string
   * @param  x           the x coordinate at which to center the string
   * @param  y           the y coordinate at which to center the string
   * @param  alignment   the horizontal location of the center, from the point
   *                     of view of the string, a value between 0 and 1.
   * @param  foreground  the Color to use for rendering the string
   * @param  background  the Color to use as a background to the string
   * @param  thickness   the integer width of background pixels
   */
  public static void drawFloatingString(String string, Graphics graphics,
                                        Font font, int x, int y,
                                        double alignment,
                                        Color foreground, Color background,
                                        int thickness) {
    FontMetrics fm = graphics.getFontMetrics(font);
    int height = fm.getHeight();
    int width = fm.stringWidth(string);
    graphics.setFont(font);

    drawFloatingBackground(string, graphics, font, x, y, alignment, background,
                           thickness);
    graphics.setColor(foreground);
    x = x - (int)(alignment * width);
    graphics.drawString(string, x, y);
  }

  /**
   * Draws a halo-like background for a string in the given graphics.
   *
   * @param  string      the String to draw
   * @param  graphics    the Graphics context into which to draw
   * @param  font        the Font to use for rendering the string
   * @param  x           the x coordinate at which to center the string
   * @param  y           the y coordinate at which to center the string
   * @param  alignment   the horizontal location of the center, from the point
   *                     of view of the string, a value between 0 and 1.
   * @param  background  the Color to use as a background to the string
   * @param  thickness   the integer width of background pixels
   */
  public static void drawFloatingBackground(String string, Graphics graphics,
                                            Font font, int x, int y,
                                            double alignment,
                                            Color background, int thickness) {
    FontMetrics fm = graphics.getFontMetrics(font);
    int height = fm.getHeight();
    int width = fm.stringWidth(string);
    graphics.setFont(font);
    x = x - (int)(alignment * width);
    graphics.setColor(background);
    // background
    for( int ring = 2; ring <= thickness; ring++ ) {
      int minmax = ring - (int)( Math.sqrt( ring * ring / 2 ) );
      for( int i = -minmax; i <= minmax; i++ ) {
        graphics.drawString( string, x - minmax, y + i );
        graphics.drawString( string, x + minmax, y + i );
        graphics.drawString( string, x + i, y - minmax );
        graphics.drawString( string, x + i, y + minmax );
      }
    }
  }
}







