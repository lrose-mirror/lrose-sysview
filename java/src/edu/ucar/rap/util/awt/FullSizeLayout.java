// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:59:16 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.awt;

import java.awt.LayoutManager;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;

/**
 * The FullSize layout is a layout in which all components are laid out at the
 * full size of their Container (minus insets) at the same location.
 * @author Aaron Braeckel
 *
 */
public class FullSizeLayout implements LayoutManager {

  /**
   * Creates a full size overlapping layout
   */
  public FullSizeLayout() {
  }


  /**
   * Adds the specified component with the specified name to the layout.
   * @param name the name of the component
   * @param comp the component to be added
   */
  public void addLayoutComponent(String name, Component comp) {
  }

  /**
   * Removes the specified component from the layout.
   * @param comp the component to be removed
   */
  public void removeLayoutComponent(Component comp) {
  }

  /**
   * Determines the preferred size of the container argument using
   * this grid layout.
   * <p>
   * The preferred size of a this layout is the preferred size of the given
   * parent</p>
   * @param     parent   the container in which to do the layout
   * @return    the preferred dimensions to lay out the
   *                      subcomponents of the specified container
   */
  public Dimension preferredLayoutSize(Container parent) {
    synchronized (parent.getTreeLock()) {
      int w = 0;
      int h = 0;
      int ncomponents = parent.getComponentCount();
      Insets insets = parent.getInsets();
      for (int i = 0 ; i < ncomponents ; i++) {
        Component comp = parent.getComponent(i);
        Dimension d = comp.getPreferredSize();
        if (w < d.width) {
          w = d.width;
        }
        if (h < d.height) {
          h = d.height;
        }
      }
      return new Dimension(insets.left + insets.right + w,
                           insets.top + insets.bottom + h );
    }
  }

  /**
   * Determines the minimum size of the container argument using this
   * grid layout.
   * <p>
   * The minimum size of this layout is the minimum size of the parent container
   * @param       parent   the container in which to do the layout
   * @return      the minimum dimensions needed to lay out the
   *                      subcomponents of the specified container
   */
  public Dimension minimumLayoutSize(Container parent) {
    synchronized (parent.getTreeLock()) {
      int w = 0;
      int h = 0;
      int ncomponents = parent.getComponentCount();
      Insets insets = parent.getInsets();
      for (int i = 0 ; i < ncomponents ; i++) {
        Component comp = parent.getComponent(i);
        Dimension d = comp.getMinimumSize();
        if (w < d.width) {
          w = d.width;
        }
        if (h < d.height) {
          h = d.height;
        }
      }
      return new Dimension(insets.left + insets.right + w,
                           insets.top + insets.bottom + h );
    }
  }

  /**
   * Lays out the specified container using this layout.
   * <p>
   * This method reshapes the components in the specified target
   * container in order to satisfy the constraints of the
   * <code>FullSizeLayout</code> object.
   * <p>
   * This layout manager determines the size of individual
   * components by the size of the given parent Container.  All components in this
   * layout are given the same size and location.  The location is based on the
   * insets of this layout, and size is the maximum size possible that will fit
   * within the insets.
   *
   * @param      parent   the container in which to do the layout
   */
  public void layoutContainer(Container parent) {
    synchronized (parent.getTreeLock()) {
      Insets insets = parent.getInsets();
      int ncomponents = parent.getComponentCount();

      if (ncomponents == 0) {
        return;
      }
      int w = parent.getWidth() - (insets.left + insets.right);
      int h = parent.getHeight() - (insets.top + insets.bottom);
      int x = insets.left;
      int y = insets.top;
      //go through all the components and set their bounds to be inside the insets
      //but all overlapping over one another
      for (int i = 0; i < parent.getComponentCount() ; i++ ) {
        parent.getComponent( i ).setBounds(x, y, w, h);
      }
    }
  }
}
