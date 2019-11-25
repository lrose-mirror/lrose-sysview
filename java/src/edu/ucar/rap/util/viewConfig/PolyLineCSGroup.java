// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
// ** Copyright UCAR (c) 1992 - 2012
// ** University Corporation for Atmospheric Research(UCAR)
// ** National Center for Atmospheric Research(NCAR)
// ** Research Applications Laboratory(RAL)
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
// ** 2012/9/24 14:50:8
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
package edu.ucar.rap.util.viewConfig;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Stroke;
import java.util.HashMap;
import java.util.Map;

/**
 * Defines configuration of a polyline.  A polyline is any series of points that form a
 * line
 *
 * @author margolis@ucar.edu
 * @see java.awt.BasicStroke
 */
public class PolyLineCSGroup extends CSGroup
{
  public static final String POLYLINE_CSG_ID = "csg_polyline";

  /**
   * ConfigSetting ids for the ConfigSettings in the CSGroup
   */
  public static final String POLYLINE_CONNECT_POINTS_ID = "cs_polylineConnectPoints";
  public static final String POLYLINE_COLOR_ID = "cs_polylineColor";
  public static final String POLYLINE_THICKNESS_ID = "cs_polylineThickness";
  public static final String POLYLINE_PATTERN_ID = "cs_polylinePattern";
  public static final String POLYLINE_MIN_KM_SPAN_ID = "cs_polylineMinKmSpan";
  public static final String POLYLINE_MAX_KM_SPAN_ID = "cs_polylineMaxKmSpan";

  /**
   * Poly line thicknesses
   */
  private static float[] _thicknessArray = new float[] {1.f, 2.f, 3.f, 4.f, 5.f, 6.f, 7.f};
  private static final String[] _lineThicknessValues = new String[ _thicknessArray.length ];
  static
  {
    for( int i=0; i < _thicknessArray.length; i++ )
    {
      _lineThicknessValues[i] = String.valueOf( _thicknessArray[i] );
    }
  }

  /**
   * BasicStroke dash patterns
   */
  public static final float[] SOLID = null;
  public static final float[] DASH_LARGE = new float[]{ 10.f, 10.f };
  public static final float[] DASH_STANDARD = new float[]{ 6.f, 6.f };
  public static final float[] DASH_SMALL = new float[]{ 2.f, 2.f };

  public static final String SOLID_STR = "Solid";
  public static final String DASH_LARGE_STR = "Dashed, large";
  public static final String DASH_STANDARD_STR = "Dashed";
  public static final String DASH_SMALL_STR = "Dashed, small";
  private static final String[] _patternNames = new String[] { SOLID_STR,
                                                               DASH_LARGE_STR,
                                                               DASH_STANDARD_STR,
                                                               DASH_SMALL_STR };
  private static Map<String,float[]> _patternNamesToFloats = new HashMap<String,float[]>();
  static
  {
    _patternNamesToFloats.put( SOLID_STR, SOLID );
    _patternNamesToFloats.put( DASH_LARGE_STR, DASH_LARGE );
    _patternNamesToFloats.put( DASH_STANDARD_STR, DASH_STANDARD );
    _patternNamesToFloats.put( DASH_SMALL_STR, DASH_SMALL );
  }

  public PolyLineCSGroup()
  throws ConfigException
  {
    super();

    // Over-ride automatically-generated random id
    setName( POLYLINE_CSG_ID );

    setLabel( "Poly Line" );

    /*** Add ConfigSettings ***/

    // Line and point color
    ColorConfigSetting lineColorCS = new ColorConfigSetting();
    lineColorCS.setId( POLYLINE_COLOR_ID );
    lineColorCS.setLabel( "Line color:" );
    addConfigSetting( lineColorCS );

    // Connect points?
    BooleanConfigSetting connectPointsCS = new BooleanConfigSetting( true );
    connectPointsCS.setId( POLYLINE_CONNECT_POINTS_ID );
    connectPointsCS.setLabel( "Connect points:" );
    addConfigSetting( connectPointsCS );

    // Poly line thickness
    ListConfigSetting lineThicknessCS = new ListConfigSetting( _lineThicknessValues, _lineThicknessValues,
                                                               new ListConfigRestriction( ListConfigRestriction.SINGLE_SELECT, true ) );
    lineThicknessCS.setLabel( "Line width:" );
    lineThicknessCS.setId( POLYLINE_THICKNESS_ID );
    lineThicknessCS.setInitialSelectedValue( _lineThicknessValues[0] );
    addConfigSetting( lineThicknessCS );

    // Poly line patterns
    ListConfigSetting linePatternCS = new ListConfigSetting( _patternNames, _patternNames,
                                                             new ListConfigRestriction( ListConfigRestriction.SINGLE_SELECT, true ) );
    linePatternCS.setLabel( "Line pattern:" );
    linePatternCS.setId( POLYLINE_PATTERN_ID );
    linePatternCS.setInitialSelectedValue( _patternNames[0] );
    addConfigSetting( linePatternCS );

    //Min KM distance span for the polylines to be shown.  By default there is no minimum,
    //so they are shown no matter the current viewable area.  A value of 0 indicates that
    //there is no minimum
    TextConfigSetting minSpanInKmCS = new TextConfigSetting( Integer.toString( 0 ),
      new TextConfigRestriction( TextConfigRestriction.ONLY_NONNEG_DIGITS, true ) );
    minSpanInKmCS.setLabel( "Minimum distance across screen in km that lines are displayed" );
    minSpanInKmCS.setVisibility( false );
    minSpanInKmCS.setId( POLYLINE_MIN_KM_SPAN_ID );
    addConfigSetting( minSpanInKmCS );

    //Max KM distance span for the polylines to be shown.  By default there is no maximum,
    //so they are shown no matter the current viewable area.  A value of 0 indicates that
    //there is no maximum
    TextConfigSetting maxSpanInKmCS = new TextConfigSetting( Integer.toString( 0 ),
      new TextConfigRestriction( TextConfigRestriction.ONLY_NONNEG_DIGITS, true ) );
    maxSpanInKmCS.setLabel( "Maximum distance across screen in km that lines are displayed" );
    maxSpanInKmCS.setVisibility( false );
    maxSpanInKmCS.setId( POLYLINE_MAX_KM_SPAN_ID );
    addConfigSetting( maxSpanInKmCS );

    cacheState();
  }

  public boolean connectPoints()
  {
    return ( (BooleanConfigSetting) getConfigSetting( POLYLINE_CONNECT_POINTS_ID ) ).isSelected();
  }

  public Color getLineColor() throws ConfigException
  {
    return ( (ColorConfigSetting) getConfigSetting( POLYLINE_COLOR_ID ) ).getColor();
  }

  public void setLineColor( Color color )
  {
    String colorStr = color.getRed()+","+color.getGreen()+","+color.getBlue();
    getConfigSetting( POLYLINE_PATTERN_ID ).setSelectedValue( colorStr );
  }

  /**
   * Corresponds to the first argument in the java.awt.BasicStroke constructor.
   */
  public float getLineThickness() throws ConfigException
  {
    return Float.parseFloat( getConfigSetting( POLYLINE_THICKNESS_ID ).getSelectedValue() );
  }

  public void setLineThickness( float thickness ){
    getConfigSetting( POLYLINE_THICKNESS_ID ).setSelectedValue( thickness + "" );
  }

  /**
   * Returns a float[] which corresponds to the dash[] argument in the
   * java.awt.BasicStroke constructor. NOTE: rturns null if the pattern
   * is a solid line.
   */
  public float[] getLinePattern() throws ConfigException
  {
    return _patternNamesToFloats.get( getPatternName() );
  }

  public void setLinePattern( String linePattern ){
    getConfigSetting( POLYLINE_PATTERN_ID ).setSelectedValue( linePattern );
  }

  public String getPatternName() throws ConfigException
  {
    return getConfigSetting( POLYLINE_PATTERN_ID ).getSelectedValue();
  }

  /**
   * A Map where the keys are descriptive strings, and each value is a float[] which
   * corresponds to the dash[] argument in the java.awt.BasicStroke constructor.
   * NOTE: one value is null, representing a solid line pattern.
   */
  public static Map getPatterns()
  {
    return _patternNamesToFloats;
  }

  /**
   * An array of the floats corresponding to the first
   * argument in the java.awt.BasicStroke constructor.
   */
  public static float[] getThicknesses()
  {
    return _thicknessArray;
  }

  public PolyLineCSGroup( PolyLineCSGroup other )
  throws ConfigException
  {
    super( other );
  }

  /**
   * Returns true if the value for POLYLINE_MAX_KM_SPAN_ID is not zero
   * @throws ConfigException
   */
  public boolean hasMaxSpanInKm()
      throws ConfigException
  {
    return getMaxSpanInKm() != 0;
  }

  /**
   * return the maximum distance (in the x direction) that the polyline should be displayed.
   * For example, if this is set to 10000 then this polyline should not be displayed when
   * the viewable area of the screen exceeds 10000 km in the X direction
   * @throws ConfigException
   */
  public int getMaxSpanInKm()
      throws ConfigException
  {
    return Integer.parseInt( getSelectedValue( POLYLINE_MAX_KM_SPAN_ID ) );
  }

  /**
   * Returns true if the value for POLYLINE_MIN_KM_SPAN_ID is not zero
   * @throws ConfigException
   */
  public boolean hasMinSpanInKm()
      throws ConfigException
  {
    return getMinSpanInKm() != 0;
  }

  /**
   * return the minimum distance (in the x direction) that the polyline should be displayed.
   * For example, if this is set to 10000 then this polyline should not be displayed when
   * the viewable area of the screen is less than 10000 km in the X direction
   * @throws ConfigException
   */
  public int getMinSpanInKm()
      throws ConfigException
  {
    return Integer.parseInt( getSelectedValue( POLYLINE_MIN_KM_SPAN_ID ) );
  }

  /**
   * Return a copy of this CSGroup
   *
   * @return a copy of this CSGroup
   */
  public Object clone()
  {
    PolyLineCSGroup clonedGroup = null;

    try
    {
      clonedGroup = new PolyLineCSGroup(this);
    }
    catch( ConfigException ce )
    {
      ce.printStackTrace();
    }

    return clonedGroup;
  }
  public Stroke getStroke() throws ConfigException
  {
    if( null == getLinePattern() )
    {
      return new BasicStroke(getLineThickness(), BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND);
    }
    else
    {
      return new BasicStroke(getLineThickness(), BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND,
                                     1.f, getLinePattern(), 1.f);
    }
  }
}


