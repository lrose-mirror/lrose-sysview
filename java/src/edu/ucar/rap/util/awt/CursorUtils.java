// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:59:35 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.awt;

import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.net.URL;

/**
 * Utilities for generating custom Cursors.
 *
 * @author Arnaud Dumont
 */
public class CursorUtils {

  /**
   * Creates and returns a custom cursor from the given image resource.
   *
   * @param component the Component for which this Cursor will be used. Needed
   *                  as an image observer for the loading of the image.
   * @param resource  a URL to an image resource which will be the cursor
   * @param hotSpot   the Point at which the cursor will focus. Must be less than
   *                  the Cursor image's width and height.
   * @param name      the String to assign as the name of this Cursor. May be null
   * @return a new custom Cursor, or null, if the image resource was invalid
   */
  public static Cursor getCustomCursor( Component component, URL resource,
      Point hotSpot, String name )
  {
    Image image = ImageUtilities.downloadImageFromRes( component, resource );
    return getCustomCursor( component, image, hotSpot, name );
  }

  public static Cursor getCustomCursor( Component component, Image image,
      Point hotSpot, String name )
  {
    Cursor customCursor = null;
    int cursorImageWidth = image.getWidth( component );
    int cursorImageHeight = image.getHeight( component );
    Dimension bestSize = Toolkit.getDefaultToolkit().getBestCursorSize(
        cursorImageWidth, cursorImageHeight);
    if( !(bestSize.getWidth() == 0 || bestSize.getHeight() == 0) ) {
      BufferedImage scaledCursorImage = new BufferedImage(
          (int) (bestSize.getWidth()), (int) (bestSize.getHeight()),
          BufferedImage.TYPE_INT_ARGB);
      Graphics scaledImageGraphics = null;
      try {
        scaledImageGraphics = scaledCursorImage.getGraphics();
        int horizOffset = (int) ((bestSize.getWidth() - cursorImageWidth) / 2);
        int vertOffset = (int) ((bestSize.getHeight() - cursorImageHeight) / 2);
        scaledImageGraphics.drawImage( image, horizOffset, vertOffset,
            component );
        hotSpot.translate(horizOffset, vertOffset);
        customCursor = Toolkit.getDefaultToolkit().createCustomCursor(
            scaledCursorImage, hotSpot, name );
      } finally {
        if( scaledImageGraphics != null ) {
          scaledImageGraphics.dispose();
          scaledImageGraphics = null;
        }
      }
    }
    return customCursor;
  }

}
