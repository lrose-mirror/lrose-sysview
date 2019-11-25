// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:49:40 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.viewConfig.swing;

import edu.ucar.rap.util.viewConfig.*;

import javax.swing.*;
import java.awt.*;

/**
 * Utilities for converting a ConfigSetting to a Swing component.
 * ConfigSettingJPanels will be created which contain implementations of ConfigSettingComponentIF.
 * To retrieve the ConfigSettingComponentIF within the returned ConfigSettingJPanel, and extract
 * the ConfigSetting id and selected values from this component:
 * <pre>
 *    ConfigSettingComponentIF comp = (ConfigSettingComponentIF) jpanel.getComponent(0);
 *    String id = comp.getId();
 *    String[] selValues = comp.getSelValues();
 * </pre>
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class SwingConfigSettingUtils
{
  public static void showErrorDialog( ConfigException ce )
  {
    showErrorDialog( ce.getMessage() );
  }

  public static void showErrorDialog( String s )
  {
    JOptionPane.showMessageDialog( null, s, "ERROR", JOptionPane.ERROR_MESSAGE );
  }

  public static ConfigSettingComponentIF createComponent( ConfigSetting cs )
  throws ConfigException
  {
    if( null == cs )
      throw new ConfigException( "SwingConfigSettingUtils.createComponent: received a null ConfigSetting" );

    if( !cs.isVisible() )
      return null;

    ConfigSettingComponentIF configSettingComponent = null;

    if( cs instanceof ListConfigSetting )
    {
      configSettingComponent = createListComponent( (ListConfigSetting) cs );
    }

    if( cs instanceof TextConfigSetting )
    {
      configSettingComponent = createTextComponent( (TextConfigSetting) cs );
    }

    if( cs instanceof BooleanConfigSetting )
    {
      configSettingComponent = createCheckBoxComponent( (BooleanConfigSetting) cs );
    }

    // No component created? Return null
    if( null == configSettingComponent )
      return null;

    return configSettingComponent;
  }

  public static ConfigSettingJPanel createJPanel( CSGroup parentGroup, String configSettingId )
  throws ConfigException
  {
    // Look for ConfigSetting in parentGroup and all sub-groups
    ConfigSetting cs = parentGroup.getConfigSetting(configSettingId, true);

    return createJPanel( cs );
  }

  public static ConfigSettingJPanel createJPanel( ConfigSetting cs )
  throws ConfigException
  {
    ConfigSettingComponentIF configSettingComponent = createComponent( cs );

    // No component created? Return null
    if( null == configSettingComponent )
      return null;

    return createJPanel( configSettingComponent, cs.getLabel() );
  }

  public static ConfigSettingJPanel createButtonGroupPanel( ListConfigSetting cs )
  throws ConfigException
  {
    ConfigSettingJButtonGroup group = createButtonGroup( cs );

    // Create JPanel to hold this component
    ConfigSettingJPanel panel = new ConfigSettingJPanel( group );

    // Create label for this component
    JLabel jlabel = new JLabel( cs.getLabel().trim() );
    panel.setLayout(new BorderLayout(1, 1));
    panel.add( new JLabel( group.getLabel() ), BorderLayout.WEST );

    JRadioButton[] buttons = group.getButtons();
    JPanel thisButtonPanel = new JPanel();
    for( int i=0; i < buttons.length; i++ )
    {
      thisButtonPanel.add( buttons[i] );
    }
    panel.add( thisButtonPanel, BorderLayout.EAST );

    // Set ConfigSettingJPanel to visible
    panel.setVisible(true);

    return panel;
  }

  public static ConfigSettingJButtonGroup createButtonGroup( ListConfigSetting cs )
  throws ConfigException
  {
    ListConfigRestriction res = (ListConfigRestriction) cs.getRestriction();

    if( !res.getSelectionRestriction().equals( ListConfigRestriction.SINGLE_SELECT ) )
      throw new ConfigException( "Cannot create a ButtonGroup using a ListConfigSetting with restriction " + res.getSelectionRestriction() );

    return new ConfigSettingJButtonGroup( cs );
  }

  private static ConfigSettingJPanel createJPanel( ConfigSettingComponentIF comp, String panelLabel )
  {
    // Create JPanel to hold this component
    ConfigSettingJPanel panel = new ConfigSettingJPanel( comp );

    // Create label for this component
    JLabel jlabel = new JLabel( panelLabel.trim() );
    panel.setLayout(new BorderLayout(1, 1));
    panel.add( jlabel, BorderLayout.WEST );
    panel.add( (Component) comp, BorderLayout.EAST );

    // Set ConfigSettingJPanel to visible
    panel.setVisible(true);

    return panel;
  }

  private static ConfigSettingComponentIF createListComponent( ListConfigSetting cs )
  throws ConfigException
  {
    ListConfigRestriction res = (ListConfigRestriction) cs.getRestriction();

    // Single-select lists become JComboBoxes
    if( res.getSelectionRestriction().equals( ListConfigRestriction.SINGLE_SELECT ) )
      return new ConfigSettingJComboBox( cs );

    // Multi-select lists become JLists
    return new ConfigSettingJList( cs );
  }

  private static ConfigSettingComponentIF createTextComponent( TextConfigSetting cs )
  {
    ConfigSettingJTextField field = new ConfigSettingJTextField( cs );
    field.setColumns( cs.getColumns() );

    return field;
  }

  private static ConfigSettingComponentIF createCheckBoxComponent( BooleanConfigSetting cs )
  {
    return new ConfigSettingJCheckBox( cs );
  }
}


