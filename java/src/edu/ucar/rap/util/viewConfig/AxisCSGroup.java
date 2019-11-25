// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:49:51 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.viewConfig;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;

import edu.ucar.rap.util.viewConfig.fontConfig.*;

/**
 * Defines configuration of an axis on a plotted graph.
 *
 * @author      Tom Margolis
 */
public class AxisCSGroup extends CSGroup
{
  public static final String AXIS_CSG_ID = "csg_axis";

  public static int LABEL_BUFFER = 6;

  /**
   * ConfigSetting ids for the ConfigSettings in the CSGroup
   */
  public static final String AXIS_LABEL_ID = "cs_axisLabel";
  public static final String AXIS_COLOR_ID = "cs_axisColor";
  public static final String SCI_NOTATION_ID = "cs_axisSciNotation";
  public static final String TICK_INTERVAL_CNT_ID = "cs_axisTickIntervalCount";
  public static final String TICK_LABEL_MAX_CHARS_ID = "cs_axisTickLabelMaxChars";
  public static final String AXIS_FONT_CSG_ID = "csg_axisFont";

  public AxisCSGroup()
  throws ConfigException
  {
    super();

    // Over-ride automatically-generated random id
    setName( AXIS_CSG_ID );
    setId( AXIS_CSG_ID );
    setLabel( "Axis" );

    /*** Add ConfigSettings ***/

    // Scientific notation?
    BooleanConfigSetting sciNotationCS = new BooleanConfigSetting( false );
    sciNotationCS.setId( SCI_NOTATION_ID );
    sciNotationCS.setLabel( "Scientific Notation" );
    addConfigSetting( sciNotationCS );

    // Axis color: this supercedes the Font color in the FontCSGroup below
    ColorConfigSetting lineColorCS = new ColorConfigSetting();
    lineColorCS.setId( AXIS_COLOR_ID );
    lineColorCS.setLabel( "Axis Color" );
    addConfigSetting( lineColorCS );

    // Axis label - this value is set in AxisDataLayer.initCSGroup(),
    // and is not exposed in AxisConfigPanel
    TextConfigSetting axisLabelCS = new TextConfigSetting( "",
                                                           new TextConfigRestriction( TextConfigRestriction.ALL_ALLOWED, true ) );
    axisLabelCS.setLabel( "Axis label" );
    axisLabelCS.setId( AXIS_LABEL_ID );
    addConfigSetting( axisLabelCS );

    // Number of tick marks
    TextConfigSetting tickMarkCntCS = new TextConfigSetting( "10",
                                                             new TextConfigRestriction( TextConfigRestriction.ONLY_DIGITS, true ) );
    tickMarkCntCS.setLabel( "# tick intervals" );
    tickMarkCntCS.setId( TICK_INTERVAL_CNT_ID );
    addConfigSetting( tickMarkCntCS );

    // Maximum number of characters for a tick-mark label
    TextConfigSetting tickLabelMaxCharCS = new TextConfigSetting( "5",
                                                          new TextConfigRestriction( TextConfigRestriction.ONLY_DIGITS, true ) );
    tickLabelMaxCharCS.setLabel( "Max. chars on tick label" );
    tickLabelMaxCharCS.setId( TICK_LABEL_MAX_CHARS_ID );
    addConfigSetting( tickLabelMaxCharCS );

    /*** Add child groups: ***/
    // Axis label font
    // NOTE: We will ignore the Font color in this SCGroup, and just use AXIS_COLOR_ID
    FontCSGroup axisFontGroup = new FontCSGroup();
    axisFontGroup.setId( AXIS_FONT_CSG_ID );
    axisFontGroup.setName( AXIS_FONT_CSG_ID );
    axisFontGroup.setLabel( "Axis Font" );
    addCSGroup( axisFontGroup );

    // MarginCSGroup
    AxisMarginCSGroup marginCSG = new AxisMarginCSGroup();
    marginCSG.setAxisCSGroup( this );
    addCSGroup( marginCSG );

    cacheState();
  }

  public Color getAxisColor() throws ConfigException
  {
    return ( (ColorConfigSetting) getConfigSetting( AXIS_COLOR_ID ) ).getColor();
  }

  public String getAxisLabel() throws ConfigException
  {
    return getConfigSetting( AXIS_LABEL_ID ).getSelectedValue();
  }

  /**
   * Returns int[]{ width, height } of the axis label.
   *
   * @return int[]
   */
  public int[] getAxisLabelDimensions( Graphics graphics ) throws ConfigException
  {
    // Temporarily set the tick label's Font on our Graphics
    graphics.setFont( getAxisFont() );
    FontMetrics fontMetrics = graphics.getFontMetrics();

    TextConfigSetting axisLabelCS = (TextConfigSetting) getConfigSetting( AXIS_LABEL_ID );
    String axisLabel = axisLabelCS.getSelectedValue();

    int axisLabelWidth = (int) fontMetrics.stringWidth( axisLabel );
    int axisLabelHeight = (int) fontMetrics.getLineMetrics( axisLabel, graphics ).getHeight();

    return new int[] {axisLabelWidth, axisLabelHeight};
  }


  public Font getAxisFont() throws ConfigException
  {
    return ( (FontCSGroup) getCSGroup(AXIS_FONT_CSG_ID) ).getFont();
  }

  public Color getAxisFontColor() throws ConfigException
  {
    return ( (FontCSGroup) getCSGroup(AXIS_FONT_CSG_ID) ).getFontColor();
  }

  /**
   * Returns int[]{ width, height } of the tick labels.
   *
   * @return int[]
   */
  public int[] getTickLabelDimensions( Graphics graphics ) throws ConfigException
  {
    // Temporarily set the tick label's Font on our Graphics
    graphics.setFont( getAxisFont() );
    FontMetrics fontMetrics = graphics.getFontMetrics();

    // Find the length of a sample tick label for this axis
    StringBuffer sampleTickLabel = new StringBuffer();
    for( int i=0; i < getTickLabelMaxChars(); i++ )
    {
      sampleTickLabel.append( 'x' );
    }
    String sampleLabel = sampleTickLabel.toString();

    int tickLabelWidth = (int) fontMetrics.stringWidth( sampleLabel );
    int tickLabelHeight = (int) fontMetrics.getLineMetrics( sampleLabel, graphics ).getHeight();

    return new int[] {tickLabelWidth, tickLabelHeight};
  }

  public int getTickIntervalCount() throws ConfigException
  {
    return Integer.parseInt( getConfigSetting( TICK_INTERVAL_CNT_ID ).getSelectedValue() );
  }

  public int getTickLabelMaxChars() throws ConfigException
  {
    return Integer.parseInt( getConfigSetting( TICK_LABEL_MAX_CHARS_ID ).getSelectedValue() );
  }

  public boolean isScientificNotation()
  {
    return ( (BooleanConfigSetting) getConfigSetting( SCI_NOTATION_ID ) ).isSelected();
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

    if( !isScientificNotation() )
      return;

    // If Scientific Notation is enabled, the TICK_LABEL_MAX_CHARS_ID must be at least '6'.
    // This accounts for a negative sign, a decimal point, and "EN" (e.g. E7): "-2.0E7".
    if( getTickLabelMaxChars() < 6 )
      throw new ConfigException( getConfigSetting(SCI_NOTATION_ID).getLabel() +
                                 " requires " + getConfigSetting(TICK_LABEL_MAX_CHARS_ID).getLabel() +
                                 " to be at least '6'." );
  }

  public AxisCSGroup( AxisCSGroup other )
  throws ConfigException
  {
    super( other );

    AxisMarginCSGroup marginCSG = (AxisMarginCSGroup) getCSGroup( MarginCSGroup.MARGIN_CSG_ID );
    marginCSG.setAxisCSGroup( this );
  }

  /**
   * Return a copy of this CSGroup
   *
   * @return a copy of this CSGroup
   */
  public Object clone()
  {
    AxisCSGroup clonedGroup = null;

    try
    {
      clonedGroup = new AxisCSGroup(this);
    }
    catch( ConfigException ce )
    {
      ce.printStackTrace();
    }

    return clonedGroup;
  }
}


