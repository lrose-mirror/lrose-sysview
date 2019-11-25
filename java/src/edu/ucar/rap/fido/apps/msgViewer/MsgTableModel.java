// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:44 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  MsgTableModel
//
//  $Id: MsgTableModel.java,v 1.5 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.apps.msgViewer;

import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.msg.*;
import java.util.*;
import javax.swing.table.*;

public class MsgTableModel extends AbstractTableModel
{
  private static final MsgKey DEFAULT_KEY = MsgKey.DATA_TYPE;
  private static final MsgValue DEFAULT_VALUE = new MsgValue( "" );
  private static final int NUM_COLUMNS = 2;
  private ArrayList msgRows = new ArrayList();

  Class [] columnClasses = { MsgKey.class, MsgValue.class };

  String [] headers = { "Key", "Value" };

  class MsgRow
  {
    MsgKey key;
    MsgValue value;

    public boolean equals( Object obj )
    {
      if( obj instanceof MsgRow )
      {
        return ((MsgRow)obj).key == key;
      }
      return false;
    }
  }

  /**
   *  Create a new table model.
   */
  public MsgTableModel( Msg m )
  {
    // first get the id
    String id = (String)m.get( Msg.KEY_ID );
    if( id != null )
    {
      addMsgRow( MsgKey.ID, id );
    }
    // Second get the command
    String command = (String)m.get( Msg.KEY_COMMAND );
    if( command != null )
    {
      addMsgRow( MsgKey.COMMAND, command );
    }

    // Add the remaining items
    Enumeration enumeration = m.keys();
    while( enumeration.hasMoreElements() )
    {
      String key = (String)enumeration.nextElement();
      if( ! key.equals( Msg.KEY_ID ) && ! key.equals( Msg.KEY_COMMAND ) )
      {
        Object value = m.get( key );
        addMsgRow( key, value );
      }
    }
  }

  /**
   *  Create a new blank table model.
   */
  public MsgTableModel()
  {
  }

  /**
   *  Clear the data.
   */
  public void clearData()
  {
    msgRows.clear();
  }

  /**
   *  Add a new blank row.
   */
  public void addMsgRow()
  {
    addMsgRow( DEFAULT_KEY, DEFAULT_VALUE );
  }

  /**
   *  Add a new row.
   */
  public void addMsgRow( String key, Object value )
  {
    MsgKey msgKey = MsgKey.getMsgKey( key );
    if( msgKey == null )
    {
      System.err.println( "ERROR - Couldn't get MsgKey for key: " + key );
      //addMsgRow( new MsgKey( key ), value );
    }
    else
    {
      addMsgRow( MsgKey.getMsgKey( key ), value );
    }
  }

  /**
   *  Add a new row.
   */
  public void addMsgRow( MsgKey key, Object value )
  {
    if( key == null )
    {
      throw new IllegalArgumentException( "Key is null" );
    }
    MsgRow mr = new MsgRow();
    mr.key = key;
    mr.value = new MsgValue( value );
    msgRows.add( mr );
  }

  /**
   *  Remove a row from the list of rows.
   */
  public void removeMsgRow( MsgKey key )
  {
    MsgRow mr = new MsgRow();
    mr.key = key;
    msgRows.remove( mr );
  }

  /**
   *  Get the number of rows.
   */
  public int getRowCount()
  {
    return msgRows.size();
  }

  /**
   *  Get the number of columns.
   */
  public int getColumnCount()
  {
    return NUM_COLUMNS;
  }

  /**
   *  Get the class for a column.
   */
  public Class getColumnClass( int col )
  {
    return columnClasses[ col ];
  }

  /**
   *  Get the header for a column.
   */
  public String getColumnName( int col )
  {
    return headers[ col ];
  }

  /**
   *  Is a cell editable?
   */
  public boolean isCellEditable( int row, int col )
  {
    if( ( col == 0 ) && ( row < 2 ) )
    {
      return false;
    }
    return true;
  }

  /**
   *  Get the value of a cell.
   */
  public Object getValueAt( int row, int col )
  {
    MsgRow mr = (MsgRow)msgRows.get( row );
    Object value = ( col == 0 ) ? (Object)mr.key : (Object)mr.value;
    return value;
  }

  /**
   *  Set the value of a cell.
   */
  public void setValueAt( Object value, int row, int col )
  {
    MsgRow mr = (MsgRow)msgRows.get( row );
    if( col == 0 )
    {
      mr.key = (MsgKey)value;
    }
    else
    {
      mr.value = (MsgValue)value;
    }
  }
}


