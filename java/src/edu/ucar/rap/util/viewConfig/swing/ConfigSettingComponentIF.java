// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:49:46 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.viewConfig.swing;

/**
 * Interface defining behaviors for "ConfigSetting[Swing component]" classes
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public interface ConfigSettingComponentIF
{
  /**
   * Return id of ConfigSetting associated with this component
   *
   * @return id of ConfigSetting associated with this component
   */
  public String getId();

  /**
   * Return label of ConfigSetting associated with this component
   *
   * @return label of ConfigSetting associated with this component
   */
  public String getLabel();

  /**
   * Return array of this component's user-selected, or user-entered, values
   *
   * @return array of this component's user-selected, or user-entered, values
   */
  public String[] getSelValues();
}


