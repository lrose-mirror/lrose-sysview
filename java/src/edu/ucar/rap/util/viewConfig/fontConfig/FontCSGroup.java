// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:49:23 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.viewConfig.fontConfig;

import java.awt.Color;
import java.awt.Font;

import edu.ucar.rap.util.viewConfig.*;

/**
 * Represents a group of Font ConfigSettings.
 * Contains a FontStyleCSGroup as a sub-group.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class FontCSGroup extends CSGroup
{
  public static final String FONT_CSG_ID = "csg_font";

  /**
   * ConfigSetting ids for the ConfigSettings in the CSGroup
   */
  public static final String FONT_COLOR_ID = "cs_fontColor";
  public static final String FONT_FACE_ID = "cs_fontFace";
  public static final String FONT_SIZE_ID = "cs_fontSize";

  public FontCSGroup()
  throws ConfigException
  {
    super();

    // Over-ride automatically-generated random id
    setName( FONT_CSG_ID );

    setLabel( "Font" );

    // Add our ConfigSettings
    ColorConfigSetting fontColorCS = new ColorConfigSetting();
    FontFaceConfigSetting fontFaceCS = new FontFaceConfigSetting();
    FontSizeConfigSetting fontSizeCS = new FontSizeConfigSetting();

    fontColorCS.setLabel( "Font Color" );

    fontColorCS.setId( FONT_COLOR_ID );
    fontFaceCS.setId( FONT_FACE_ID );
    fontSizeCS.setId( FONT_SIZE_ID );

    addConfigSetting(fontColorCS );
    addConfigSetting( fontFaceCS );
    addConfigSetting( fontSizeCS );

    // Add a child group
    FontStyleCSGroup fontStyleCSGroup = new FontStyleCSGroup();
    addCSGroup( fontStyleCSGroup );

    cacheState();
  }

  public FontCSGroup( FontCSGroup other )
  throws ConfigException
  {
    super( other );
  }

  public Font getFont()
  throws ConfigException
  {
    return new Font( "Default", //[See NOTE in FontFaceConfigSetting] getSelectedValue(FontCSGroup.FONT_FACE_ID),
                     ( (FontStyleCSGroup) getCSGroup( FontStyleCSGroup.FONT_STYLE_CSG_ID ) ).getStyle(),
                     Integer.parseInt( getSelectedValue(FontCSGroup.FONT_SIZE_ID) )
                   );
  }

  public Color getFontColor()
  throws ConfigException
  {
    return ( (ColorConfigSetting) getConfigSetting(FONT_COLOR_ID) ).getColor();
  }

  /**
   * Return a copy of this CSGroup. Implemented in extending classes.
   *
   * @return a copy of this CSGroup
   */
  public Object clone()
  {
    FontCSGroup clonedGroup = null;

    try
    {
      clonedGroup = new FontCSGroup(this);
    }
    catch( ConfigException ce )
    {
      ce.printStackTrace();
    }

    return clonedGroup;
  }
}


