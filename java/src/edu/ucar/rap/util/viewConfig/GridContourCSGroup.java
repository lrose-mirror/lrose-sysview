// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:49:52 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.viewConfig;

import java.awt.Color;
import java.awt.Font;

import edu.ucar.rap.util.math.Rounding;
import edu.ucar.rap.util.viewConfig.fontConfig.FontCSGroup;

/**
 * A group of ConfigSettings which defines the following configuration parameters
 * for contoured grid rendering.  This is equivalent to the "cont" type of rendering done
 * by CIDD
 *
 * @author      Aaron Braeckel
 */
public class GridContourCSGroup extends CSGroup
{
  public static final String GRID_CONTOUR_CSG_ID = "csg_gridContours";

  /**
   * The threshhold of cells to be rendered at which the MdvGridRenderer is used instead
   * of filled contour rendering.  So, for example, if this was set at 75000 then all grids
   * whose nx * ny was less than that number would be rendered as contours.  Any grids
   * whose size exceeded that threshold would be rendered as a "normal" grid.  This is a
   * performance optimization, as filled contour rendering is very slow with large grids.
   * Values of 0 indicate that there is no threshold, and that this grid will always be
   * rendered as contours
   */
  public static final String FILLED_CONTOUR_CELL_THRESHOLD_ID = "cs_gridContourCellThreshold";

  public static final String USE_COLORSCALE_BINS_AS_INTERVALS_ID = "cs_useColorScaleBinsAsGridContourIntervals";

  public static final String GRID_CONTOUR_MIN_VALUE_ID = "cs_gridContourMinValue";
  public static final String GRID_CONTOUR_MAX_VALUE_ID = "cs_gridContourMaxValue";
  public static final String GRID_CONTOUR_DELTA_ID = "cs_gridContourDelta";
  public static final double DEFAULT_MIN_VALUE = 0.0;
  public static final double DEFAULT_MAX_VALUE = 10.0;
  public static final double DEFAULT_DELTA_VALUE = 1.0;

  public GridContourCSGroup()
  throws ConfigException
  {
    super();

    // Over-ride automatically-generated random id
    setName( GRID_CONTOUR_CSG_ID );
    setLabel( "Contours" );

    //FILLED_CONTOUR_CELL_THRESHOLD - the number of cells after which we will start
    //using gridded rendering.  If the number of cells for the rendered layer is LESS
    //than this number, normal filled contouring is used.  If it is greater than this
    //number, normal gridded cell rendering is used
    //if 0 is set, no thresholding is done
    TextConfigSetting filledContourCellThreshold = new TextConfigSetting( Integer.toString( 0 ),
          new TextConfigRestriction( TextConfigRestriction.ONLY_NONNEG_DIGITS, false ) );
    filledContourCellThreshold.setLabel( "Filled contour cell threshold" );
    filledContourCellThreshold.setId( FILLED_CONTOUR_CELL_THRESHOLD_ID );
    addConfigSetting( filledContourCellThreshold );

    // Use the DataLayerView's ColorScale for rendering contours instead of the
    //min/max/delta.  Defaults to true
    BooleanConfigSetting useColorScaleBinsAsIntervalsCS = new BooleanConfigSetting( true );
    useColorScaleBinsAsIntervalsCS.setId( USE_COLORSCALE_BINS_AS_INTERVALS_ID );
    useColorScaleBinsAsIntervalsCS.setLabel( "Use layer's color scale intervals" );
    addConfigSetting( useColorScaleBinsAsIntervalsCS );

    // Contour interval
    TextConfigSetting contourIntervalCS = new TextConfigSetting( Double.toString( GridContourCSGroup.DEFAULT_DELTA_VALUE ),
                                                                 new TextConfigRestriction( TextConfigRestriction.SCIENTIFIC_NOTATION, true ) );
    contourIntervalCS.setLabel( "Contour Interval" );
    contourIntervalCS.setId( GridContourCSGroup.GRID_CONTOUR_DELTA_ID );
    addConfigSetting( contourIntervalCS );

    // Minimum value
    TextConfigSetting minValueCS = new TextConfigSetting( Double.toString( GridContourCSGroup.DEFAULT_MIN_VALUE ),
                                                          new TextConfigRestriction( TextConfigRestriction.SCIENTIFIC_NOTATION, true ) );
    minValueCS.setLabel( "Min. Contour Level" );
    minValueCS.setId( GridContourCSGroup.GRID_CONTOUR_MIN_VALUE_ID );
    addConfigSetting( minValueCS );

    // Maximum value
    TextConfigSetting maxValueCS = new TextConfigSetting( Double.toString( GridContourCSGroup.DEFAULT_MAX_VALUE ),
                                                          new TextConfigRestriction( TextConfigRestriction.SCIENTIFIC_NOTATION, true ) );
    maxValueCS.setLabel( "Max. Contour Level" );
    maxValueCS.setId( GridContourCSGroup.GRID_CONTOUR_MAX_VALUE_ID );
    addConfigSetting( maxValueCS );

    cacheState();
  }

  public GridContourCSGroup( GridContourCSGroup other )
  throws ConfigException
  {
    super( other );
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

  public int getGridContourCellThreshold()
  throws ConfigException
  {
    return Integer.parseInt( getSelectedValue( FILLED_CONTOUR_CELL_THRESHOLD_ID ) );
  }

  public boolean useColorScaleBinsAsGridContourIntervals() throws ConfigException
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

  public double getGridContourDelta()
  throws ConfigException
  {
    return Double.parseDouble( getSelectedValue( GridContourCSGroup.GRID_CONTOUR_DELTA_ID ) );
  }

  public double getGridContourMax()
  throws ConfigException
  {
    return Double.parseDouble( getSelectedValue( GridContourCSGroup.GRID_CONTOUR_MAX_VALUE_ID ) );
  }

  public double getGridContourMin()
  throws ConfigException
  {
    return Double.parseDouble( getSelectedValue( GridContourCSGroup.GRID_CONTOUR_MIN_VALUE_ID ) );
  }

  /**
   * Calculate the maximum number of relevant digits entered by the user of the
   * interval (delta) and the minimum value
   * @return
   * @throws ConfigException
   */
  public int getMaxPrecision()
      throws ConfigException
  {
    String sigDelta = Rounding.removeInsignificantZeros( getSelectedValue( GridContourCSGroup.GRID_CONTOUR_DELTA_ID ) );
    String sigMin = Rounding.removeInsignificantZeros( getSelectedValue( GridContourCSGroup.GRID_CONTOUR_MIN_VALUE_ID ) );

    return Math.max( Rounding.numSignificantFigures( sigDelta ), Rounding.numSignificantFigures( sigMin ) );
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
   * @param configSettingId of ConfigSetting to validate, or null to validate all child groups
   * and all ConfigSettings.
   * @throws ConfigException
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
    Double minDbl = Double.valueOf( getConfigSetting( GridContourCSGroup.GRID_CONTOUR_MIN_VALUE_ID ).getSelectedValue().trim() );
    Double maxDbl = Double.valueOf( getConfigSetting( GridContourCSGroup.GRID_CONTOUR_MAX_VALUE_ID ).getSelectedValue().trim() );
    if( minDbl.compareTo(maxDbl) > 0 )
    {
      // Reset to something reasonable.
      getConfigSetting( GridContourCSGroup.GRID_CONTOUR_DELTA_ID).setInitialSelectedValue( String.valueOf( GridContourCSGroup.DEFAULT_DELTA_VALUE ) );
      getConfigSetting( GridContourCSGroup.GRID_CONTOUR_MIN_VALUE_ID).setInitialSelectedValue( String.valueOf( GridContourCSGroup.DEFAULT_MAX_VALUE ) );
      getConfigSetting( GridContourCSGroup.GRID_CONTOUR_MAX_VALUE_ID).setInitialSelectedValue( String.valueOf( GridContourCSGroup.DEFAULT_MAX_VALUE ) );
    }

    Double minDbl2 = Double.valueOf( getConfigSetting( GridContourCSGroup.GRID_CONTOUR_MIN_VALUE_ID ).getSelectedValue().trim() );
    Double maxDbl2 = Double.valueOf( getConfigSetting( GridContourCSGroup.GRID_CONTOUR_MAX_VALUE_ID ).getSelectedValue().trim() );
    if( minDbl2.compareTo(maxDbl2) > 0 )
    {
      throw new ConfigException( "'" + getConfigSetting( GridContourCSGroup.GRID_CONTOUR_MIN_VALUE_ID ).getLabel() + "' value cannot be greater than '" +
                                       getConfigSetting( GridContourCSGroup.GRID_CONTOUR_MAX_VALUE_ID ).getLabel() + "' value" );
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
    GridContourCSGroup clonedGroupGrid = null;

    try
    {
      clonedGroupGrid = new GridContourCSGroup(this);
    }
    catch( ConfigException ce )
    {
      ce.printStackTrace();
    }

    return clonedGroupGrid;
  }
}


