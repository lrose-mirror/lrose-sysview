// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:47:46 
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
import edu.ucar.rap.util.time.CalendarWrapper;
import edu.ucar.rap.util.time.ClimatologySpecification;
import edu.ucar.rap.util.time.ClimatologyCalendarWrapper;
import edu.ucar.rap.util.log.*;

/**
 * Just like CalendarEditPanel, except no year, minutes or seconds.
 * Note: hours might get ignored by client code, depending on context...
 * In other words, a lot of climo stuff uses 00:00:00 - 23:59:59
 */
public class ClimatologyCalendarEditPanel extends PropertyEditPanel
{
  private boolean allowsEdits = true;
  private boolean showTimeZone = true;
  public static String[] MONTHS = { "January", "February", "March", "April",
                                   "May", "June", "July", "August", "September",
                                   "October", "November", "December" };
  public static String[] WEEKDAYS = { "S", "M", "T", "W", "T", "F", "S" };
  public static int[]    MONTH_NUM_DAYS = { 31, 29, 31, 30, 31, 30, 31, 31, 30,
                                            31, 30, 31 }; // note the 29
  private int             day;
  private DayCell[]       dayCells;
  private JPanel          dayCellsPanel;
  private int             fixedHours;   // set via timeOfDay String
  private int             fixedMinutes; // set via timeOfDay String
  private int             fixedSeconds; // set via timeOfDay String
  private Font            font = new Font( "Courier New", Font.PLAIN, 14 );
  private Font            fontBold = new Font( "Courier New", Font.BOLD, 14 );
  private UpDownTextPanel hourPanel;
  private CalendarWrapper maxTime;
  private CalendarWrapper minTime;
  private JComboBox       monthComboBox;
  private boolean         showTime;
  private JPanel          southPanel;
  private String          timeOfDay;
  private int             upDownArrowSize = 6;

  public ClimatologyCalendarEditPanel()
  {
    this( new CalendarWrapper(), true, "" );
  }

  public ClimatologyCalendarEditPanel( CalendarWrapper theDate )
  {
    this( theDate, true, "" );
  }

  public ClimatologyCalendarEditPanel( CalendarWrapper theDate, boolean showTime )
  {
    this( theDate, showTime, "" );
  }

  public ClimatologyCalendarEditPanel( CalendarWrapper theDate, boolean showTime, String timeOfDay )
  {
    this( theDate, showTime, timeOfDay, true );
  }

  public ClimatologyCalendarEditPanel( CalendarWrapper theDate, boolean showTime, String timeOfDay, boolean allowsEdits )
  {
    super();
    this.allowsEdits = allowsEdits;
    try
    {
      this.showTime = showTime;
      this.showTimeZone = false;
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

      JSeparator horizontalBar = new JSeparator( JSeparator.HORIZONTAL );
      topPanel.add( horizontalBar, BorderLayout.SOUTH );

      dayCellsPanel = new JPanel();
      add( dayCellsPanel, BorderLayout.CENTER );
      dayCellsPanel.setLayout( new GridLayout( 0, 7, 2, 2 ) );

      // Hour (sometimes)
      southPanel = new JPanel();
      Method setHour = getClass().getDeclaredMethod( "setHour",
                       new Class[] { Integer.class } );
      hourPanel = new UpDownTextPanel( setHour, this, font, 0, 23, 3, upDownArrowSize, allowsEdits );
      if( showTime )
      {
        add( southPanel, BorderLayout.SOUTH );
        southPanel.setLayout( new BorderLayout( 4, 0 ) );

        JSeparator horizontalBar2 = new JSeparator( JSeparator.HORIZONTAL );
        southPanel.add( horizontalBar2, BorderLayout.NORTH );

        JPanel hourWrapper = new JPanel();
        hourWrapper.setLayout( new GridLayout( 2, 1, 4, 1  ) );
        JLabel hourLabel = new JLabel( "Hour" );
        hourWrapper.add( hourLabel );
        hourWrapper.add( hourPanel );
        southPanel.add( hourWrapper, BorderLayout.EAST );
      }

      // Prepare to become visible:
      theDate.setShowTimeZone( showTimeZone );
      setValue( theDate );
      revalidateLayout();
    }
    catch( Throwable t )
    {
      Log.error( "ClimatologyCalendarEditPanel: ", t );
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

    if( southPanel != null )
    {
      southPanel.removeAll();
    }
    if( showTime )
    {
      try
      {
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
        southPanel.add( hourWrapper, BorderLayout.EAST );
        int hour = ((CalendarWrapper)this.getValue()).getHour();
        hourPanel.setTextAsInt( hour );
      }
      catch( Throwable ignore )
      {
      }
    }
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
    return hourPanel.getTextAsInt();
  }

  public int getMinute()
  {
    return 0;
  }

  public int getMonth()
  {
    return( monthComboBox.getSelectedIndex() );
  }

  private int getMonthLength( int month, int year )
  {
    return MONTH_NUM_DAYS[ month ]; // Feb 29 - always
  }

  public int getSecond()
  {
    return 0;
  }

  private int getWeekdayOfFirstDay( int month, int year )
  {
    Calendar cal = Calendar.getInstance();
    cal.set( year, month, 1 );
    return cal.get( Calendar.DAY_OF_WEEK );
  }

  public int getYear()
  {
    return ClimatologySpecification.FIXED_YEAR;
  }

  public void set( int newMonth, int newDay )
  {
    // Watch out for leap year and short months...
    // Make sure to correct the day first...
    day = newDay;
    int numDays = getMonthLength( newMonth, ClimatologySpecification.FIXED_YEAR );
    if( day > numDays )
    {
      day = numDays;
    }
    CalendarWrapper theDate = (CalendarWrapper) getValue();
    theDate.set( Calendar.DAY_OF_MONTH, day );
    theDate.set( Calendar.MONTH, newMonth );
    monthComboBox.setSelectedIndex( newMonth );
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
    if( hourPanel != null )
    {
      hourPanel.setFont( font );
    }
  }

  protected void setHour( Integer hour )
  {
    // Called ONLY by UpDownTextPanel via Reflection.
    setTime( hour.intValue(), getMinute(), getSecond() );
  }

  private void setTime( int newHour, int newMinute, int newSecond )
  {
    CalendarWrapper theDate = (CalendarWrapper) getValue();

    theDate.set( Calendar.HOUR_OF_DAY, newHour );
    theDate.set( Calendar.MINUTE, newMinute );
    theDate.set( Calendar.SECOND, newSecond );

    if( showTime )
    {
      hourPanel.setTextAsInt( newHour );
    }
    firePropertyChange();
  }

  private void setTimeOfDay( String timeOfDayString )
  {
    if( timeOfDayString == null )
    {
      timeOfDay = "";
    }
    else if( timeOfDayString.length() == 0 )
    {
      timeOfDay = "";
    }
    else if( timeOfDayString.length() != 8 )
    {
      System.out.println( "Warning: timeOfDay not formatted correctly; must be HH:MM:SS - " + timeOfDayString );
      timeOfDay = "";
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
        System.out.println( "Warning: timeOfDay not formatted correctly; must be HH:MM:SS - " + timeOfDay + " : " + t );
      }
    }
  }

  public void setTime( CalendarWrapper newTime )
  {
    setValue( newTime );
    firePropertyChange();
  }

  public void setMaxTime( CalendarWrapper newTime )
  {
    maxTime = newTime;
  }

  public void setMinTime( CalendarWrapper newTime )
  {
    minTime = newTime;
  }

  public void setShowTime( boolean show )
  {
    showTime = show;
    arrangeDays();
  }

  public void setValue( Object value )
  {
    CalendarWrapper newDate = null;
    if( value == null )
    {
      value = new ClimatologyCalendarWrapper( CalendarWrapper.now() );
      newDate = (CalendarWrapper) value;
    }
    else if( value instanceof ClimatologyCalendarWrapper )
    {
      newDate = (CalendarWrapper) value;
    }
    else if( value instanceof CalendarWrapper )
    {
      newDate = new ClimatologyCalendarWrapper( (CalendarWrapper)value );
    }
    else
    {
      // must be a String...
      newDate = ClimatologyCalendarWrapper.makeClimatologyCalendarWrapper( value.toString() );
    }
    newDate.setShowTimeZone( showTimeZone );
    super.setValue( newDate );

    firePropertyChange();

    set( newDate.getMonth(), newDate.getDay() );
    setTime( newDate.getHour(), newDate.getMinute(), newDate.getSecond() );
    arrangeDays( );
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
      g.setFont( ClimatologyCalendarEditPanel.this.getFont() );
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
        set( getMonth(), getDay() );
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
          set( getMonth(), getDay() );
          arrangeDays( );
        }
      }
      catch( Throwable t )
      {
        Log.error( "ClimatologyCalendarEditPanel : Problem setting month", t );
      }
    }
  }
}



