// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:0:12 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.awt;

import javax.swing.*;
import java.awt.*;
import java.awt.image.*;
import java.util.*;
import java.io.*;

/**
 * <p>Title: </p>
 * <p>Description: </p>
 * <p>Company: NCAR/RAP</p>
 * @author unascribed
 * @version $Id: Histogram.java,v 1.4 2012/09/25 16:51:55 gaydos Exp $
 */

public class Histogram extends java.awt.Canvas
{
  public static final String PLOT_TYPE_BAR          = "Plot Type Bar";
  public static final String PLOT_TYPE_LINE         = "Plot Type Line";
  public static final String PLOT_TYPE_BAR_AND_LINE = "Plot Type Bar And Line";

  public static final int DEFAULT_HEIGHT = 800;
  public static final int DEFAULT_WIDTH  = 800;

  private Vector xData;
  private Vector yData;
  private String mainTitle = "";
  private String xAxisLabel = "";
  private String yAxisLabel = "";
  private String plotType = PLOT_TYPE_BAR;
  private int    virtualWidth = DEFAULT_WIDTH;
  private int    virtualHeight = DEFAULT_HEIGHT;


  /**
   * Default constructor
   */
  public Histogram( )
  {
    xData   = new Vector();
    yData   = new Vector();
  }


  /**
   *
   * @param x
   * @param y
   */
  public void addData( Object x, Double y )
  {
    xData.addElement( x );
    yData.addElement( y );
  }


  /**
   *
   * @param mainTitle
   */
  public void setTitle( String mainTitle )
  {
    this.mainTitle = mainTitle;
  }


  /**
   *
   * @param xAxisLabel
   * @param yAxisLabel
   */
  public void setAxisLabels( String xAxisLabel, String yAxisLabel )
  {
    this.xAxisLabel = xAxisLabel;
    this.yAxisLabel = yAxisLabel;
  }


  /**
   *
   * @param plotType
   */
  public void setPlotType( String plotType )
  {
    if( !plotType.equals( PLOT_TYPE_BAR ) && !plotType.equals( PLOT_TYPE_LINE ) && !plotType.equals( PLOT_TYPE_BAR_AND_LINE ) )
    {
      return;
    }

    this.plotType = plotType;
  }


  /**
   *
   * @param g
   */
  public void paint( Graphics g )
  {
    if( g == null ) return;

    int         width            = ( getWidth() == 0 ) ? virtualWidth : getWidth();
    int         height           = ( getHeight() == 0 ) ? virtualHeight : getHeight();
    int         plotStartBottom  = height - 60;
    int         plotStartLeft    = 100;
    int         plotWidth        = width - (plotStartLeft + 60);
    int         plotHeight       = height - 120;
    int         barWidth         = (int) ( (double)plotWidth / (double)xData.size() * 0.92 );  // old value was 0.73
    int         barSpacing       = (int) ( (double)plotWidth / (double)xData.size() * 0.08 );  // old value was 0.27
    double      yScale           = ( (double)plotHeight / getMaxYData() );
    int         offCenter        = 0;
    Font        barFont          = new Font( "Monospaced", Font.PLAIN, 10 );
    FontMetrics barFontMetrics   = g.getFontMetrics( barFont );
    Font        axisFont         = new Font( "Monospaced", Font.PLAIN, 17 );
    FontMetrics axisFontMetrics  = g.getFontMetrics( axisFont );
    Font        titleFont        = new Font( "Monospaced", Font.PLAIN, 25 );
    FontMetrics titleFontMetrics = g.getFontMetrics( titleFont );
    Font        hashFont         = new Font( "Monospaced", Font.PLAIN, 12 );
    FontMetrics hashFontMetrics  = g.getFontMetrics( hashFont );
    int         lastCenterX      = 0;
    int         lastCenterY      = 0;

    g.setColor( Color.white );
    g.fillRect( 0, 0, width, height );

    g.setColor( Color.black );
    g.drawLine( plotStartLeft, plotStartBottom, plotStartLeft, plotStartBottom - plotHeight );
    g.drawLine( plotStartLeft, plotStartBottom, plotStartLeft + plotWidth, plotStartBottom );

    /* draw the labels */
    drawXAxisLabel( (Graphics2D) g, axisFont, Color.black );
    drawYAxisLabel( (Graphics2D) g, axisFont, Color.black );
    drawTitle( (Graphics2D) g, titleFont, Color.black );

    /* draw the bars */
    for( int i = 0; i < xData.size(); i++ )
    {
      String dataX   = xData.elementAt( i ).toString();
      double dataY   = ( (Double) yData.elementAt( i ) ).doubleValue();
      int    x       = plotStartLeft + ( barWidth + barSpacing ) * i + ( barSpacing / 2 );
      int    y       = (int) ( dataY * yScale );
      int    xCenter = x + ( barWidth / 2 );

      if( plotType.equals( PLOT_TYPE_BAR ) || plotType.equals( PLOT_TYPE_BAR_AND_LINE ) )
      {
        /* draw a bar */
        g.setColor( Color.lightGray );
        g.fillRect( x, plotStartBottom - y, barWidth, y );
        g.setColor( Color.black );
        g.drawRect( x, plotStartBottom - y, barWidth, y );
      }
      if( plotType.equals( PLOT_TYPE_LINE ) || plotType.equals( PLOT_TYPE_BAR_AND_LINE ) )
      {
        /* draw a line */
        if( i > 0 )
        {
          g.setColor( Color.black );
          g.drawLine( lastCenterX, plotStartBottom - lastCenterY, xCenter, plotStartBottom - y );
        }

        lastCenterX = xCenter;
        lastCenterY = y;
      }

      /* label the ordinate */
      offCenter = ( ( barWidth + barSpacing ) / 2 ) - ( barFontMetrics.stringWidth( "" + dataY ) / 2 );
      g.setColor( Color.red );
      g.setFont( barFont );
      g.drawString( "" + dataY, x - ( barSpacing / 2 ) + offCenter, plotStartBottom - y - 1 );

      /* label the x-axis */
      offCenter = ( ( barWidth + barSpacing ) / 2 ) - ( barFontMetrics.stringWidth( "" + dataX ) / 2 );
      g.setColor( Color.black );
      g.setFont( barFont );
      g.drawString( "" + dataX, x - ( barSpacing / 2 ) + offCenter, plotStartBottom + 15 );
    }

    /* draw the hash marks on the y-axis */
    g.setColor( Color.black );
    g.setFont( hashFont );
    double maxYValue = getMaxYData();
    int    maxScale  = Math.max( (int) ( maxYValue * 0.11 ) * 10, (int) maxYValue );
    int    order     = (int) Math.pow( 10, ( (int) ( Math.log( maxScale ) / Math.log( 10 ) ) ) );
    int    interval  = order / 10; //maxScale / order * 10;
    if( interval == 0 ) interval = 1;
    if( maxYValue / order >= 5 ) interval *= 3;
    for( int i = interval; i <= maxScale - interval && i <= (int) maxYValue; i += interval )
    {
      int x         = plotStartLeft;
      int y         = plotStartBottom - (int) ( i * yScale );
      int textWidth = hashFontMetrics.stringWidth( "" + i );

      g.drawLine( x, y, x - 5, y );
      g.drawString( "" + i, x - 5 - textWidth - 2, y + ( hashFontMetrics.getHeight() / 3 ) );
    }
  }


  /**
   *
   * @return
   */
  private double getMaxYData( )
  {
    double max = 0.0;

    for( int i = 0; i < yData.size(); i++ )
    {
      double d = ( (Double) yData.elementAt( i ) ).doubleValue();

      if( d > max )
      {
        max = d;
      }
    }

    return max;
  }


  /**
   *
   * @param g2
   * @param font
   * @param color
   */
  private void drawXAxisLabel( Graphics2D g2, Font font, Color color )
  {
    FontMetrics fontMetrics = g2.getFontMetrics( font );
    int         width       = ( getWidth() == 0 ) ? virtualWidth : getWidth();
    int         height      = ( getHeight() == 0 ) ? virtualHeight : getHeight();
    int         x           = ( width - fontMetrics.stringWidth( xAxisLabel ) ) / 2;
    int         y           = height - 25;

    g2.setColor( color );
    g2.setFont( font );
    g2.drawString( xAxisLabel, x, y );
  }


  /**
   *
   * @param g2
   * @param font
   * @param color
   */
  private void drawYAxisLabel( Graphics2D g2, Font font, Color color )
  {
    int         width       = ( getWidth() == 0 ) ? virtualWidth : getWidth();
    int         height      = ( getHeight() == 0 ) ? virtualHeight : getHeight();
    FontMetrics fontMetrics = g2.getFontMetrics( font );
    int         x           = height - fontMetrics.stringWidth( yAxisLabel ) / 2;
    int         y           = height - ( height / 2 ) + 25;

    g2.setColor( color );
    g2.setFont( font );
    g2.rotate( -Math.PI / 2, height / 2, height );
    g2.drawString( yAxisLabel, x, y );
    g2.rotate( Math.PI / 2, height / 2, height );
  }


  /**
   *
   * @param g2
   * @param font
   * @param color
   */
  private void drawTitle( Graphics2D g2, Font font, Color color )
  {
    int     width       = ( getWidth() == 0 ) ? virtualWidth : getWidth();
    int     height      = ( getHeight() == 0 ) ? virtualHeight : getHeight();
    boolean correctFontSize = false;
    int     fontSize = 25;

    while( ! correctFontSize )
    {
      font = new Font( "Monospaced", Font.PLAIN, fontSize );
      FontMetrics fontMetrics = g2.getFontMetrics( font );
      if( width > fontMetrics.stringWidth( mainTitle ) )
      {
        correctFontSize = true;
      }
      else
      {
        fontSize--;
      }
    }

    FontMetrics fontMetrics = g2.getFontMetrics( font );
    int         x           = ( width - fontMetrics.stringWidth( mainTitle ) ) / 2;
    int         y           = 30;

    g2.setColor( color );
    g2.setFont( font );
    g2.drawString( mainTitle, x, y );
  }
  
  /**
   * Sets the component's virtual size for subsequent rendering in a graphics context.
   *
   * @param virtualWidth   the int width of the rendered image
   * @param virtualHeight  the int height of the rendered image
   */
  public void setVirtualSize( int virtualWidth, int virtualHeight ) {
    this.virtualWidth = virtualWidth;
    this.virtualHeight = virtualHeight;
  }
  

  /**
   * Set the data for this histogram to this set of integers
   *
   * @param data The data set for this histogram
   * @param bins The number of bins in this histogram
   */
  public void setData( int[] data, double binSize )
  {
    double [] doubleData = new double[data.length];

    for (int i = 0; i < data.length; i++)
    {
      doubleData[i] = (double)data[i];
    }

    setData( doubleData, binSize );
  }


  /**
   * Set the data for this histogram to this set of doubles
   *
   * @param data The data set for this histogram
   * @param bins The number of bins in this histogram
   */
  public void setData( double[] data, double binSize )
  {
    double min      = Double.MAX_VALUE;
    double max      = Double.MIN_VALUE;
    int[]  binArray = null;
    int    bins     = 0;

    /* find the min and max values from the data set */
    for (int j = 0; j < data.length; j++)
    {
      if (data[j]  > max)
      {
        max  = data[j];
      }
      if (data[j]  < min)
      {
       min  = data[j];
      }
    }

    /* if min > max there must have been no data */
    if (min > max)
    {
      return;
    }

    /* calculate the number of bins */
    bins = (int) ( ( max - min ) / binSize ) + 1;
    binArray = new int[ bins ];

    /* munge through the data and calculate the value for each of the bins */
    for( int i = 0; i < binArray.length; i++ )
    {
      double lowerBound = min + ( i * binSize );
      double upperBound = lowerBound + binSize;
      for( int j = 0; j < data.length; j++ )
      {
        if( data[j] >= lowerBound && data[j] < upperBound )
        {
          binArray[i]++;
        }
      }
    }

    /* clear any data that was previously added to this histogram */
    clearData();

    /* add all the new data to the histogram */
    for (int i = 0; i < binArray.length; i++)
    {
      String lowerBoundString = min + ( i * binSize ) + "      ";
      String upperBoundString = min + ( i * binSize ) + binSize + "      ";
      String xLabel = "< " + upperBoundString.substring(0,4);

      addData( xLabel, new Double(binArray[i]));
    }
  }


  /**
   * Clear any data that has been added to this histogram
   */
  public void clearData()
  {
    xData.clear();
    yData.clear();
  }


  /**
   *
   * @param args
   */
  public static void main( String[] args )
  {
    JFrame    f = new JFrame( "Histogram" );
    JPanel    p = new JPanel( );
    Histogram h = new Histogram( );

    f.getContentPane().add( h );
    f.setSize( DEFAULT_WIDTH, DEFAULT_HEIGHT );
    f.setVisible( true );

    h.setTitle( "Beautiful Histogram of Random Data" );
    h.setAxisLabels( "Probability", "Frequency" );

//    double [] data = new double[] { -5, -5, -5, -5, -3, -3, -3, -3, -2, -2, -1, 0, 0, 0, 1, 1, 1, 2, 2, 3, 3, 3, 4, 4, 4, 5 };

//    double [] data = new double[] { 1, 1, 1, 1, 2, 2, 3, 4, 4, 4, 4, 5, 5, 5, 5, 5, 5, 6, 6, 6, 6, 7, 7, 8, 8, 10, 10, 10, 10, 10, 10 };

    double[] data = new double[8000];
    for (int i = 0; i < data.length; i++)
    {
      data[i] = Math.random() - 0.5;
    }

    h.setPlotType( PLOT_TYPE_BAR_AND_LINE );
    h.setData( data, 0.1 );
    // h.histogramToJPEG( "/tmp/beautiful_histogram.jpg", 1500, 1000);
    h.repaint();
  }
}


