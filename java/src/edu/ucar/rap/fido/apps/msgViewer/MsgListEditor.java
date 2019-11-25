// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:48 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  MsgListEditor
//
//  $Id: MsgListEditor.java,v 1.4 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.apps.msgViewer;

import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.msg.*;
import java.awt.*;
import javax.swing.*;

/**
 *  This class implements a message editor.
 */
public class MsgListEditor extends JPanel
{
  /** Prefix that FIDOMsgConst keys start with. */
  private static final String KEY_PREFIX = "KEY_";
  /** Label for the message name. */
  //private static final String LABEL_MESSAGE_NAME = "Message Name:";
  /** Length of the message name text field. */
  private static final int MESSAGE_NAME_LENGTH = 20;
  /** The default KEY_COMMAND for new messages. */
  //private static final FIDOCommand DEFAULT_COMMAND = FIDOCommand.LOGIN;
  //private static final MsgKey DEFAULT_KEY = MsgKey.COMMAND;
  private static final String DEFAULT_COMMAND_STRING = FIDOCommand.COMMAND_LOGIN;

  /** The editor toolbar. */
  private JToolBar toolbar;
  /** The message editing table. */
  private JTable msgTable;
  /** The message editing table model. */
  private MsgTableModel tableModel;
  /** The message name field. */
  //private JTextField txtMsgName;
  /** The message chooser. */
  private JComboBox msgChooser;
  /** Used to create unique default message names. */
  private int msgNum = 1;
  /** The message list. */
  private MsgList msgList;
  /** The current message name. */
  private String currentMsgName;
  /** The combo box message chooser. */
  private JComboBox msgCombo;
  /** The current message index. */
  private int currentIndex = -1;

  /**
   *  Create a new MsgListEditor instance.
   */
  public MsgListEditor( MsgList list )
  {
    //this.msgList = msgList;

    setBackground( Color.white );
    setLayout( new BorderLayout() );

    JPanel mainPanel = new JPanel( new BorderLayout() );
    //JPanel namePanel = new JPanel( new FlowLayout() );
    //JLabel label = new JLabel( LABEL_MESSAGE_NAME, JLabel.RIGHT );
    //namePanel.add( label );
    //txtMsgName = new JTextField();
    //txtMsgName.setColumns( MESSAGE_NAME_LENGTH );
    //txtMsgName.setEditable( false );

    //namePanel.add( txtMsgName );
    //mainPanel.add( namePanel, BorderLayout.NORTH );

    toolbar = makeToolbar();
    add( toolbar, BorderLayout.NORTH );

    msgTable = makeTable();
    JScrollPane jsp = new JScrollPane( msgTable );
    mainPanel.add( jsp, BorderLayout.CENTER );
    add( mainPanel, BorderLayout.CENTER );

    setMsgList( list );
  }

  /**
   *  Default constructor, creates a new editor with
   *  one empty message in the list.
   */
  public MsgListEditor()
  {
    this( new MsgList() );
  }

  /**
   *  Make the toolbar.
   */
  private JToolBar makeToolbar()
  {
    ViewerToolBar toolbar = new ViewerToolBar();

    toolbar.addButton( MsgViewerCommand.MESSAGE_NEW );
    toolbar.addSeparator();
    toolbar.addButton( MsgViewerCommand.MESSAGE_PREVIOUS );
    toolbar.addButton( MsgViewerCommand.MESSAGE_NEXT );
    msgChooser = new JComboBox();
    toolbar.addSeparator();
    toolbar.addButton( MsgViewerCommand.MESSAGE_UP );
    toolbar.addButton( MsgViewerCommand.MESSAGE_DOWN );
    toolbar.addSeparator();
    toolbar.addButton( MsgViewerCommand.MESSAGE_NEW_ROW );
    toolbar.addSeparator();
    msgCombo = toolbar.addComboBox( MsgViewerCommand.MESSAGE_CHANGE );

    return toolbar;
  }

  /**
   *  Make the table.
   */
  private JTable makeTable()
  {
    tableModel = new MsgTableModel();
    msgTable = new JTable( tableModel );
    msgTable.setDefaultEditor( MsgKey.class, new KeyCellEditor() );
    msgTable.setDefaultRenderer( MsgKey.class, new KeyCellRenderer() );
    msgTable.setDefaultEditor( MsgValue.class, new MsgValueEditor() );
    msgTable.setDefaultRenderer( MsgValue.class, new MsgValueRenderer() );

    // Increase row height
    int height = msgTable.getRowHeight();
    height = height + ( 2 * ( height / 3 ) );
    msgTable.setRowHeight( height );

    return msgTable;
  }

  /**
   *  Sets up the table for a msg.
   */
  public void setMessageTable( Msg m )
  {
    MsgTableModel model = new MsgTableModel( m );
    msgTable.setModel( model );
  }

  /**
   *  Select a message.
   */
  public void selectMsg( String msgName )
  {
    Msg m = msgList.getMsg( msgName );
    if( m == null )
    {
      System.err.println( "ERROR - Couldn't locate message: " + msgName );
    }
    int index = msgList.indexOf( msgName );
    if( index == -1 )
    {
      System.err.println( "ERROR - Couldn't get index for message: " + msgName );
    }
    currentIndex = index;
    currentMsgName = msgName;

    setMessageTable( m );
  }

  /**
   *  Create a new message and add it to the message list.
   */
  public void newMessage()
  {
    String name = "Message " + msgNum++;
    Msg m = new Msg( name, DEFAULT_COMMAND_STRING );
    int numMessages = msgList.size();
    currentMsgName = name;
    currentIndex = numMessages;
    msgList.addMsg( name, m );
    msgCombo.addItem( name );
    msgCombo.setSelectedItem( name );
    //txtMsgName.setText( name );

    setMessageTable( m );
  }

  /**
   *  Add a new row to the table.
   */
  public void addNewRow()
  {
    tableModel.addMsgRow();
    //msgTable.tableChanged();
  }

  /**
   *  Get the message list.
   */
  public MsgList getMsgList()
  {
    return msgList;
  }

  /**
   *  Set the msg list.
   */
  public void setMsgList( MsgList list )
  {
    msgList = list;
    System.out.println( "Resetting the msg combo." );

    String [] msgNames = msgList.getMsgNames();
    msgCombo.removeAllItems();
    for( int i = 0; i < msgNames.length; i++ )
    {
      System.out.println( "Adding: " + msgNames[ i ] );
      msgCombo.addItem( msgNames[ i ] );
    }
    if( msgNames.length > 0 )
    {
      selectMsg( msgNames[ 0 ] );
    }
  }

  /**
   *  Make a new blank message.
   */
  public void makeNewMsg()
  {
    //FIDOMsg fm = new FIDOMsg();
    //  setMsgName() will generate a new unique default name.
    //  This will be stored in currentMsgName
    //setMsgName();
    //msgList.put( currentMsgName, fm );
    //clearTable();
  }

  /**
   *  Change a message name in the message list.
   */
  public void changeMsgName( String newName )
  {
    //FIDOMsg fm = (FIDOMsg)msgList.get( currentMsgName );
    //msgList.put( newName, fm );
    //msgList.remove( currentMsgName );
    currentMsgName = newName;
  }

  /**
   *  Set the current message name to the next default name.
   */
//  public void setMsgName()
//  {
//  }

  /**
   *  Set the current message name.
   */
//  public void setMsgName( String name )
//  {
//    txtMsgName.setText( name );
//    currentMsgName = name;
//  }

  /**
   *  Get the current message name.
   */
//  public String getMsgName()
//  {
//    return currentMsgName;
//  }
}


