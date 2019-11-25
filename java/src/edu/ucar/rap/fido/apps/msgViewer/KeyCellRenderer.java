// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:41 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  KeyCellRenderer
//
//  $Id: KeyCellRenderer.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.apps.msgViewer;

import edu.ucar.rap.fido.msg.*;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.TableCellRenderer;

/**
 *  This class renders items of type MsgKey into a JTable cell.
 */
public class KeyCellRenderer extends JLabel implements TableCellRenderer
{

  public KeyCellRenderer()
  {
    System.out.println( "Creating KeyCellRenderer" );
  }

  /**
   *  Get a component to render the MsgKey.
   */
  public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
                                                 int row, int column)
  {
    if( value == null )
    {
      setText( "Huh?" );
    }
    else if( value instanceof MsgKey )
    {
      String fieldName = MsgKeyNames.getNameFromKey( (MsgKey)value );
      setText( fieldName );
      if( fieldName.equals( "ID" ) || fieldName.equals( "COMMAND" ) )
      {
        setForeground( Color.red );
      }
      else
      {
        setForeground( Color.blue );
      }
    }
    else
    {
      setText( "Huh?" );
    }
    return this;
  }
}


