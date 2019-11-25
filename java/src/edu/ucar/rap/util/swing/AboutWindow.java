// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:48:47 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/**
 * Created by braeckel on Oct 26, 2010
 */
package edu.ucar.rap.util.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

/**
 * A window for displaying About information concerning an application, such as that seen in most Help menus
 */
public class AboutWindow extends JFrame{
  /**
   * Application name, such as "JMDS", "AWOS Display" or "Tim's Magical Happy App"
   */
  private String _appName;
  /**
   * Application version, expected to be of the form "9.0" or "1.1.3"
   */
  private String _appVersion;

  private String _appDescription;

  /**
   *
   * @param applicationName such as "JMDS", "AWOS Display" or "Tim's Magical Happy App"
   * @param applicationVersion of the form "9.0" or "1.1.3"
   * @param appDescription a textual description of the application.  May be null
   */
  public AboutWindow( String applicationName, String applicationVersion, String appDescription ){
    super( "About "+applicationName );
    if( applicationName == null || applicationVersion == null ){
      throw new NullPointerException( );
    }
    _appName = applicationName;
    _appVersion = applicationVersion;
    _appDescription = appDescription;
    init();
  }

  private void init(){
    setResizable( false );
    //fixed size.  Can be overridden if needed
    setSize( 450, 300 );
    setBackground( Color.WHITE );

    setLayout( new BorderLayout() );

    //center panel (displaying versions and content)
    JPanel centerPanel = new JPanel( new BorderLayout() );
    centerPanel.setBackground( getBackground() );
    JLabel contentTitleLabel = new JLabel( _appName + " " +_appVersion, SwingConstants.CENTER );
    contentTitleLabel.setFont( new Font( "Arial", Font.BOLD, 24 ) );
    centerPanel.add( contentTitleLabel, BorderLayout.NORTH );
    if( _appDescription != null ){
      JTextArea descriptionLabel = new JTextArea( );
      //give us some space between the title and the content
      descriptionLabel.setText( "\n"+ _appDescription );
      descriptionLabel.setLineWrap( true );
      descriptionLabel.setWrapStyleWord( true );
      descriptionLabel.setEditable( false );
      descriptionLabel.setAlignmentY( 0.5f );
      centerPanel.add( descriptionLabel, BorderLayout.CENTER );
    }
    add( centerPanel, BorderLayout.CENTER );

    //bottom panel
    JButton closeButton = new JButton( "Close" );
    closeButton.addActionListener( new ActionListener(){
      public void actionPerformed( final ActionEvent e ){
        AboutWindow.this.setVisible( false );
      }
    } );

    JPanel bottomPanel = new JPanel();
    bottomPanel.setBackground( getBackground() );
    bottomPanel.add( closeButton );
    add( bottomPanel, BorderLayout.SOUTH );
  }
}


