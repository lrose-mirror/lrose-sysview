// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
// ** Copyright UCAR (c) 1992 - 2012
// ** University Corporation for Atmospheric Research(UCAR)
// ** National Center for Atmospheric Research(NCAR)
// ** Research Applications Laboratory(RAL)
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
// ** 2012/9/24 14:49:28
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
package edu.ucar.rap.util.viewConfig;

import edu.ucar.rap.util.math.Rounding;
import edu.ucar.rap.util.viewConfig.fontConfig.FontCSGroup;

import java.awt.*;

/**
 * A group of ConfigSettings which defines the following configuration parameters
 * for contour-line display: Contour label (font, font color, font size, font style);
 * contour line color; contour minimum, maximum, and delta.
 *
 * @author      Tom Margolis
 */
public class LineContourCSGroup extends CSGroup
{
  public static final String LINE_CONTOUR_CSG_ID = "csg_lineContours";

  public static final int DEFAULT_LABEL_DENSITY_VALUE = 15;
  public static final int MIN_LABEL_DENSITY = 1;
  public static final int MAX_LABEL_DENSITY = 40;
  public static final int DEFAULT_CONTOUR_LINE_THICKNESS_VALUE = 1;

  public static final double DEFAULT_MIN_VALUE = Double.MIN_VALUE;
  public static final double DEFAULT_MAX_VALUE = Double.MAX_VALUE;
  public static final double DEFAULT_DELTA_VALUE = 1.0;
  public static final boolean DEFAULT_AUTO_DELTA_VALUE = true;

  public static final String LINE_MIN_VALUE_ID = "cs_lineContourMinValue";
  public static final String LINE_MAX_VALUE_ID = "cs_lineContourMaxValue";
  public static final String LINE_DELTA_ID = "cs_lineContourDelta";
  public static final String LINE_AUTO_DELTA_ID = "cs_lineContourAutoDelta";

  public static final String SHOWING_LABELS_ID = "cs_showingLabels";

  public static final String LINE_COLOR_ID = "cs_contourLineColor";
  public static final String CONTOUR_LINE_THICKNESS_ID = "cs_contourLineThickness";
  public static final String LABEL_DENSITY_ID = "cs_labelDensity";

  public static final String USE_COLORSCALE_BINS_AS_INTERVALS_ID = "cs_useColorScaleForLineContourIntervals";
  public static final String CONTOUR_LINE_COLOR_SCALE_ID_ID = "cs_contourLineColorScaleId";

  public LineContourCSGroup()
  throws ConfigException
  {
    super();

    // Over-ride automatically-generated random id
    setName( LineContourCSGroup.LINE_CONTOUR_CSG_ID );
    setLabel( "Contours" );

    /*** Add ConfigSettings ***/

    //id to the ColorScale to be used for the line contour intervals.  This is REQUIRED if
    //USE_COLORSCALE_BINS_AS_INTERVALS_ID is set to true
    TextConfigSetting contourLineColorScaleId = new TextConfigSetting( "",
        new TextConfigRestriction( TextConfigRestriction.ALL_ALLOWED, false ) );
    contourLineColorScaleId.setId( CONTOUR_LINE_COLOR_SCALE_ID_ID );
    contourLineColorScaleId.setLabel( "Id of the ColorScale used for line contour intervals" );
    addConfigSetting( contourLineColorScaleId );

    // Contour line thickness
    TextConfigSetting contourLineThicknessCS = new TextConfigSetting( Integer.toString( LineContourCSGroup.DEFAULT_CONTOUR_LINE_THICKNESS_VALUE ),
                                                                      new TextConfigRestriction( TextConfigRestriction.ONLY_NONNEG_DIGITS, false ) );
    contourLineThicknessCS.setLabel( "Contour Line Thickness" );
    contourLineThicknessCS.setId( LineContourCSGroup.CONTOUR_LINE_THICKNESS_ID );
    addConfigSetting( contourLineThicknessCS );

    // Use a ColorScale for rendering contours instead of the min/max/delta.  Defaults to false
    BooleanConfigSetting useColorScaleBinsAsIntervalsCS = new BooleanConfigSetting( false );
    useColorScaleBinsAsIntervalsCS.setId( USE_COLORSCALE_BINS_AS_INTERVALS_ID );
    useColorScaleBinsAsIntervalsCS.setLabel( "Use colors and intervals from ColorScale" );
    addConfigSetting( useColorScaleBinsAsIntervalsCS );

    // Line color
    ColorConfigSetting lineColorCS = new ColorConfigSetting();
    lineColorCS.setId( LineContourCSGroup.LINE_COLOR_ID );
    lineColorCS.setLabel( "Line Color" );
    addConfigSetting( lineColorCS );

    /* Show contour labels */
    BooleanConfigSetting showContourLabelsCS = new BooleanConfigSetting( true );
    showContourLabelsCS.setId( LineContourCSGroup.SHOWING_LABELS_ID );
    showContourLabelsCS.setLabel( "Show Labels" );
    addConfigSetting( showContourLabelsCS );

    /*** Add a child group: Contour label font ***/
    FontCSGroup contourLabelFontGroup = new FontCSGroup();
    contourLabelFontGroup.setLabel( "Contour Labels" );
    addCSGroup( contourLabelFontGroup );

    /* Label density */
    TextConfigSetting labelDensityCS = new TextConfigSetting( Integer.toString( LineContourCSGroup.DEFAULT_LABEL_DENSITY_VALUE ),
        new TextConfigRestriction( TextConfigRestriction.ONLY_DIGITS, false ) );
    labelDensityCS.setId( LineContourCSGroup.LABEL_DENSITY_ID );
    addConfigSetting( labelDensityCS );

    // Contour interval
    BooleanConfigSetting useAutoContourIntervalCS = new BooleanConfigSetting( DEFAULT_AUTO_DELTA_VALUE );
    useAutoContourIntervalCS.setId( LINE_AUTO_DELTA_ID );
    useAutoContourIntervalCS.setLabel( "Use automatic contour intervals" );
    addConfigSetting( useAutoContourIntervalCS );

    TextConfigSetting contourIntervalCS = new TextConfigSetting( Double.toString( LineContourCSGroup.DEFAULT_DELTA_VALUE ),
                                                                 new TextConfigRestriction( TextConfigRestriction.SCIENTIFIC_NOTATION, true ) );
    contourIntervalCS.setLabel( "Contour Interval" );
    contourIntervalCS.setId( LineContourCSGroup.LINE_DELTA_ID );
    addConfigSetting( contourIntervalCS );

    // Minimum value
    TextConfigSetting minValueCS = new TextConfigSetting( Double.toString( LineContourCSGroup.DEFAULT_MIN_VALUE ),
                                                          new TextConfigRestriction( TextConfigRestriction.SCIENTIFIC_NOTATION, true ) );
    minValueCS.setLabel( "Min. Contour Level" );
    minValueCS.setId( LineContourCSGroup.LINE_MIN_VALUE_ID );
    addConfigSetting( minValueCS );

    // Maximum value
    TextConfigSetting maxValueCS = new TextConfigSetting( Double.toString( LineContourCSGroup.DEFAULT_MAX_VALUE ),
                                                          new TextConfigRestriction( TextConfigRestriction.SCIENTIFIC_NOTATION, true ) );
    maxValueCS.setLabel( "Max. Contour Level" );
    maxValueCS.setId( LineContourCSGroup.LINE_MAX_VALUE_ID );
    addConfigSetting( maxValueCS );

    cacheState();
  }

  public LineContourCSGroup( LineContourCSGroup other )
  throws ConfigException
  {
    super( other );
  }

  public double getLineContourDelta()
  throws ConfigException
  {
    return Double.parseDouble( getSelectedValue( LineContourCSGroup.LINE_DELTA_ID ) );
  }

  public Font getFont()
  throws ConfigException
  {
    return ( (FontCSGroup) getCSGroup(FontCSGroup.FONT_CSG_ID) ).getFont();
  }

  public Color getFontColor()
  throws ConfigException
  {
    return ( (FontCSGroup) getCSGroup(FontCSGroup.FONT_CSG_ID) ).getFontColor();
  }

  public double getLineContourMax()
  throws ConfigException
  {
    return Double.parseDouble( getSelectedValue( LineContourCSGroup.LINE_MAX_VALUE_ID ) );
  }

  public double getLineContourMin()
  throws ConfigException
  {
    return Double.parseDouble( getSelectedValue( LineContourCSGroup.LINE_MIN_VALUE_ID ) );
  }

  public boolean useColorScaleBinsAsLineContourIntervals() throws ConfigException
  {
    String value    = getConfigSetting( USE_COLORSCALE_BINS_AS_INTERVALS_ID ).getSelectedValue();
    boolean boolValue;

    if( value == null )
    {
      return false;
    }

    boolValue = Boolean.parseBoolean( value );

    return boolValue;
  }

  public String getContourLineColorScaleId() throws ConfigException
  {
    return getConfigSetting( CONTOUR_LINE_COLOR_SCALE_ID_ID ).getSelectedValue();
  }

  /**
   * Calculate the position of the last relevant digit.  For instance, for a value of 0.01, the position
   * would be 2, and for a value of 235, the position would be 0, and for 1,432,600 the position would be
   * @return
   * @throws edu.ucar.rap.util.viewConfig.ConfigException
   */
  public int getLineContourMaxPrecision()
      throws ConfigException
  {
    String sigDelta = Rounding.removeInsignificantZeros( getSelectedValue( LineContourCSGroup.LINE_DELTA_ID ) );
    String sigMin = Rounding.removeInsignificantZeros( getSelectedValue( LineContourCSGroup.LINE_MIN_VALUE_ID ) );

    return Math.max( Rounding.numSignificantFigures( sigDelta ), Rounding.numSignificantFigures( sigMin ) );
  }

  public int getLabelDensity() throws ConfigException
  {
    String value    = getConfigSetting( LineContourCSGroup.LABEL_DENSITY_ID ).getSelectedValue();
    int    intValue;

    if( value == null )
    {
      return 10;
    }

    try
    {
      intValue = Integer.parseInt( value );
    }
    catch( NumberFormatException nfx )
    {
      intValue = 10;
    }

    return intValue;
  }

  public int getContourLineThickness() throws ConfigException
  {
    String value    = getConfigSetting( LineContourCSGroup.CONTOUR_LINE_THICKNESS_ID ).getSelectedValue();
    int    intValue = 1;

    if( value == null )
    {
      return intValue;
    }

    try
    {
      intValue = Integer.parseInt( value );
    }
    catch( NumberFormatException nfx )
    {
      return intValue;
    }

    return intValue;
  }

  public boolean isShowingLabels()
  {
    return ( (BooleanConfigSetting) getConfigSetting( LineContourCSGroup.SHOWING_LABELS_ID ) ).isSelected();
  }

  public Color getLineColor()
  throws ConfigException
  {
    return ( (ColorConfigSetting) getConfigSetting( LineContourCSGroup.LINE_COLOR_ID ) ).getColor();
  }

  /**
   * Validate the state of this CSGroup, all child groups, and all ConfigSettings.
   *
   * @throws edu.ucar.rap.util.viewConfig.ConfigException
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
   * @param configSettingId of ConfigSetting to validate, or null to validate all child groups
   * and all ConfigSettings.
   * @throws edu.ucar.rap.util.viewConfig.ConfigException
   */
  public void validate( String configSettingId ) throws ConfigException
  {
    // If we are validating only a single ConfigSetting,
    // skip validating the group as a whole
    if( null != configSettingId )
    {
      super.validate( configSettingId );
      return;
    }

    /****** GROUP VALIDATION FIRST ******/
    // We want minValue  to be less than maxValue
    // NOTE: We already know that minValue and maxValue are not null, and are
    // doubles, because the TextConfigRestrictions set on these two specify as such.
    Double minDbl = Double.valueOf( getConfigSetting( LineContourCSGroup.LINE_MIN_VALUE_ID ).getSelectedValue().trim() );
    Double maxDbl = Double.valueOf( getConfigSetting( LineContourCSGroup.LINE_MAX_VALUE_ID ).getSelectedValue().trim() );
    if( minDbl.compareTo(maxDbl) > 0 )
    {
      // Reset to something reasonable.
      getConfigSetting( LineContourCSGroup.LINE_DELTA_ID).setInitialSelectedValue( String.valueOf( LineContourCSGroup.DEFAULT_DELTA_VALUE ) );
      getConfigSetting( LineContourCSGroup.LINE_MIN_VALUE_ID).setInitialSelectedValue( String.valueOf( LineContourCSGroup.DEFAULT_MAX_VALUE ) );
      getConfigSetting( LineContourCSGroup.LINE_MAX_VALUE_ID).setInitialSelectedValue( String.valueOf( LineContourCSGroup.DEFAULT_MAX_VALUE ) );
    }

    Double minDbl2 = Double.valueOf( getConfigSetting( LineContourCSGroup.LINE_MIN_VALUE_ID ).getSelectedValue().trim() );
    Double maxDbl2 = Double.valueOf( getConfigSetting( LineContourCSGroup.LINE_MAX_VALUE_ID ).getSelectedValue().trim() );
    if( minDbl2.compareTo(maxDbl2) > 0 )
    {
      throw new ConfigException( "'" + getConfigSetting( LineContourCSGroup.LINE_MIN_VALUE_ID ).getLabel() + "' value cannot be greater than '" +
                                       getConfigSetting( LineContourCSGroup.LINE_MAX_VALUE_ID ).getLabel() + "' value" );
    }

    /****** VALIDATE INDIVIDUAL CONFIG SETTINGS ******/
    super.validate( configSettingId );
  }

  /**
   * Return a copy of this CSGroup
   *
   * @return a copy of this CSGroup
   */
  public Object clone()
  {
    LineContourCSGroup clonedGroup = null;

    try
    {
      clonedGroup = new LineContourCSGroup(this);
    }
    catch( ConfigException ce )
    {
      ce.printStackTrace();
    }

    return clonedGroup;
  }
}
