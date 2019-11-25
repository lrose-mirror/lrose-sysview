// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:37 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  IMsgViewerCommandHandler
//
//  $Id: IMsgViewerCommandHandler.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.apps.msgViewer;

import java.awt.event.ActionEvent;

/**
 *  This interface is implemented by the class
 *  that will handle the message viewer commands.
 */
public interface IMsgViewerCommandHandler
{
  /** Handle the NEW command. */
  void doNew( ActionEvent event );
  /** Handle the OPEN command. */
  void doOpen( ActionEvent event );
  /** Handle the SAVE command. */
  void doSave( ActionEvent event );
  /** Handle the CLOSE command. */
  void doClose( ActionEvent event );
  /** Handle the EXIT command. */
  void doExit( ActionEvent event );
  /** Handle the SERVER_URL command. */
  void doServerURL( ActionEvent event );
  /** Handle the CONNECT command. */
  void doConnect( ActionEvent event );
  /** Handle the DISCONNECT command. */
  void doDisconnect( ActionEvent event );
  /** Handle the UNDO command. */
  void doUndo( ActionEvent event );
  /** Handle the REDO command. */
  void doRedo( ActionEvent event );
  /** Handle the CUT command. */
  void doCut( ActionEvent event );
  /** Handle the COPY command. */
  void doCopy( ActionEvent event );
  /** Handle the PASTE command. */
  void doPaste( ActionEvent event );
  /** Handle the DELETE command. */
  void doDelete( ActionEvent event );
  /** Handle the PROXY_PROPERTIES command. */
  void doProxyProperties( ActionEvent event );
  /** Handle the SERVER_CONFIG command. */
  void doServerConfig( ActionEvent event );
  /** Handle the LOOK_AND_FEEL command. */
  void doLookAndFeel( ActionEvent event );
  /** Handle the TOOLBAR command. */
  void doToolBar( ActionEvent event );
  /** Handle the STATUSBAR command. */
  void doStatusBar( ActionEvent event );
  /** Handle the MESSAGE_NEW commad. */
  void doMessageNew( ActionEvent evennt );
  /** Handle the MESSAGE_NEXT commad. */
  void doMessageNext( ActionEvent evennt );
  /** Handle the MESSAGE_PREVIOUS commad. */
  void doMessagePrevious( ActionEvent evennt );
  /** Handle the MESSAGE_UP commad. */
  void doMessageUp( ActionEvent evennt );
  /** Handle the MESSAGE_DOWN commad. */
  void doMessageDown( ActionEvent evennt );
  /** Handle the MESSAGE_NEW_ROW commad. */
  void doMessageNewRow( ActionEvent evennt );
}


