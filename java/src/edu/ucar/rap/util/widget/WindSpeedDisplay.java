// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:55:30 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.widget;

import javax.swing.JPanel;
import java.awt.Graphics;
import edu.ucar.rap.util.dataWrapper.IntegerRange;
import java.awt.Rectangle;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Font;
import java.awt.Point;
import edu.ucar.rap.util.graphics.DrawingUtils;

/**
 * A component that displays the wind speed on a dial in various units, including
 * (optionally) the range over a period
 * @author Aaron Braeckel
 *
 */

public class WindSpeedDisplay extends JPanel {
  public static final int INVALID_WIND_SPEED = Integer.MIN_VALUE;
  public static final double DEGREES_TO_RADIANS = Math.PI / 180;

  private int _currentSpeed = INVALID_WIND_SPEED;
  private IntegerRange _currentRange = null;
  private Color _rangeColor = new Color( 1.0f, 1.0f, 0.0f, 1.0f );
  private Font _axisFont = new Font( "Arial", Font.PLAIN, 12 );

  public WindSpeedDisplay() {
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
    int textWidth = fm.stringWidth( "40" ) + 1;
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
    //starting at straight down (180 degrees) move around the circle 40 degrees
    //at a time (as there are 7 drawn positions on the circle: 0...60 and one
    //non-drawn position at 180 degrees
    //start at 40 degrees past 180 because we don't want to draw anything at the first position
    //theta is the current position starting at 180 degrees (with a 0 degree origin)
    //drawn in a clockwise fashion
    for( int theta = 40,workingDegrees,curDrawnSpeed = 0; theta < 360; theta +=40,curDrawnSpeed+=10 ){
      //when drawing, 0 degrees is on the right so only add 90 instead of 180 degrees
      //workingDegrees is the adjusted theta so that it will get drawn correctly
      workingDegrees = theta + 90;
      double cosTheta = Math.cos( workingDegrees * DEGREES_TO_RADIANS );
      double sinTheta = Math.sin( workingDegrees * DEGREES_TO_RADIANS );
      int x1 = (int)Math.round( centerOfCircle.x + (1.0 * circleRadius * cosTheta ) );
      int y1 = (int)Math.round( centerOfCircle.y + (1.0 * circleRadius * sinTheta ) );
      int x2 = (int)Math.round( centerOfCircle.x + (0.9 * circleRadius * cosTheta ) );
      int y2 = (int)Math.round( centerOfCircle.y + (0.9 * circleRadius * sinTheta ) );
      //draw the marker
      DrawingUtils.drawThickLine( g, x1, y1, x2, y2, 3 );

      int textX = (int)Math.round( centerOfCircle.x + (1.05 * circleRadius * cosTheta ) );
      int textY = (int)Math.round( centerOfCircle.y + (1.05 * circleRadius * sinTheta ) );

      //move the text position around based on where we are relative to the center
      //of the circle.  the drawn strings are originated at the lower left corner
      //of the x,y, so adjust accordingly so the circle doesn't overlap with the
      //text
      if( curDrawnSpeed >= 10 && curDrawnSpeed <= 30 ){
        textX -= textWidth;
      }
      else if( curDrawnSpeed == 0 ) {
        textX -= halfTextWidth;
        textY += halfTextHeight;
      }
      else if( curDrawnSpeed == 70 ){
        textX += halfTextWidth;
        textY += halfTextHeight;
      }

      g.drawString( ""+curDrawnSpeed, textX, textY );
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
    if( _currentSpeed != INVALID_WIND_SPEED ){
      int[] xpoints = new int[3];
      int[] ypoints = new int[3];

      int theta = _currentSpeed - 90;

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
   * Set the current wind speed.  If given an invalid wind speed (less than 0)
   * then the wind speed is not shown in the display
   * @param windSpeed
   */
  public void setWindSpeed( int windSpeed ){
    _currentSpeed = windSpeed;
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

  public void setValues( int windSpeed, IntegerRange range ){
    _currentSpeed = windSpeed;
    _currentRange = range;
    repaint();
  }

  public static void main( String[] args ){
    javax.swing.JFrame frame = new javax.swing.JFrame("Wind dir test" );
    frame.setDefaultCloseOperation( javax.swing.JFrame.EXIT_ON_CLOSE );

    WindSpeedDisplay display = new WindSpeedDisplay();
    display.setWindSpeed( 30 );
    display.setValueRange( new IntegerRange( 20, 40 ) );
    frame.getContentPane().add( display );

    frame.setSize( 200, 200 );
    frame.setVisible( true );

  }
}
