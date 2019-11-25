// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:49:20 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.viewConfig.fontConfig;

import edu.ucar.rap.util.viewConfig.*;

import java.awt.GraphicsEnvironment;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Represents a list of font-faces.  The allowed values in this list
 * are extracted from the local GraphicsEnvironment.  By default the
 * restriction associated with this list is as follows:
 * only single selections are allowed; a font-face must be selected.
 *
 * NOTE: This is unstable: selecting certain Font faces through a GUI can cause the GUI to crash without
 * generating error messages.  For instance, "Duncan" style can cause a crash under Linux.  The solution,
 * unfortunately, lies not in our code, but in people configuring their xfontservers to "behave" according
 * to the interface contract.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class FontFaceConfigSetting extends ListConfigSetting
{
  private static String[] _fonts = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();

  public FontFaceConfigSetting()
  throws ConfigException
  {
    super( _fonts, _fonts,
           new ListConfigRestriction( ListConfigRestriction.SINGLE_SELECT, true ) );

    setLabel( "Font Face" );

    if( Arrays.asList(_fonts).contains( "Default" ) )
      setInitialSelectedValue( "Default" );
  }

  public FontFaceConfigSetting( FontFaceConfigSetting other )
  throws ConfigException
  {
    super( other );
  }

  /**
   * Return a copy of this ConfigSetting
   *
   * @return a copy of this CSGrConfigSettingup
   */
  public Object clone()
  {
    FontFaceConfigSetting clonedCS = null;

    try
    {
      clonedCS = new FontFaceConfigSetting(this);
    }
    catch( ConfigException ce )
    {
      ce.printStackTrace();
    }

    return clonedCS;
  }
}
