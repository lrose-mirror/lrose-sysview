// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:49:18 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.viewConfig.fontConfig;

import edu.ucar.rap.util.viewConfig.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents a list of font sizes.  By default the
 * restriction associated with this list is as follows:
 * only single selections are allowed; a font-size must be selected.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class FontSizeConfigSetting extends ListConfigSetting
{
  private static String[] values = new String[] {"6", "7", "8", "9", "10", "12", "14", "16"};

  public FontSizeConfigSetting()
  throws ConfigException
  {
    super( values, values,
           new ListConfigRestriction( ListConfigRestriction.SINGLE_SELECT, true ) );

    setLabel( "Font Size" );

    setInitialSelectedValue( "12" );
  }

  public FontSizeConfigSetting( FontSizeConfigSetting other )
  throws ConfigException
  {
    super( other );
  }

  public int getSize()
  throws ConfigException
  {
    return Integer.parseInt( getSelectedValue() );
  }

  /**
   * Return a copy of this ConfigSetting
   *
   * @return a copy of this CSGrConfigSettingup
   */
  public Object clone()
  {
    FontSizeConfigSetting clonedCS = null;

    try
    {
      clonedCS = new FontSizeConfigSetting(this);
    }
    catch( ConfigException ce )
    {
      ce.printStackTrace();
    }

    return clonedCS;
  }
}
