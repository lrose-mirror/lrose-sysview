// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:59 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  MsgValueRenderer
//
//  $Id: MsgValueRenderer.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.apps.msgViewer;

import edu.ucar.rap.fido.msg.*;
import java.awt.Component;
import javax.swing.*;
import javax.swing.table.TableCellRenderer;

/**
 *  This class renders MsgValues into a JTable cell.
 */
public class MsgValueRenderer extends JLabel implements TableCellRenderer
{
  /**
   *  Create a new MsgValueRenderer instance.
   */
  public MsgValueRenderer()
  {
    //System.out.println( "Creating MsgValueRenderer" );
  }

  /**
   *  Get a component to render the MsgValue.
   */
  public Component getTableCellRendererComponent( JTable table, Object value, boolean isSelected, boolean hasFocus,
                                                  int row, int column)
  {
    if( value == null )
    {
      setText( "Huh?" );
    }
    else if( value instanceof MsgValue )
    {
      String valString = null;
      Object obj = ((MsgValue)value).getValue();
      if( obj instanceof String )
      {
        valString = (String)obj;
      }
      else if( obj instanceof FIDOCommand )
      {
        valString = CommandNames.getNameFromCommand( (FIDOCommand)obj );
      }
      else
      {
        valString = "Unrenderable";
      }
      setText( valString );
    }
    else
    {
      setText( "Huh? part 2" );
    }
    return this;
  }
}


