// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:40 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  KeyCellEditor
//
//  $Id: KeyCellEditor.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.apps.msgViewer;

import edu.ucar.rap.fido.msg.*;
import java.awt.*;
import java.lang.reflect.*;
import javax.swing.*;
import java.util.*;
import javax.swing.event.*;
import javax.swing.table.*;

/**
 *  Edits the KEY column for the message table.
 */
public class KeyCellEditor implements TableCellEditor
{
  /** Prefix that FIDOMsgConst keys start with. */
  //private static final String KEY_PREFIX = "KEY_";


  private transient JComboBox combo;
  private transient ArrayList listeners;

  public KeyCellEditor()
  {
    listeners = new ArrayList();
  }

  public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column)
  {
    String selected = MsgKeyNames.getNameFromKey( (MsgKey)value );
    if( selected != null )
    {
      String [] msgKeys = MsgKeyNames.getMsgKeyNames();
      combo = new JComboBox( msgKeys );
      combo.setSelectedItem( selected );
    }
    return combo;
  }

  public Object getCellEditorValue()
  {
    String currentValue = (String)combo.getSelectedItem();
    MsgKey key = MsgKeyNames.getKeyFromName( currentValue );
    return key;
  }

  public boolean isCellEditable(EventObject anEvent)
  {
    return true;
  }

  public boolean shouldSelectCell(EventObject anEvent)
  {
    return true;
  }

  public boolean stopCellEditing()
  {
    fireEditingStopped();
    return true;
  }

  public void cancelCellEditing()
  {
    fireEditingCanceled();
  }

  public void addCellEditorListener(CellEditorListener l)
  {
    listeners.add( l );
  }

  public void removeCellEditorListener(CellEditorListener l)
  {
    listeners.remove( l );
  }

  private void fireEditingCanceled()
  {
    for( int i = 0; i < listeners.size(); i++ )
    {
      ( (CellEditorListener)listeners.get( i ) ).editingCanceled( new ChangeEvent( this ) );
    }
  }

  private void fireEditingStopped()
  {
    for( int i = 0; i < listeners.size(); i++ )
    {
      ( (CellEditorListener)listeners.get( i ) ).editingStopped( new ChangeEvent( this ) );
    }
  }
}


