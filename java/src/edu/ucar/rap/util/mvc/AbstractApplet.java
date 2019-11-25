// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:57:28 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.mvc;

import java.applet.Applet;

import java.applet.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.net.*;

import edu.ucar.rap.util.log.*;

/**
 * This class implements IApp to provide handy services for MVC Applets.
 * AbstractApplet also runs as an Application, for easier debugging.
 * This class is designed to work with TabSplitter, where there is one
 * Model - View - Controller triad per tab.
 * Controllers may be hierarchical so that there can be sub-MVC triads
 * per screen within a tab...
 */
public class AbstractApplet extends Applet implements IApp
{
  protected static boolean   isApplication    = false;
  protected static Hashtable parameters       = new Hashtable();
  protected static Frame     applicationFrame = null;

  protected Project project     = null; // Serializable collection of Models
  protected boolean firstPaint  = true; // For second wave of initialization

  // DEFAULTS may be declared for all "parameters".
  // For example, if there is an Applet HTML parameter "host"
  // or an Application "arg" passed into main of the form: "host=xxx"
  // then a default for the value of "host" may be provided
  // by declaring a public String host_default.
  // Subclasses may "shadow" this "localhost" host_default
  // to provide a different default value for "host" and it will still work.
  public String host_default = "localhost";

  // usageString must be public static - used by app version in main()
  // Subclasses may "shadow" this usageString...
  public static String usageString = "Usage: java edu.ucar.rap.util.mvc.AbstractApplet foo=bar true";

  public AbstractApplet()
  {
  }

  public AppletContext getAppletContext()
  {
    if( ! isApplication() )
    {
      return super.getAppletContext();
    }
    return null;
  }

  public URL getCodeBase()
  {
    if( ! isApplication() )
    {
      return super.getCodeBase();
    }
    String host = getParameter( "host" ); // this is actually the code_base
    URL cb = null;
    try
    {
      cb = new URL( host );
    }
    catch( Throwable t )
    {
      Log.error( "Can't get code base", t );
    }
    return cb;
  }

  public URL getDocumentBase()
  {
    if( ! isApplication() )
    {
      return super.getDocumentBase();
    }
    String host = getParameter( "host" );
    URL db = null;
    try
    {
      db = new URL( host );
    }
    catch( Throwable t )
    {
      Log.error( "Can't get document base", t );
    }
    return db;
  }

  public boolean isApplication()
  {
    return isApplication;
  }

  /**
   * Snags the application parameters from the command line if we
   * are running as an application.
   */
  protected static void getApplicationParameters( String[] args, Class c )
  {
    try
    {
      for( int i = 0; i < args.length; i++ )
      {
        int loc = args[i].indexOf("=");
        String key = ( loc > 0 ) ? args[i].substring( 0, loc ) : args[i];
        String value = ( loc > 0 ) ? args[i].substring( loc + 1 ) : "";
        parameters.put( key.toLowerCase(), value );
      }
    }
    catch( Throwable t )
    {
      try
      {
        java.lang.reflect.Field f = c.getDeclaredField( "usageString" );
        String usageString = (String) f.get( c );
        System.out.println( usageString );
      }
      catch( Throwable t2 )
      {
        System.out.println( "ERROR: Unable to retrieve usageString " + t + " : " + t2 );
      }
    }
  }

  /**
   * Decides if it is an application or an applet and returns
   * the parameters accordingly... with defaults.
   */
  public String getParameter( String parm )
  {
    String paramValue = null;
    if( ! isApplication )
    {
      paramValue = super.getParameter( parm );
    }
    else
    {
      paramValue = (String) parameters.get( parm.toLowerCase() );
    }
    if( paramValue == null )
    {
      // Try the default...
      // NOTE: this will look for a field with the name <parm>_default !
      try
      {
        String fieldName = parm.toLowerCase() + "_default";
        Class c = this.getClass();
        java.lang.reflect.Field f = c.getDeclaredField( fieldName );
        paramValue = (String) f.get( this );
      }
      catch( Throwable t ) {}
    }
    return paramValue;
  }

  /** main() for running the applet as an application (DEBUG) ... */
  // SUBCLASSES should CLONE THIS METHOD and change nits
  // such as the name of the frame accordingly...
  public static void main( String[] args ) // for DEBUG only
  {
//    // This is the entry point for the application version.
//    isApplication = true;
//    try
//    {
//      getApplicationParameters( args, AbstractApplet.class );
//
//      // The application's top-level Container will be a Frame.
//      applicationFrame = new Frame( "Abstract Applet's Application Frame" );
//      applicationFrame.setName( "Abstract Applet's Application Frame" );
//
//      // Put the Applet (which is-a-kind-of-Panel) inside the Frame...
//      // Needs to be declared final for the annonomous inner class below.
//      final Applet applet = new AbstractApplet();
//
//      applicationFrame.setLayout( new FlowLayout() );
//      applicationFrame.add( applet );
//
//      // Finish initializing the Frame...
//      applicationFrame.setLocation( 0, 0 );
//
//      // Required, to be able to click on the little x to kill the Frame.
//      applicationFrame.addWindowListener(
//        // Note the unusual syntax for an "annonomous inner class":
//        new WindowAdapter()
//        {
//          public void windowClosing( WindowEvent event )
//          {
//            // The little x on the Frame has been clicked.
//            System.out.println( "Abstract Applet EXIT " + event );
//            applet.destroy();
//            event.getWindow().dispose(); // garbage
//            System.gc();
//            System.exit( 0 );
//          } } );
//
//      // Initialize the Applet Component.
//      // Note: Applet.init() gets called automatically for the Applet version.
//      applet.init();
//
//      // Minimize the size of the Frame, respecting the preferred sizes of
//      // the various Components, if possible.
//      applicationFrame.pack();
//
//      // Configure the Logging infrastructure
//      Log.getInstance().setLogToScreen( true );
//      Log.getInstance().setLogToFile( true );
//      Log.getInstance().setLogToDB( false );
//      Log.getInstance().setFileNamePrefix( "AbstractApplet" );
//      Log.getInstance().setLogLevel( Severity.DEBUG );
//
//      // Bring the Frame to the screen.
//      // Initiate the AWT event handling infrastructure (in another Thread).
//      applicationFrame.show();
//    }
//    catch( Throwable t )
//    {
//      //ServletProxy.logError( "VCR (Application *DEBUG* version) ERROR !!! ... ", t );
//    }
  }

  public void refreshLayout()
  {
    // Assuming that the current layout is "invalid"
    // Then redo the layout management...
    validate();
    if( isApplication )
    {
      ((Frame)getParent()).validate();
      ((Frame)getParent()).pack();
    }
    repaint();
  }

  public void init()
  {
//      // Subclasses should CLONE and then OVERRIDE THIS METHOD...
//      Log.getInstance().setLogToScreen( true );
//      Log.getInstance().setLogToFile( false );
//      Log.getInstance().setLogToDB( false );
//      Log.getInstance().setLogLevel( Severity.DEBUG );
//
//      project = new Project( this );
//
//      Panel example = project.makeView( "edu.ucar.rap.util.mvc", "Example", "Example" );
//
//      TabSplitter myTab = new TabSplitter();
//
//      String tabtext[] = { "Example" };
//      Color tabcolor[] = { Color.black };
//
//      myTab.setTabTextColor( tabcolor );
//      myTab.setTabText( tabtext );
//
//      myTab.add( example, "Example" );
//
//      add("Center",myTab);
//      setVisible(true);
  }

  public Project getProject()
  {
    return project;
  }

  public String getServletHostName()
  {
    if(!isApplication())
    {
      return getCodeBase().getHost();
    }
    else
    {
      return getParameter("SERVLET_HOST");
    }
  }

  private void firstPaint()
  {
    // Kick off a second wave of initialization if needed...
    project.firstPaint();
  }

  public void paint( Graphics g )
  {
    if( firstPaint )
    {
      firstPaint();
      firstPaint = false;
    }
    super.paint( g );
  }
}



