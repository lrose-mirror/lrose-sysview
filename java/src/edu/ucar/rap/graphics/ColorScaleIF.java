// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 20:0:44 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.graphics;

import edu.ucar.rap.util.dataWrapper.DoubleRange;

import java.awt.*;

/**
 * Interface for colorscales: mappings from values to rendering Paints (Colors, Textures, and/or
 * Gradients).
 */
public interface ColorScaleIF {

  /**
   * Sets the new Paints and the Ranges over which to apply them. If both are supplied, they must be
   * of identical lengths. Either may be null, but if so, the length of the non-null Array must be
   * equal to the length of the other Array already set on this ColorScale. Fires a colorscale
   * changed event.
   *
   * @param paints  an Array of Paint objects to use in rendering each DoubleRange
   * @param ranges  an Array of DoubleRange objects over which to render using each Paint
   */
  public void rescale( Paint[] paints, DoubleRange[] ranges );

  /**
   * Return a Paint implementation to represent the data value.
   *
   * @param value  A double for the data value.
   * @return Paint A Paint object (Color, Gradient, or Texture) that represents the data value.
   */
  public Paint getPaintForValue( double value );

  /**
   * Return the number of Paints (Colors, Gradients, and/or Textures) used in this Colorscale. This
   * can be useful for ColorScale renderers who might adapt their rendering based on the complexity
   * of the ColorScale.
   *
   * @return the integer number of discrete Paints defined in this Colorscale.
   */
  public int getNumPaints();

  /**
   * Return a color to represent the data value.
   *
   * @param value double A data value.
   * @return Color A color that represents the data value.
   */
  @Deprecated
  public Color getColorForValue( double value );

  /**
   * Return the list of colors used in this color scale.
   *
   * @return Color[] An array of Color objects used in this color scale.
   */
  @Deprecated
  public Color[] getColors();

}

