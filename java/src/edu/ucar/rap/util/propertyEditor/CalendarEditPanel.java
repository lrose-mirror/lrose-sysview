// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
// ** Copyright UCAR (c) 1992 - 2012
// ** University Corporation for Atmospheric Research(UCAR)
// ** National Center for Atmospheric Research(NCAR)
// ** Research Applications Laboratory(RAL)
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
// ** 2012/9/24 14:47:52
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
package edu.ucar.rap.util.propertyEditor;

import edu.ucar.rap.util.log.Log;
import edu.ucar.rap.util.time.CalendarWrapper;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.lang.reflect.Method;
import java.text.DateFormatSymbols;
import java.util.Calendar;
import java.util.GregorianCalendar;

/**
 * Visually edit a CalendarWrapper (a convenient wrapper around Calendar).
 * Fire PropertyChangeEvents when the value changes, ala the JavaBean standard.
 */
public class CalendarEditPanel extends PropertyEditPanel
{
  private boolean allowsEdits = true;
  private boolean showTimeZone = true;
  private boolean _showCalendar = true; // show the button to open the calendar.
  public static String[] MONTHS = new DateFormatSymbols().getMonths();
    public static String[] WEEKDAYS = new DateFormatSymbols().getShortWeekdays();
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
    private Color           selectedColor = Color.red;
    private Color           unselectedColor = null;
    private CalendarWrapper maxTime;
    private CalendarWrapper minTime;
    private UpDownTextPanel hourPanel;
    private UpDownTextPanel minutePanel;
    private UpDownTextPanel secondPanel;
    private JComboBox       monthComboBox;
    private boolean         showHoursOnly;
    private boolean         showTime;
    private String          timeOfDay;
    private int             upDownArrowSize = 6;
    private UpDownTextPanel yearPanel;
    private String          displayTZ = "UTC";

    public CalendarEditPanel()
    {
      this( new CalendarWrapper(), true, "" );
    }

    public CalendarEditPanel( CalendarWrapper theDate )
    {
      this( theDate, true, "" );
    }

    public CalendarEditPanel( CalendarWrapper theDate, boolean showTime )
    {
      this( theDate, showTime, "" );
    }

    public CalendarEditPanel( CalendarWrapper theDate, boolean showTime, String timeOfDay )
    {
      this( theDate, showTime, timeOfDay, true );
    }

    public CalendarEditPanel( CalendarWrapper theDate, boolean showTime, String timeOfDay, boolean allowsEdits )
    {
      super();
      this.allowsEdits = allowsEdits;
      try
      {
        this.showTime = showTime;
        this.showTimeZone = false;
        // If the XML configurable timeOfDay string is 00:00 (MM:SS) then don't let 'em edit minutes or seconds
        showHoursOnly = timeOfDay != null && timeOfDay.equals( "00:00" );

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
        Method setYear = getClass().getDeclaredMethod( "setYear", Integer.class );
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
          Method setHour = getClass().getDeclaredMethod( "setHour", Integer.class );
          hourPanel = new UpDownTextPanel( setHour, this, font, 0, 23, 3, upDownArrowSize, allowsEdits );
          hourWrapper.add( hourPanel );
          southPanel.add( hourWrapper, BorderLayout.CENTER );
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
          Method setHour = getClass().getDeclaredMethod( "setHour", Integer.class );
          hourPanel = new UpDownTextPanel( setHour, this, font, 0, 23, 3, upDownArrowSize, allowsEdits );
          hourWrapper.add( hourPanel );
          southPanel.add( hourWrapper, BorderLayout.WEST );

          JPanel minuteWrapper = new JPanel();
          minuteWrapper.setLayout( new GridLayout( 2, 1, 4, 1  ) );
          JLabel minuteLabel = new JLabel( "Minute" );
          minuteWrapper.add( minuteLabel );
          Method setMinute = getClass().getDeclaredMethod( "setMinute", Integer.class );
          minutePanel = new UpDownTextPanel( setMinute, this, font, 0, 59, 3, upDownArrowSize, allowsEdits );
          minuteWrapper.add( minutePanel );
          southPanel.add( minuteWrapper, BorderLayout.CENTER );

          JPanel secondWrapper = new JPanel();
          secondWrapper.setLayout( new GridLayout( 2, 1, 4, 1  ) );
          JLabel secondLabel = new JLabel( "Second" );
          secondWrapper.add( secondLabel );
          Method setSecond = getClass().getDeclaredMethod( "setSecond", Integer.class );
          secondPanel = new UpDownTextPanel( setSecond, this, font, 0, 59, 3, upDownArrowSize, allowsEdits );
          secondWrapper.add( secondPanel );
          southPanel.add( secondWrapper, BorderLayout.EAST );

          JPanel timeOfDayPresetPanel = new JPanel( new GridLayout( 1, 3 ) );
          JButton beginOfDayButton = new JButton( "00:00:00" );
          JButton endOfDayButton = new JButton( "23:59:59" );
          JButton nowButton = new JButton( "Now" );
          beginOfDayButton.addActionListener( new PresetTimeListener( 0, 0, 0 ) );
          endOfDayButton.addActionListener( new PresetTimeListener( 23, 59, 59 ) );
          nowButton.addActionListener( new PresetTimeListener() );
          timeOfDayPresetPanel.add( beginOfDayButton );
          timeOfDayPresetPanel.add( nowButton );
          timeOfDayPresetPanel.add( endOfDayButton );
          southPanel.add( timeOfDayPresetPanel, BorderLayout.SOUTH );
        }

        // Prepare to become visible:
        theDate.setShowTimeZone( showTimeZone );
        setValue( theDate );

        if( showHoursOnly )
        {
          this.setMinute( 0 );
          this.setSecond( 0 );
        }

        revalidateLayout();
      }
      catch( Throwable t )
      {
        System.out.println( "CalendarEditPanel: " + t );
      }
    }

    public void arrangeDays()
    {
      dayCellsPanel.removeAll();

      int weekdayOfFirstDay = getWeekdayOfFirstDay( getMonth(), getYear() );
      int numDays = getMonthLength( getMonth(), getYear() );
      int dayOfMaxDate = getDayOfMaxDate( getMonth(), getYear() );
      int dayOfMinDate = getDayOfMinDate( getMonth(), getYear() );
      Dimension cellsize = getCellSize();

      if( day > numDays )
      {
        day = numDays;
      }

      for( int i = 1; i < 8; i++ ) // WEEKDAYS array is 1-based
      {
        dayCellsPanel.add( new WeekdayCell( WEEKDAYS[ i ], cellsize ) );
      }
      for( int i = 1; i < weekdayOfFirstDay ; i++ )
      {
        dayCellsPanel.add( new WeekdayCell( "", cellsize ) );
      }

      dayCells = new DayCell[ numDays ];
      DayCell lastValid = null;
      for( int i = 0; i < numDays; i++ )
      {
        if( i+1 >= dayOfMinDate && i+1 <= dayOfMaxDate ) {
          dayCells[ i ] = new DayCell( i + 1, cellsize, allowsEdits );
          dayCellsPanel.add( dayCells[ i ] );
          lastValid = dayCells[ i ];
        } else {
          WeekdayCell invalidCell = new WeekdayCell( Integer.toString( i + 1 ), cellsize );
          invalidCell.setFont( getFont() );
          invalidCell.setForeground( Color.GRAY );
          dayCellsPanel.add( invalidCell );
        }
      }
      if( dayOfMaxDate < day )
      {
        if( lastValid != null )
        {
          lastValid.select();
        }
      }
      else
      {
        dayCells[ day - 1 ].select();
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
      CalendarWrapper theDate = (CalendarWrapper) getValue();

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

  /**
   * Gets the day of the given month on which the maximum allowed date/time falls. If the maximum
   * does not fall in this month, but falls before it, Integer.MIN_VALUE is returned. If the maximum
   * does not fall in this month, but falls after it, Integer.MAX_VALUE is returned. Used to draw
   * the dates outside of the min/max date range differently from those within it.
   *
   * @param month  the integer month in who's context we want to evaluate the max allowed date/time
   * @param year   the integer year in who's context we want to evaluate the max allowed date/time
   * @return  Integer.MIN_VALUE if the max date is before this month, Integer.MAX_VALUE if the max
   *          date is after this month, or the day of this month on which the max date/time falls.
   */
  private int getDayOfMaxDate( int month, int year ) {
    if( maxTime == null ) {
      return Integer.MAX_VALUE;
    }
    int maxYear = maxTime.getYear();
    int maxMonth = maxTime.getMonth();
    if( maxYear == year && maxMonth == month ) {
      return maxTime.getDay();
    } else if( maxYear > year || ( maxYear == year && maxMonth > month ) ) {
      return Integer.MAX_VALUE;
    } else {
      return Integer.MIN_VALUE;
    }
  }

  /**
   * Gets the day of the given month on which the minimum allowed date/time falls. If the minimum
   * does not fall in this month, but falls before it, Integer.MIN_VALUE is returned. If the minimum
   * does not fall in this month, but falls after it, Integer.MAX_VALUE is returned. Used to draw
   * the dates outside of the min/max date range differently from those within it.
   *
   * @param month  the integer month in who's context we want to evaluate the min allowed date/time
   * @param year   the integer year in who's context we want to evaluate the min allowed date/time
   * @return  Integer.MIN_VALUE if the min date is before this month, Integer.MAX_VALUE if the min
   *          date is after this month, or the day of this month on which the min date/time falls.
   */
  private int getDayOfMinDate( int month, int year ) {
    if( minTime == null ) {
      return Integer.MIN_VALUE;
    }
    int minYear = minTime.getYear();
    int minMonth = minTime.getMonth();
    if( minYear == year && minMonth == month ) {
      return minTime.getDay();
    } else if( minYear > year || ( minYear == year && minMonth > month ) ) {
      return Integer.MAX_VALUE;
    } else {
      return Integer.MIN_VALUE;
    }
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
      CalendarWrapper theDate = (CalendarWrapper) getValue();
      theDate.set( Calendar.DAY_OF_MONTH, day );
      theDate.set( Calendar.MONTH, newMonth );
      theDate.set( Calendar.YEAR, newYear );
      yearPanel.setTextAsInt( newYear );
      monthComboBox.setSelectedIndex( newMonth );
      verifyTimeInRange();
      firePropertyChange();
    }

    public void setDisplayTimeZone( String displayTZ )
    {
      this.displayTZ = displayTZ;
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
      setTime( hour, getMinute(), getSecond() );
    }

    protected void setMinute( Integer minute )
    {
      // Called ONLY by UpDownTextPanel via Reflection.
      setTime( getHour(), minute, getSecond() );
    }

    protected void setSecond( Integer sec )
    {
      // Called ONLY by UpDownTextPanel via Reflection.
      setTime( getHour(), getMinute(), sec );
    }

    private void setTime( int newHour, int newMinute, int newSecond )
    {
      CalendarWrapper theDate = (CalendarWrapper) getValue();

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
        System.out.println( "Warning: inconsistent use of showTime and timeOfDay" );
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
          fixedMinutes = Integer.valueOf( timeOfDay.substring( 0, 2 ) );
          fixedSeconds = Integer.valueOf( timeOfDay.substring( 3, 5 ) );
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
          fixedHours   = Integer.valueOf( timeOfDay.substring( 0, 2 ) );
          fixedMinutes = Integer.valueOf( timeOfDay.substring( 3, 5 ) );
          fixedSeconds = Integer.valueOf( timeOfDay.substring( 6, 8 ) );
        }
        catch( Throwable t )
        {
          System.out.println( "Warning: timeOfDay not formatted correctly; must be HH:MM:SS or MM:SS - " + timeOfDay + " : " + t );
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
      arrangeDays();
    }

    public void setMinTime( CalendarWrapper newTime )
    {
      minTime = newTime;
      arrangeDays();
    }

  /**
   * Sets the interval on which hours must land. The interval is counted beginning with the
   * minimum value set on the hour panel (usually 0).
   *
   * @param interval the integer interval on which hours must land
   */
  public void setHourInterval( int interval ) {
    hourPanel.setInterval( interval );
  }

  public void setValue( Object value )
  {
    CalendarWrapper newDate;
    if( value == null )
    {
      value = CalendarWrapper.now();
    }
    if( value instanceof CalendarWrapper )
    {
      newDate = (CalendarWrapper) value;
    }
    else
    {
      // must be a String...
      newDate = CalendarWrapper.valueOf( value.toString() );
    }
    newDate.setShowTimeZone( showTimeZone );
    super.setValue( newDate );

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
    set( year, getMonth(), getDay() );
    arrangeDays();
  }

  private boolean verifyTimeInRange()
  {
    CalendarWrapper theDate = (CalendarWrapper) getValue();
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

  /**
   * Only call this before the panel is constructed.
   * @param show
   */
  private void showCalendar(boolean show) {
    _showCalendar = show;
  }

  /**
   * Sets the background color with which the selected day will be drawn.
   *
   * @param selectedColor  the Color to use as the background of the selected day
   */
  public void setSelectedColor( final Color selectedColor ) {
    this.selectedColor = selectedColor;
  }

  //////////////////////////////////////////////////////////////////////////////
    class DayCell extends JPanel
    {
      private Dimension size;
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
        g.setFont( CalendarEditPanel.this.getFont() );
        FontMetrics fm = g.getFontMetrics();
        String dayString = "" + day;
        int dayX = ( getSize().width - fm.stringWidth( dayString ) ) / 2;
        int dayY = ( getSize().height - fm.getDescent() + fm.getAscent() ) / 2;
        g.drawString( dayString, dayX, dayY );
      }

      public void select()
      {
        for( DayCell dayCell : dayCells ) {
          if( dayCell != null && dayCell.selected ) {
            dayCell.deselect();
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
      private Font font = getFontBold();

      public WeekdayCell( String newDay, Dimension size )
      {
        this.size = size;
        day = newDay;
        setSize( size );
      }

      public void setFont( Font newFont ) {
        font = newFont;
      }

      public Dimension getPreferredSize()
      {
        return size;
      }

      public void paint( Graphics g )
      {
        super.paint( g );
        g.setFont( font );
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
          Log.error( "CalendarEditPanel : Problem setting month", t );
        }
      }
    }

    class PresetTimeListener implements ActionListener
    {
      Integer hour   = null;
      Integer minute = null;
      Integer second = null;

      public PresetTimeListener()
      {
      }

      public PresetTimeListener( int hour, int minute, int second )
      {
        this.hour   = hour;
        this.minute = minute;
        this.second = second;
      }

      public void actionPerformed( ActionEvent e )
      {
        if( hour == null || minute == null || second == null )
        {
          /* set the current time of day */
          CalendarWrapper now      = CalendarWrapper.now();
          CalendarWrapper localNow = new CalendarWrapper( now.getDate(), displayTZ );
          setTime( now );
          setHour( localNow.getHour() );
          setMinute( localNow.getMinute() );
          setSecond( localNow.getSecond() );

        }
        else
        {
          /* use the preset time */
          setHour( hour );
          setMinute( minute );
          setSecond( second );
        }
      }
    }
}


