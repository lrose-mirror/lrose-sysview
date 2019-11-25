// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:56:0 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/**
 * Created by dumont on Jan 12, 2007 
 */
package edu.ucar.rap.util.time.timecontrol;

import java.util.Date;

/**
 * Interface for classes which can provide pixel locations for times along an axis. This is useful
 * for other UI components which need to keep themselves visually aligned with times on an axis.
 */
public interface TimeAxisView {

  /**
   * Define the two possible orientations. Usually HORIZONTAL, but we sometimes need time VERTICAL.
   */
  public enum Orientation { HORIZONTAL, VERTICAL };

  /**
   * Returns the Orientation of this view, either HORIZONTAL or VERTICAL
   * @return the Orientation of this view
   */
  public Orientation getOrientation();

  /**
   * Returns the current width of this component.
   *
   * @return the current width of this component
   */
  public int getWidth();

  /**
   * Returns the current height of this component.
   *
   * @return the current height of this component
   */
  public int getHeight();

  /**
   * Gets the pixel location for the given time, as measured from the left edge of this
   * TimeAxisView component (if the Orientation is HORIZONTAL) or as measured from the top edge of
   * this TimeAxisView component (if the Orientation is VERTICAL). The pixel location includes any
   * margins/padding between the edge of the component and the start of its time axis.
   *
   * @param time  the Date for which to determine the axis pixel location
   * @return  an integer number of pixels indicating where the given time would be represented. May
   *          be negative or greater than the width of this component, if out of range.
   */
  public int getPixelForTime( Date time );

  /**
   * Gets the Date which would be represented at the given pixel location along this TimeAxisView.
   * May return null if the pixel location is not within the bounds of this TimeAxisView.
   *
   * @param pixel  the pixel location, measured from the left edge or top of this component
   * @return  the Date corresponding to that location along the axis, if available.
   */
  public Date getTimeForPixel( int pixel );

  /**
   * Gets the earliest date rendered on this TimeAxisView.
   *
   * @return the Date of the earliest time represented on this axis.
   */
  public Date getStartTime();

  /**
   * Gets the latest date rendered on this TimeAxisView.
   *
   * @return the Date of the latest time represented on this axis.
   */
  public Date getEndTime();

  /**
   * Gets the pixel location of the earliest date rendered on this TimeAxisView.
   *
   * @return the integer pixel location of the earliest time represented on this axis.
   */
  public int getStartTimePixel();

  /**
   * Gets the pixel location of the latest date rendered on this TimeAxisView.
   *
   * @return the integer pixel location of the latest time represented on this axis.
   */
  public int getEndTimePixel();

  /**
   * Adds the given TimeAxisViewListener to the list of listeners to be notified when this TimeAxisView
   * changes in any way that would require the listener to re-render itself.
   *
   * @param listener  the TimeAxisViewListener to notify when this TimeAxisView changes
   */
  public void addTimeAxisViewListener( TimeAxisViewListener listener );

  /**
   * Removes the given TimeAxisViewListener from the list of listeners to be notified when this
   * TimeAxisView changes.
   *
   * @param listener  the TimeAxisViewListener to remove
   */
  public void removeTimeAxisViewListener( TimeAxisViewListener listener );
}


