// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
// ** Copyright UCAR (c) 1992 - 2012
// ** University Corporation for Atmospheric Research(UCAR)
// ** National Center for Atmospheric Research(NCAR)
// ** Research Applications Laboratory(RAL)
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
// ** 2012/9/24 14:50:5
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
package edu.ucar.rap.util.viewConfig;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

/**
 * Represents a list of selectable colors.  Custom RGB values are allowed
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class ColorConfigSetting extends ListConfigSetting
{
  public static final String RGB_DELIMITER = ",";

  private static String[] _colors = new String[] {
    "Black",
    "Gray",
    "Brown",
    "Crimson",
    "Red",
    "Orange",
    "Yellow",
    "Green",
    "Cyan",
    "Blue",
    "Pink",
    "Bright Pink",
    "White",
    "Magenta",
    "Purple",
    "Silver",
    "Olive",
    "Navy",
    "Dark Yellow",
    "Light Brown"
  };

  private static Map<String,Color> _colorObjectMap = new HashMap<String,Color>();
  static
  {
    _colorObjectMap.put( _colors[0].toLowerCase(), Color.BLACK );
    _colorObjectMap.put( _colors[1].toLowerCase(), Color.GRAY );
    _colorObjectMap.put( _colors[2].toLowerCase(), new Color(102,51,0) );
    _colorObjectMap.put( _colors[3].toLowerCase(), new Color(140,0,0) );
    _colorObjectMap.put( _colors[4].toLowerCase(), Color.RED );
    _colorObjectMap.put( _colors[5].toLowerCase(), Color.ORANGE );
    _colorObjectMap.put( _colors[6].toLowerCase(), Color.YELLOW );
    _colorObjectMap.put( _colors[7].toLowerCase(), new Color(0,155,0) );
    _colorObjectMap.put( _colors[8].toLowerCase(), Color.CYAN );
    _colorObjectMap.put( _colors[9].toLowerCase(), Color.BLUE );
    _colorObjectMap.put( _colors[10].toLowerCase(), Color.PINK );
    _colorObjectMap.put( _colors[11].toLowerCase(), new Color( 255, 0, 255 ) );
    _colorObjectMap.put( _colors[12].toLowerCase(), Color.WHITE );
    _colorObjectMap.put( _colors[13].toLowerCase(), Color.MAGENTA );
    _colorObjectMap.put( _colors[14].toLowerCase(), new Color( 128, 0, 128 ) );
    _colorObjectMap.put( _colors[15].toLowerCase(), new Color( 192, 192, 192 ) );
    _colorObjectMap.put( _colors[16].toLowerCase(), new Color( 128, 128, 0 ) );
    _colorObjectMap.put( _colors[17].toLowerCase(), new Color( 0, 0, 128 ) );
    _colorObjectMap.put( _colors[18].toLowerCase(), new Color( 192, 192, 0 ) );
    _colorObjectMap.put( _colors[19].toLowerCase(), new Color( 145, 111, 78 ) );
  }

  /**
   * This ConfigSetting is created by default with the following restriction:
   * can only select one color at a time, and a color must be selected.
   *
   * @throws ConfigException
   */
  public ColorConfigSetting()
  throws ConfigException
  {
    super( _colors, _colors,
           new ListConfigRestriction( ListConfigRestriction.SINGLE_SELECT, true ) );


    setLabel( "Color" );
  }

  public ColorConfigSetting( String colorName )
  throws ConfigException
  {
    this();

    setInitialSelectedValue( colorName );
    setSelectedValue( colorName );
  }

  public ColorConfigSetting( ColorConfigSetting other )
  throws ConfigException
  {
    super( other );
  }

  public Color getColor()
  throws ConfigException
  {
    String selectedValue = getSelectedValue();
    //there
    return getColorForString( selectedValue );
  }

  public static Color getColorForString( String colorStr )
      throws ConfigException
  {
    String[] split = colorStr.split( RGB_DELIMITER );
    //if there are RGB_DELIMITED values, they are indicating raw RGB values
    if( split.length > 1  )
    {
      if( split.length != 3 )
      {
        throw new ConfigException( "Expected color specification of the form: RED,GREEN,BLUE" );
      }
      try
      {
        return new Color(
            Short.parseShort( split[0] ),
            Short.parseShort( split[1] ),
            Short.parseShort( split[2] )
        );
      }
      catch( NumberFormatException e )
      {
        throw new ConfigException( "Could not parse RGB values from '"+colorStr +"'", e );
      }
    }

    //otherwise the selected value refers to a name.  Get the Color for that name
    Color color = _colorObjectMap.get( colorStr.toLowerCase() );
    if( color == null )
    {
      throw new ConfigException( "Color named '"+ colorStr + "' not found" );
    }
    return color;
  }

  public static String getRGBStringForColor( Color c )
  {
    return c.getRed()+RGB_DELIMITER+c.getGreen()+RGB_DELIMITER+c.getBlue();
  }

  /**
   * Return a copy of this ConfigSetting
   *
   * @return a copy of this CSGrConfigSettingup
   */
  public Object clone()
  {
    ColorConfigSetting clonedCS = null;

    try
    {
      clonedCS = new ColorConfigSetting(this);
    }
    catch( ConfigException ce )
    {
      ce.printStackTrace();
    }

    return clonedCS;
  }
}
