// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:49:36 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.viewConfig.swing;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import edu.ucar.rap.util.log.RapLogLevel;
import edu.ucar.rap.util.viewConfig.*;

/**
 * JComboBox extension for representing ConfigSettings as Swing components.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class ConfigSettingJComboBox extends JComboBox implements ConfigSettingComponentIF
{
  private static final Logger _log = Logger.getLogger( ConfigSettingJComboBox.class.getName() );

  private ListConfigSetting _configSetting;

  public ConfigSettingJComboBox( ListConfigSetting cs )
  throws ConfigException
  {
    super();

    setConfigSetting( cs );

    String selectedValue = cs.getSelectedValue();
    int selectedIndex = 0;

    String[] items = cs.getDisplayedValues();
    for( int i=0; i < items.length; i++ )
    {
      String itemLabel = cs.getAllowedValueLabel( items[i] );
      addItem( itemLabel );

      if( items[i].equals(selectedValue) )
        selectedIndex = i;
    }

    setSelectedIndex( selectedIndex );
  }

  private void setConfigSetting( ListConfigSetting cs )
  {
    _configSetting = cs;
  }

  public String getId()
  {
    return _configSetting.getId();
  }

  public String getLabel()
  {
    return _configSetting.getLabel();
  }

  public String[] getSelValues()
  {
    // Ids of all items in list
    String[] itemIds = _configSetting.getDisplayedValues();

    // Index of items selected in list
    int selectedIndex = this.getSelectedIndex();

    return new String[] { itemIds[selectedIndex] };
  }
}


