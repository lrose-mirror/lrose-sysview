// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:47 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  MsgValueEditor
//
//  $Id: MsgValueEditor.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.apps.msgViewer;

import edu.ucar.rap.fido.msg.*;
import java.awt.Component;
import java.util.*;
import javax.swing.*;
import java.util.EventObject;
import javax.swing.event.*;
import javax.swing.table.TableCellEditor;

/**
 *  This class implements TableCellEditor for a MsgValue
 *  in a JTable cell.
 */
public class MsgValueEditor implements TableCellEditor
{
  /** The list of CellEditorListeners registered to this editor. */
  private ArrayList listeners = new ArrayList();

  /** The original value stored in the MsgValue. */
  Object originalObject;

  /** The component returned by getTableCellEditorComponent. */
  Component component;

  /**  Create a new MsgValueEditor instance. */
  public MsgValueEditor()
  {
    //System.out.println( "Creating MsgValueEditor" );
  }

  /**  Set the original value. */
  public void setOriginalObject( Object obj )
  {
    this.originalObject = obj;
  }

  /**  Get a component suitable for editing the value contained in the cell. */
  public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int col )
  {
    Object obj = ((MsgValue)value).getValue();
    setOriginalObject( obj );
    //
    //  This class handles editing of all differed types of data that can be entered
    //  into the value field.  So check the class of the value to see which
    //  editor to invoke.
    //
    if( obj instanceof FIDOCommand )
    {
      String [] commandNames = CommandNames.getCommandNames();
      component = new JComboBox( commandNames );
      String selected = CommandNames.getNameFromCommand( (FIDOCommand)obj );
      ((JComboBox)component).setSelectedItem( selected );
    }
    else if( obj instanceof String )
    {
      component = new JTextField();
      ((JTextField)component).setText( (String)obj );
    }
    table.setRowSelectionInterval( row, row );
    table.setColumnSelectionInterval( col, col );

    return component;
  }

  /**
   *  Get the value after editing.
   */
  public Object getCellEditorValue()
  {
    Object value = null;
    if( originalObject instanceof String )
    {
      JTextField tf = (JTextField)component;
      value = tf.getText();
    }
    else if( originalObject instanceof FIDOCommand )
    {
      JComboBox jcb = (JComboBox)component;
      String selected = (String)jcb.getSelectedItem();
      value = CommandNames.getCommandFromName( selected );
    }

    Object retValue = new MsgValue( value );
    //System.out.println( "Returning: " + retValue );
    return retValue;
  }

  /**
   *  Return true if this cell is editable.
   */
  public boolean isCellEditable( EventObject anEvent )
  {
    return true;
  }

  /**
   *  Return true if this cell should be selected when editing.
   */
  public boolean shouldSelectCell( EventObject anEvent )
  {
    return true;
  }

  /**
   *  Stop editing the cell.
   */
  public boolean stopCellEditing()
  {
    fireEditingStopped();
    return true;
  }

  /**
   *  Cancel editing.
   */
  public void cancelCellEditing()
  {
    fireEditingCanceled();
  }

  /**
   *  Add a CellEditorListener to this editor.
   */
  public void addCellEditorListener( CellEditorListener l )
  {
    listeners.add( l );
  }

  /**
   *  Remove a CellEditorListener from this editor.
   */
  public void removeCellEditorListener( CellEditorListener l )
  {
    listeners.remove( l );
  }

  /**
   *  Tell all of the listeners that editing was canceled.
   */
  private void fireEditingCanceled()
  {
    for( int i = 0; i < listeners.size(); i++ )
    {
      ( (CellEditorListener)listeners.get( i ) ).editingCanceled( new ChangeEvent( this ) );
    }
  }

  /**
   *  Tell all of the listeners that editing has stopped.
   */
  private void fireEditingStopped()
  {
    for( int i = 0; i < listeners.size(); i++ )
    {
      ( (CellEditorListener)listeners.get( i ) ).editingStopped( new ChangeEvent( this ) );
    }
  }

}


