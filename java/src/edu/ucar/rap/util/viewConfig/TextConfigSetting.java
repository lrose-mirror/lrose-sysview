// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:49:27 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.viewConfig;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents a text configuration setting,
 * allowing users to enter text into a field.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class TextConfigSetting extends ConfigSetting
{
  private int _columns = 10;

  public TextConfigSetting()
  {
    super();

    // TYPE
    setType( ConfigSetting.TEXT_CS );
  }

  /**
   * Constructs a TextConfigSetting given the submitted default value (which
   * may be null) and restriction
   * @param defaultValue : may be null
   * @param restriction
   */
  public TextConfigSetting( String defaultValue, TextConfigRestriction restriction )
  {
    // Generate id and set type
    this();

    // RESTRICTION
    setRestriction( restriction );

    // SELECTED VALUES
    if( null != defaultValue && defaultValue.trim().length() > 0 )
    {
      Map allowedValuesMap = new HashMap();
      allowedValuesMap.put( new String[] {defaultValue}, new String[] {defaultValue} );
      setAllowedValuesMap( allowedValuesMap );

      setDisplayedValues( new String[] {defaultValue} );

      setInitialSelectedValues( getDisplayedValues() );
    }
  }

  public TextConfigSetting( TextConfigSetting other )
  throws ConfigException
  {
    super( other );
  }

  /**
   * Get the number of columns (i.e. the width) for this text field
   *
   * @return columns
   */
  public int getColumns()
  {
    return _columns;
  }

  /**
   * Set the number of columns (i.e. the width) for this text field
   *
   * @param columns int
   */
  public void setColumns( int columns )
  {
    _columns = columns;
  }

  /**
   * Selected values and displayed values must stay in sync
   *
   * @param ids of values currently selected/entered in this CS.
   */
  public void setSelectedValues( String[] sv )
  {
    super.setSelectedValues( sv );

    Map allowedValuesMap = getAllowedValuesMap();
    allowedValuesMap.clear();
    allowedValuesMap.put( sv, sv );

    setDisplayedValues( sv );
  }

  /**
   * Determines whether the current text value is valid according to this
   * ConfigSetting's ConfigRestriction.
   *
   * @throws ConfigException if string entered in this text field is invalid.
   */
  public void validate() throws ConfigException
  {
    super.validate();

    TextConfigRestriction res = (TextConfigRestriction) getRestriction();

    if( !res.isValid( (String) getSelectedValue() ) )
      throw new ConfigException( getLabel() +": " + res.getRestrictionMessage() );
  }

  /**
   * Return a copy of this ConfigSetting
   *
   * @return a copy of this CSGrConfigSettingup
   */
  public Object clone()
  {
    TextConfigSetting clonedCS = null;

    try
    {
      clonedCS = new TextConfigSetting(this);
    }
    catch( ConfigException ce )
    {
      ce.printStackTrace();
    }

    return clonedCS;
  }
}
