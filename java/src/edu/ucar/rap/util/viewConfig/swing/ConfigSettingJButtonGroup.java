// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:49:35 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.viewConfig.swing;

import javax.swing.*;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.logging.Logger;

import edu.ucar.rap.util.log.RapLogLevel;
import edu.ucar.rap.util.viewConfig.*;

/**
 * JList extension for representing ConfigSettings as Swing components.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class ConfigSettingJButtonGroup extends ButtonGroup implements ConfigSettingComponentIF
{
  private static final Logger _log = Logger.getLogger( ConfigSettingJButtonGroup.class.getName() );

  private ListConfigSetting _configSetting;

  public ConfigSettingJButtonGroup( ListConfigSetting cs )
  {
    super();

    setConfigSetting( cs );

    String[] buttonIds = cs.getAllowedValues();
    String[] buttonLabels = cs.getAllowedValueLabels();
    String selectedButtonId = null;
    try
    {
      selectedButtonId = cs.getSelectedValue();
    }
    catch( ConfigException ce)
    {
      _log.log( RapLogLevel.DVLPR_WARNING, "Could not get selected value from ListConfigSetting " + cs.getLabel() + ":\n" + ce );
    }

    boolean isSelected = false;
    for( int i=0; i < buttonLabels.length; i++ )
    {
      isSelected = ( buttonIds[i].equals(selectedButtonId) );
      JRadioButton radioButton = new JRadioButton( buttonLabels[i], isSelected );

      this.add( radioButton );
    }
  }

  private void setConfigSetting( ListConfigSetting cs )
  {
    _configSetting = cs;
  }

  public JRadioButton[] getButtons()
  {
    List buttonList = new ArrayList();
    Enumeration e = this.getElements();
    while( e.hasMoreElements() )
    {
      buttonList.add( (JRadioButton) e.nextElement() );
    }

    return (JRadioButton[]) buttonList.toArray( new JRadioButton[0] );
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
    String[] itemIds = _configSetting.getAllowedValues();

    JRadioButton thisButton = null;
    Enumeration e = this.getElements();
    int cnt = 0;
    while( e.hasMoreElements() )
    {
      thisButton = (JRadioButton) e.nextElement();

      if( thisButton.isSelected() )
      {
        // Return the id associated with the selected radio button
        return new String[] { itemIds[cnt] };
      }

      cnt++;
    }

    return new String[0];
  }
}


