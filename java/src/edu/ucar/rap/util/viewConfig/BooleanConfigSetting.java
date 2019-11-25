// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:50:18 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.viewConfig;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a boolean configuration setting, which can
 * be in either the "selected" or "deselected" state.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class BooleanConfigSetting extends ConfigSetting
{
  public BooleanConfigSetting()
  {
    this( false );
  }

  /**
   * @param onByDefault : Should this ConfigSetting be in the "selected" state upon initialization?
   */
  public BooleanConfigSetting( boolean onByDefault )
  {
    // Generate id
    super();

    // TYPE
    setType( ConfigSetting.BOOLEAN_CS );

    // RESTRICTION
    setRestriction( new BooleanConfigRestriction() );

    // ALLOWED VALUES == ACTIVE VALUES
    Map allowedValuesMap = new HashMap();
    String[] avIds = new String[] { BooleanConfigRestriction.FALSE, BooleanConfigRestriction.TRUE };
    allowedValuesMap.put( avIds, avIds );

    setAllowedValuesMap( allowedValuesMap );
    setDisplayedValues( avIds );

    // SELECTED VALUES
    String selectedValue = (onByDefault) ? BooleanConfigRestriction.TRUE : BooleanConfigRestriction.FALSE;
    setInitialSelectedValues( new String[] {selectedValue} );
  }

  public BooleanConfigSetting( BooleanConfigSetting other )
  throws ConfigException
  {
    super( other );
  }

  /**
   * Determines whether this BooleanConfigSetting is in the "selected" state
   *
   * @return true if in "selected" state, false otherwise
   */
  public boolean isSelected()
  {
    boolean selected = false;
    try
    {
      selected = ( null != getSelectedValue() &&
                   getSelectedValue().trim().equals(BooleanConfigRestriction.TRUE)
                 );
    }
    catch( ConfigException ce )
    {
      ce.printStackTrace();
    }

    return selected;
  }

  /**
   * Determine whether the currently selected value is valid
   *
   * @throws ConfigException if currently selected value(s) are invalid
   */
  public void validate() throws ConfigException
  {
    super.validate();

    BooleanConfigRestriction res = (BooleanConfigRestriction) getRestriction();

    if( !res.isValid( getSelectedValues() ) )
      throw new ConfigException( getLabel() +": " + res.getRestrictionMessage() );
  }

  /**
   * Return a copy of this ConfigSetting
   *
   * @return a copy of this ConfigSetting
   */
  public Object clone()
  {
    BooleanConfigSetting clonedCS = null;

    try
    {
      clonedCS = new BooleanConfigSetting(this);
    }
    catch( ConfigException ce )
    {
      ce.printStackTrace();
    }

    return clonedCS;
  }
}
