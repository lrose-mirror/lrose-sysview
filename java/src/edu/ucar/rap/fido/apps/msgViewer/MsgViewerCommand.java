// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:51:0 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  MsgViewerCommand
//
//  $Id: MsgViewerCommand.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.apps.msgViewer;

public class MsgViewerCommand
{
  //  All of the commands are defined here.
  public static final String NEW = "NEW";
  public static final String OPEN = "OPEN";
  public static final String SAVE = "SAVE";
  public static final String CLOSE = "CLOSE";
  public static final String EXIT = "EXIT";
  public static final String UNDO = "UNDO";
  public static final String REDO = "REDO";
  public static final String CUT = "CUT";
  public static final String COPY = "COPY";
  public static final String PASTE = "PASTE";
  public static final String DELETE = "DELETE";
  public static final String SERVER_URL = "SERVER_URL";
  public static final String LOOK_AND_FEEL = "LOOK_AND_FEEL";
  public static final String CONNECT = "CONNECT";
  public static final String TOOLBAR = "TOOLBAR";
  public static final String STATUSBAR = "STATUSBAR";
  public static final String SERVER_CONFIG = "SERVER_CONFIG";
  public static final String PROXY_PROPERTIES = "PROXY_PROPERTIES";
  public static final String MESSAGE_NEW = "MESSAGE_NEW";
  public static final String MESSAGE_PREVIOUS = "MESSAGE_PREVIOUS";
  public static final String MESSAGE_NEXT = "MESSAGE_NEXT";
  public static final String MESSAGE_UP = "MESSAGE_UP";
  public static final String MESSAGE_DOWN = "MESSAGE_DOWN";
  public static final String MESSAGE_NEW_ROW = "MESSAGE_NEW_ROW";
  public static final String MESSAGE_CHANGE = "MESSAGE_CHANGE";

  /** The singleton instance. */
  static MsgViewerCommand instance = new MsgViewerCommand();

  /**
   *  Create the singleton MsgViewerCommands instance.
   */
  private MsgViewerCommand()
  {
    makeActions();
  }

  /**
   *  Get the singleton MsgViewerCommands instance.
   */
  public static MsgViewerCommand getInstance()
  {
    return instance;
  }

  /**
   *  Create all of the actions for the message viewer application.
   */
  private void makeActions()
  {
    ViewerAction.makeAction( "New", "Create a new message list", "toolbarButtonGraphics/general/New16.gif", null, "N", true, NEW, ViewerAction.MENU );
    ViewerAction.makeAction( "New", "Create a new message list", "toolbarButtonGraphics/general/New24.gif", null, "N", true, NEW, ViewerAction.TOOLBAR );
    ViewerAction.makeAction( "Open...", "Open a message list", "toolbarButtonGraphics/general/Open16.gif", null, "O", true, OPEN, ViewerAction.MENU );
    ViewerAction.makeAction( "Open...", "Open a message list", "toolbarButtonGraphics/general/Open24.gif", null, "O", true, OPEN, ViewerAction.TOOLBAR );
    ViewerAction.makeAction( "Save...", "Save a message list", "toolbarButtonGraphics/general/Save16.gif", null, "S", true, SAVE, ViewerAction.MENU );
    ViewerAction.makeAction( "Save...", "Save a message list", "toolbarButtonGraphics/general/Save24.gif", null, "S", true, SAVE, ViewerAction.TOOLBAR );
    ViewerAction.makeAction( "Exit", "Exit the application", null, "X", null, true, EXIT, ViewerAction.MENU );
    ViewerAction.makeAction( "Undo", "Undo the previous operation", "toolbarButtonGraphics/general/Undo16.gif", null, "Z", false, UNDO, ViewerAction.MENU );
    ViewerAction.makeAction( "Undo", "Undo the previous operation", "toolbarButtonGraphics/general/Undo24.gif", null, "Z", false, UNDO, ViewerAction.TOOLBAR );
    ViewerAction.makeAction( "Redo", "Undo the previous operation", "toolbarButtonGraphics/general/Redo16.gif", null, null, false, REDO, ViewerAction.MENU );
    ViewerAction.makeAction( "Redo", "Undo the previous operation", "toolbarButtonGraphics/general/Redo24.gif", null, null, false, REDO, ViewerAction.TOOLBAR );
    ViewerAction.makeAction( "Cut", "Cut the selected text", "toolbarButtonGraphics/general/Cut16.gif", null, "X", false, CUT, ViewerAction.MENU );
    ViewerAction.makeAction( "Cut", "Cut the selected text", "toolbarButtonGraphics/general/Cut24.gif", null, "X", false, CUT, ViewerAction.TOOLBAR );
    ViewerAction.makeAction( "Copy", "Copy the selected text", "toolbarButtonGraphics/general/Copy16.gif", null, "C", false, COPY, ViewerAction.MENU );
    ViewerAction.makeAction( "Copy", "Copy the selected text", "toolbarButtonGraphics/general/Copy24.gif", null, "C", false, COPY, ViewerAction.TOOLBAR );
    ViewerAction.makeAction( "Paste", "Paste text from the clipboard", "toolbarButtonGraphics/general/Paste16.gif", null, "V", false, PASTE, ViewerAction.MENU );
    ViewerAction.makeAction( "Paste", "Paste text from the clipboard", "toolbarButtonGraphics/general/Paste24.gif", null, "V", false, PASTE, ViewerAction.TOOLBAR );
    ViewerAction.makeAction( "Delete", "Delete message", "toolbarButtonGraphics/general/Delete16.gif", null, "D", false, DELETE, ViewerAction.MENU );
    ViewerAction.makeAction( "Delete", "Delete message", "toolbarButtonGraphics/general/Delete24.gif", null, "D", false, DELETE, ViewerAction.TOOLBAR );
    ViewerAction.makeAction( "Server URL...", "Set the server URL", null, null, "S", true, SERVER_URL, ViewerAction.MENU );
    ViewerAction.makeAction( "Connect", "Connect to the server", null, "C", null, true, CONNECT, ViewerAction.MENU );
    ViewerAction.makeAction( "Look and Feel", "Set the look and feel", null, "L", null, true, LOOK_AND_FEEL, ViewerAction.MENU );
    ViewerAction.makeAction( "Tool Bar", "Toggle the display of the toolbar", null, "T", null, true, TOOLBAR, ViewerAction.MENU );
    ViewerAction.makeAction( "Status Bar", "Toggle the display of the toolbar", null, "S", null, true, STATUSBAR, ViewerAction.MENU );
    ViewerAction.makeAction( "Get Server Config...", "Get the configuration from the server", null, "G", null, false, SERVER_CONFIG, ViewerAction.MENU );
    ViewerAction.makeAction( "Proxy Properties...", "Edit the proxy properties", null, null, null, true, PROXY_PROPERTIES, ViewerAction.MENU );
    ViewerAction.makeAction( "Close", "Close the message list", null, "C", null, false, CLOSE, ViewerAction.MENU );
    ViewerAction.makeAction( "New Message", "Create a new message", "toolbarButtonGraphics/general/New16.gif", null, null, false, MESSAGE_NEW, ViewerAction.MENU );
    ViewerAction.makeAction( "New Message", "Create a new message", "toolbarButtonGraphics/general/New24.gif", null, null, false, MESSAGE_NEW, ViewerAction.TOOLBAR );
    ViewerAction.makeAction( "Next Message", "Go to the next message", "toolbarButtonGraphics/navigation/Forward16.gif", null, null, false, MESSAGE_NEXT, ViewerAction.MENU );
    ViewerAction.makeAction( "Next Message", "Go to the next message", "toolbarButtonGraphics/navigation/Forward24.gif", null, null, false, MESSAGE_NEXT, ViewerAction.TOOLBAR );
    ViewerAction.makeAction( "Previous Message", "Go to the previous message", "toolbarButtonGraphics/navigation/Back16.gif", null, null, false, MESSAGE_PREVIOUS, ViewerAction.MENU );
    ViewerAction.makeAction( "Previous Message", "Go to the previous message", "toolbarButtonGraphics/navigation/Back24.gif", null, null, false, MESSAGE_PREVIOUS, ViewerAction.TOOLBAR );
    ViewerAction.makeAction( "Up", "Go up one row in the message", "toolbarButtonGraphics/navigation/Up16.gif", null, null, false, MESSAGE_UP, ViewerAction.MENU );
    ViewerAction.makeAction( "Up", "Go up one row in the message", "toolbarButtonGraphics/navigation/Up24.gif", null, null, false, MESSAGE_UP, ViewerAction.TOOLBAR );
    ViewerAction.makeAction( "Down", "Go down one row in the message", "toolbarButtonGraphics/navigation/Down16.gif", null, null, false, MESSAGE_DOWN, ViewerAction.MENU );
    ViewerAction.makeAction( "Down", "Go down one row in the message", "toolbarButtonGraphics/navigation/Down24.gif", null, null, false, MESSAGE_DOWN, ViewerAction.TOOLBAR );
    ViewerAction.makeAction( "New Row", "Add a row to the message", "toolbarButtonGraphics/table/RowInsertAfter16.gif", null, null, false, MESSAGE_NEW_ROW, ViewerAction.MENU );
    ViewerAction.makeAction( "New Row", "Add a row to the message", "toolbarButtonGraphics/table/RowInsertAfter24.gif", null, null, false, MESSAGE_NEW_ROW, ViewerAction.TOOLBAR );
    ViewerAction.makeAction( "Message", "Select a message", null, null, null, true, MESSAGE_CHANGE, ViewerAction.TOOLBAR );
  }

  /**
   *  Map the commands to the given command handler.
   */
  public void makeCommandMap( IMsgViewerCommandHandler handler )
  {
    ViewerAction.addCommandMapEntry( handler, NEW, "doNew" );
    ViewerAction.addCommandMapEntry( handler, OPEN, "doOpen" );
    ViewerAction.addCommandMapEntry( handler, SAVE, "doSave" );
    ViewerAction.addCommandMapEntry( handler, EXIT, "doExit" );
    ViewerAction.addCommandMapEntry( handler, UNDO, "doUndo" );
    ViewerAction.addCommandMapEntry( handler, REDO, "doRedo" );
    ViewerAction.addCommandMapEntry( handler, CUT, "doCut" );
    ViewerAction.addCommandMapEntry( handler, COPY, "doCopy" );
    ViewerAction.addCommandMapEntry( handler, PASTE, "doPaste" );
    ViewerAction.addCommandMapEntry( handler, SERVER_URL, "doServerURL" );
    ViewerAction.addCommandMapEntry( handler, CONNECT, "doConnect" );
    ViewerAction.addCommandMapEntry( handler, LOOK_AND_FEEL, "doLookAndFeel" );
    ViewerAction.addCommandMapEntry( handler, TOOLBAR, "doToolBar" );
    ViewerAction.addCommandMapEntry( handler, STATUSBAR, "doStatusBar" );
    ViewerAction.addCommandMapEntry( handler, SERVER_CONFIG, "doServerConfig" );
    ViewerAction.addCommandMapEntry( handler, PROXY_PROPERTIES, "doProxyProperties" );
    ViewerAction.addCommandMapEntry( handler, CLOSE, "doClose" );
    ViewerAction.addCommandMapEntry( handler, DELETE, "doDelete" );
    ViewerAction.addCommandMapEntry( handler, MESSAGE_NEW, "doMessageNew" );
    ViewerAction.addCommandMapEntry( handler, MESSAGE_NEXT, "doMessageNext" );
    ViewerAction.addCommandMapEntry( handler, MESSAGE_PREVIOUS, "doMessagePrevious" );
    ViewerAction.addCommandMapEntry( handler, MESSAGE_UP, "doMessageUp" );
    ViewerAction.addCommandMapEntry( handler, MESSAGE_DOWN, "doMessageDown" );
    ViewerAction.addCommandMapEntry( handler, MESSAGE_NEW_ROW, "doMessageNewRow" );
    ViewerAction.addCommandMapEntry( handler, MESSAGE_CHANGE, "doMessageChange" );
  }

}


