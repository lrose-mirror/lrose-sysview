// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:50:16 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/**
 * Created by braeckel on Sep 1, 2008
 */
package edu.ucar.rap.util.viewConfig;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/**
 * Defines configuration of a polyline.  A polyline is any series of points that form a
 * line
 *
 * @author margolis@ucar.edu
 * @see java.awt.BasicStroke
 */
public class PlotCSGroup extends CSGroup
{
  public static final String PLOT_CSG_ID = "csg_plot";

  /**
   * ConfigSetting ids for the ConfigSettings in the CSGroup
   */
  private static final String ICON_SHAPE_ID = "cs_plotPointShape";
  private static final String FILL_SHAPE_ID = "cs_fillPlotPointShape";
  public static final String BIN_VALUES_BY_COLORSCALE_ID = "cs_binValuesByColorScale";

  // Radius of plotted points along plot lines
  private static final int DEFAULT_PLOTTED_POINT_SIZE = 7;

  public PlotCSGroup()
  throws ConfigException
  {
    super();

    // Over-ride automatically-generated random id
    setName( PLOT_CSG_ID );

    setLabel( "Plot" );

    //polyline configuration
    PolyLineCSGroup polyCSG = new PolyLineCSGroup();
    addCSGroup( polyCSG );


    /*** Add ConfigSettings ***/

    //data point icon (different shapes)
    //either 'Square' (default), 'Triangle', 'Circle'
    IconShapeConfigSetting iconShapeCS = new IconShapeConfigSetting( "Circle" );
    iconShapeCS.setId( ICON_SHAPE_ID );
    iconShapeCS.setLabel( "Plot point shape" );
    addConfigSetting( iconShapeCS );

    //fill the shape?  Default is true
    BooleanConfigSetting fillCS = new BooleanConfigSetting( true );
    fillCS.setId( FILL_SHAPE_ID );
    fillCS.setLabel( "Fill plot point shape" );
    addConfigSetting( fillCS );

    //bin the values according to this view's color scale (i.e. a step function as defined by the
    //colorscale)
    //typically this would be used with discrete rather than continuous fields (i.e. LIGHT, MOD, or
    //SEVERE turbulence instead of a continuous field)
    BooleanConfigSetting binByColorScaleCS = new BooleanConfigSetting( false );
    binByColorScaleCS.setId( BIN_VALUES_BY_COLORSCALE_ID );
    binByColorScaleCS.setLabel( "Render values according to the associated color scale bin" );
    binByColorScaleCS.setVisibility( false );
    addConfigSetting( binByColorScaleCS );

    cacheState();
  }

  public PlotCSGroup( PlotCSGroup other )
  throws ConfigException
  {
    super( other );
  }

  public boolean fillShape()
  {
    return ( (BooleanConfigSetting) getConfigSetting( FILL_SHAPE_ID ) ).isSelected();
  }

  public void setIconShape( String iconShape ){
    ( (IconShapeConfigSetting) getConfigSetting( ICON_SHAPE_ID ) ).setShape( iconShape );
  }

  public boolean binValuesByColorScale()
  {
    return ( (BooleanConfigSetting) getConfigSetting( BIN_VALUES_BY_COLORSCALE_ID ) ).isSelected();
  }

  public BufferedImage getPlotPointIcon() throws ConfigException
  {
    PolyLineCSGroup polylineCSG = (PolyLineCSGroup)getCSGroup( PolyLineCSGroup.POLYLINE_CSG_ID );
    IconShapeConfigSetting iconShapeCS = (IconShapeConfigSetting)getConfigSetting( ICON_SHAPE_ID );
    String shapeName = iconShapeCS.getSelectedValue();

    int plotImageSize = DEFAULT_PLOTTED_POINT_SIZE;
    BufferedImage plottedPointImg = new BufferedImage( plotImageSize,
                                            plotImageSize,
                                            BufferedImage.TYPE_INT_ARGB );
    Graphics2D graphics = (Graphics2D) plottedPointImg.getGraphics();

    //this try/finally is here to ensure that the graphics get disposed even if there is an exception
    //otherwise you get a fun memory leak
    try {
      graphics.setColor( polylineCSG.getLineColor() );

      //Square
      if( shapeName.equals( "Square" ) )
      {
        if( fillShape() )
          graphics.fillRect( 0, 0, plotImageSize, plotImageSize );
        else
          graphics.drawRect( 0, 0, plotImageSize, plotImageSize );
      }
      //Circle
      else if( shapeName.equals( "Circle" ) )
      {
        if( fillShape() )
          graphics.fillOval( 0, 0, plotImageSize, plotImageSize );
        else
          graphics.drawOval( 0, 0, plotImageSize, plotImageSize );
      }
      //Triangle
      else if( shapeName.equals( "Triangle" ) )
      {
        int[] xPoints = new int[3];
        int[] yPoints = new int[3];

        //lower left
        xPoints[0] = 0;
        yPoints[0] = plotImageSize;

        //lower right
        xPoints[1] = plotImageSize;
        yPoints[1] = plotImageSize;

        //upper middle
        xPoints[2] = plotImageSize / 2;
        yPoints[2] = 0;

        if( fillShape() )
          graphics.fillPolygon( xPoints, yPoints, xPoints.length );
        else
          graphics.drawPolygon( xPoints, yPoints, xPoints.length );
      }
    } finally {
      graphics.dispose();
    }

    return plottedPointImg;
  }

  /**
   * Return a copy of this CSGroup
   *
   * @return a copy of this CSGroup
   */
  public Object clone()
  {
    PlotCSGroup clonedGroup = null;

    try
    {
      clonedGroup = new PlotCSGroup(this);
    }
    catch( ConfigException ce )
    {
      ce.printStackTrace();
    }

    return clonedGroup;
  }
}


