/*
 *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
 ** Copyright UCAR (c) 1992 - 2012
 ** University Corporation for Atmospheric Research(UCAR)
 ** National Center for Atmospheric Research(NCAR)
 ** Research Applications Laboratory(RAL)
 ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
 ** Updated 2012/3/12
 *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
 */
package edu.ucar.rap.util.swing;

import edu.ucar.rap.util.log.LoggerUtils;
import edu.ucar.rap.util.text.TextUtils;

import javax.swing.*;
import java.awt.*;

public class SwingUtils extends JPanel {
  /**
   * Show an informative JOptionPane for a thrown Throwable that shows the stack trace.  This wraps the
   * text to the specified number of characters
   * @param cause
   * @param parentComponent
   */
  public static void showErrorDialog( Throwable cause, String message, Component parentComponent, int maxCharsPerLine ){
    String totalMessage = "";
    if( message != null ){
      totalMessage = message + "\n\n";
    }
    totalMessage += LoggerUtils.getStackTraceText( cause ).toString();
    totalMessage = TextUtils.insertLineWraps( totalMessage, maxCharsPerLine );
    JOptionPane.showMessageDialog( parentComponent, totalMessage, "Error", JOptionPane.ERROR_MESSAGE );
  }

  /**
   * Show an informative JOptionPane for a thrown Throwable that shows the stack trace.  This wraps the
   * text to 100 characters
   * @param cause
   * @param parentComponent
   */
  public static void showErrorDialog( Throwable cause, String message, Component parentComponent ){
    showErrorDialog( cause, message, parentComponent, 100 );
  }


  /**
   * Revalidates all current and parent containers.
   *
   * @param container  Any container which requires re-validation and re-validation of parent containers.
   */
  public static void revalidateLayout( Container container )
    {
      container.invalidate();
      Container c = container.getParent();
      if( c == null )
      {
        container.validate();
      }
      else
      {
        // Find the top-most container to force a total re-layout - brute force.
        while( c != null )
        {
          c.invalidate();
          c.validate();
          if( c instanceof Frame )
          {
            ((Frame) c).pack();
            break;
          }
          if( c instanceof JFrame )
          {
            ((JFrame) c).pack();
            break;
          }
          if( c instanceof Dialog )
          {
            ((Dialog) c).pack();
            break;
          }
          if( c instanceof JDialog )
          {
            ((JDialog) c).pack();
            break;
          }
          c = c.getParent();
        }
      }
    }
}
