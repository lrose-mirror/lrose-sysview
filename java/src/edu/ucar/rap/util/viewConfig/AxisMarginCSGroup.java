// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:49:49 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.viewConfig;

import java.awt.Graphics;

/**
 * Used by AxisCSGroup to define axis placement in a margin.
 *
 * @author      Tom Margolis
 */
  public class AxisMarginCSGroup extends MarginCSGroup
  {
    private AxisCSGroup _axisCSG;

    public AxisMarginCSGroup() throws ConfigException
    {
      super();
    }

    public AxisMarginCSGroup( AxisMarginCSGroup other )
        throws ConfigException
    {
      super( other );
    }

    public void setAxisCSGroup( AxisCSGroup axisCSG )
    {
      _axisCSG = axisCSG;
    }

    public Object clone()
    {
      AxisMarginCSGroup clonedGroup = null;

      try
      {
        clonedGroup = new AxisMarginCSGroup( this );
      }
      catch( ConfigException ce )
      {
        ce.printStackTrace();
      }

      return clonedGroup;
    }

    /**
     * Uses margin orientation (horizontal, vertical), the tick label dimensions,
     * and the axis label dimensions, to calculate the minimum margin size needed
     * to fit an axis displayed with these configurations.
     */
    public int getMinMargin( Graphics graphics ) throws ConfigException
    {
      int[] labelDims = _axisCSG.getAxisLabelDimensions( graphics );
      //int axisLabelLength = labelDims[0];
      int axisLabelHeight = labelDims[1];

      labelDims = _axisCSG.getTickLabelDimensions( graphics );
      int tickLabelLength = labelDims[0];
      int tickLabelHeight = labelDims[1];

      // Horizontal margin
      if( orientationMatches( AxisMarginCSGroup.TOP_MARGIN ) )
        return tickLabelHeight + axisLabelHeight + (2 * AxisCSGroup.LABEL_BUFFER);

      // Vertical margin: still use axis label height, since axis label will be rotated -90 degrees
      else
        return tickLabelLength + axisLabelHeight + (2 * AxisCSGroup.LABEL_BUFFER);
    }
  }


