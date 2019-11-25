// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:51:1 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  MsgViewerFrame
//
//  $Id: MsgViewerFrame.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.apps.msgViewer;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;

/**
 *  This class implements the main frame of the Message Viewer
 *  application.
 */
public class MsgViewerFrame extends JFrame
{
  /** The status bar. */
  StatusBar statusBar;

  /** The tool bar. */
  JToolBar toolbar;

  /** The msg list editor. */
  MsgListEditor msgListEditor;

  /**
   *  Create a new MsgViewerFrame instance.
   */
  public MsgViewerFrame()
  {
    Container contentPane = getContentPane();
    contentPane.setLayout( new BorderLayout() );

    contentPane.setBackground( Color.white );

    //  Add the status bar.
    statusBar = new StatusBar( 0, MsgViewer.MAX_CONNECTION_TRIES );
    contentPane.add( statusBar, BorderLayout.SOUTH );

    toolbar = makeToolbar();
    getContentPane().add( toolbar, BorderLayout.NORTH );

    JMenuBar menubar = makeMenuBar();
    setJMenuBar( menubar );
  }

  /**
   *  Make the menu bar.
   */
  private JMenuBar makeMenuBar()
  {
    ViewerMenu menubar = new ViewerMenu();

    //  File menu
    menubar.addMenuItem( "File", MsgViewerCommand.NEW );
    menubar.addMenuItem( "File", MsgViewerCommand.OPEN );
    menubar.addMenuItem( "File", MsgViewerCommand.SAVE );
    menubar.addMenuItem( "File", MsgViewerCommand.CLOSE );
    menubar.addSeparator( "File" );
    menubar.addMenuItem( "File", MsgViewerCommand.SERVER_URL );
    menubar.addMenuItem( "File", MsgViewerCommand.CONNECT );
    menubar.addSeparator( "File" );
    menubar.addMenuItem( "File", MsgViewerCommand.EXIT );

    // Edit menu
    menubar.addMenuItem( "Edit", MsgViewerCommand.UNDO );
    menubar.addMenuItem( "Edit", MsgViewerCommand.REDO );
    menubar.addSeparator( "Edit" );
    menubar.addMenuItem( "Edit", MsgViewerCommand.CUT );
    menubar.addMenuItem( "Edit", MsgViewerCommand.COPY );
    menubar.addMenuItem( "Edit", MsgViewerCommand.PASTE );
    menubar.addMenuItem( "Edit", MsgViewerCommand.DELETE );
    menubar.addSeparator( "Edit" );
    menubar.addMenuItem( "Edit", MsgViewerCommand.PROXY_PROPERTIES );
    menubar.addMenuItem( "Edit", MsgViewerCommand.SERVER_CONFIG );

    // View menu
    menubar.addCheckBoxMenuItem( "View", MsgViewerCommand.TOOLBAR, true );
    menubar.addCheckBoxMenuItem( "View", MsgViewerCommand.STATUSBAR, true );
    menubar.addMenuItem( "View", MsgViewerCommand.LOOK_AND_FEEL );

    //  Message menu
    menubar.addMenuItem( "Message", MsgViewerCommand.MESSAGE_NEW );
    menubar.addSeparator( "Message" );
    menubar.addMenuItem( "Message", MsgViewerCommand.MESSAGE_NEXT );
    menubar.addMenuItem( "Message", MsgViewerCommand.MESSAGE_PREVIOUS );
    menubar.addMenuItem( "Message", MsgViewerCommand.MESSAGE_UP );
    menubar.addMenuItem( "Message", MsgViewerCommand.MESSAGE_DOWN );
    menubar.addSeparator( "Message" );
    menubar.addMenuItem( "Message", MsgViewerCommand.MESSAGE_NEW_ROW );
    return menubar;
  }

  /**
   *  Make the toolbar.
   */
  private JToolBar makeToolbar()
  {
    ViewerToolBar toolbar = new ViewerToolBar();
    toolbar.setFloatable( true );

    toolbar.addButton( MsgViewerCommand.NEW );
    toolbar.addButton( MsgViewerCommand.OPEN );
    toolbar.addButton( MsgViewerCommand.SAVE );
    toolbar.addSeparator();
    toolbar.addButton( MsgViewerCommand.UNDO );
    toolbar.addButton( MsgViewerCommand.REDO );
    toolbar.addSeparator();
    toolbar.addButton( MsgViewerCommand.CUT );
    toolbar.addButton( MsgViewerCommand.COPY );
    toolbar.addButton( MsgViewerCommand.PASTE );
    toolbar.addButton( MsgViewerCommand.DELETE );
    toolbar.addSeparator();


    //toolbar.add
    return toolbar;
  }

  /**
   *  Get the status bar.
   */
  public StatusBar getStatusBar()
  {
    return statusBar;
  }

  /**
   *  Toggle display of tool bar.
   */
  public void setToolBarVisible( boolean visible )
  {
    toolbar.setVisible( visible );
  }

  /**
   *  Toggle display of status bar.
   */
  public void setStatusBarVisible( boolean visible )
  {
    statusBar.setVisible( visible );
  }

  /**
   *  Set the message list editor
   */
  public void setMsgListEditor( MsgListEditor editor )
  {
    //  Remove the old editor.
    if( msgListEditor != null )
    {
      msgListEditor.setVisible( false );
    }

    msgListEditor = editor;

    //  Show the new editor.
    getContentPane().add( msgListEditor, BorderLayout.CENTER );
    validate();
    System.out.println( "Added new message editor." );

    //  Enable the message list editing commands
    ViewerAction.setActionEnabled( MsgViewerCommand.CLOSE, true );
    ViewerAction.setActionEnabled( MsgViewerCommand.MESSAGE_NEW, true );
    ViewerAction.setActionEnabled( MsgViewerCommand.MESSAGE_NEXT, true );
    ViewerAction.setActionEnabled( MsgViewerCommand.MESSAGE_PREVIOUS, true );
    ViewerAction.setActionEnabled( MsgViewerCommand.MESSAGE_UP, true );
    ViewerAction.setActionEnabled( MsgViewerCommand.MESSAGE_DOWN, true );
    ViewerAction.setActionEnabled( MsgViewerCommand.MESSAGE_NEW_ROW, true );
  }

  /**
   *  Get the message list editor.
   */
  public MsgListEditor getMsgListEditor()
  {
    return msgListEditor;
  }

  /**
   *  Close the message list editor.
   */
  public void closeMsgListEditor()
  {
    if( msgListEditor != null )
    {
      msgListEditor.setVisible( false );
    }
    msgListEditor = null;


    //  Disable the message list editing commands
    ViewerAction.setActionEnabled( MsgViewerCommand.CLOSE, false );
    ViewerAction.setActionEnabled( MsgViewerCommand.MESSAGE_NEW, false );
    ViewerAction.setActionEnabled( MsgViewerCommand.MESSAGE_NEXT, false );
    ViewerAction.setActionEnabled( MsgViewerCommand.MESSAGE_PREVIOUS, false );
    ViewerAction.setActionEnabled( MsgViewerCommand.MESSAGE_UP, false );
    ViewerAction.setActionEnabled( MsgViewerCommand.MESSAGE_DOWN, false );
    ViewerAction.setActionEnabled( MsgViewerCommand.MESSAGE_NEW_ROW, false );
  }
}


