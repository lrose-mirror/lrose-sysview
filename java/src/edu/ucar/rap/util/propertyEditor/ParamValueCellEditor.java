// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:47:36 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.propertyEditor;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.text.*;
import javax.swing.*;
import javax.swing.table.*;
import javax.swing.event.*;
import javax.swing.text.*;
import edu.ucar.rap.util.log.*;

/**
 * Parameters may have custom property editors for their configurable values.
 * To enable this, we need to implement TableCellEditor and provide a way to determine
 * the desired "CellEditorComponent" for the given Parameter
 * (based on the row in the Parameter JTable).  This is achieved by having each
 * subclass of Parameter provide its own CellEditorComponent.
 * This gets glued to the Parameter JTable's value column in the class AlertView.
 */
public class ParamValueCellEditor implements TableCellEditor,
                                             IPropertyEditorListener
{
  private Vector          listenerList = new Vector();
  private Object          value;
  private IPropertyEditor editor;
  private int             row;
  private int             column;
  private ArrayList       paramInfo;
  private JTable          theTable;

  public ParamValueCellEditor( ArrayList paramInfo )
  {
     this.paramInfo = paramInfo;
  }

  public Component getTableCellEditorComponent( JTable table,
    Object value, boolean isSelected, int _row, int _column )
  {
    try
    {
      theTable = table;
      row = _row;
      column = _column;
      IParameter param = (IParameter) paramInfo.get( _row );

      Component editorComp = param.getCellEditor();
      if( editorComp instanceof IPropertyEditor )
      {
        editor = (IPropertyEditor)editorComp;
        editor.addListener( this );
        editor.addListener( param );
      }
      return editorComp;
    }
    catch( Throwable t )
    {
      Log.error( "ParamValueCellEditor.getTableCellEditorComponent( ... )", t );
      return null;
    }
  }

  public int getRow()
  {
    return row;
  }

  public int getColumn()
  {
    return column;
  }

  public void addCellEditorListener( CellEditorListener l )
  {
    listenerList.addElement( l );
  }

  public void removeCellEditorListener( CellEditorListener l )
  {
    listenerList.removeElement( l );
  }

  public void propertyChange( Object value, boolean comittingChange, int rowNumber )
  {
    this.value = value;
    theTable.setEditingRow( rowNumber );
    if( rowNumber != -1 )
    {
      for( int i = listenerList.size() -1; i >= 0; i-- )
      {
        ChangeEvent changeEvent = new ParameterPropertyChangeEvent( this, rowNumber );
        ((CellEditorListener)listenerList.elementAt( i )).editingStopped( changeEvent );
      }
    }
  }

  public void propertyChange( Object value )
  {
    propertyChange( value, false, row );
  }

  public Object getCellEditorValue()
  {
    return value;
  }

  public void setCellEditorValue( Object _value )
  {
    value = _value;
  }

  public boolean isCellEditable( EventObject anEvent )
  {
    return true;
  }

  public boolean shouldSelectCell( EventObject anEvent )
  {
    return true;
  }

  public boolean stopCellEditing( )
  {
    value = editor.getValue();
    propertyChange( "" + value, false, row );
    return true;
  }

  public void cancelCellEditing( )
  {
    // Never called.
  }
}


