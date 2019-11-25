// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:50:10 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.viewConfig;

import java.awt.Color;
import java.awt.Stroke;
import java.awt.BasicStroke;

/**
 * Defines configuration of a set of range rings around a radar.
 * line
 *
 */

public class RangeRingsCSGroup extends CSGroup
{
  public static final String RANGE_RINGS_CSG_ID = "csg_range_rings";

  /**
   * ConfigSetting ids for the ConfigSettings in the CSGroup
   */

  public static final String RANGE_RINGS_COLOR_ID = "cs_rangeRingsColor";
  public static final String RANGE_RINGS_LINE_WIDTH_ID = "cs_rangeRingsLineWidth";
  public static final String RANGE_RINGS_NUM_RINGS_ID = "cs_rangeRingsNumRings";
  public static final String RANGE_RINGS_RADIUS_INCR_ID = "cs_rangeRingsRadiusIncr";
  public static final String RANGE_RINGS_DISPLAY_AZ_LINES_ID = "cs_rangeRingsDisplayAzLines";
  public static final String RANGE_RINGS_START_AZ_ID = "cs_rangeRingsStartAz";
  public static final String RANGE_RINGS_NUM_AZ_LINES_ID = "cs_rangeRingsNumAzLines";
  
  public RangeRingsCSGroup()
    throws ConfigException
  {
    super();

    // Over-ride automatically-generated random id

    setName(RANGE_RINGS_CSG_ID );

    setLabel("Range Rings");

    /*** Add ConfigSettings ***/

    // Line and text color

    ColorConfigSetting line_color_cs = new ColorConfigSetting();
    line_color_cs.setId(RANGE_RINGS_COLOR_ID);
    line_color_cs.setLabel("Line and text color:");
    addConfigSetting(line_color_cs);

    // Line width

    TextConfigSetting line_width_cs =
      new TextConfigSetting(Float.toString(1.0f),
			    new TextConfigRestriction(TextConfigRestriction.ONLY_DOUBLES,
						      true));
    line_width_cs.setId(RANGE_RINGS_LINE_WIDTH_ID);
    line_width_cs.setLabel("Line width:");
    addConfigSetting(line_width_cs);

    // Number of rings

    TextConfigSetting num_rings_cs =
      new TextConfigSetting(Integer.toString(4),
			    new TextConfigRestriction(TextConfigRestriction.ONLY_NONNEG_DIGITS,
						      true));
    num_rings_cs.setId(RANGE_RINGS_NUM_RINGS_ID);
    num_rings_cs.setLabel("Number of rings to draw:");
    addConfigSetting(num_rings_cs);
    
    // Radius increment

    TextConfigSetting radius_incr_cs =
      new TextConfigSetting(Double.toString(100.0),
			    new TextConfigRestriction(TextConfigRestriction.ONLY_DOUBLES,
						      true));
    radius_incr_cs.setId(RANGE_RINGS_RADIUS_INCR_ID);
    radius_incr_cs.setLabel("Radius increment in km:");
    addConfigSetting(radius_incr_cs);
    
    // Display azimuth lines flag

    BooleanConfigSetting display_az_lines_cs = new BooleanConfigSetting(false);
    display_az_lines_cs.setId(RANGE_RINGS_DISPLAY_AZ_LINES_ID);
    display_az_lines_cs.setLabel("Display azimuth lines:");
    addConfigSetting(display_az_lines_cs);
    
    // Start azimuth

    TextConfigSetting start_az_cs =
      new TextConfigSetting(Double.toString(45.0),
			    new TextConfigRestriction(TextConfigRestriction.ONLY_DOUBLES,
						      true));
    start_az_cs.setId(RANGE_RINGS_START_AZ_ID);
    start_az_cs.setLabel("Starting azimuth for azimuth lines in degrees (this is also the line where the range labels will appear):");
    addConfigSetting(start_az_cs);
    
    // Number of azimuth lines

    TextConfigSetting num_az_lines_cs =
      new TextConfigSetting(Integer.toString(4),
			    new TextConfigRestriction(TextConfigRestriction.ONLY_NONNEG_DIGITS,
						      true));
    num_az_lines_cs.setId(RANGE_RINGS_NUM_AZ_LINES_ID);
    num_az_lines_cs.setLabel("Number of azimuth lines to draw:");
    addConfigSetting(num_az_lines_cs);
    
    cacheState();
  }

  public Color getColor() throws ConfigException
  {
    return ((ColorConfigSetting)getConfigSetting(RANGE_RINGS_COLOR_ID)).getColor();
  }

  /**
   * Corresponds to the first argument in the java.awt.BasicStroke constructor.
   */

  public float getLineWidth() throws ConfigException
  {
    return Float.parseFloat(getSelectedValue(RANGE_RINGS_LINE_WIDTH_ID));
  }

  public Stroke getStroke() throws ConfigException
  {
    return new BasicStroke(getLineWidth(),
			   BasicStroke.CAP_BUTT,
			   BasicStroke.JOIN_ROUND);
  }

  public int getNumRings() throws ConfigException
  {
    return Integer.parseInt(getSelectedValue(RANGE_RINGS_NUM_RINGS_ID));
  }
  
  public double getRadiusIncrKm() throws ConfigException
  {
    return Double.parseDouble(getSelectedValue(RANGE_RINGS_RADIUS_INCR_ID));
  }

  public boolean displayAzLines() throws ConfigException
  {
    return ((BooleanConfigSetting)getConfigSetting(RANGE_RINGS_DISPLAY_AZ_LINES_ID)).isSelected();
  }

  public double getStartAz() throws ConfigException
  {
    return Double.parseDouble(getSelectedValue(RANGE_RINGS_START_AZ_ID));
  }

  public int getNumAzLines() throws ConfigException
  {
    return Integer.parseInt(getSelectedValue(RANGE_RINGS_NUM_AZ_LINES_ID));
  }
  
  public RangeRingsCSGroup(RangeRingsCSGroup other)
    throws ConfigException
  {
    super(other);
  }

  /**
   * Return a copy of this CSGroup
   *
   * @return a copy of this CSGroup
   */

  public Object clone()
  {
    RangeRingsCSGroup clonedGroup = null;

    try
    {
      clonedGroup = new RangeRingsCSGroup(this);
    }
    catch( ConfigException ce )
    {
      ce.printStackTrace();
    }

    return clonedGroup;
  }

}


