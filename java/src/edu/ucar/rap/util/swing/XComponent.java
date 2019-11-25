// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:49:8 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.swing;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.FontMetrics;
import javax.swing.JLabel;

import edu.ucar.rap.util.misc.FontUtils;

/**
 * A Component that renders an X in a given Color from the upper left to lower right, and upper right to lower left
 * to form an X.  This has been used as an overlay to indicate missing or late data.
 */
public class XComponent extends JLabel{
  private static final Color TEXT_OUTLINE_COLOR = Color.WHITE;
  /**
   * The text that is rendered at the center of the component when an X is displayed
   */
  private String _displayedText = null;
  /**
   * The ratio of component width to line width.  For example, if the component is 100 pixels wide and the line width
   * ratio is 0.1, then the rendered X would have lines 10 pixels wide
   *
   * This is a value > 0.0 and < 1.0
   */
  private float _lineWidthRatio = .01f;

  public XComponent() {
  }

  public XComponent( Color fgColor ){
    setForeground( fgColor );
  }

  public XComponent( Color fgColor, float lineWidthRatio ){
    this( fgColor );
    setLineWidthRatio( lineWidthRatio );
  }

  public XComponent( Color fgColor, float lineWidthRatio, String displayedText ){
    this( fgColor, lineWidthRatio );
    _displayedText = displayedText;
  }

  public boolean equals(Object obj) {
    if (obj instanceof XComponent ) {
      XComponent effect = (XComponent) obj;
      if (effect.getForeground().equals(getForeground())) {
        if (Math.abs( effect.getLineWidthRatio() - getLineWidthRatio() ) < 0.1 ) {
          return true;
        }
      }
    }
    return false;
  }

  public int hashCode()
  {
    return toString().hashCode();
  }

  public String toString()
  {
    return "XComponent: "+getForeground()+": "+_lineWidthRatio;
  }

  public float getLineWidthRatio() {
    return _lineWidthRatio;
  }

  /**
   * Draws an X, stretched across to the corners of the component, in the current
   * _color and with the current _lineWidthRatio.
   * @param g the Graphics to use to render
   */
  public void paintComponent(Graphics g) {
    //clear the drawing area by calling super class constructor
    super.paintComponent(g);

    Graphics2D graphics = (Graphics2D)g;
    int width = (int)getSize().getWidth();
    int height = (int)getSize().getHeight();
//    System.out.println( "Drawing X with size "+size);
    graphics.setColor(getForeground());
    float lineWidth = getLineWidthRatio() * width;
    if( lineWidth < 1.0 ){
      lineWidth = 1.0f;
    }
    graphics.setStroke(
      new BasicStroke(
        lineWidth,
        BasicStroke.CAP_ROUND,
        BasicStroke.JOIN_ROUND));
    graphics.drawLine( 0, 0, width, height );
    graphics.drawLine( 0, height, width, 0 );


    //render the text, if needed
    if( _displayedText != null ){
      //pick a font size that would fill less than 1/3 of the width and half the height
      graphics.setFont( FontUtils.getFontForSize( getFont(), graphics, width / 3, height / 2, _displayedText.length(), _displayedText ) );
//      DrawingUtils.drawCenteredText( graphics, width, (int)Math.round( height * 0.9f ), _displayedText );

      FontMetrics metrics = g.getFontMetrics(  );
      int textWidth = metrics.stringWidth( _displayedText );
      int textHeight = Math.round( metrics.getAscent() * 0.75f );

      int x = ( width - textWidth ) / 2;
      int y = (height + textHeight ) / 2;
      graphics.setColor( TEXT_OUTLINE_COLOR );
//      graphics.draw(shape);
      graphics.drawString(  _displayedText, x - 2, y - 2 );
      graphics.drawString(  _displayedText, x + 2, y - 2 );
      graphics.drawString(  _displayedText, x - 2, y + 2 );
      graphics.drawString(  _displayedText, x + 2, y + 2 );

      graphics.setColor( getForeground() );
      graphics.drawString( _displayedText, x, y );
    }
  }

  /**
   * Sets the width of the line used to draw the X.
   * @param ratio  a float indicating the width of the line
   */
  public void setLineWidthRatio(float ratio) {
    if( ratio > 1.00 ||
        ratio < 0.0 ){
      throw new IllegalArgumentException(
          "Line width ratio must be between 0 and 1" );
    }
    _lineWidthRatio = ratio;
  }
}


