// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:3:54 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util118;

import java.util.Hashtable;
import java.io.File;
import java.io.InputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.BufferedReader;
import java.awt.Color;
import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.util.StringTokenizer;

/**
 * A class that loads and interprets X11 color names and returns their RGB values
 * Useful for converting X11 color names into their RGB values for use within
 * a Java application
 *
 * @author Aaron Braeckel
 */

public class X11RGBColorMap
{
  private boolean _debug = false;
  private Hashtable _nameToColorHashtable = null;

  public X11RGBColorMap()
  {
  }

  /**
   * Get a Color for the given X11 name
   * @param x11Name
   * @return
   */
  public Color getColor( String x11Name )
  {
    if( _nameToColorHashtable == null )
    {
      throw new IllegalStateException( "X11 color map not loaded" );
    }
    return (Color) _nameToColorHashtable.get( x11Name );
  }

  /**
   * Parses the given InputStream and place the colors into a map of color name -> Color
   * Format for the InputStream is expected to be:
   *
   * <pre>
   * ! Comments
   * Rvalue Gvalue Bvalue        Color name
   * </pre>
   *
   * @param is the InputStream to the file containing X11 name -> Color information
   * @return the number of colors loaded
   */
  public int loadColorNameToRGBMap( InputStream is )
      throws IOException
  {
    _nameToColorHashtable = loadHashtable( is );
    return _nameToColorHashtable.size();
  }

  /**
   * Parses the given File and place the colors into a map of color name -> Color
   * Format for the file is expected to be:
   *
   * <pre>
   * ! Comments
   * Rvalue Gvalue Bvalue        Color name
   * </pre>
   *
   * @param is the file containing X11 name -> Color information
   * @return the number of colors loaded
   */
  public int loadColorNameToRGBMap( File file )
      throws IOException
  {
    BufferedInputStream is = null;
    try
    {
      is = new BufferedInputStream( new FileInputStream( file ) );
      return loadColorNameToRGBMap( is );
    }
    catch( IOException ioe )
    {
      if( is != null )
        is.close();
      throw ioe;
    }
    finally
    {
      if( is != null )
        is.close();
    }
  }

  /**
   * Decomposed so that this method can be easily used for other purposes or
   * overridden
   * @param is
   * @return
   * @throws IOException
   */
  protected Hashtable loadHashtable( InputStream is )
      throws IOException
  {
    Hashtable map = new Hashtable();

    //parse out the keys and values
    BufferedReader reader = new BufferedReader( new InputStreamReader( is ) );
    String line;
    int red,green,blue;
    String key;
    int numColors = 0;
    String tempStr;
    int numDupes = 0;

    while( (line = reader.readLine()) != null )
    {
      tempStr = line.substring( 0, 3 );
      //if this line is a lon/lat point...
      if( !tempStr.startsWith( "!" ) )
      {
        if( _debug )
        {
          System.err.println( "line is "+ line );
        }
        red = Integer.parseInt( tempStr.trim() );
        green = Integer.parseInt( line.substring( 4, 7 ).trim() );
        blue = Integer.parseInt( line.substring( 8, 11 ).trim() );
        //we get the rest of the line and trim it, as there may be spaces in the
        //key/name
        key = line.substring( 13, line.length() ).trim();

        Color color = new Color( red, green, blue );
        //ensure there is not another Color already in the map with a different
        //color value
        Color previousColor = (Color)map.get( key );
        if( previousColor != null )
        {
          numDupes++;
          if( _debug )
          {
            System.out.println( "Duplicate entry for key '"+ key +"'" );
          }
          if( !previousColor.equals( color ) )
          {
            throw new IOException( "Two colors named '"+key+"' with different color values!" );
          }
        }
        map.put( key, color );
        numColors++;
        if( _debug) {
          System.err.println( "Adding '"+key+"' as the color "+red+","+green+","+blue );
        }
      }
      //this is probably a comment
      else
      {
        if( _debug ){System.err.println( "Ignoring line: "+ line );}
      }
    }
    reader.close();
    System.err.println( "X11RGBColorMap: Loaded "+numColors+" colors, "+numDupes+" duplicates" );
    return map;
  }

  public static void main( String[] args )
  {
    File file = new File( "/etc/X11/rgb.txt" );
    X11RGBColorMap map = new X11RGBColorMap();
    try
    {
      int numColors = map.loadColorNameToRGBMap( file );
      Color green = map.getColor( "green" );

      if( green == null ||
          !green.equals( Color.green ) )
      {
        System.err.println( "Colors not loaded correctly!!!" );
      }
      else
      {
        System.out.println( numColors + " colors loaded successfully from "+ file );
      }
    }
    catch( IOException e )
    {
      e.printStackTrace();
    }

  }
}
