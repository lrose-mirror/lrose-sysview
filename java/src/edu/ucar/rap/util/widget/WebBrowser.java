// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:55:47 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.widget;

import javax.swing.JPanel;
import javax.swing.Action;
import javax.swing.JEditorPane;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.AbstractAction;
import java.awt.event.ActionEvent;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import javax.swing.event.HyperlinkListener;
import javax.swing.JScrollPane;
import javax.swing.event.HyperlinkEvent;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.io.IOException;
import javax.swing.text.html.HTMLFrameHyperlinkEvent;
import javax.swing.text.html.HTMLDocument;
import java.io.FileNotFoundException;
import java.net.MalformedURLException;
import java.net.URL;

/**
 * This class adds to JEditorPane to provide back and forward buttons and so on.
 * This is a mini browser, and by no means implements the full functionality of
 * a full browser.  This class is a panel that can be added to another component
 *
 * KNOWN ISSUES:
 * -images that are directly linked to are shown as text.  If someone has time to
 *  dig in the libraries to figure out why...  The current solution is to change
 *  the HTML displayed to have a page that acts as a wrapper for the image.  This
 *  is not a problem for images that are embedded in a page, only for images that
 *  are directly displayed in the browser without a wrapping page
 * -pages that specify a base page for all links with a tag resembling:
 * <PRE>
 *  <head>
 *    <base TARGET="main">
 *  </head>
 * <PRE>
 *  are ignored.  Thus all targets must be specified in each link for frame links
 *  to work correctly.
 *
 * @author Aaron Braeckel
 *
 */

public class WebBrowser extends JPanel {
  /**
   * editor pane for the actual content
   */

  protected JEditorPane _editPane;

  /**
   * Toolbar that has the forward, back, and home buttons.
   *
   */
  private JToolBar _toolbar;

  /**
   * Internal panel that has the url field, the edit pane, and the toolbar as
   * its children
   */
  private JPanel _internalPane;

  /**
   * URL input/output field
   */
  protected JTextField _urlField;

  /**
   * _history object for Back/Forward buttons
   */
  protected WebBrowserHistory _history = new WebBrowserHistory();

  private Action _backAction;
  private Action _forwardAction;
  private Action _homeAction;

  private String _homeUrl;

  private boolean _showUrlField = false;
  private boolean _showToolbar = false;

  /**
   * Initialize a new WebBrowser with no initial page loaded.
   * @param initialUrl
   */
  public WebBrowser(){
    JScrollPane scrollpane;				// content area
    _internalPane = new JPanel(new BorderLayout());	// internal panel

    _urlField = new JTextField();			// location bar
    _urlField.addActionListener(new LoadAction());

    _toolbar = new JToolBar();		// tool bar
    insertActions( _toolbar );

    _editPane = new JEditorPane();			// display component
    _editPane.setEditable(false);
    _editPane.addHyperlinkListener(new LinkListener());
    _editPane.setDocument( new HTMLDocument() );
    scrollpane = new JScrollPane(_editPane);

    _internalPane.add(scrollpane, BorderLayout.CENTER);

    setLayout( new BorderLayout() );
    add(_internalPane, BorderLayout.CENTER);
  }

  /**
   * Initialize a new WebBrowser instance for the given URL string.
   */
  public WebBrowser (String initialUrl)
  {
    this();
    enterURL( initialUrl );
  }

  /**
   * Insert all required actions into the menus and (if appropriate)
   * also into the tool bar (for the File and View menus). Also sets
   * the menu mnemonics.
   */
  protected void insertActions (JToolBar toolbar)
  {
    Action action;				// generic action

    _backAction = new BackAction();
    _backAction.setEnabled( false );
    toolbar.add(_backAction);
    _forwardAction = new ForwardAction();
    _forwardAction.setEnabled( false );
    toolbar.add(_forwardAction);
    action = new LoadAction();		// Load/Reload
    toolbar.add(action);
    _homeAction = new HomeAction();
    toolbar.add( _homeAction );
  }

  public void showToolbar( boolean showToolbar )
  {
    if ( showToolbar == _showToolbar ) return;
    _showToolbar = showToolbar;

    if ( showToolbar ) add(_toolbar, BorderLayout.NORTH);
    else remove(_toolbar);
  }

  public void setShowUrlField( boolean showUrlField ){
    if( _showUrlField == showUrlField ){
      return;
    }
    _showUrlField = showUrlField;
    if( showUrlField ){
      _internalPane.add(_urlField, BorderLayout.NORTH );
    }
    else{
      _internalPane.remove( _urlField );
    }
  }

  public void setHomeUrl( String url ){
    _homeUrl = url;
  }

  /**
   * Action implementation for View -&gt; Back .
   */
  protected class BackAction extends AbstractAction
  {
    public BackAction ()
    {
      super("Back" );
      putValue(Action.ACCELERATOR_KEY,
               KeyStroke.getKeyStroke("control B"));
      putValue(Action.MNEMONIC_KEY, new Integer('B'));
      putValue(Action.SHORT_DESCRIPTION, "Go to previous Page");
    }

    public void actionPerformed (ActionEvent event)
    {
      HyperlinkEvent evt = _history.back();
      // display empty page first so that the "intelligent" JEditorPane won't
      //potentially see the same URL and ignore our event
      /*
      try{
        _editPane.setPage( "http://www.google.com" );
      }
      catch( IOException ioe ){
        ioe.printStackTrace();
      }
      */
      boolean wentToPage = browseTo( evt, false );
      _backAction.setEnabled(_history.canBack());	// update menus
      _forwardAction.setEnabled(_history.canForward());
    }
  }

  /**
   * Action implementation for View -&gt; Forward .
   */
  protected class ForwardAction extends AbstractAction
  {
    public ForwardAction ()
    {
      super("Forward" );
      putValue(Action.ACCELERATOR_KEY,
               KeyStroke.getKeyStroke("control F"));
      putValue(Action.MNEMONIC_KEY, new Integer('F'));
      putValue(Action.SHORT_DESCRIPTION, "Go to next Page");
    }

    public void actionPerformed (ActionEvent event)
    {
      HyperlinkEvent evt = _history.forward();
      browseTo( evt, false );
      _backAction.setEnabled(_history.canBack());	// update menus
      _forwardAction.setEnabled(_history.canForward());
    }
  }

  /**
   * Action implementation for Load (ActionEvent from the URL field)
   * and View -&gt; Reload .
   */
  protected class LoadAction extends AbstractAction
  {
    public LoadAction ()
    {
      super("Reload" );
      putValue(Action.ACCELERATOR_KEY,
               KeyStroke.getKeyStroke("control R"));
      putValue(Action.MNEMONIC_KEY, new Integer('R'));
      putValue(Action.SHORT_DESCRIPTION, "Reload Current Page");
    }

    public void actionPerformed (ActionEvent event)
    {
      enterURL(_urlField.getText());		// simple ...
    }
  }

  protected class HomeAction extends AbstractAction
  {
    public HomeAction(){
      super( "Home" );
      putValue(Action.ACCELERATOR_KEY,
               KeyStroke.getKeyStroke("control H"));
      putValue(Action.MNEMONIC_KEY, new Integer('H'));
      putValue(Action.SHORT_DESCRIPTION, "Load Home Page");
    }

    public void actionPerformed( ActionEvent event ){
      enterURL( _homeUrl );
    }
  }

  /**
   * Simple HyperlinkListener to enable clickable links in the EditorPane.
   */
  protected class LinkListener implements HyperlinkListener
  {
    /**
     * A hypertext link has been activated.
     */
    public void hyperlinkUpdate (HyperlinkEvent event)
    {
      browseTo( event, true );
    }
  }

  /**
   * (Try to) display the given URL and enter it into the _history list.
   */
  public void enterURL (String string)
  {
    URL url = null;
    try{
      url = new URL( string );
    }
    catch( MalformedURLException e ){
      handleException( e );
      return;
    }
    HyperlinkEvent event = new HyperlinkEvent( _editPane,
        HyperlinkEvent.EventType.ACTIVATED,
        url );
    browseTo( event, true );
//    HyperlinkEvent historyEvent = new HTMLFrameHyperlinkEvent( _editPane, HyperlinkEvent.EventType.ACTIVATED,
//        url, url.toString(), "_top" );
//    browseTo( historyEvent, true );
  }

  protected void enterEventIntoHistory( HyperlinkEvent evt ){
    _history.add( evt );
    _backAction.setEnabled(_history.canBack());	// update menus
    _forwardAction.setEnabled(_history.canForward());
  }

  /**
   * (Try to) display the given URL in the input field.
   */
  protected void showURL(String string)
  {
    if( string == null ){
      return;
    }
    _urlField.setText(string);
  }

  /**
   * Handle the current event.
   * @param event
   */
  protected boolean browseTo( HyperlinkEvent event, boolean addEventToHistory ){
    if( event == null ){
      return false;
    }
    if (event.getEventType() == HyperlinkEvent.EventType.ACTIVATED)
    {
      //a frame event
      if (event instanceof HTMLFrameHyperlinkEvent) {
        HTMLFrameHyperlinkEvent  evt = (HTMLFrameHyperlinkEvent)event;
        HTMLDocument doc = (HTMLDocument)_editPane.getDocument();
        doc.processHTMLFrameHyperlinkEvent(evt);
      }
      //a non-frame event
      else{
        try
        {
          //if the incoming page and the current page in the JEditorPage are the same,
          //don't bother doing anything.  There is a bug where the JEditorPane thinks
          //the incoming URL is exactly the same as the current URL and it ignores
          //the setPage call so in that case we don't want to mess with our history
          if( event.getURL().equals( _editPane.getPage() ) ){
            _editPane.setDocument( new HTMLDocument() );
          }
          _editPane.setPage( event.getURL().toString() );			// display page
          showURL( event.getURL().toString() );
        }
        catch (IOException e)
        {
          //print a message, show the user
          handleException( e );
        }
      }
    }
    if( addEventToHistory ){
      enterEventIntoHistory( event );
    }
    return true;
  }

  /**
   * Display a simple modal info/message/warning/error dialogue window
   * (using the appropriate JOptionPane methods).
   * @param msg	message text to display (<tt>msg.toString()</tt>)
   * @param type	type of message (e.g. JOptionPane.ERROR_MESSAGE)
   */
  public void showMessage (Object msg, int type)
  {
    JOptionPane.showMessageDialog(this, msg, "Error", type);
  }

  public void handleException( Exception e ){
    e.printStackTrace();
    Throwable exc = e;
    //show the root cause if there is one
    if( exc.getCause() != null ){
      exc = exc.getCause();
    }
    if( exc instanceof FileNotFoundException ){
      showMessage( exc.getMessage() + " not found", JOptionPane.ERROR_MESSAGE );
    }
    else if( exc instanceof MalformedURLException ){
      showMessage( exc.getMessage() + " is not a valid URL", JOptionPane.ERROR_MESSAGE );
    }
    else{
      showMessage( exc.getMessage(), JOptionPane.ERROR_MESSAGE );	// I/O error
    }
  }

  /**
   * Main program:
   * Process command line arguments and open a browser window for each
   * given URL. If the command line is empty, open the default URL.
   */
  public static void main (String[] args) {
    int index;
    javax.swing.JFrame frame = new javax.swing.JFrame( "Web browser" );
    WebBrowser browser = null;

    for (index = 0; index < args.length; ++index)
      browser = new WebBrowser(args[index]);

    if (args.length == 0)
      browser = new WebBrowser( "http://www.google.com" );

    frame.getContentPane().add( browser );
    frame.setSize( 500, 500 );
    frame.setVisible( true );
  }
}
