// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:49:31 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.viewConfig;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;

import java.util.HashMap;
import java.util.Map;

/**
 * Defines configuration for views which draw into a screen margin
 *
 * @author      Tom Margolis
 */
public class MarginCSGroup extends CSGroup
{
  public static final String MARGIN_CSG_ID = "csg_margin";

  /**
   * left, right, top, or bottom
   */
  public static final String MARGIN_ID = "cs_marginId";

  /**
   * Min. margin size required to draw this view; '0' if view doesn't draw into margin
   */
  public static final String MIN_MARGIN_SIZE_ID = "cs_minMarginSize";

  /**
   * IDs of margins
   */
  public static final int TOP_MARGIN = 0;
  public static final int LEFT_MARGIN = 1;
  public static final int BOTTOM_MARGIN = 2;
  public static final int RIGHT_MARGIN = 3;

  public static final String TOP_MARGIN_STR = String.valueOf( TOP_MARGIN );
  public static final String LEFT_MARGIN_STR = String.valueOf( LEFT_MARGIN );
  public static final String BOTTOM_MARGIN_STR = String.valueOf( BOTTOM_MARGIN );
  public static final String RIGHT_MARGIN_STR = String.valueOf( RIGHT_MARGIN );
  private static final String[] _marginIdValues = new String[] { TOP_MARGIN_STR,
                                                                 LEFT_MARGIN_STR,
                                                                 BOTTOM_MARGIN_STR,
                                                                 RIGHT_MARGIN_STR };
  private static final String[] _marginIdDisplays = new String[] {"Top", "Left", "Bottom", "Right"};

  public MarginCSGroup()
  throws ConfigException
  {
    super();

    // Over-ride automatically-generated random id
    setName( MARGIN_CSG_ID );
    setId( MARGIN_CSG_ID );
    setLabel( "Margin" );

    /*** Add ConfigSettings ***/
    // Minimum margin size
    TextConfigSetting minMarginCS = new TextConfigSetting( "0",
                                                           new TextConfigRestriction( TextConfigRestriction.ONLY_DIGITS, true ) );
    minMarginCS.setLabel( "Min. margin size" );
    minMarginCS.setId( MIN_MARGIN_SIZE_ID );
    addConfigSetting( minMarginCS );

    // Which margin is this axis positioned in?
    // Currently not exposed in AxisConfigPanel.
    ConfigSetting marginCS = new ListConfigSetting( _marginIdValues, _marginIdDisplays,
                                                    new ListConfigRestriction(ListConfigRestriction.SINGLE_SELECT, true)
                                                  );
    marginCS.setLabel( "Margin position" );
    marginCS.setId( MARGIN_ID );
    addConfigSetting( marginCS );

    cacheState();
  }

  /**
   * Minimum margin size
   */
  public int getMinMargin( Graphics graphics ) throws ConfigException
  {
    return Integer.parseInt( getConfigSetting( MIN_MARGIN_SIZE_ID ).getSelectedValue() );
  }

  public int getWhichMargin() throws ConfigException
  {
    return Integer.parseInt( getConfigSetting( MARGIN_ID ).getSelectedValue() );
  }

  /**
   * Does the orientation of the submitted margin ID (top, left, bottom, right)
   * match our orientation?  Top and bottom match (both horizontal); left and
   * right match (both vertical).
   */
  public boolean orientationMatches( int marginId ) throws ConfigException
  {
    int diff = Math.abs( getWhichMargin() - marginId );
    return ( diff ==0 || diff == 2 );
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

  public MarginCSGroup( MarginCSGroup other )
  throws ConfigException
  {
    super( other );
  }

  /**
   * Return a copy of this CSGroup
   *
   * @return a copy of this CSGroup
   */
  public Object clone()
  {
    MarginCSGroup clonedGroup = null;

    try
    {
      clonedGroup = new MarginCSGroup(this);
    }
    catch( ConfigException ce )
    {
      ce.printStackTrace();
    }

    return clonedGroup;
  }
}


