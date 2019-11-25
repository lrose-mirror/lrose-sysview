// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 20:0:56 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * BorderPanel
 *
 * @author Arnaud Dumont
 *
 */
package edu.ucar.rap.graphics;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Insets;
import java.awt.Panel;

/**
 * Panel which has a border drawn all the way around it. Use in the same way
 * as a java.awt.Panel, but border color and width may be specified.
 */
public class BorderedPanel extends Panel {
  
  private Color   _borderColor = Color.black;
  private int     _borderWidth = 1;
  private boolean _draw3D      = false;

  /**
   * Default no-args constructor. Creates a panel which is drawn with a black
   * border, 1 pixel wide, and with no 3D effect.
   */
  public BorderedPanel() {
    super();
  }

  /**
   * Sets the border color for the panel. The color applies only to the "flat"
   * border. The 3D border, if enabled, is drawn with a lighter shade of the
   * given color.
   *
   * @param color  the Color with which to paint the border
   */
  public void setBorderColor(Color color) {
    _borderColor = color;
  }

  /**
   * Sets the border width for the panel. The width applies only to the "flat"
   * border, and is independent of the 3D border, if enabled.
   *
   * @param width  the Integer width of the border
   */
  public void setBorderWidth(int width) {
    _borderWidth = width;
    invalidate();
  }

  /**
   * Enables or disables whether this panel is drawn with a 3D border inside 
   * the "flat" border. If the 3D border is enabled, it is recommended that the
   * "flat" border width be set to 0 or 1.
   *
   * @param enable  a boolean, where true draws a 3D border and false does not
   */
  public void set3D(boolean enable) {
    _draw3D = enable;
  }

  /**
   * Gets the insets for this panel.
   *
   * @return the insets of the contained components from the edges of the panel
   */
  public Insets getInsets() {
    if (!_draw3D) {
      return new Insets(_borderWidth, _borderWidth, 
                        _borderWidth, _borderWidth);
    } else {
      return new Insets(_borderWidth + 1, _borderWidth + 1, 
                        _borderWidth + 1, _borderWidth + 1);
    }
  }

  /**
   * Draws the outline of the border.
   *
   * @param graphics  the Graphics context in which to render this component
   */
  public void paint(Graphics graphics) {
    Dimension size = getSize();
    
    graphics.setColor(_borderColor);
    for (int i = 0; i < _borderWidth; i++) {
      graphics.drawRect(0 + i, 0 + i, 
                        size.width - 1 - (2*i), size.height - 1 - (2*i));
    }

    if (_draw3D) {
      graphics.setColor(getBackground());
      graphics.draw3DRect(_borderWidth, _borderWidth,
                          size.width - 2 - _borderWidth, 
                          size.height - 2 - _borderWidth, true);
    }
  }
}


