// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:56 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  MsgViewer
//
//  $Id: MsgViewer.java,v 1.5 2019/08/29 20:19:39 dumont Exp $
//
package edu.ucar.rap.fido.apps.msgViewer;

import edu.ucar.rap.fido.client.*;
import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.util.log.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import javax.swing.*;
import javax.swing.border.*;
import org.jdom2.*;
import org.jdom2.output.Format;


/**
 *  This application allows the user to create a request message, and see the response.
 */
public class MsgViewer implements IFIDOStateChangedObserver, IMsgViewerCommandHandler
{
  /**  The application name. */
  private static final String APP_NAME = "Message Viewer";
  /**  Default FIDO server URL. */
  private static final String DEFAULT_FIDO_URL = "fido://localhost:4556/";
  /**  Directory for the icons. */
  private static final String ICON_DIRECTORY = "toolbarButtonGraphics/general";

  //  Connection status
  private static final int STATUS_NOT_CONNECTED = 0;
  private static final int STATUS_CONNECTED = 1;
  private static final int STATUS_CONNECTION_PENDING = 2;

  //  Status messages.
  private static final String MSG_CONNECTED = "Connected";
  private static final String MSG_CONNECTING = "Connecting...";
  private static final String MSG_NOT_CONNECTED = "Not Connected.";
  private static final String MSG_COULD_NOT_CONNECT = "Could not connect";

  //  Look and feel types.
  private static final String METAL_LOOK_AND_FEEL = "Metal";
  private static final String MOTIF_LOOK_AND_FEEL = "Motif";
  private static final String WINDOWS_LOOK_AND_FEEL = "Windows";
  private static final String DEFAULT_LOOK_AND_FEEL = METAL_LOOK_AND_FEEL;

  /**  Current look and feel name. */
  private String currentLookAndFeel = DEFAULT_LOOK_AND_FEEL;
  /**  Number of seconds to wait before timing out. */
  static final int MAX_CONNECTION_TRIES = 10;
  /**  Current number of connection tries. */
  private int connectionTries;
  /**  The FIDO server URL. */
  private String fidoURL = DEFAULT_FIDO_URL;
  /**  If true, then pack the frame.  If false, then just validate it. */
  private boolean packFrame = false;
  /**  If true, then the main frame is resizable. */
  private boolean resizable = true;
  /**  The main application frame. */
  private MsgViewerFrame mainFrame;
  /**  The proxy properties panel. */
  ProxyPropertiesPanel proxyProperties = new ProxyPropertiesPanel();
  /**  Timer to check for connection time-out. */
  private Timer connectionTimer;
  /** Current connection status. */
  private int connectionStatus = STATUS_NOT_CONNECTED;
  /** The file chooser. */
  private JFileChooser fileChooser;

  private javax.swing.filechooser.FileFilter xmlFileFilter = new javax.swing.filechooser.FileFilter()
  {
    public boolean accept( File file )
    {
      if( file.getName().endsWith( ".xml" ) )
      {
        return true;
      }
      return false;
    }

    public String getDescription()
    {
      return "XML files";
    }
  };

  /** This listener handles window closing correctly. */
  WindowAdapter windowMonitor = new WindowAdapter()
  {
    public void windowClosing( WindowEvent e )
    {
      doExit( null );
    }
  };

  /**
   *  Create a new MsgViewer instance.
   */
  public MsgViewer()
  {
    //  Map the commands to this command handler.
    MsgViewerCommand.getInstance().makeCommandMap( this );

    //  Create the main message viewer frame.
    mainFrame = new MsgViewerFrame();
    mainFrame.setResizable( resizable );
    mainFrame.setSize( new Dimension( 500, 650 ) );
    mainFrame.setTitle( APP_NAME );
    mainFrame.addWindowListener( windowMonitor );

    //  Don't close the window automatically when user clicks the close button.
    mainFrame.setDefaultCloseOperation( JFrame.DO_NOTHING_ON_CLOSE );

    //Validate frames that have preset sizes
    //Pack frames that have useful preferred size info, e.g. from their layout
    if( packFrame )
    {
      mainFrame.pack();
    }
    else
    {
      mainFrame.validate();
    }

    //Center the window
    Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
    Dimension frameSize = mainFrame.getSize();
    if( frameSize.height > screenSize.height )
    {
      frameSize.height = screenSize.height;
    }
    if( frameSize.width > screenSize.width )
    {
      frameSize.width = screenSize.width;
    }
    mainFrame.setLocation( ( screenSize.width - frameSize.width ) / 2, ( screenSize.height - frameSize.height ) / 2 );

    //  Display the frame.
    mainFrame.setVisible( true );
    //  Initialize the number of connection tries.
    setConnectionTries( 0 );
    //  Initialize the status message.
    mainFrame.getStatusBar().setStatusLabel( MSG_NOT_CONNECTED );
    //  Listen for FIDO state changed events.
    FIDOProxy.getFIDO().addFIDOStateChangedObserver( this );

    fileChooser = new JFileChooser();
    fileChooser.addChoosableFileFilter( xmlFileFilter );
  }




  /**
   *  Exit the application.
   */
  public void doExit( ActionEvent event )
  {
    if( canQuit() )
    {
      System.out.println( "Exiting." );
      System.exit( 0 );
    }
  }

  /**
   *   Create a new message list.
   */
  public void doNew( ActionEvent event )
  {
    //  Create a new editor
    MsgListEditor editor = new MsgListEditor();

    mainFrame.setMsgListEditor( editor );

  }

  /**
   *  Open a previously saved message list.
   */
  public void doOpen( ActionEvent event )
  {
    int retVal = fileChooser.showOpenDialog( mainFrame );
    if( retVal == JFileChooser.APPROVE_OPTION )
    {
      File file = fileChooser.getSelectedFile();
      try
      {
        org.jdom2.input.SAXBuilder builder = new org.jdom2.input.SAXBuilder();
        java.io.FileReader reader = new java.io.FileReader( file );
        Document doc = builder.build( reader );
        Element root = doc.getRootElement();
        MsgList ml = new MsgList();
        ml.initFromXML( root );

        mainFrame.closeMsgListEditor();
        MsgListEditor editor = new MsgListEditor( ml );
        mainFrame.setMsgListEditor( editor );
      }
      catch( Throwable t )
      {
        System.err.println( "Error reading XML message list: " + t );
        t.printStackTrace();
      }
    }
  }

  /**
   *  Save the current message list.
   */
  public void doSave( ActionEvent event )
  {
    int retVal = fileChooser.showSaveDialog( mainFrame );
    if( retVal == JFileChooser.APPROVE_OPTION )
    {
      File file = fileChooser.getSelectedFile();
      MsgList list = mainFrame.getMsgListEditor().getMsgList();
      Element listElement = list.toXML();
      org.jdom2.output.XMLOutputter outputter = new org.jdom2.output.XMLOutputter( Format.getPrettyFormat() );
      try
      {
        FileOutputStream os = new FileOutputStream( file );
        outputter.output( listElement, os );
      }
      catch( Throwable t )
      {
        System.err.println( "Error outputting XML message list: " + t );
        t.printStackTrace();
      }
    }
  }

  /**
   *  Close the current message list.
   */
  public void doClose( ActionEvent event )
  {
    if( JOptionPane.showConfirmDialog( mainFrame, "Are you sure you want to close this message list?", "Confirm",
                                       JOptionPane.YES_NO_CANCEL_OPTION ) == JOptionPane.YES_OPTION )
    {
      mainFrame.closeMsgListEditor();
    }

  }


  /**
   *  Get the server URL from the user.
   */
  public void doServerURL( ActionEvent event )
  {
    String newURL = null;
    if( ( newURL = (String)JOptionPane.showInputDialog( mainFrame, "Enter the FIDO server URL:", "FIDO Server",
                                                        JOptionPane.QUESTION_MESSAGE,
                                                        null, null, fidoURL ) ) != null )
    {
      System.out.println( "Setting URL to: " + newURL );
      fidoURL = newURL;
    }
  }

  /**
   *  Undo the previous command.
   */
  public void doUndo( ActionEvent event )
  {
    System.out.println( "doUndo() NYI." );
  }

  /**
   *  Redo last undone command.
   */
  public void doRedo( ActionEvent event )
  {
    System.out.println( "doRedo() NYI." );
  }

  /**
   *  Cut the selected text.
   */
  public void doCut( ActionEvent event )
  {
    System.out.println( "doCut() NYI." );
  }

  /**
   *  Copy the selected text.
   */
  public void doCopy( ActionEvent event )
  {
    System.out.println( "doCopy() NYI." );
  }

  /**
   *  Paste text from the clipboard.
   */
  public void doPaste( ActionEvent event )
  {
    System.out.println( "doPaste() NYI." );
  }

  /**
   *  Delete the current message.
   */
  public void doDelete( ActionEvent event )
  {
    System.out.println( "doDelete() NYI." );
  }

  /**
   *  Toggle display of the tool bar.
   */
  public void doToolBar( ActionEvent event )
  {
    //System.out.println( "doToolBar() NYI. event=" + event );
    Object source = event.getSource();
    if( source instanceof JCheckBoxMenuItem )
    {
      boolean visible = ((JCheckBoxMenuItem)source).getState();
      mainFrame.setToolBarVisible( visible );
    }
  }

  /**
   *  Toggle display of the status bar.
   */
  public void doStatusBar( ActionEvent event )
  {
    Object source = event.getSource();
    if( source instanceof JCheckBoxMenuItem )
    {
      boolean visible = ((JCheckBoxMenuItem)source).getState();
      mainFrame.setStatusBarVisible( visible );
    }
  }

  /**
   *  Open an option dialog to allow the user
   *  to select the look and feel.
   */
  public void doLookAndFeel( ActionEvent event )
  {
    String option = (String)JOptionPane.showInputDialog( mainFrame, "Please choose a look and feel:", "Look and Feel", JOptionPane.QUESTION_MESSAGE,
                                                         null, new Object [] { METAL_LOOK_AND_FEEL, MOTIF_LOOK_AND_FEEL, WINDOWS_LOOK_AND_FEEL }, currentLookAndFeel );
    if( option != null )
    {
      String lnfName = null;
      if( option.equals( METAL_LOOK_AND_FEEL ) )
      {
        lnfName = "javax.swing.plaf.metal.MetalLookAndFeel";
      }
      else if( option.equals( MOTIF_LOOK_AND_FEEL ) )
      {
        lnfName = "javax.swing.plaf.motif.MotifLookAndFeel";
      }
      else if( option.equals( WINDOWS_LOOK_AND_FEEL ) )
      {
        lnfName = "javax.swing.plaf.windows.WindowsLookAndFeel";
      }
      try
      {
        UIManager.setLookAndFeel( lnfName );
        SwingUtilities.updateComponentTreeUI( mainFrame );
      }
      catch( Exception e )
      {
        System.err.println( "Couldn't change look and feel: " + e );
        e.printStackTrace();
      }
    }
  }

  /**
   *  Connect to the FIDO server.
   */
  public synchronized void doConnect( ActionEvent event )
  {
    if( connectionStatus != STATUS_NOT_CONNECTED )
    {
      System.out.println( "ERROR: Already connected to server." );
    }
    else
    {
      try
      {
        URL url = new URL( fidoURL );
        FIDOProxy.getFIDO().startClient( url );
        setConnectionStatus( STATUS_CONNECTION_PENDING );
        mainFrame.getStatusBar().setStatusLabel( MSG_CONNECTING );
        startConnectionTimer();
      }
      catch( Exception e )
      {
        System.err.println( "Cannot connect to server: " + e );
      }
    }
  }


  /**
   *  Disconnect from the server.
   */
  public synchronized void doDisconnect( ActionEvent event )
  {
    if( connectionStatus != STATUS_CONNECTED )
    {
      System.out.println( "ERROR: Not connected to server." );
    }
    else
    {
      FIDOProxy.getFIDO().stopClient();
      Action action = ViewerAction.getAction( MsgViewerCommand.CONNECT, ViewerAction.MENU );
      action.putValue( Action.NAME, "Connect" );
      setConnectionStatus( STATUS_NOT_CONNECTED );
      mainFrame.getStatusBar().setStatusLabel( MSG_NOT_CONNECTED );
    }
  }

  /**
   *  The server connection timed out.
   */
  private synchronized void doConnectionTimeOut()
  {
    connectionTimer.stop();
    System.out.println( "Connection timed out." );
    FIDOProxy.getFIDO().stopClient();
    setConnectionStatus( STATUS_NOT_CONNECTED );
    mainFrame.getStatusBar().setStatusLabel( MSG_COULD_NOT_CONNECT + ": " + fidoURL );
  }

  /**
   *   Start the connection timer.
   */
  private synchronized void startConnectionTimer()
  {
    //  This action handles the timer events.
    Action connectionTimeOut = new AbstractAction() {
      public void actionPerformed( ActionEvent e )
      {
        setConnectionTries( connectionTries + 1 );
        if( connectionTries > MAX_CONNECTION_TRIES )
        {
          doConnectionTimeOut();
        }
      }
    };

    setConnectionTries( 0 );
    connectionTimer = new Timer( 1000, connectionTimeOut );
    connectionTimer.start();
  }

  /**
   *  Set the number of connection tries.
   */
  private void setConnectionTries( int tries )
  {
    connectionTries = tries;
    mainFrame.getStatusBar().setStatusProgress( connectionTries );
  }

  /**
   *  Determine if the application can exit.
   */
  public boolean canQuit()
  {
    if( JOptionPane.showConfirmDialog( mainFrame, "Are you sure you want to quit?", "Confirm",
                                       JOptionPane.YES_NO_CANCEL_OPTION ) == JOptionPane.YES_OPTION )
    {
      return true;
    }
    return false;
  }

  /**
   *  Handle FIDO state changed event.
   */
  public synchronized void fidoStateChanged( int newState )
  {
    System.out.println( "FIDO state has changed: " + ( ( newState == FIDOProxy.FIDO_STATE_AVAILABLE ) ? "AVAILABLE" : "UNAVAILABLE" ) );
    if( connectionStatus == STATUS_CONNECTION_PENDING &&
        newState == FIDOProxy.FIDO_STATE_AVAILABLE )
    {
      connectionTimer.stop();
      setConnectionStatus( STATUS_CONNECTED );
      mainFrame.getStatusBar().setStatusLabel( MSG_CONNECTED + ": " + fidoURL );
    }

  }

  /**
   *  Set the connection status.
   */
  private synchronized void setConnectionStatus( int newStatus )
  {
    Action action = null;
    connectionStatus = newStatus;
    switch( connectionStatus )
    {
      case STATUS_CONNECTED:
        //  Connected to server
        action = ViewerAction.getAction( MsgViewerCommand.CONNECT, ViewerAction.MENU );
        action.setEnabled( true );
        action = ViewerAction.getAction( MsgViewerCommand.SERVER_CONFIG, ViewerAction.MENU );
        action.setEnabled( true );
        setConnectionTries( MAX_CONNECTION_TRIES );
        break;
      case STATUS_NOT_CONNECTED:
        //  Not connected to server
        action = ViewerAction.getAction( MsgViewerCommand.CONNECT, ViewerAction.MENU );
        action.putValue( Action.NAME, "Connect" );
        action.setEnabled( true );
        setConnectionTries( 0 );
        action = ViewerAction.getAction( MsgViewerCommand.SERVER_CONFIG, ViewerAction.MENU );
        action.setEnabled( false );
        break;
      case STATUS_CONNECTION_PENDING:
        //  Attempting connection
        action = ViewerAction.getAction( MsgViewerCommand.CONNECT, ViewerAction.MENU );
        action.putValue( Action.NAME, "Disconnect" );
        action.setEnabled( false );
        action = ViewerAction.getAction( MsgViewerCommand.SERVER_CONFIG, ViewerAction.MENU );
        action.setEnabled( false );
        break;
    }
  }

  /**
   *  Enable a command.
   */
//  private void setCommandEnabled( String command, boolean enabled )
//  {
//    Action action = ViewerAction.getAction( command, ViewerAction.MENU );
//    if( action != null )
//    {
//      action.setEnabled( enabled );
//    }
//  }

  /**
   *  Edit the proxy properties.
   */
  public void doProxyProperties( ActionEvent event )
  {
    JOptionPane.showOptionDialog( mainFrame, proxyProperties, "Proxy Properties", JOptionPane.OK_CANCEL_OPTION,
                                  JOptionPane.PLAIN_MESSAGE, null, null, null );
  }

  /**
   *  Get the configuration from the server and display it in a window.
   */
  public void doServerConfig( ActionEvent event )
  {
    FIDORequest request = FIDORequestFactory.createRequest( FIDOCommand.GET_SERVER_INFO );
    request.put( FIDOMsgConst.KEY_SERVER_INFO_TYPE, FIDOMsgConst.VALUE_SERVER_INFO_TYPE_CONFIG );
    System.out.println( "Request: " + request );
    FIDOResponse response = request.getResponse();
    System.out.println( "Response: " + response );
    String serverInfo = (String)response.get( FIDOMsgConst.KEY_SERVER_INFO );

    JTextArea area = new JTextArea();
    area.setText( serverInfo );
    JPanel panel = new JPanel();
    panel.setBorder( new BevelBorder( BevelBorder.LOWERED ) );
    panel.add( area );
    JOptionPane.showMessageDialog( mainFrame, panel, "Server Config", JOptionPane.INFORMATION_MESSAGE );
  }

  /**
   *  Create a new message.
   */
  public void doMessageNew( ActionEvent event )
  {
    mainFrame.getMsgListEditor().newMessage();
  }

  /**
   *  Go to the next message.
   */
  public void doMessageNext( ActionEvent event )
  {
    System.out.println( "doMessageNext() NYI." );
  }

  /**
   *  Go to the previous message.
   */
  public void doMessagePrevious( ActionEvent event )
  {
    System.out.println( "doMessagePrevious() NYI." );
  }

  /**
   *  Go up one row in the message.
   */
  public void doMessageUp( ActionEvent event )
  {
    System.out.println( "doMessageUp() NYI." );
  }

  /**
   *  Go up down row in the message.
   */
  public void doMessageDown( ActionEvent event )
  {
    System.out.println( "doMessageDown() NYI." );
  }

  /**
   *  Select the current message.
   */
  public void doMessageChange( ActionEvent event )
  {
    JComboBox cbox = (JComboBox)event.getSource();
    String msgName = (String)cbox.getSelectedItem();
    System.out.println( "doMessageChange() - size: " + cbox.getItemCount() + " select: " + msgName );

    MsgListEditor editor = mainFrame.getMsgListEditor();
    if( editor != null )
    {
      mainFrame.getMsgListEditor().selectMsg( msgName );
    }
  }

  /**
   *  Add a row to the message.
   */
  public void doMessageNewRow( ActionEvent event )
  {
    mainFrame.getMsgListEditor().addNewRow();
  }

  /**
   *   Run the application.
   */
  public static void main(String[] args)
  {
    try
    {
      //  Log setup.
      Log.getInstance().setAppName( APP_NAME );
      Log.getInstance().setLogToDB( false );
      Log.getInstance().setLogToFile( false );
      Log.getInstance().setLogToScreen( true );
      Log.getInstance().setLogLevel( Severity.WARNING );

      //  Create the Message Viewer.
      MsgViewer viewer = new MsgViewer();
    }
    catch( Throwable t )
    {
      System.err.println( "ERROR - Unexpected exception: " + t );
      t.printStackTrace();
    }
  }
}


