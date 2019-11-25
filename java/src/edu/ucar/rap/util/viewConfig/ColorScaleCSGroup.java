// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:49:30 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.viewConfig;

import java.awt.Color;
import java.awt.Font;

import edu.ucar.rap.util.viewConfig.fontConfig.*;

/**
 * A group of ConfigSettings which defines the following configuration parameters
 * for contour-line display: Contour label (font, font color, font size, font style);
 * contour line color; contour minimum, maximum, and delta.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class ColorScaleCSGroup extends CSGroup
{
  public static final String COLORSCALE_CSG_ID = "csg_colorScale";

  /**
   * ConfigSetting ids for the ConfigSettings in the CSGroup
   */
  public static final String MIN_VALUE_ID    = "cs_colorScaleMinValue";
  public static final String MAX_VALUE_ID    = "cs_colorScaleMaxValue";
  public static final String USE_GRADIENT_ID = "cs_useGradient";
  // Are the ranges of each color - the span of values represented by each color - configurable?
  // Can the user explicitly define the range of each color?
  public static final String CONFIGURABLE_COLOR_RANGES = "cs_configurableColorRanges";

  public ColorScaleCSGroup()
  throws ConfigException
  {
    super();

    // Over-ride automatically-generated random id
    setName( COLORSCALE_CSG_ID );

    setLabel( "Color scale" );

    /*** Add ConfigSettings ***/

    // Minimum value
    TextConfigSetting minValueCS = new TextConfigSetting( "0",
                                                          new TextConfigRestriction( TextConfigRestriction.SCIENTIFIC_NOTATION, true ) );
    minValueCS.setLabel( "Minimum" );
    minValueCS.setId( MIN_VALUE_ID );
    addConfigSetting( minValueCS );

    // Maximum value
    TextConfigSetting maxValueCS = new TextConfigSetting( "0",
                                                          new TextConfigRestriction( TextConfigRestriction.SCIENTIFIC_NOTATION, true ) );
    maxValueCS.setLabel( "Maximum" );
    maxValueCS.setId( MAX_VALUE_ID );
    addConfigSetting( maxValueCS );

    // Use gradient
    BooleanConfigSetting useGradientCS = new BooleanConfigSetting( false );
    useGradientCS.setLabel( "Use Gradient" );
    useGradientCS.setId( USE_GRADIENT_ID );
    addConfigSetting( useGradientCS );

    // Are bin ranges configurable?
    BooleanConfigSetting configureColorRangesCS = new BooleanConfigSetting( false );
    configureColorRangesCS.setLabel( "Define color ranges" );
    configureColorRangesCS.setId( CONFIGURABLE_COLOR_RANGES );
    addConfigSetting( configureColorRangesCS );

    cacheState();
  }

  public ColorScaleCSGroup( ColorScaleCSGroup other )
  throws ConfigException
  {
    super( other );
  }

  public float getMax()
  throws ConfigException
  {
    return Float.parseFloat( getSelectedValue(MAX_VALUE_ID) );
  }

  public float getMin()
  throws ConfigException
  {
    return Float.parseFloat( getSelectedValue(MIN_VALUE_ID) );
  }

  public boolean isUsingGradient()
  throws ConfigException
  {
    return ( (BooleanConfigSetting) getConfigSetting( USE_GRADIENT_ID ) ).isSelected();
  }

  public boolean areRangesConfigurable()
  throws ConfigException
  {
    return ( (BooleanConfigSetting) getConfigSetting( CONFIGURABLE_COLOR_RANGES ) ).isSelected();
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

    // We want minValue  to be less than maxValue
    // NOTE: We already know that minValue and maxValue are not null, and are
    // doubles, because the TextConfigRestrictions set on these two specify as such.
    Double minDbl = Double.valueOf( getConfigSetting(MIN_VALUE_ID).getSelectedValue().trim() );
    Double maxDbl = Double.valueOf( getConfigSetting(MAX_VALUE_ID).getSelectedValue().trim() );
    if( minDbl.compareTo(maxDbl) > 0 )
      throw new ConfigException( "'" + getConfigSetting(MIN_VALUE_ID).getLabel() + "' value cannot be greater than '" +
                                       getConfigSetting(MAX_VALUE_ID).getLabel() + "' value" );
  }

  /**
   * Return a copy of this CSGroup
   *
   * @return a copy of this CSGroup
   */
  public Object clone()
  {
    ColorScaleCSGroup clonedGroup = null;

    try
    {
      clonedGroup = new ColorScaleCSGroup(this);
    }
    catch( ConfigException ce )
    {
      ce.printStackTrace();
    }

    return clonedGroup;
  }
}


