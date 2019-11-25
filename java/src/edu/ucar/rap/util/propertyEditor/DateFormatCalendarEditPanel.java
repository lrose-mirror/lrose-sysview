// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:47:26 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.propertyEditor;

import java.beans.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.text.*;
import javax.swing.*;
import javax.swing.event.*;
import java.lang.reflect.Method;
import edu.ucar.rap.util.time.DateFormatCalendarWrapper;
import edu.ucar.rap.util.log.*;


/**
 * Visually edit a CalendarWrapper (a convenient wrapper around Calendar).
 * Fire PropertyChangeEvents when the value changes, ala the JavaBean standard.
 */
public class DateFormatCalendarEditPanel extends PropertyEditPanel
{
  private boolean allowsEdits = true;
  private boolean showTimeZone = true;
  public static String[] MONTHS = { "January", "February", "March", "April",
                                   "May", "June", "July", "August", "September",
                                   "October", "November", "December" };
  public static String[] WEEKDAYS = { "S", "M", "T", "W", "T", "F", "S" };
  public static int[]    MONTH_NUM_DAYS = { 31, 28, 31, 30, 31, 30, 31, 31, 30,
                                            31, 30, 31 };
  private int             day;
  private DayCell[]       dayCells;
  private JPanel          dayCellsPanel;
  private int             fixedHours;   // set via timeOfDay String
  private int             fixedMinutes; // set via timeOfDay String
  private int             fixedSeconds; // set via timeOfDay String
  private Font            font = new Font( "Courier New", Font.PLAIN, 14 );
  private Font            fontBold = new Font( "Courier New", Font.BOLD, 14 );
  private UpDownTextPanel hourPanel;
  private DateFormatCalendarWrapper maxTime;
  private DateFormatCalendarWrapper minTime;
  private UpDownTextPanel minutePanel;
  private JComboBox       monthComboBox;
  private UpDownTextPanel secondPanel;
  private boolean         showHoursOnly;
  private boolean         showTime;
  private String          timeOfDay;
  public String datePattern = "HHmm z dd MMM yy";
  public String timezone = "GMT";
  private int             upDownArrowSize = 6;
  private UpDownTextPanel yearPanel;

  public DateFormatCalendarEditPanel()
  {
    this( new DateFormatCalendarWrapper(), true, "" );
  }

  public DateFormatCalendarEditPanel( DateFormatCalendarWrapper theDate )
  {
    this( theDate, true, "" );
  }

  public DateFormatCalendarEditPanel( DateFormatCalendarWrapper theDate, boolean showTime )
  {
    this( theDate, showTime, "" , "HHmm z dd MMM yy", "GMT" );
  }

  public DateFormatCalendarEditPanel( DateFormatCalendarWrapper theDate, boolean showTime, String timeOfDay )
  {
    this( theDate, showTime, timeOfDay, true, "HHmm z dd MMM yy", "GMT" );
  }

  public DateFormatCalendarEditPanel( DateFormatCalendarWrapper theDate, boolean showTime, String timeOfDay, String datePattern, String timezone )
  {
    this( theDate, showTime, timeOfDay, true , datePattern, timezone );
  }

  public DateFormatCalendarEditPanel( DateFormatCalendarWrapper theDate, boolean showTime, String timeOfDay, boolean allowsEdits, String datePattern, String timezone )
  {
    super();
    this.allowsEdits = allowsEdits;
    this.datePattern = datePattern;
    this.timezone = timezone;
    try
    {
      this.showTime = showTime;
      this.showTimeZone = true;
      // If the XML configurable timeOfDay string is 00:00 (MM:SS) then don't let 'em edit minutes or seconds
      if( timeOfDay != null && timeOfDay.equals( "00:00" ) )
      {
        showHoursOnly = true;
      }
      else
      {
        showHoursOnly = false;
      }

      setTimeOfDay( timeOfDay );
      Font font = getFont();

      // Layout initialization:
      setLayout( new BorderLayout( 4, 4 ) );
      JPanel topPanel = new JPanel();
      add( topPanel, BorderLayout.NORTH );
      topPanel.setLayout( new BorderLayout( 15, 4 ) );

      monthComboBox = new JComboBox( MONTHS );
      monthComboBox.setFont( getFont() );
      topPanel.add( monthComboBox, BorderLayout.WEST );

      if( allowsEdits )
      {
        monthComboBox.addActionListener( new MonthListener() );
      }
      Method setYear = getClass().getDeclaredMethod( "setYear",
                       new Class[] { Integer.class } );
      yearPanel = new UpDownTextPanel( setYear, this, font, 0, 3000, 5, upDownArrowSize, allowsEdits );
      topPanel.add( yearPanel, BorderLayout.EAST );

      JSeparator horizontalBar = new JSeparator( JSeparator.HORIZONTAL );
      topPanel.add( horizontalBar, BorderLayout.SOUTH );

      dayCellsPanel = new JPanel();
      add( dayCellsPanel, BorderLayout.CENTER );
      dayCellsPanel.setLayout( new GridLayout( 0, 7, 2, 2 ) );

      if( showHoursOnly )
      {
        JPanel southPanel = new JPanel();
        add( southPanel, BorderLayout.SOUTH );
        southPanel.setLayout( new BorderLayout( 4, 0 ) );

        JSeparator horizontalBar2 = new JSeparator( JSeparator.HORIZONTAL );
        southPanel.add( horizontalBar2, BorderLayout.NORTH );

        JPanel hourWrapper = new JPanel();
        hourWrapper.setLayout( new GridLayout( 2, 1, 4, 1  ) );
        JLabel hourLabel = new JLabel( "Hour" );
        hourWrapper.add( hourLabel );
        Method setHour = getClass().getDeclaredMethod( "setHour",
                         new Class[] { Integer.class } );
        hourPanel = new UpDownTextPanel( setHour, this, font, 0, 23, 3, upDownArrowSize, allowsEdits );
        hourWrapper.add( hourPanel );
        southPanel.add( hourWrapper, BorderLayout.WEST );
      }
      else if( showTime )
      {
        JPanel southPanel = new JPanel();
        add( southPanel, BorderLayout.SOUTH );
        southPanel.setLayout( new BorderLayout( 4, 0 ) );

        JSeparator horizontalBar2 = new JSeparator( JSeparator.HORIZONTAL );
        southPanel.add( horizontalBar2, BorderLayout.NORTH );

        JPanel hourWrapper = new JPanel();
        hourWrapper.setLayout( new GridLayout( 2, 1, 4, 1  ) );
        JLabel hourLabel = new JLabel( "Hour" );
        hourWrapper.add( hourLabel );
        Method setHour = getClass().getDeclaredMethod( "setHour",
                         new Class[] { Integer.class } );
        hourPanel = new UpDownTextPanel( setHour, this, font, 0, 23, 3, upDownArrowSize, allowsEdits );
        hourWrapper.add( hourPanel );
        southPanel.add( hourWrapper, BorderLayout.WEST );

        JPanel minuteWrapper = new JPanel();
        minuteWrapper.setLayout( new GridLayout( 2, 1, 4, 1  ) );
        JLabel minuteLabel = new JLabel( "Minute" );
        minuteWrapper.add( minuteLabel );
        Method setMinute = getClass().getDeclaredMethod( "setMinute",
                         new Class[] { Integer.class } );
        minutePanel = new UpDownTextPanel( setMinute, this, font, 0, 59, 3, upDownArrowSize, allowsEdits );
        minuteWrapper.add( minutePanel );
        southPanel.add( minuteWrapper, BorderLayout.CENTER );

        JPanel secondWrapper = new JPanel();
        secondWrapper.setLayout( new GridLayout( 2, 1, 4, 1  ) );
        JLabel secondLabel = new JLabel( "Second" );
        secondWrapper.add( secondLabel );
        Method setSecond = getClass().getDeclaredMethod( "setSecond",
                         new Class[] { Integer.class } );
        secondPanel = new UpDownTextPanel( setSecond, this, font, 0, 59, 3, upDownArrowSize, allowsEdits );
        secondWrapper.add( secondPanel );
        southPanel.add( secondWrapper, BorderLayout.EAST );
        secondWrapper.setVisible( false );
        JLabel secondLabel2 = new JLabel( "                   " );
        southPanel.add( secondLabel2, BorderLayout.EAST );
      }

      // Prepare to become visible:
//      theDate.setShowTimeZone( showTimeZone );
      setValue( theDate );

      if( showHoursOnly )
      {
        this.setMinute( new Integer( 0 ) );
        this.setSecond( new Integer( 0 ) );
      }

      revalidateLayout();
    }
    catch( Throwable t )
    {
      System.out.println( "DateFormatCalendarEditPanel: " + t );
    }
  }

  public void arrangeDays()
  {
    dayCellsPanel.removeAll();

    int weekdayOfFirstDay = getWeekdayOfFirstDay( getMonth(), getYear() );
    int numDays = getMonthLength( getMonth(), getYear() );
    Dimension cellsize = getCellSize();

    if( day > numDays )
    {
      day = numDays;
    }

    for( int i = 0; i < 7; i++ )
    {
      dayCellsPanel.add( new WeekdayCell( WEEKDAYS[ i ], cellsize ) );
    }
    for( int i = 1; i < weekdayOfFirstDay ; i++ )
    {
      dayCellsPanel.add( new WeekdayCell( "", cellsize ) );
    }

    dayCells = new DayCell[ numDays ];
    for( int i = 0; i < numDays; i++ )
    {
      dayCells[ i ] = new DayCell( i + 1, cellsize, allowsEdits );
      dayCellsPanel.add( dayCells[ i ] );
    }
    dayCells[ day - 1 ].select();

    revalidateLayout();
  }

  private Dimension getCellSize()
  {
    FontMetrics fm = getFontMetrics( font );
    int cellPadding = 4;
    return new Dimension( fm.charWidth( '0' ) * 2 + cellPadding * 3,
                          fm.getHeight() + cellPadding * 2 );
  }

  public int getDay()
  {
    return day;
  }

  public Font getFont()
  {
    return font;
  }

  public Font getFontBold()
  {
    return fontBold;
  }

  public int getHour()
  {
    if( hourPanel == null )
    {
      return 0;
    }
    return hourPanel.getTextAsInt();
  }

  public int getMinute()
  {
    if( minutePanel == null )
    {
      return 0;
    }
    return minutePanel.getTextAsInt();
  }

  public int getMonth()
  {
    return( monthComboBox.getSelectedIndex() );
  }

  private int getMonthLength( int month, int year )
  {
    DateFormatCalendarWrapper theDate = (DateFormatCalendarWrapper) getValue();

    GregorianCalendar gc = (GregorianCalendar) theDate.getCalendar();
    if( month == 1 && gc.isLeapYear( year ) )
    {
      return 29;
    }
    else
    {
      return MONTH_NUM_DAYS[ month ];
    }
  }

  public int getSecond()
  {
    if( secondPanel == null )
    {
      return 0;
    }
    return secondPanel.getTextAsInt();
  }

  private int getWeekdayOfFirstDay( int month, int year )
  {
    Calendar cal = Calendar.getInstance();
    cal.set( year, month, 1 );
    return cal.get( Calendar.DAY_OF_WEEK );
  }

  public int getYear()
  {
    return yearPanel.getTextAsInt();
  }

  public void set( int newYear, int newMonth, int newDay )
  {
    // Watch out for leap year and short months...
    // Make sure to correct the day first...
    day = newDay;
    int numDays = getMonthLength( newMonth, newYear );
    if( day > numDays )
    {
      day = numDays;
    }
    DateFormatCalendarWrapper theDate = (DateFormatCalendarWrapper) getValue();
    theDate.set( Calendar.DAY_OF_MONTH, day );
    theDate.set( Calendar.MONTH, newMonth );
    theDate.set( Calendar.YEAR, newYear );
    yearPanel.setTextAsInt( newYear );
    monthComboBox.setSelectedIndex( newMonth );
    verifyTimeInRange();
    firePropertyChange();
  }

  public void setFont( Font f )
  {
    font = f;
    fontBold = new Font( font.getName(), Font.BOLD, font.getSize() );
    // Watch out for first time, these can be null.
    if( monthComboBox != null )
    {
      monthComboBox.setFont( font );
    }
    if( yearPanel != null )
    {
      yearPanel.setFont( font );
    }
    if( hourPanel != null )
    {
      hourPanel.setFont( font );
    }
    if( minutePanel != null )
    {
      minutePanel.setFont( font );
    }
    if( secondPanel != null )
    {
      secondPanel.setFont( font );
    }
  }

  protected void setHour( Integer hour )
  {
    // Called ONLY by UpDownTextPanel via Reflection.
    setTime( hour.intValue(), getMinute(), getSecond() );
  }

  protected void setMinute( Integer minute )
  {
    // Called ONLY by UpDownTextPanel via Reflection.
    setTime( getHour(), minute.intValue(), getSecond() );
  }

  protected void setSecond( Integer sec )
  {
    // Called ONLY by UpDownTextPanel via Reflection.
    setTime( getHour(), getMinute(), sec.intValue() );
  }

  private void setTime( int newHour, int newMinute, int newSecond )
  {
    DateFormatCalendarWrapper theDate = (DateFormatCalendarWrapper) getValue();

    theDate.set( Calendar.HOUR_OF_DAY, newHour );
    theDate.set( Calendar.MINUTE, newMinute );
    theDate.set( Calendar.SECOND, newSecond );

    verifyTimeInRange();
    if( showHoursOnly )
    {
      hourPanel.setTextAsInt( newHour );
    }
    else if( showTime )
    {
      hourPanel.setTextAsInt( newHour );
      minutePanel.setTextAsInt( newMinute );
      secondPanel.setTextAsInt( newSecond );
    }
    firePropertyChange();
  }

  private void setTimeOfDay( String timeOfDayString )
  {
    if( timeOfDayString == null )
    {
      timeOfDay = "";
    }
    if( showTime && timeOfDayString.length() != 0 )
    {
      //System.out.println( "Warning: inconsistent use of showTime and timeOfDay" );
      timeOfDay = "";
    }
    else if( timeOfDayString.length() == 0 )
    {
      timeOfDay = "";
    }
    else if( timeOfDayString.length() != 8 && timeOfDayString.length() != 5 )
    {
      System.out.println( "Warning: timeOfDay not formatted correctly; must be HH:MM:SS or MM:SS - " + timeOfDayString );
      timeOfDay = "";
    }
    else if( timeOfDayString.length() == 5 )
    {
      timeOfDay = timeOfDayString;
      try
      {
        //fixedHours   = Integer.valueOf( timeOfDay.substring( 0, 2 ) ).intValue();
        fixedMinutes = Integer.valueOf( timeOfDay.substring( 0, 2 ) ).intValue();
        fixedSeconds = Integer.valueOf( timeOfDay.substring( 3, 5 ) ).intValue();
      }
      catch( Throwable t )
      {
        System.out.println( "Warning: timeOfDay not formatted correctly; must be HH:MM:SS or MM:SS - " + timeOfDay + " : " + t );
      }
    }
    else
    {
      timeOfDay = timeOfDayString;
      try
      {
        fixedHours   = Integer.valueOf( timeOfDay.substring( 0, 2 ) ).intValue();
        fixedMinutes = Integer.valueOf( timeOfDay.substring( 3, 5 ) ).intValue();
        fixedSeconds = Integer.valueOf( timeOfDay.substring( 6, 8 ) ).intValue();
      }
      catch( Throwable t )
      {
        System.out.println( "Warning: timeOfDay not formatted correctly; must be HH:MM:SS or MM:SS - " + timeOfDay + " : " + t );
      }
    }
  }

  public void setTime( DateFormatCalendarWrapper newTime )
  {
    setValue( newTime );
    firePropertyChange();
  }

  public void setMaxTime( DateFormatCalendarWrapper newTime )
  {
    maxTime = newTime;
  }

  public void setMinTime( DateFormatCalendarWrapper newTime )
  {
    minTime = newTime;
  }

  public void setValue(  Object value )
  {
    DateFormatCalendarWrapper newDate = null;

    if( value == null )
    {
      value = DateFormatCalendarWrapper.now();
    }
    if( value instanceof DateFormatCalendarWrapper )
    {
      newDate = (DateFormatCalendarWrapper) value;
      newDate.setDateStyle( datePattern );
    }
    else
    {
      // must be a String...
      try
      {
//        newDate = new DateFormatCalendarWrapper(DateFormatCalendarWrapper.valueOf( value.toString() ));
        newDate = (DateFormatCalendarWrapper)DateFormatCalendarWrapper.valueOf( value.toString() , datePattern, timezone);
        newDate.setDateStyle( datePattern );
      }
      catch( Throwable t )
      {
        Log.error( "DateFormatCalendarEditPanel " , t );
        String title = " Bad selected time";
        String message = " The selected time is not a valid time format." +
        System.getProperty( "line.separator" ) + "Please re-select proper values.";
        showInYourFaceErrorMessage( title, message );
        return;
      }

    }
//    String tz = newDate.getTimeZoneID();
//    DateFormatCalendarWrapper newDateDateFormatCalendarWrapper = new DateFormatCalendarWrapper( newDate  );
//    newDateDateFormatCalendarWrapper.setShowTimeZone( showTimeZone );
//    super.setValue( newDateDateFormatCalendarWrapper );
    super.setValue( newDate);

    if( ! verifyTimeInRange() )
    {
      firePropertyChange();
    }

    set( newDate.getYear(), newDate.getMonth(), newDate.getDay() );
    if( timeOfDay.length() == 8 )
    {
      setTime( fixedHours, fixedMinutes, fixedSeconds );
    }
    else
    {
      setTime( newDate.getHour(), newDate.getMinute(), newDate.getSecond() );
    }
    arrangeDays( );
  }

  protected void setYear( Integer year )
  {
    // Called ONLY by UpDownTextPanel via Reflection.
    set( year.intValue(), getMonth(), getDay() );
    arrangeDays();
  }

  protected void showInYourFaceErrorMessage( final String title, final String message )
  {

      Thread runner = new Thread() {
        public void run()
        {
          try
          {
            JOptionPane.showConfirmDialog( null, message, title, JOptionPane.DEFAULT_OPTION, JOptionPane.ERROR_MESSAGE );
          }
          catch( Throwable t )
          {
            Log.error( "showConfirmDialog: " , t );
          }
        }
      };
    SwingUtilities.invokeLater( runner ); // !

  }


  private boolean verifyTimeInRange()
  {
    DateFormatCalendarWrapper theDate = (DateFormatCalendarWrapper) getValue();
    if( maxTime == null || minTime == null )
    {
      return true;
    }
    int compmax = theDate.compareTo( maxTime );
    int compmin = theDate.compareTo( minTime );
    if( compmax < 0 )
    {
//       System.out.println( "The Date " + theDate + "( " + theDate.getTime() + " ) is greater than the Max Date " + maxTime
//                          + "( " + maxTime.getTime() + " ) ");
       theDate.setTime( maxTime.getTime() );
      return false;
    }
    if( compmin > 0 )
    {
//      System.out.println( "The Date " + theDate + "( " + theDate.getTime() + " ) is less than the Min Date " + minTime
//                          + "( " + minTime.getTime() + " ) ");
      theDate.setTime( minTime.getTime() );
      return false;
    }
    return true;
  }

  //////////////////////////////////////////////////////////////////////////////
  class DayCell extends JPanel
  {
    private Dimension size;
    private Color selectedColor = Color.red;
    private Color unselectedColor = null;
    private boolean selected = false;
    private int day;

    public DayCell( int newDay, Dimension size )
    {
      this( newDay, size, true );
    }

    public DayCell( int newDay, Dimension size, boolean allowsEdits )
    {
      this.size = size;
      day = newDay;
      if( allowsEdits )
      {
        addMouseListener( new MouseListener() );
      }
      setSize( size );
      unselectedColor = getBackground();
    }

    public Dimension getPreferredSize()
    {
      return size;
    }

    public void paint( Graphics g )
    {
      super.paint( g );
      if( selected )
      {
        setBackground( selectedColor );
      }
      else
      {
        setBackground( unselectedColor );
      }
      g.setFont( DateFormatCalendarEditPanel.this.getFont() );
      FontMetrics fm = g.getFontMetrics();
      String dayString = "" + day;
      int dayX = ( getSize().width - fm.stringWidth( dayString ) ) / 2;
      int dayY = ( getSize().height - fm.getDescent() + fm.getAscent() ) / 2;
      g.drawString( dayString, dayX, dayY );
    }

    public void select()
    {
      for( int i = 0; i < dayCells.length; i++ )
      {
        if( dayCells[ i ].selected )
        {
          dayCells[ i ].deselect();
          break;
        }
      }
      selected = true;
      repaint();
    }

    public void deselect()
    {
      selected = false;
      repaint();
    }

    int getDay()
    {
      return day;
    }

    class MouseListener extends MouseAdapter
    {
      public void mousePressed( MouseEvent e )
      {
        select();
        set( getYear(), getMonth(), getDay() );
      }
    }
  }

  //////////////////////////////////////////////////////////////////////////////
  class WeekdayCell extends JPanel
  {
    private String day;
    private Dimension size;

    public WeekdayCell( String newDay, Dimension size )
    {
      this.size = size;
      day = newDay;
      setSize( size );
    }

    public Dimension getPreferredSize()
    {
      return size;
    }

    public void paint( Graphics g )
    {
      super.paint( g );
      g.setFont( getFontBold() );
      FontMetrics fm = g.getFontMetrics();
      int dayX = ( getSize().width - fm.stringWidth( day ) ) / 2;
      int dayY = ( getSize().height - fm.getDescent() + fm.getAscent() ) / 2;
      g.drawString( day, dayX, dayY );
    }
  }

  //////////////////////////////////////////////////////////////////////////////
  class MonthListener implements ActionListener
  {
    int selectedIndex = -1;
    public void actionPerformed( ActionEvent e )
    {
      try
      {
        final JComboBox cb = (JComboBox)e.getSource();
        int newIndex = cb.getSelectedIndex();
        if( newIndex != selectedIndex )
        {
          selectedIndex = newIndex;
          set( getYear(), getMonth(), getDay() );
          arrangeDays( );
        }
      }
      catch( Throwable t )
      {
        Log.error( "DateFormatCalendarEditPanel : Problem setting month", t );
      }
    }
  }
}



