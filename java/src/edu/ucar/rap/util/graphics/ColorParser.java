// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
// ** Copyright UCAR (c) 1992 - 2012
// ** University Corporation for Atmospheric Research(UCAR)
// ** National Center for Atmospheric Research(NCAR)
// ** Research Applications Laboratory(RAL)
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
// ** 2012/9/24 15:2:6
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
/**
 * Created by braeckel on Jun 4, 2008
 */
package edu.ucar.rap.util.graphics;

import java.awt.Color;
import java.text.ParseException;

public class ColorParser
{
  /**
   * Parse a Color object from a String value.  Examples: "black", "127,127,127", and "#AA33FF" (hex).  The string-valued
   * variants are X11 color names
   *
   * @see edu.ucar.rap.util.graphics.XColors
   *
   * @param value
   * @return
   * @throws ParseException if a Color cannot be parsed from the String
   */
  //note that it is possible for the caller of this method to do something meaningful if we fail to parse the color
  //properly (including providing targeted information on where the color parsing problem stems from).  All callers to
  //this method had a try/catch block when it threw RuntimeException, indicating that this is a condition that callers
  //should be explicitly dealing with.  Therefore this is a checked Exception
  public static Color parseColor( String value ) throws ParseException
  {
    value = value.trim();

    //if this starts with a #, it is hex
    if( value.startsWith( "#" ) )
    {
      //strip the #
      value = value.substring( 1, value.length() );
      if( value.length() != 6 )
      {
        throw new ParseException( "Invalid hex value for color \"" + value + "\"", 0 );
      }
      String hexVal = value.substring( 0, 2 );
      try
      {
        int red = Integer.parseInt( hexVal, 16 );
        hexVal = value.substring( 2, 4 );
        int green = Integer.parseInt( hexVal, 16 );
        hexVal = value.substring( 4, 6 );
        int blue = Integer.parseInt( hexVal, 16 );
        return new Color( red, green, blue );
      }
      catch( NumberFormatException e )
      {
        throw new ParseException( "Could not parse color from hex value \"" + value, 0 );
      }
    }
    //if there are commas, this is an RGB value
    else if( value.contains( "," ) )
    {
      String[] split = value.split( "," );
      try
      {
        return new Color( Integer.parseInt( split[ 0 ] ), Integer.parseInt( split[ 1 ] ), Integer.parseInt( split[ 2 ] ) );
      }
      catch( Exception e )
      {
        throw new ParseException( "Could not parse color from RGB value \"" + value +"\". Must be in the form " +
                                    "color=\"[0..255],[0..255],[0..255]\".", 0 );
      }
    }
    //otherwise check in the RGB name->Color map
    else
    {
      Color color = XColors.getColor( value );
      if( color == null )
      {
        throw new ParseException( "Invalid X11 color name for color \"" + value + "\"", 0 );
      }
      return color;
    }
  }

  /**
   * Get a string of hex RGB values representing this color, eg '#FFFFFF'
   * @param color The color to convert into a string
   */
  public static String getColorString( Color color )
  {
      String rgb = Integer.toHexString( color.getRGB() );
      rgb = rgb.substring(2, rgb.length());
      return "#"+rgb.toUpperCase();
  }
}


