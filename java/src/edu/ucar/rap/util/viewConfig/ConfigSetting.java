// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:50:4 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.viewConfig;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import edu.ucar.rap.util.misc.EqualsUtil;

/**
 * Represents a configurable parameter of a display.  A ConfigSetting contains
 * information required to display a GUI component which can modify the
 * parameter in question.  For instance, a ConfigSetting may represent a GUI
 * component which allows users to modify the color of contour lines displayed
 * on-screen.
 * <p>
 * This information is generic in nature, and is not associated
 * with any specific GUI implementation.  Because of the decoupled nature of a
 * ConfigSetting, the same CS can be used by Swing applications, JSP applications,
 * or any other GUI-display API to generate a GUI component.  For example, a
 * ConfigSetting which allows users to modify contour-line colors would contain
 * a list of colors to display, a restriction on the way colors can be selected,
 * and a means to indicate which color(s) the user has selected.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class ConfigSetting
{
  /**
   * For generating id's
   */
  private final static Random RANDOM = new Random();

  /**
   * Types of ConfigSettings
   */
  public static final String TEXT_CS = "TextConfigSetting";
  public static final String LIST_CS = "ListConfigSetting";
  public static final String BOOLEAN_CS = "BooleanConfigSetting";

  /**
   * Type of this ConfigSetting
   */
  public String _type;

  /**
   * Unique id for this ConfigSetting
   */
  public String _id;

  /**
   * Is the component represented by this ConfigSetting visible?
   */
  public boolean _isVisible = true;

  /**
   * Label associated with the component represented by this ConfigSetting
   */
  public String _label;

  /**
   * Restriction on the value(s) of this ConfigSetting
   */
  public ConfigRestriction _restriction;

  /**
   * Map of allowed values for this ConfigSetting.
   * Map key=String[] array of value ids; Map value=String[] array of value labels
   */
  private Map _allowedValuesMap = new HashMap();

  /**
   * String[] array of the id's of the values which are currently displayed to the user
   */
  private String[] _displayedValues = new String[0];

  /**
   * String[] array of the id's of the values which are currently "selected"
   * (i.e. - displayed and/or selected).
   */
  private String[] _selectedValues = new String[0];

  /**
   * String[] array of the id's of the values which are INITIALLY "selected"
   * (i.e. - displayed and/or selected).
   */
  private String[] _initialSelectedValues = new String[0];

  /**
   * A string which provides help info to be displayed through a GUI.
   * This string can be of type 'URL' or type 'Text', and may be null.
   */
  private String _helpString;

  /**
   * A type of the string which provides help info to be displayed through a GUI.
   * This type can be 'URL' or 'Text'.  The type is 'Text' by default.
   */
  public static final String HELP_ELEMENT = "Help";
  public static final String HELP_TYPE_ATTRIB = "helpType";
  public static final String URL_HELP_TYPE = "URL";
  public static final String TEXT_HELP_TYPE = "Text";
  private String _helpStringType = TEXT_HELP_TYPE;

  /**
   * Determine whether the currently selected value(s) are valid,
   * in accordance with the CS's ConfigRestriction.
   *
   * @throws ConfigException if currently selected value(s) are invalid
   */
  public void validate() throws ConfigException
  {
    // To be implemented in extending classes
  }

  public ConfigSetting()
  {
    setId( generateId() );
    setLabel( getId() );
  }

  public ConfigSetting( ConfigSetting other )
  {
    setType( other.getType() );
    setId( other.getId() );
    setVisibility( other.isVisible() );
    setLabel( other.getLabel() );
    setRestriction( other.getRestriction() );
    setAllowedValuesMap( new HashMap( other.getAllowedValuesMap() ) );
    setDisplayedValues( (String[]) Arrays.asList(other.getDisplayedValues()).toArray( new String[0] ) );
    setSelectedValues( (String[]) Arrays.asList(other.getSelectedValues()).toArray( new String[0] ) );
    setHelpType( other.getHelpType() );
    setHelpString( other.getHelpString() );
  }

  /**
   * Get ids of values currently displayable to the user
   *
   * @return ids of values currently displayable to the user
   */
  public String[] getDisplayedValues()
  {
    return _displayedValues;
  }

  /**
   * Get labels of the values displyabale to the user
   *
   * @return String[] array of value labels currently displayable to the user
   */
  public String[] getDisplayedValueLabels()
  {
    String[] dvLabels = new String[ _displayedValues.length ];
    for( int i=0; i < _displayedValues.length; i++ )
    {
      dvLabels[i] = getAllowedValueLabel( _displayedValues[i] );
    }

    return dvLabels;
  }

  /**
   * Get ids and labels of the values allowed in this CS.
   * Map key=String[] array of value ids; Map value=String[] array of value labels
   *
   * @return Map of values allowed in this CS:
   * Map key=String[] array of value ids; Map value=String[] array of value labels
   */
  protected Map getAllowedValuesMap()
  {
    return _allowedValuesMap;
  }

  /**
   * Get ids of the values allowed in this CS.
   *
   * @return String[] array of value ids
   */
  public String[] getAllowedValues()
  {
    if( getAllowedValuesMap().isEmpty() )
      return new String[0];

    return (String[]) ( new ArrayList(getAllowedValuesMap().keySet()) ).get(0);
  }

  /**
   * Get labels of the values allowed in this CS.
   *
   * @return String[] array of value labels
   */
  public String[] getAllowedValueLabels()
  {
    if( getAllowedValuesMap().isEmpty() )
      return new String[0];

    return (String[]) ( new ArrayList(getAllowedValuesMap().values()) ).get(0);
  }

  /**
   * Get the label associated with the submitted value id.
   * Returns null if no label is associated with this id.
   *
   * @param allowedValueId
   * @return the label associated with the submitted value
   * id, or null if no label is associated with this id.
   */
  public String getAllowedValueLabel( String allowedValueId )
  {
    int index = Arrays.asList( getAllowedValues() ).indexOf( allowedValueId );
    return ( index == -1 ) ? null : getAllowedValueLabels()[index];
  }

  /**
   * Returns a string providing help info to a user.
   * The string can be a URL or text.
   *
   * @return String
   * @see getHelpStringType()
   */
  public String getHelpString()
  {
    return _helpString;
  }

  /**
   * Returns the type of the string providing help info to a user.
   * The string type can be a 'URL' or 'Text'.
   *
   * @return String
   * @see getHelpString()
   */
  public String getHelpType()
  {
    return _helpStringType;
  }

  /**
   * Get unique id of CS
   *
   * @return unique id
   */
  public String getId()
  {
    return _id;
  }

  /**
   * Get label
   *
   * @return label
   */
  public String getLabel()
  {
    return _label;
  }

  /**
   * Get restriction on this CS's value(s)
   *
   * @return restriction
   */
  public ConfigRestriction getRestriction()
  {
    return _restriction;
  }

  /**
   * Get id of value currently selected/entered in this CS.
   *
   * @return id of value currently selected/entered in this CS.
   */
  public String getSelectedValue()
  throws ConfigException
  {
    String[] values = getSelectedValues();

    if( values.length > 1 )
      throw new ConfigException( "More than one value has been selected." );

    if( values.length == 0 )
      return null;

    return values[0];
  }

  /**
   * Get ids of values currently selected/entered in this CS.
   *
   * @return ids of values currently selected/entered in this CS.
   */
  public String[] getSelectedValues()
  {
    return _selectedValues;
  }

  /**
   * Get type of CS
   *
   * @return type
   */
  public String getType()
  {
    return _type;
  }

  public boolean hasInitialSelectedValues()
  {
    return EqualsUtil.unorderedEquals( getSelectedValues(), _initialSelectedValues );
  }

  /**
   * Is this CS visible to the user (true) or not (false)
   *
   * @return Is this CS visible to the user (true) or not (false)
   */
  public boolean isVisible()
  {
    return _isVisible;
  }

  /**
   * Set ids of values currently displayable to the user
   *
   * @param ids of values currently displayable to the user
   */
  public void setDisplayedValues( String[] av )
  {
    _displayedValues = av;
  }

  /**
   * Set ids and labels of values allowed in this CS.
   * Map key=String[] array of value ids; Map value=String[] array of value labels
   *
   * @param ids and labels of values allowed in this CS:
   * Map key=String[] array of value ids; Map value=String[] array of value labels
   */
  public void setAllowedValuesMap( Map av )
  {
    _allowedValuesMap = av;
  }

  /**
   * Sets a string providing help info to a user.
   * The string can be a URL or text.
   *
   * @return String
   * @see getHelpStringType()
   */
  public void setHelpString( String helpString )
  {
    _helpString = helpString;
  }

  /**
   * Sets the type of the string providing help info to a user.
   * The string type can be a 'URL' or 'Text'.
   *
   * @return String
   * @see getHelpString()
   */
  public void setHelpType( String helpStringType )
  {
    _helpStringType = helpStringType;
  }

  /**
   * Set unique id of CS
   *
   * @param unique id
   */
  public void setId( String id )
  {
    _id = id;
  }

  /**
   * Set label
   *
   * @param label
   */
  public void setLabel( String l )
  {
    _label = l;
  }

  /**
   * Set restriction on this CS's value(s)
   *
   * @param restriction
   */
  public void setRestriction( ConfigRestriction r )
  {
    _restriction = r;
  }

  /**
   * Set id of value currently selected/entered in this CS.
   * Also sets the submitted value as the "initial" (default) value.
   *
   * @param id of value currently selected/entered in this CS.
   */
  public void setInitialSelectedValue( String value )
  {
    String[] values = new String[] {value};
    setInitialSelectedValues( values );
  }

  /**
   * Set ids of values currently selected/entered in this CS.
   * Also sets the submitted values as the "initial" (default) values.
   *
   * @param ids of values currently selected/entered in this CS.
   */
  public void setInitialSelectedValues( String[] sv )
  {
    _selectedValues = sv;
    _initialSelectedValues = sv;
  }

  /**
   * Set id of value currently selected/entered in this CS.
   *
   * @param id of value currently selected/entered in this CS.
   */
  public void setSelectedValue( String value )
  {
    String[] values = new String[] {value};
    setSelectedValues( values );
  }

  /**
   * Set ids of values currently selected/entered in this CS.
   *
   * @param ids of values currently selected/entered in this CS.
   */
  public void setSelectedValues( String[] sv )
  {
    _selectedValues = sv;
  }

  /**
   * Set type of CS
   *
   * @param type
   */
  public void setType( String type )
  {
    _type = type;
  }

  /**
   * Set whether this CS is visible to the user (true) or not (false)
   *
   * @param isVisible : is this CS visible to the user (true) or not (false)
   */
  public void setVisibility( boolean isVisible )
  {
    _isVisible = isVisible;
  }

  /**
   * Return a copy of this ConfigSetting
   *
   * @return a copy of this ConfigSetting
   */
  public Object clone()
  {
    return new ConfigSetting( this );
  }

  private String generateId()
  {
    int length = RANDOM.nextInt(8);
    StringBuffer a = new StringBuffer();
    for ( int i = 0; i < length; i++ )
    {
        a.append( ( char ) ( RANDOM.nextFloat() * 26 + 65 ) );
    }
    return a.toString();
  }

  public boolean equals( Object o )
  {
    if( !(o instanceof ConfigSetting) )
      return false;

    ConfigSetting other = (ConfigSetting) o;

    return( EqualsUtil.nullEquals( getLabel(), other.getLabel() ) &&
            EqualsUtil.nullEquals( getId(), other.getId() ) &&
            EqualsUtil.nullEquals( getRestriction(), other.getRestriction() ) &&
            isVisible() == other.isVisible() &&
            Arrays.asList( getAllowedValues() ).equals( Arrays.asList( other.getAllowedValues() ) ) &&
            Arrays.asList( getAllowedValueLabels() ).equals( Arrays.asList( other.getAllowedValueLabels() ) ) &&
            Arrays.asList( getDisplayedValues() ).equals( Arrays.asList( other.getDisplayedValues() ) ) &&
            Arrays.asList( getSelectedValues() ).equals( Arrays.asList( other.getSelectedValues() ) )
          );
  }

  public String toString()
  {
    String ret = getClass().getName() + ": " +
        "label=" + getLabel() +
        ", id=" + getId() +
        ",isVisible=" + isVisible() +
        ", type=" + getType() +
        ", restriction=" + getRestriction();

    StringBuffer buf = new StringBuffer();
    String[] avIds = getAllowedValues();
    String[] avLabels = getAllowedValueLabels();
    for( int i=0; i < avIds.length; i++ )
    {
      buf.append( "    " + avIds[i] + "=" + avLabels[i] + "\n" );
    }
    ret += "\nallowed values=\n"+buf.toString();

    buf = new StringBuffer();
    String[] list = getDisplayedValues();
    int index = 0;
    for( int i=0; i < list.length; i++ )
    {
      index = Arrays.binarySearch( avIds, list[i] );

      if( index > -1 )
        buf.append( "    " + avLabels[index] + "\n" );
      else
        buf.append( "    " + list[i] + "\n" );
    }
    ret += "displayed values=\n"+buf.toString();

    buf = new StringBuffer();
    list = getSelectedValues();
    for( int i=0; i < list.length; i++ )
    {
      index = Arrays.binarySearch( avIds, list[i] );

      if( index > -1 )
        buf.append( "    " + avLabels[index] + "\n" );
      else
        buf.append( "    " + list[i] + "\n" );
    }
    ret += "selected values=\n"+buf.toString();

    return ret;
  }
}
