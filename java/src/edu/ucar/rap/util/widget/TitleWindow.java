// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:55:46 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.widget;

import javax.swing.*;
import java.awt.*;
import java.net.*;
import edu.ucar.rap.util.time.CalendarWrapper;

/**
 * Display a logo or title in the center of the screen
 *
 * @author David Hahn
 * @date Tue Aug 20 14:55:39 MDT 2002
 * @version $Id: TitleWindow.java,v 1.2 2012/09/25 16:51:55 gaydos Exp $
 */
public class TitleWindow
{
  private String  imageFileName;
  private URL     imageUrl;
  private int     width;
  private int     height;
  private JWindow window;
  private boolean showPleaseWait = false;
  private String  pleaseWaitText = "Please wait...";
  private int     pleaseWaitTimerValue = -1;
  private PleaseWaitTimerThread  pleaseWaitTimerThread;


  /**
   * Constructor with local file
   *
   * @param imageFileName The file name of the image
   * @param width The width of the image in pixels
   * @param height The height of the image in pixels
   */
  public TitleWindow( String imageFileName, int width, int height, int pleaseWaitTimerValue, String pleaseWaitText )
  {
    this.imageFileName = imageFileName;
    this.width         = width;
    this.height        = height;
    this.window        = new JWindow();
    this.pleaseWaitTimerValue = pleaseWaitTimerValue;
    this.pleaseWaitText = pleaseWaitText;

    if( pleaseWaitTimerValue >= 0 )
    {
      pleaseWaitTimerThread = new PleaseWaitTimerThread( );
    }
  }


  /**
   * Constructor with URL
   *
   * @param imageUrl The URL of the image
   * @param width The width of the image in pixels
   * @param height The height of the image in pixels
   */
  public TitleWindow( URL imageUrl, int width, int height, int pleaseWaitTimerValue, String pleaseWaitText )
  {
    this.imageUrl = imageUrl;
    this.width    = width;
    this.height   = height;
    this.window   = new JWindow();
    this.pleaseWaitTimerValue = pleaseWaitTimerValue;
    this.pleaseWaitText = pleaseWaitText;

    if( pleaseWaitTimerValue >= 0 )
    {
      pleaseWaitTimerThread = new PleaseWaitTimerThread( );
    }
  }


  /**
   * Show the image in the center of the screen
   */
  public void showTitleWindow( )
  {
    Toolkit     toolkit     = Toolkit.getDefaultToolkit();
    Dimension   screenSize  = toolkit.getScreenSize();
    Image       image       = null;
    ImageCanvas imageCanvas = null;
    int         xLocation   = ( screenSize.width - width ) / 2;
    int         yLocation   = ( screenSize.height - height ) / 2;

    if( imageFileName != null )
    {
      image = toolkit.getImage( imageFileName );
    }
    else if( imageUrl != null )
    {
      image = toolkit.getImage( imageUrl );
    }

    imageCanvas = new ImageCanvas( image );
    imageCanvas.setPleaseWait( false, "Please wait while CQT loads" );

    window.getContentPane().add( imageCanvas, BorderLayout.CENTER );
    window.setSize( width, height );
    window.setLocation( xLocation, yLocation );
    window.setVisible( true );

    if( pleaseWaitTimerThread != null )
    {
      pleaseWaitTimerThread.setPleaseWaitInfo( imageCanvas, pleaseWaitText, pleaseWaitTimerValue );
      pleaseWaitTimerThread.start();
    }
  }


  /**
   * Close the window
   */
  public void hideTitleWindow( )
  {
    window.setVisible( false );
    window.dispose();

    if( pleaseWaitTimerThread != null )
    {
      try
      {
        pleaseWaitTimerThread.stopPleaseWaitThread();
        pleaseWaitTimerThread.join();
      }
      catch( Throwable ignore )
      {
      }
    }
  }


  /**
   * Test the functionality of this class.
   *
   * @param args See usage statement
   */
  public static void main( String[] args )
  {
    if( args.length != 3 )
    {
      System.out.println( "Usage:\n  java TitleWindow [filename] [width] [height]" );
      System.exit(0);
    }

    String fileName = null;
    int    width = 0;
    int    height = 0;

    try
    {
      fileName = args[0];
      width    = Integer.parseInt( args[1] );
      height   = Integer.parseInt( args[2] );
    }
    catch( Throwable t )
    {
      System.out.println( "Invalid parameter" );
      t.printStackTrace();
    }

    TitleWindow titleWindow = new TitleWindow( fileName, width, height, 5, "Please Wait There..." );
    titleWindow.showTitleWindow();
    try { Thread.sleep( 20000 ); } catch( Throwable ignore ) { }
    titleWindow.hideTitleWindow();
  }
}


/**
 * Paint an image on a Canvas
 *
 * @author David Hahn
 * @date Tue Aug 20 15:06:10 MDT 2002
 * @version $Id: TitleWindow.java,v 1.2 2012/09/25 16:51:55 gaydos Exp $
 */
class ImageCanvas extends java.awt.Canvas
{
  private boolean showPleaseWait = false;
  private String pleaseWaitText;
  private Image image;


  /**
   * Constructor
   *
   * @param image The image to use for painting
   */
  public ImageCanvas( Image image )
  {
    this.image = image;
  }


  /**
   *
   *
   * @param showPleaseWait
   * @param pleaseWaitText
   */
  public void setPleaseWait( boolean showPleaseWait, String pleaseWaitText )
  {
    this.showPleaseWait = showPleaseWait;
    this.pleaseWaitText = pleaseWaitText;
  }


  /**
   * Draw the image on the canvas
   *
   * @param g The Graphics object to paint on
   */
  public void paint( Graphics g )
  {
    if( g == null ) return;
    if( image == null ) return;

    g.drawImage( image, 0, 0, this );

    if( showPleaseWait )
    {
      Font        pleaseWaitFont = null;
      FontMetrics fontMetrics    = null;
      int         width     = this.getWidth();
      int         height    = this.getHeight();
      int         boxWidth  = Integer.MAX_VALUE;
      int         boxHeight = Integer.MAX_VALUE;
      int         fontSize  = 51;

      /* select the largest reasonable font size */
      while( boxWidth > (int)((double)width * 0.8) || boxHeight > height )
      {
        fontSize--;
        pleaseWaitFont = new Font( "Monospaced", Font.PLAIN, fontSize );
        fontMetrics    = g.getFontMetrics( pleaseWaitFont );
        boxWidth       = 20 + fontMetrics.stringWidth( pleaseWaitText );
        boxHeight      = 20 + fontMetrics.getMaxAscent() + fontMetrics.getMaxDescent();
      }

      /* draw the please wait message */
      g.setColor( Color.white );
      g.fillRect( (width / 2) - (boxWidth / 2), (height / 2) - (boxHeight / 2), boxWidth, boxHeight );
      g.setColor( Color.blue );
      g.setFont( pleaseWaitFont );
      g.drawString( pleaseWaitText, (width / 2) - (boxWidth / 2) + 10, (height / 2) + 10 );
    }
  }
}


class PleaseWaitTimerThread extends java.lang.Thread
{
  private boolean calledStop = false;
  private ImageCanvas imageCanvas;
  private String pleaseWaitText;
  private int pleaseWaitTimerValue;


  public void setPleaseWaitInfo( ImageCanvas imageCanvas, String pleaseWaitText, int pleaseWaitTimerValue )
  {
    this.imageCanvas          = imageCanvas;
    this.pleaseWaitText       = pleaseWaitText;
    this.pleaseWaitTimerValue = pleaseWaitTimerValue;
  }


  public void stopPleaseWaitThread( )
  {
    calledStop = true;
  }

  public void run( )
  {
    CalendarWrapper startTime = CalendarWrapper.now();
    boolean showPleaseWait = false;

    while( ! calledStop && ! showPleaseWait )
    {
      try
      {
        sleep( 300 );
      }
      catch( Throwable ignore )
      {
      }

      CalendarWrapper now = CalendarWrapper.now();

      if( now.getTime() - startTime.getTime() > pleaseWaitTimerValue )
      {
        showPleaseWait = true;
        imageCanvas.setPleaseWait( showPleaseWait, pleaseWaitText );
        imageCanvas.repaint();
      }
    }
  }
}


