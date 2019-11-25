/*
 *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
 ** Copyright UCAR (c) 1992 - 2012
 ** University Corporation for Atmospheric Research(UCAR)
 ** National Center for Atmospheric Research(NCAR)
 ** Research Applications Laboratory(RAL)
 ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
 ** Updated 2012/3/10
 *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
 */
package edu.ucar.rap.util.widget;

import javax.swing.JMenuItem;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * A JMenuItem that stays in sync with the visibility of a Frame.  When the
 * Frame is visible, this item is enabled.  When this button is clicked and is
 * not currently activated, it makes the JFrame visible.  So the Frame visibility
 * changes this button's activated state and vice versa.
 * <p>Copyright: Copyright (c) 2004</p>
 * <p>Company: UCAR/NCAR</p>
 *
 * @author braeckel@ucar.edu
 * @version %I%, %G%
 */

public class FrameToggleMenuItem extends JMenuItem
{
  private Frame _frame = null;

  public FrameToggleMenuItem( String text, final Frame f)
  {
    super( text );
    addActionListener( new ActionListener(){
      @Override
      public void actionPerformed(ActionEvent e) {
        f.setVisible( true );
      }
    });
  }

}