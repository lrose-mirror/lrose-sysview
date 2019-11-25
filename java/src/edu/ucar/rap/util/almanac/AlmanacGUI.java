// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:57:45 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.almanac;

import java.awt.*;
import javax.swing.*;
import edu.ucar.rap.util.propertyEditor.*;
import edu.ucar.rap.util.time.*;
import java.awt.event.*;
import java.util.*;

/**
 *
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: AlmanacGUI.java,v 1.2 2012/09/25 16:51:55 gaydos Exp $
 */
public class AlmanacGUI extends JFrame
{
  private static final String SUNRISE               = "Sun(rise/set)";
  private static final String CIVIL_TWILIGHT        = "Civil Twilight";
  private static final String NAUTICAL_TWILIGHT     = "Nautical Twilight";
  private static final String ASTRONOMICAL_TWILIGHT = "Astronomical Twilight";

  private JLabel _dateLabel     = new JLabel( "Date:" );
  private JLabel _latLabel      = new JLabel( "Lat:" );
  private JLabel _lonLabel      = new JLabel( "Lon:" );
  private JLabel _eventLabel    = new JLabel( "Event:" );
  private JLabel _sunRiseLabel  = new JLabel( "Sunrise: N/A" );
  private JLabel _sunSetLabel   = new JLabel( "Sunset: N/A" );
  private JLabel _moonLabel     = new JLabel( "Moon Illumination: N/A" );
  private JLabel _moonRiseLabel = new JLabel( "Moonrise: N/A" );
  private JLabel _moonSetLabel  = new JLabel( "Moonset: N/A" );

  private DateEditPanel _dateEditPanel = new DateEditPanel( new CalendarWrapper(), "Select Date" );

  private JTextField _latTF = new JTextField( "40.1853", 10 );
  private JTextField _lonTF = new JTextField( "-112.915", 10 );

  private DefaultComboBoxModel _eventCBModel = new DefaultComboBoxModel();

  private JComboBox _eventCB = new JComboBox( _eventCBModel );

  private JButton _calcButton = new JButton( "Calculate" );


  public AlmanacGUI()
  {
    initView();
  }


  private void initView()
  {
    Container     main = getContentPane();
    GridBagLayout gbl  = new GridBagLayout();

    main.setLayout( gbl );

    GridBagConstraints labelConstraints    = new GridBagConstraints( 0, 0, 1, 1, 1.0, 1.0, GridBagConstraints.EAST, GridBagConstraints.NONE, new Insets(0,0,0,0), 0, 0 );
    GridBagConstraints valueConstraints    = new GridBagConstraints( 1, 0, 1, 1, 1.0, 1.0, GridBagConstraints.WEST, GridBagConstraints.NONE, new Insets(0,0,0,0), 0, 0 );
    GridBagConstraints buttonConstraints   = new GridBagConstraints( 0, 4, 2, 1, 1.0, 1.0, GridBagConstraints.CENTER, GridBagConstraints.NONE, new Insets(0,0,0,0), 0, 0 );
    GridBagConstraints sunRiseConstraints  = new GridBagConstraints( 0, 5, 2, 1, 1.0, 1.0, GridBagConstraints.CENTER, GridBagConstraints.NONE, new Insets(0,0,0,0), 0, 0 );
    GridBagConstraints sunSetConstraints   = new GridBagConstraints( 0, 6, 2, 1, 1.0, 1.0, GridBagConstraints.CENTER, GridBagConstraints.NONE, new Insets(0,0,0,0), 0, 0 );
    GridBagConstraints moonConstraints     = new GridBagConstraints( 0, 7, 2, 1, 1.0, 1.0, GridBagConstraints.CENTER, GridBagConstraints.NONE, new Insets(0,0,0,0), 0, 0 );
    GridBagConstraints moonRiseConstraints = new GridBagConstraints( 0, 8, 2, 1, 1.0, 1.0, GridBagConstraints.CENTER, GridBagConstraints.NONE, new Insets(0,0,0,0), 0, 0 );
    GridBagConstraints moonSetConstraints  = new GridBagConstraints( 0, 9, 2, 1, 1.0, 1.0, GridBagConstraints.CENTER, GridBagConstraints.NONE, new Insets(0,0,0,0), 0, 0 );

    labelConstraints.gridy = 0;
    gbl.setConstraints( _dateLabel, labelConstraints );
    labelConstraints.gridy = 1;
    gbl.setConstraints( _latLabel, labelConstraints );
    labelConstraints.gridy = 2;
    gbl.setConstraints( _lonLabel, labelConstraints );
    labelConstraints.gridy = 3;
    gbl.setConstraints( _eventLabel, labelConstraints );

    main.add( _dateLabel );
    main.add( _latLabel );
    main.add( _lonLabel );
    main.add( _eventLabel );

    valueConstraints.gridy = 0;
    gbl.setConstraints( _dateEditPanel, valueConstraints );
    valueConstraints.gridy = 1;
    gbl.setConstraints( _latTF, valueConstraints );
    valueConstraints.gridy = 2;
    gbl.setConstraints( _lonTF, valueConstraints );
    valueConstraints.gridy = 3;
    gbl.setConstraints( _eventCB, valueConstraints );

    main.add( _dateEditPanel );
    main.add( _latTF );
    main.add( _lonTF );
    main.add( _eventCB );

    gbl.setConstraints( _calcButton, buttonConstraints );
    gbl.setConstraints( _sunRiseLabel, sunRiseConstraints );
    gbl.setConstraints( _sunSetLabel, sunSetConstraints );
    gbl.setConstraints( _moonLabel, moonConstraints );
    gbl.setConstraints( _moonRiseLabel, moonRiseConstraints );
    gbl.setConstraints( _moonSetLabel, moonSetConstraints );

    main.add( _calcButton );
    main.add( _sunRiseLabel );
    main.add( _sunSetLabel );
    main.add( _moonRiseLabel );
    main.add( _moonSetLabel );
    main.add( _moonLabel );

    _eventCBModel.addElement( SUNRISE );
    _eventCBModel.addElement( CIVIL_TWILIGHT );
    _eventCBModel.addElement( NAUTICAL_TWILIGHT );
    _eventCBModel.addElement( ASTRONOMICAL_TWILIGHT );

    _calcButton.addActionListener( new CalcActionListener() );

    setSize( getPreferredSize() );
    setTitle( "Sun and Moon Almanac" );
    updateDisplay();
  }


  public void setSize( Dimension d )
  {
    setSize( d.width, d.height );
  }


  public void setSize( int x, int y )
  {
    if( x > 270 ) x = 270;
    if( y > 270 ) y = 270;

    super.setSize( x, y );
  }


  private void updateDisplay()
  {
    try
    {
      String eventStr = (String) _eventCBModel.getSelectedItem();
      double event    = ( eventStr.equals( SUNRISE ) ? SunAlmanac.SUNRISE :
                        ( eventStr.equals( CIVIL_TWILIGHT ) ? SunAlmanac.CIVIL_TWILIGHT :
                        ( eventStr.equals( NAUTICAL_TWILIGHT ) ? SunAlmanac.NAUTICAL_TWILIGHT :
                        ( eventStr.equals( ASTRONOMICAL_TWILIGHT ) ? SunAlmanac.ASTROMONICAL_TWILIGHT : -9999 ) ) ) );

      Calendar rise = SunAlmanac.getSunrise( _dateEditPanel.getDate().getYear(),
                                          _dateEditPanel.getDate().getMonth() + 1,
                                          _dateEditPanel.getDate().getDay(),
                                          Double.parseDouble( _lonTF.getText() ),
                                          Double.parseDouble( _latTF.getText() ),
                                          event );
      Calendar set = SunAlmanac.getSunset( _dateEditPanel.getDate().getYear(),
                                          _dateEditPanel.getDate().getMonth() + 1,
                                          _dateEditPanel.getDate().getDay(),
                                          Double.parseDouble( _lonTF.getText() ),
                                          Double.parseDouble( _latTF.getText() ),
                                          event );

      _moonLabel.setText( "Moon Illumination: " + MoonAlmanac.getMoonIllumination(
        _dateEditPanel.getDate().getYear(),
        _dateEditPanel.getDate().getMonth() + 1,
        _dateEditPanel.getDate().getDay(),
        _dateEditPanel.getDate().getHour(),
        _dateEditPanel.getDate().getMinute(),
        _dateEditPanel.getDate().getSecond() ) + "%" );

      double[] moonRiseSet = MoonAlmanac.getMoonriseset( _dateEditPanel.getDate().getYear(),
                                                   _dateEditPanel.getDate().getMonth() + 1,
                                                   _dateEditPanel.getDate().getDay(),
                                                   Double.parseDouble( _lonTF.getText() ),
                                                   Double.parseDouble( _latTF.getText() ) );

      _moonRiseLabel.setText( "Moonrise: " + MoonAlmanac.hmString( moonRiseSet[0] ) );
      _moonSetLabel.setText( "Moonset: " + MoonAlmanac.hmString( moonRiseSet[1] ) );

      if( rise == null )
      {
        _sunRiseLabel.setText( "Sunrise: N/A" );
      }
      else
      {
        _sunRiseLabel.setText( "Sunrise: " + rise.getTime() );
      }

      if( set == null )
      {
        _sunSetLabel.setText( "Sunset: N/A" );
      }
      else
      {
        _sunSetLabel.setText( "Sunset: " + set.getTime() );
      }
    }
    catch( Throwable t )
    {
      t.printStackTrace();
      _sunRiseLabel.setText( "Parameters have errors" );
      _sunSetLabel.setText( "Parameters have errors" );
    }
  }


  public static void main( String[] args )
  {
    AlmanacGUI almanacgui = new AlmanacGUI();

    almanacgui.setDefaultCloseOperation( JFrame.EXIT_ON_CLOSE );
    almanacgui.setVisible( true );
  }


  class CalcActionListener implements ActionListener
  {
    public void actionPerformed( ActionEvent e )
    {
      updateDisplay();
    }
  }
}
