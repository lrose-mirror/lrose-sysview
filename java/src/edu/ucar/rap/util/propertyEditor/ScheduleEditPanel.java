// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:47:29 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.propertyEditor;

import java.beans.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.text.*;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.border.Border;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.util.time.Schedule;
import edu.ucar.rap.util.propertyEditor.*;
import edu.ucar.rap.util.time.CalendarWrapper;

public class ScheduleEditPanel extends PropertyEditPanel
{
  private JLabel firstScheduleDateLabel = null;
  private JRadioButton onceOnlyRB       = null;
  private JRadioButton repeatRB         = null;
  private ButtonGroup group             = null;
  private JLabel readLikeSentenceLabel  = null;

  private JTextField intervalTextField = null;
  private JComboBox intervalUnitJCombo = null;

  private JRadioButton untilRadio = null;
  private JRadioButton foreverRadio = null;
  private JLabel untilLabel = null;

  private PropertyEditorWithDialog firstScheduleDateEditor = null;
  private PropertyEditorWithDialog lastScheduleDateEditor = null;

  private CalendarWrapper firstScheduleDate = null;
  private CalendarWrapper lastScheduleDate = null;

  private Schedule theSchedule = null;

  public ScheduleEditPanel( String theValue, int rowNumber )
  {
    super();
    try
    {
      theSchedule = new Schedule( theValue );

      JPanel mainPanel = new JPanel( new BorderLayout() );

      this.setLayout( new BorderLayout() );
      this.add( mainPanel, BorderLayout.CENTER );

      firstScheduleDateLabel = new JLabel( "First time to run query " );
      onceOnlyRB       = new JRadioButton( "Execute query one time only", ! theSchedule.isQueryRepeats() );
      repeatRB = new JRadioButton( "Repeat query every", theSchedule.isQueryRepeats() );

      group = new ButtonGroup();
      group.add(onceOnlyRB);
      group.add(repeatRB);

      intervalTextField = new JTextField(5);
      intervalUnitJCombo = new JComboBox( Schedule.INTERVAL_UNIT_LIST );

      untilRadio = new JRadioButton( "", ! theSchedule.isForever() );
      foreverRadio = new JRadioButton( "forever", theSchedule.isForever() );
      untilLabel = new JLabel( "until" );
      ButtonGroup repeatGroup = new ButtonGroup();
      repeatGroup.add( untilRadio );
      repeatGroup.add( foreverRadio );

      firstScheduleDate = theSchedule.getStartDate();
      lastScheduleDate = theSchedule.getEndDate();
      firstScheduleDateEditor = getPropertyEditorWithDialog( firstScheduleDate, rowNumber );
      lastScheduleDateEditor = getPropertyEditorWithDialog( lastScheduleDate, rowNumber );

      JPanel startPanel = new JPanel( new FlowLayout( FlowLayout.LEFT ) );
      startPanel.add( firstScheduleDateLabel );
      startPanel.add( firstScheduleDateEditor );
      Border startBorder = BorderFactory.createEtchedBorder();
      startPanel.setBorder( startBorder );

      JPanel schedulePanel = new JPanel( new BorderLayout() );

      JPanel repeatPanel = new JPanel( new FlowLayout() );
      repeatPanel.add( repeatRB );
      repeatPanel.add( intervalTextField );
      repeatPanel.add( intervalUnitJCombo );
      repeatPanel.add( untilLabel );

      //      JPanel
      JPanel everySubPanel = new JPanel( new GridLayout( 2, 1 ) );

      JPanel upperEverySub = new JPanel( new FlowLayout( FlowLayout.LEFT ) );
      upperEverySub.add( untilRadio );
      upperEverySub.add( lastScheduleDateEditor );

      JPanel lowerEverySub = new JPanel( new FlowLayout( FlowLayout.LEFT ) );
      lowerEverySub.add( foreverRadio );

      everySubPanel.add( upperEverySub );
      everySubPanel.add( lowerEverySub );

      repeatPanel.add( everySubPanel );

      Border repeatBorder = BorderFactory.createEtchedBorder();
      schedulePanel.setBorder( repeatBorder );

      mainPanel.add( startPanel, BorderLayout.NORTH );
      mainPanel.add( schedulePanel, BorderLayout.CENTER );
      readLikeSentenceLabel = new JLabel(theSchedule.toString());
      mainPanel.add( readLikeSentenceLabel, BorderLayout.SOUTH );

      schedulePanel.add(repeatPanel, BorderLayout.SOUTH);
      JPanel onceOnlyPanel = new JPanel( new FlowLayout( FlowLayout.LEFT) );
      onceOnlyPanel.add(onceOnlyRB);
      schedulePanel.add(onceOnlyPanel, BorderLayout.NORTH);

      Border mainBorder = BorderFactory.createEtchedBorder();
      mainPanel.setBorder( mainBorder );

      setValue( theSchedule );
      updateWidgets();
      maybeDisableIntervalWidgets();

      /* add listeners */
      repeatRB.addActionListener( new RepeatListener( ));
      onceOnlyRB.addActionListener( new RepeatListener( ));
      intervalTextField.addKeyListener( new IntervalListener() );
      intervalTextField.addFocusListener( new IntervalListener() );
      intervalTextField.addActionListener( new IntervalListener() );

      firstScheduleDateEditor.addListener( new ScheduleDateListener() );
      lastScheduleDateEditor.addListener( new ScheduleDateListener() );

      intervalUnitJCombo.addItemListener( new OurItemListener() );

      untilRadio.addItemListener( new OurItemListener() );
      foreverRadio.addItemListener( new OurItemListener() );
    }
    catch( Throwable t )
    {
      Log.error( "ScheduleEditPanel: " , t );
    }
  }

  public ScheduleEditPanel( int rowNumber )
  {
    this( new Schedule().toString(), rowNumber );
  }

  private void updateDates()
  {
    firstScheduleDate = theSchedule.getStartDate();
    lastScheduleDate = theSchedule.getEndDate();
    firstScheduleDateEditor.setValue( firstScheduleDate );
    lastScheduleDateEditor.setValue( lastScheduleDate );

    maybeDisableIntervalWidgets();
  }

  public int getInterval( )
  {
    try
    {
      String theText = intervalTextField.getText();
      if( theText.trim().equalsIgnoreCase( "" ) )
      {
        theText = "1";
        intervalTextField.setText( theText );
      }
      return Integer.parseInt( theText );
    }
    catch( Throwable t )
    {
      repeatRB.setSelected( false );
      intervalTextField.setText( "1" );
      return 1;
    }
  }

  public String getIntervalUnits( )
  {
    return this.intervalUnitJCombo.getSelectedItem().toString();
  }

  public CalendarWrapper getFirstScheduleDateTime( )
  {
    String dateString = firstScheduleDateEditor.getValue().toString();
    CalendarWrapper date = CalendarWrapper.valueOf( dateString );
    return date;
  }

  public CalendarWrapper getLastScheduleDateTime( )
  {
    String dateString = lastScheduleDateEditor.getValue().toString();
    CalendarWrapper date = CalendarWrapper.valueOf( dateString );
    return date;
  }

  public boolean getRepeat( )
  {
    return repeatRB.isSelected();
  }

  public boolean isForever( )
  {
    return ( foreverRadio.isSelected() && foreverRadio.isEnabled() );
  }

  private PropertyEditorWithDialog getPropertyEditorWithDialog( CalendarWrapper theDate, int rowNumber )
  {
    boolean showTime = true;

    CalendarEditPanel widget = new CalendarEditPanel( theDate, showTime, "" );
    Object cancelValue = theDate;
    PropertyEditorWithDialog editor = new PropertyEditorWithDialog(
                                      theDate, widget, getName(), cancelValue, true, rowNumber );
    return editor;
  }

  private void recalculateValue()
  {
    theSchedule.setValue( this.getFirstScheduleDateTime(), this.getLastScheduleDateTime(), this.isForever(),
                          this.getRepeat(), this.getInterval(), this.getIntervalUnits() );
    super.setValue( theSchedule );
    updateWidgets();
  }

  private void updateWidgets()
  {
    updateDates();

    // Only update if the gui if different, else "infinite-ish awt" loop
    if( repeatRB.isSelected() != theSchedule.isQueryRepeats() )
    {
      repeatRB.setSelected( theSchedule.isQueryRepeats() );
    }

    String intervalText1 = intervalTextField.getText().trim();
    String intervalText2 = "" + theSchedule.getInterval();
    if( ! intervalText1.equalsIgnoreCase( intervalText2 ) )
    {
      intervalTextField.setText( intervalText2 );
    }

    String intervalUnit1 = ((String) intervalUnitJCombo.getSelectedItem()).trim();
    String intervalUnit2 = theSchedule.getRepeatIntervalUnits();
    if( ! intervalUnit1.equalsIgnoreCase( intervalUnit2 ) )
    {
      intervalUnitJCombo.setSelectedItem( intervalUnit2 );
    }

    boolean isForever = theSchedule.isForever();
    if( isForever() != isForever )
    {
      foreverRadio.setSelected( isForever );
    }

    maybeDisableIntervalWidgets();
    readLikeSentenceLabel.setText(theSchedule.toString());
  }

  private void maybeDisableIntervalWidgets()
  {
    boolean checked = ScheduleEditPanel.this.repeatRB.isSelected();

    ScheduleEditPanel.this.intervalTextField.setEnabled( checked );
    ScheduleEditPanel.this.intervalUnitJCombo.setEnabled( checked );

    ScheduleEditPanel.this.untilLabel.setEnabled( checked );
    ScheduleEditPanel.this.untilRadio.setEnabled( checked );
    ScheduleEditPanel.this.foreverRadio.setEnabled( checked );

    boolean isForever = ScheduleEditPanel.this.foreverRadio.isSelected();
    if( (checked) && (! isForever) )
    {
      ScheduleEditPanel.this.lastScheduleDateEditor.setEnabled( true );
    }
    else
    {
      ScheduleEditPanel.this.lastScheduleDateEditor.setEnabled( false );
    }
  }

  private void resetDateEditorCancelValues()
  {
    firstScheduleDateEditor.setCancelValue( CalendarWrapper.valueOf( theSchedule.getStartDate().toString() ) ); //clone
    CalendarWrapper theEnd = theSchedule.getEndDate();
    if( theEnd == null )
      lastScheduleDateEditor.setCancelValue( null );
    else
      lastScheduleDateEditor.setCancelValue( CalendarWrapper.valueOf( theSchedule.getEndDate().toString() ) ); //clone
  }

  private void rebuildPartOfValue( JComponent part )
  {
    Schedule ourValue = (Schedule) getValue();
    if( part == intervalTextField )
    {
      int i = 0;
      try
      {
        i = Integer.parseInt( intervalTextField.getText() );
      }
      catch( Throwable ignore )
      {
        i = 0;
      }

      ourValue.setInterval( i );
    }
    setValue( ourValue );
  }

/////////////////////////////////////////////////////////////////////////////////
  private class RepeatListener implements ActionListener
  {
    public void actionPerformed( ActionEvent e )
    {
      ScheduleEditPanel.this.recalculateValue();
    }
  }

/////////////////////////////////////////////////////////////////////////////////
  private class IntervalListener implements FocusListener, ActionListener, KeyListener
  {
    public void focusLost( FocusEvent e )
    {
      ScheduleEditPanel.this.rebuildPartOfValue( ScheduleEditPanel.this.intervalTextField );
    }

    public void focusGained( FocusEvent e )
    {
    }

    public void actionPerformed( ActionEvent e )
    {
      ScheduleEditPanel.this.rebuildPartOfValue( ScheduleEditPanel.this.intervalTextField );
    }

    public void keyTyped( KeyEvent e )
    {
    }

    public void keyPressed( KeyEvent e )
    {
      ScheduleEditPanel.this.rebuildPartOfValue( ScheduleEditPanel.this.intervalTextField );
    }

    public void keyReleased( KeyEvent e )
    {
    }
  }

/////////////////////////////////////////////////////////////////////////////////
  private class ScheduleDateListener implements IPropertyEditorListener
  {
    public void propertyChange( Object newValue )
    {
      ScheduleEditPanel.this.recalculateValue();
    }

    public void propertyChange( Object newValue, boolean comittingChange, int rowNumber )
    {
      if( comittingChange )
      {
        ScheduleEditPanel.this.recalculateValue();
        ScheduleEditPanel.this.resetDateEditorCancelValues();
      }
    }
  }

/////////////////////////////////////////////////////////////////////////////////
  private class OurItemListener implements ItemListener
  {
    public void itemStateChanged( ItemEvent ie )
    {
      ScheduleEditPanel.this.recalculateValue();
    }
  }
}


