// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:49:17 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.viewConfig.fontConfig;

import java.awt.Font;

import java.util.HashMap;
import java.util.Map;

import edu.ucar.rap.util.viewConfig.*;

/**
 * Represents a group of three configurable Font-style parameters:
 * plain, italic, bold.  The restriction applied by this group is
 * as follows:  if plain is selected, italic and bold become deselected.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class FontStyleCSGroup extends CSGroup
{
  public static final String FONT_STYLE_CSG_ID = "csg_fontStyle";

  /**
   * ConfigSetting ids for the ConfigSettings in the CSGroup
   */
  public static final String PLAIN_ID = "cs_fontStylePlain";
  public static final String BOLD_ID = "cs_fontStyleBold";
  public static final String ITALIC_ID = "cs_fontStyleItalic";

  /**
   * Associates font-style integers with representative strings
   */
  private static Map _fontStyles = new HashMap();
  static
  {
    _fontStyles.put( new Integer(0), "PLAIN" );
    _fontStyles.put( new Integer(1), "BOLD" );
    _fontStyles.put( new Integer(2), "ITALIC" );
    _fontStyles.put( new Integer(3), "BOLDITALIC" );
  }

  public FontStyleCSGroup()
  throws ConfigException
  {
    super();

    // Over-ride automatically-generated random id
    setName( FONT_STYLE_CSG_ID );

    setLabel( "Font Style" );

    BooleanConfigSetting fontStylePlainCS  = new BooleanConfigSetting( true );
    BooleanConfigSetting fontStyleItalicCS = new BooleanConfigSetting( false );
    BooleanConfigSetting fontStyleBoldCS   = new BooleanConfigSetting( false );

    fontStylePlainCS.setLabel( "Plain" );
    fontStyleItalicCS.setLabel( "Italic" );
    fontStyleBoldCS.setLabel( "Bold" );

    fontStylePlainCS.setId( PLAIN_ID );
    fontStyleItalicCS.setId( ITALIC_ID );
    fontStyleBoldCS.setId( BOLD_ID );

    addConfigSetting( fontStylePlainCS  );
    addConfigSetting( fontStyleItalicCS );
    addConfigSetting( fontStyleBoldCS   );

    cacheState();
  }

  public FontStyleCSGroup( FontStyleCSGroup other )
  throws ConfigException
  {
    super( other );
  }

  public int getStyle()
  {
    int fontStyle = 0;

    if( ( (BooleanConfigSetting) getConfigSetting(PLAIN_ID) ).isSelected() )
      fontStyle += Font.PLAIN;

    if( ( (BooleanConfigSetting) getConfigSetting(ITALIC_ID) ).isSelected() )
      fontStyle += Font.ITALIC;

    if( ( (BooleanConfigSetting) getConfigSetting(BOLD_ID) ).isSelected() )
      fontStyle += Font.BOLD;

    return fontStyle;
  }

  public String getStyleString()
  {
    return (String) _fontStyles.get( new Integer(getStyle()) );
  }

  /**
   * Validate the state of this CSGroup, all child groups, and all ConfigSettings.
   *
   * @throws ConfigException
   */
  public void validate() throws ConfigException
  {
    validate( null );
  }

  /**
   * Validate the state of this CSGroup and of the ConfigSetting represented by
   * the submitted id.  If the id is null, then validate this group, all child
   * groups, and all ConfigSettings.
   *
   * @param id of ConfigSetting to validate, or null to validate all child groups
   * and all ConfigSettings.
   * @throws ConfigException
   */
  public void validate( String configSettingId ) throws ConfigException
  {
    super.validate( configSettingId );

    // If we are validating only a single ConfigSetting,
    // skip validating the group as a whole
    if( null != configSettingId )
      return;

    /*** Validate our ConfigSettings ***/
    // PLAIN cannot be selected while either BOLD or ITALIC are selected.
    BooleanConfigSetting plainCS  = (BooleanConfigSetting) getConfigSetting( PLAIN_ID );
    BooleanConfigSetting boldCS   = (BooleanConfigSetting) getConfigSetting( BOLD_ID );
    BooleanConfigSetting italicCS = (BooleanConfigSetting) getConfigSetting( ITALIC_ID );

    if( plainCS.isSelected() )
    {
      if( boldCS.isSelected() || italicCS.isSelected() )
        throw new ConfigException( "'" + plainCS.getLabel() + "' cannot be selected while '" +
                                         boldCS.getLabel() + "' and/or '" + italicCS.getLabel() + "' are selected" );
    }
  }

  /**
   * Update the selected values of the submitted ConfigSetting contained in this CSGroup.
   * The submitted list is expected to contain a single Boolean indicating whether the
   * new state is to be "selected" (true) or "deselected" (false).
   *
   * @param ConfigSetting contained in this CSGroup to be updated
   * @param selectedValues List of new selected values
   * @throws ConfigException
   */
  public void update( ConfigSetting cs, String[] selectedValues )
  throws ConfigException
  {
    if( selectedValues.length == 0 )
      update( cs, BooleanConfigRestriction.FALSE );

    if( selectedValues.length > 1 )
      throw new ConfigException( "Cannot have more than one selected value ('true' or 'false') for ConfigSetting '" + cs.getId() +"'" );

    update( cs, selectedValues[0] );
  }

  /**
   * Update the "selected"/"deselected" state of the submitted ConfigSetting contained in this CSGroup.
   *
   * @param ConfigSetting contained in this CSGroup to be updated
   * @param selectedValue : Boolean indicating whether the new state is to be "selected" (true) or
   * "deselected" (false)
   * @throws ConfigException
   */
  public void update( ConfigSetting cs, String selectedValue )
  throws ConfigException
  {
    BooleanConfigSetting thisCS = (BooleanConfigSetting) cs;

    /*** PLAIN cannot be selected while either BOLD or ITALIC are selected. ***/
    BooleanConfigSetting plainCS  = (BooleanConfigSetting) getConfigSetting( PLAIN_ID );
    BooleanConfigSetting italicCS = (BooleanConfigSetting) getConfigSetting( ITALIC_ID );
    BooleanConfigSetting boldCS   = (BooleanConfigSetting) getConfigSetting( BOLD_ID );

    if( selectedValue.equals(BooleanConfigRestriction.TRUE) )
    {
      // If PLAIN was selected, deselect others
      if( thisCS.getId().equals(PLAIN_ID) )
      {
        italicCS.setSelectedValue( BooleanConfigRestriction.FALSE );
        boldCS.setSelectedValue( BooleanConfigRestriction.FALSE );
      }

      // If non-PLAIN was selected, deselect PLAIN.
      else
      {
        plainCS.setSelectedValue( BooleanConfigRestriction.FALSE );
      }
    }

    // Now we are ready to toggle the submitted ConfigSetting to its new value
    thisCS.setSelectedValue( selectedValue );
    addConfigSetting( thisCS );

    /*** If nothing is selected, select PLAIN ***/
    if( !plainCS.isSelected() && !italicCS.isSelected() && !boldCS.isSelected() )
    {
      plainCS.setSelectedValue( BooleanConfigRestriction.TRUE );
    }
  }

  /**
   * Return a copy of this CSGroup. Implemented in extending classes.
   *
   * @return a copy of this CSGroup
   */
  public Object clone()
  {
    FontStyleCSGroup clonedGroup = null;

    try
    {
      clonedGroup = new FontStyleCSGroup(this);
    }
    catch( ConfigException ce )
    {
      ce.printStackTrace();
    }

    return clonedGroup;
  }
}


