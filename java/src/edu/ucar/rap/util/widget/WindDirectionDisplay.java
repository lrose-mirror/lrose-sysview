// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:55:44 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.widget;

import javax.swing.JPanel;
import java.awt.Graphics;
import edu.ucar.rap.util.dataWrapper.IntegerRange;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import edu.ucar.rap.util.graphics.DrawingUtils;

/**
 * A component that displays the wind direction on a dial in degrees, including
 * (optionally) the range over a period
 * @author Aaron Braeckel
 *
 */

public class WindDirectionDisplay extends JPanel {
  public static final int INVALID_WIND_DIRECTION = -1;
  public static final double DEGREES_TO_RADIANS = Math.PI / 180;

  private int _currentDirection = INVALID_WIND_DIRECTION;
  private IntegerRange _currentRange = null;
  private Color _rangeColor = new Color( 1.0f, 1.0f, 0.0f, 1.0f );
  private Font _axisFont = new Font( "Arial", Font.PLAIN, 12 );

  public WindDirectionDisplay() {
    setOpaque( false );
  }

  protected void paintComponent( Graphics g ){
    super.paintComponent( g );

    Rectangle drawingBounds = getBounds();
    if( getWidth() != getHeight() ){
      int smallest = getWidth();
      if( getHeight() < getWidth() ){
        smallest = getHeight();
      }
      drawingBounds = new Rectangle( smallest, smallest );
    }

    FontMetrics fm = g.getFontMetrics( _axisFont );
    int textWidth = fm.stringWidth( "27" ) + 1;
    int textHeight = fm.getMaxAscent() + 1;
    int halfTextWidth = textWidth / 2;
    int halfTextHeight = textHeight / 2;
    //the text size to worry about is the greater of the max height and max width
    int textSize = textWidth > textHeight ? textWidth : textHeight;
    Point centerOfCircle = new Point( (int)( 0.5 * drawingBounds.getWidth() ), (int) ( 0.5 * drawingBounds.getHeight() ) );
    int circleRadius = centerOfCircle.x - textSize;

    //draw the axis ticks and labels
    g.setColor( Color.WHITE );
    g.setFont( _axisFont );
    //360/0
    g.drawString( "36", centerOfCircle.x - halfTextWidth, ( centerOfCircle.y - circleRadius ) - 1);
    //90
    g.drawString( "09", centerOfCircle.x + circleRadius, centerOfCircle.y + halfTextHeight );
    //180
    g.drawString( "18", centerOfCircle.x - halfTextWidth, ( centerOfCircle.y + circleRadius + textHeight ) + 1);
    //270
    g.drawString( "27", 0, centerOfCircle.y + halfTextHeight );

    //draw the ticks every 30 degrees
    for( int theta = 0; theta < 360; theta+=30 ){
      int x1,y1,x2,y2;
      x1 = (int)Math.round( centerOfCircle.x + (1.0 * circleRadius * Math.cos( theta * DEGREES_TO_RADIANS ) ) );
      y1 = (int)Math.round( centerOfCircle.y + (1.0 * circleRadius * Math.sin( theta * DEGREES_TO_RADIANS ) ) );
      x2 = (int)Math.round( centerOfCircle.x + (0.9 * circleRadius * Math.cos( theta * DEGREES_TO_RADIANS ) ) );
      y2 = (int)Math.round( centerOfCircle.y + (0.9 * circleRadius * Math.sin( theta * DEGREES_TO_RADIANS ) ) );
      DrawingUtils.drawThickLine( g, x1, y1, x2, y2, 3 );
    }

    //if valid, display the range of values
    if( _currentRange != null ){
      Color oldColor = g.getColor();
      g.setColor( _rangeColor );
      //make the start arc and extent negative because for some reason the direction
      //is reversed for fillArc.  + values indicate COUNTER-clockwise, - values go clockwise
      int minArc = -((int)_currentRange.getStart() - 90);
      int arcExtent = -(int)_currentRange.getDuration();
      g.fillArc( textSize, textSize, (int)drawingBounds.getWidth() - (textSize * 2), (int)drawingBounds.getHeight() - (textSize * 2), minArc, arcExtent );
      g.setColor( oldColor );
    }

    //if valid, display the wind direction
    if( _currentDirection != INVALID_WIND_DIRECTION ){
      int[] xpoints = new int[3];
      int[] ypoints = new int[3];

      int theta = _currentDirection - 90;

      xpoints[0] = (int)Math.round( centerOfCircle.x + 1.0 * circleRadius * Math.cos( theta * DEGREES_TO_RADIANS ) );
      ypoints[0] = (int)Math.round( centerOfCircle.y + 1.0 * circleRadius * Math.sin( theta * DEGREES_TO_RADIANS ) );

      xpoints[1] = (int)Math.round( centerOfCircle.x + 0.05 * circleRadius * Math.cos( (theta + 90) * DEGREES_TO_RADIANS ) );
      ypoints[1] = (int)Math.round( centerOfCircle.y + 0.05 * circleRadius * Math.sin( (theta + 90) * DEGREES_TO_RADIANS ) );

      xpoints[2] = (int)Math.round( centerOfCircle.x + 0.05 * circleRadius * Math.cos( (theta - 90) * DEGREES_TO_RADIANS ) );
      ypoints[2] = (int)Math.round( centerOfCircle.y + 0.05 * circleRadius * Math.sin( (theta - 90) * DEGREES_TO_RADIANS ) );

      g.fillPolygon( xpoints, ypoints, 3 );
    }

    //paint the circle that is the display
    g.setColor( Color.WHITE );
    g.drawArc( textSize, textSize, (int)drawingBounds.getWidth() - (textSize * 2), (int)drawingBounds.getHeight() - (textSize * 2), 0, 360 );
    g.drawArc( textSize+1, textSize+1, ( (int)drawingBounds.getWidth() - (textSize * 2) ) -1, ( (int)drawingBounds.getHeight() - (textSize * 2) ) -1, 0, 360 );
  }

  /**
   * Set the current wind direction.  If given an invalid wind direction (greater
   * than 360 or less than 0) then the wind direction is not shown in the display
   * @param windDirection
   */
  public void setWindDirection( int windDirection ){
    _currentDirection = windDirection;
    repaint();
  }

  /**
   * Set the range of values that will be shown in the display
   * @param range
   */
  public void setValueRange( IntegerRange range ){
    _currentRange = range;
    repaint();
  }

  public void setValues( int windDirection, IntegerRange range ){
    _currentDirection = windDirection;
    _currentRange = range;
    repaint();
  }

  public static void main( String[] args ){
    javax.swing.JFrame frame = new javax.swing.JFrame("Wind dir test" );
    frame.setDefaultCloseOperation( javax.swing.JFrame.EXIT_ON_CLOSE );

    WindDirectionDisplay display = new WindDirectionDisplay();
    display.setWindDirection( 30 );
    display.setValueRange( new IntegerRange( 20, 80 ) );
    frame.getContentPane().add( display );

    frame.setSize( 200, 200 );
    frame.setVisible( true );

  }
}
