// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:57:17 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.time;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import java.util.*;
import java.awt.event.*;

/**
 *
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: TimeZoneSelectorDialog.java,v 1.2 2012/09/25 16:51:55 gaydos Exp $
 */
public class TimeZoneSelectorDialog extends JDialog
{
  public static final String OK_ACTION_COMMAND     = "OK";
  public static final String CANCEL_ACTION_COMMAND = "Cancel";

  private JPanel mainPanel   = new JPanel( new BorderLayout() );
  private JPanel tzPanel     = new JPanel( new GridLayout( 1, 1 ) );
  private JPanel buttonPanel = new JPanel();

  private JButton okButton     = new JButton( OK_ACTION_COMMAND );
  private JButton cancelButton = new JButton( CANCEL_ACTION_COMMAND );

  private JList tzList = new JList();

  private DefaultListModel tzListModel = new DefaultListModel();

  private String _exitCommand = null;

  public TimeZoneSelectorDialog( Frame parent )
  {
    this( parent, null );
  }

  public TimeZoneSelectorDialog( Frame parent, String selectedTimeZone )
  {
    super( parent, true );

    initView();
    initList( selectedTimeZone );
  }

  private void initView()
  {
    tzList.setSelectionMode( ListSelectionModel.SINGLE_SELECTION );

    tzPanel.setBorder( new TitledBorder( "Time Zones" ) );
    tzPanel.add( new JScrollPane( tzList ) );

    buttonPanel.add( okButton );
    buttonPanel.add( cancelButton );

    mainPanel.add( tzPanel, BorderLayout.CENTER );
    mainPanel.add( buttonPanel, BorderLayout.SOUTH );

    getContentPane().add( mainPanel );

    okButton.addActionListener( new ButtonListener() );
    cancelButton.addActionListener( new ButtonListener() );
  }

  private void initList( String selectedTimeZone )
  {
    String[] timeZones = TimeZone.getAvailableIDs();

    /* build the list */
    tzListModel.clear();
    for( int i = 0; i < timeZones.length; i++ )
    {
      tzListModel.addElement( timeZones[i] );
    }
    tzList.setModel( tzListModel );

    /* select the default time zone */
    if( selectedTimeZone == null )
    {
      tzList.setSelectedIndex( 0 );
    }
    else
    {
      int selectedIndex = tzListModel.indexOf( selectedTimeZone );
      if( selectedIndex < 0 )
      {
        tzListModel.addElement( selectedTimeZone );
        selectedIndex = tzListModel.indexOf( selectedTimeZone );
      }
      tzList.setSelectedIndex( selectedIndex );
    }
  }

  public String getExitCommand()
  {
    return _exitCommand;
  }

  public String getSelectedTimeZone()
  {
    return (String) tzList.getSelectedValue();
  }

  public static void main( String[] args )
  {
    JFrame parent = new JFrame();
    TimeZoneSelectorDialog dialog = new TimeZoneSelectorDialog( parent, "America/New_York" );

    dialog.setSize( 300, 400 );
    dialog.setVisible( true );

    if( dialog.getExitCommand().equals( OK_ACTION_COMMAND ) )
    {
      System.out.println( dialog.getSelectedTimeZone() );
    }
    else if( dialog.getExitCommand().equals( CANCEL_ACTION_COMMAND ) )
    {
      System.out.println( "Cancel was pressed" );
    }

    System.exit( 0 );
  }

  class ButtonListener implements ActionListener
  {
    public void actionPerformed( ActionEvent e )
    {
      String actionCommand = e.getActionCommand();

      if( actionCommand.equals( OK_ACTION_COMMAND ) )
      {
        _exitCommand = OK_ACTION_COMMAND;
        setVisible( false );
      }
      else if( actionCommand.equals( CANCEL_ACTION_COMMAND ) )
      {
        _exitCommand = CANCEL_ACTION_COMMAND;
        setVisible( false );
      }
    }
  }
}


