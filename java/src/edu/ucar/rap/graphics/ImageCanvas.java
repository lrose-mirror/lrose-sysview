// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 20:1:26 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * ImageCanvas
 *
 */
package edu.ucar.rap.graphics;

import java.awt.*;

public class ImageCanvas extends Component {

  private static final int BORDER = 2;

  private Image _image = null;

  /**
   * Creates an ImageCanvas that will do nothing, as there is nothing to draw.
   */
  public ImageCanvas() {
    super();
  }

  /**
   * Creates an ImageCanvas that will draw the specified image in its bounds.
   */
  public ImageCanvas(Image image) {
    super();

    _image = image;
    // setBackground(Color.white);
  }

  public void paint(Graphics g) {
    String graphicsName = g.toString();
    if (graphicsName.indexOf("PSGraphics") != -1) {
      return;
    }

    if (_image != null) {
      g.drawImage(_image, BORDER, BORDER, this);
    }
  }

  public void setImage(Image image) {
    _image = image;
  }

  public Dimension getPreferredSize() {
    int width = 0,
        height = 0;

    if (_image != null) {
      width = _image.getWidth(this);
      height = _image.getHeight(this);
    }

    return new Dimension(width + 2 * BORDER, height + 2 * BORDER);
  }

  public Dimension getMinimumSize() {
    return getPreferredSize();
  }
}







