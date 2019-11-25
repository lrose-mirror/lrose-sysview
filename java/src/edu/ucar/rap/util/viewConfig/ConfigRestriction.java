// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:50:17 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.viewConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a restriction to be applied to a ConfigSetting.
 * For example, a ConfigSetting may be required to have a value
 * selected, or may only accept integers as values.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public abstract class ConfigRestriction
{
  /**
   * "No restrictions" message
   */
  public static final String NO_RESTRICTIONS = "[No restrictions apply]";

  /**
   * "Value required" restriction message
   */
  public static final String VALUE_REQUIRED = "A value is required";

  /**
   * Types of ConfigRetrictions
   */
  public static final String _booleanType = "boolean";
  public static final String _textType = "text";
  public static final String _listType = "list";

  /**
   * Active restriction message
   */
  protected String _restrictionMessage;

  /**
   * List opf valid restriction types
   */
  private static List _validTypes = new ArrayList();
  static
  {
    _validTypes.add( _booleanType );
    _validTypes.add( _textType );
    _validTypes.add( _listType );
  }

  /**
   * Does this restriction require that the ConfigSetting have a selected value?
   */
  private boolean _valueRequired = true;

  /**
   * TYpe of restriction chosen for this ConfigRestriction
   */
  private String _restrictionType;

  /**
   * Constructs this class with the submitted restriction type
   *
   * @param type of restriction
   */
  protected ConfigRestriction( String type )
  {
    _restrictionType = type;
  }

  /**
   * Get restriction type
   *
   * @return restriction type
   */
  public String getRestrictionType()
  {
    return _restrictionType;
  }

  /**
   * Is the submitted restriction type a valid type?
   *
   * @param restriction type to be validated
   */
  public static boolean isValidType( String type )
  {
    return ( _validTypes.contains(type) );
  }

  /**
   * Is a value required?
   *
   * @return is a value required?
   */
  public boolean valueRequired()
  {
    return _valueRequired;
  }

  /**
   * Sets whether a value is required (true) or not (false)
   *
   * @param vr is a value required?
   */
  public void setValueRequired( boolean vr )
  {
    _valueRequired = vr;
  }

  /**
   * Returns a message describing this class' restriction
   *
   * @return String
   */
  public String getRestrictionMessage()
  {
    return _restrictionMessage;
  }

  /**
   * Set a message describing this class' restriction
   *
   * @param String
   */
  public void setRestrictionMessage( String msg )
  {
    _restrictionMessage = msg;
  }

  public boolean equals( Object o )
  {
    if( !(o instanceof ConfigRestriction) )
      return false;

    ConfigRestriction other = (ConfigRestriction) o;

    return( valueRequired() == other.valueRequired() &&
            getRestrictionType().equals( other.getRestrictionType() )
          );
  }

  public String toString()
  {
    return getClass().getName() + ": " +
           "type="+getRestrictionType() +
           ", valueRequired="+valueRequired() +
           ", restriction message= "+getRestrictionMessage();
  }
}
