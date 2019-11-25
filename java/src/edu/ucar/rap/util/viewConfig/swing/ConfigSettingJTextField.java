// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:49:37 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.viewConfig.swing;

import javax.swing.JTextField;
import java.util.logging.Logger;

import edu.ucar.rap.util.log.RapLogLevel;
import edu.ucar.rap.util.viewConfig.*;

/**
 * JTextField extension for representing ConfigSettings as Swing components.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class ConfigSettingJTextField extends JTextField implements ConfigSettingComponentIF
{
  private static final Logger _log = Logger.getLogger( ConfigSettingJTextField.class.getName() );

  private TextConfigSetting _configSetting;

  public ConfigSettingJTextField( TextConfigSetting cs )
  {
    super();
    setConfigSetting( cs );

    try
    {
      if (null != cs.getSelectedValue())
      {
        this.setText( cs.getSelectedValue() );
      }
    }
    catch( ConfigException ce )
    {
      _log.log( RapLogLevel.WARNING,  "ConfigSettingJTextField.ctor: Cannot set initial text on field:\n" + ce );
    }
  }

  private void setConfigSetting( TextConfigSetting cs )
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
    return new String[] { this.getText() };
  }
}


