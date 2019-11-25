// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:48:41 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/**
 * Created by braeckel on Oct 26, 2010
 */
package edu.ucar.rap.util.swing;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JMenuItem;

/**
 * This is a menu item intended to be placed in the "Help" menu of most applications.
 */
public class AboutMenuItem extends JMenuItem{
  private String _appName;
  /**
   * Expected to be of the form "9.0" or "1.1.3"
   */
  private String _appVersion;

  private AboutWindow _aboutWindow;

  /**
   *
   * @param applicationName such as "JMDS", "AWOS Display" or "Tim's Magical Happy App"
   * @param applicationVersion of the form "9.0" or "1.1.3"
   * @param applicationDescription a textual description of the application.  May be null
   */
  public AboutMenuItem( String applicationName, String applicationVersion, String applicationDescription ){
    super( "About "+applicationName );
    if( applicationName == null || applicationVersion == null ){
      throw new NullPointerException( );
    }
    _appName = applicationName;
    _appVersion = applicationVersion;
    init( applicationDescription );
  }

  private void init( String appDescription ){
    addActionListener( new ActionListener(){
      public void actionPerformed( final ActionEvent e ){
        _aboutWindow.setVisible( true );
      }
    } );

    _aboutWindow = new AboutWindow( _appName, _appVersion, appDescription );
  }
}


