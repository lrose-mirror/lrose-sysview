// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
// ** Copyright UCAR (c) 1992 - 2012
// ** University Corporation for Atmospheric Research(UCAR)
// ** National Center for Atmospheric Research(NCAR)
// ** Research Applications Laboratory(RAL)
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
// ** 2012/9/24 14:48:3
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
package edu.ucar.rap.util.propertyEditor;

import edu.ucar.rap.util.time.CalendarWrapper;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.TimeZone;

/**
 *
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: DateEditPanel.java,v 1.11 2018/06/18 16:22:24 paddy Exp $
 */
public class DateEditPanel extends JPanel
{
  private CalendarWrapper _date = null;
  private CalendarWrapper _originalDate = null;
  //this fits a string like "2000-01-01 01:01:01".  Not clear how columns relate to # of characters, but this seems to
  //work
  private JTextField _dateTF = new JTextField( "2000-08-08 08:08:08UTC" );
  private JButton _editButton = new JButton( "..." );
  private String _title = null;
  private List _listeners = new ArrayList();
  private String _displayTZ = "UTC";
  private boolean _allowEdits = true;

  public DateEditPanel( CalendarWrapper date, String title )
  {
    this._date = date;
    this._title = title;

    _originalDate = date;

    if( this._title == null )
    {
      this._title = "";
    }

    if( date != null )
    {
      _originalDate = new CalendarWrapper( date );
    }

    updateText( _date );

    initView();
  }

  public DateEditPanel( CalendarWrapper date, String title, boolean allowEdits ) {
    _allowEdits = allowEdits;
    this._date = date;
    this._title = title;

    _originalDate = date;

    if( this._title == null )
    {
      this._title = "";
    }

    if( date != null )
    {
      _originalDate = new CalendarWrapper( date );
    }

    updateText( _date );

    initView();
  }

  private void initView()
  {
    setLayout( new GridBagLayout() );

    GridBagConstraints textFieldGBC = new GridBagConstraints( 0, 0, 3, 1, 1.0, 1.0, GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets( 0, 0, 0, 0 ), 1, 1 );
    GridBagConstraints buttonGBC    = new GridBagConstraints( 3, 0, 1, 1, 1.0, 1.0, GridBagConstraints.CENTER, GridBagConstraints.NONE, new Insets( 0, 0, 0, 0 ), 1, 1 );

    add( _dateTF, textFieldGBC );
    if ( _allowEdits) {
      add(_editButton, buttonGBC);

      _editButton.addActionListener(new ActionListener() {
                                      public void actionPerformed(ActionEvent e) {
                                        CalendarEditPanel cep = null;
                                        try {
                                          cep = new CalendarEditPanel(CalendarWrapper.valueOf(_dateTF.getText()), true, "", _allowEdits);
                                        } catch (Throwable t) {
                                          cep = new CalendarEditPanel(_originalDate, true, "", _allowEdits);
                                        }
                                        PropertyEditDialog ped = new PropertyEditDialog(null, cep, _title, cep.getValue());

                                        cep.setDisplayTimeZone(_displayTZ);

                                        ped.show();

                                        long localMillis = ((CalendarWrapper) cep.getValue()).getTime() * 1000;
                                        int gmtOffset = TimeZone.getTimeZone(_displayTZ).getOffset(localMillis);

                                        DateEditPanel.this.setDate(new CalendarWrapper(new Date(localMillis - gmtOffset),
                                          _displayTZ), true);
                                      }
                                    }
      );

      _dateTF.addKeyListener(new KeyListener() {
                               public void keyPressed(KeyEvent e) {
                               }

                               public void keyTyped(KeyEvent e) {
                               }

                               public void keyReleased(KeyEvent e) {
                                 JTextField dateTF = (JTextField) e.getSource();
                                 String dateStr = dateTF.getText();

                                 if (dateStr.length() != 19) {
                                   dateTF.setForeground(Color.red);
                                 } else {
                                   try {
                                     CalendarWrapper date = CalendarWrapper.valueOf(dateStr);
                                     dateTF.setForeground(Color.black);

                                     long localMillis = date.getTime() * 1000;
                                     int gmtOffset = TimeZone.getTimeZone(_displayTZ).getOffset(localMillis);

                                     DateEditPanel.this.setDate(new CalendarWrapper(new Date(localMillis - gmtOffset),
                                       _displayTZ), true);
                                   } catch (Throwable t) {
                                     dateTF.setForeground(Color.red);
                                   }
                                 }
                               }
                             }
      );
    }
    else {
      _dateTF.setEditable(false);
    }
  }

  protected void updateText( CalendarWrapper date )
  {
    String text;
    if( date == null )
    {
      text = "";
    }
    else
    {
      text = new CalendarWrapper( date.getDate(), _displayTZ ).toString();
    }
    int pos = _dateTF.getCaretPosition();
    _dateTF.setText( text );
    _dateTF.setCaretPosition( (pos < text.length() ) ? pos : 0 );
  }

  public void setDate( CalendarWrapper date, boolean notify )
  {
    this._date = date;
    updateText( date );

    if ( notify ) {
      notifyListeners();
    }
  }

  /**
   * Propagate being enabled/disabled to our children
   * @param enabled
   */
  public void setEnabled( boolean enabled )
  {
    super.setEnabled( enabled );
    for( Component child : getComponents() )
    {
      child.setEnabled( enabled );
    }
  }

  public void setDisplayTimeZone( String timeZoneString )
  {
    this._displayTZ = timeZoneString;
    _dateTF.setText( new CalendarWrapper( _date.getDate(), _displayTZ ).toString() );
  }

  public void setDateWithoutListenerNotify( CalendarWrapper date )
  {
    this._date = date;
    _dateTF.setText( new CalendarWrapper( date.getDate(), _displayTZ ).toString() );
  }

  public CalendarWrapper getDate()
  {
    return _date;
  }

  public void addListener( ActionListener listener )
  {
    if ( !_listeners.contains(listener) ) {
      _listeners.add(listener);
    }
  }

  public boolean removeListener( ActionListener listener )
  {
    return _listeners.remove( listener );
  }

  private void notifyListeners()
  {
    Iterator i = _listeners.iterator();
    for( Object _listener : _listeners )
    {
      ( (ActionListener) _listener ).actionPerformed( new ActionEvent( this, 0, "dateChanged" ) );
    }
  }

  public static void main( String[] args )
  {
    JDialog f = new JDialog();
    DateEditPanel dep = new DateEditPanel( CalendarWrapper.now(), "Date" );
    dep.addListener( new ActionListener()
      {
        public void actionPerformed( ActionEvent e )
        {
          System.out.println( "Date changed [reset slider]" );
        }
      }
    );
    f.getContentPane().add( dep );
    f.setSize( f.getPreferredSize().width + 30, f.getPreferredSize().height + 50 );
    f.show();
  }

  /**
   * Only call this before the panel is constructed.
   * @param allow
   */
  public void allowEdits(boolean allow) {
    _allowEdits = allow;
  }
}


