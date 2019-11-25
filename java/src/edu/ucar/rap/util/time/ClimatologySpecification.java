// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:57:1 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.time;

import java.util.*;
import edu.ucar.rap.util.log.*;

/**
 * Holds options for slicing & dicing climo.
 * Refer to: edu.ucar.rap.util.propertyEditor.ClimatologyEditPanel for a UI.
 */
public class ClimatologySpecification
{
  public static final String    HOUR            = "hour";
  public static final String    DAY             = "day";
  public static final String    WEEK            = "week";
  public static final String    MONTH           = "month";

  public static final String    BROKEN_DOWN_BY  = "broken down by ";
  public static final String    CLIMATOLOGY_FOR = "Climatology for ";
  public static final String    DIURNAL         = "(diurnal)";
  public static final String    DIURNAL_OPTION  = "Diurnal analysis";
  public final static int       FIXED_YEAR      = 2000; // a leap year.  Don't change.
  public static final String    FOR_ALL_YEARS   = "for all years";
  public static final String    FOR_YEARS_FROM  = "for the years from ";
  public static final String    NOW             = "now";
  public static final String    PERIOD          = "period ";
  public static final String    STARTING_AT     = "starting at ";
  public static final String    TO              = "to ";

  public static final String[]  INCREMENT_LIST    = new String[]  { HOUR, DAY, WEEK, MONTH };
  public static final int[]     INCREMENT_LENGTHS = new int[]  { 3600, 86400, 604800, 2419200 };
  public static       HashMap   INCREMENT_MAP   = null;
  public static final String    DEFAULT_VALUE   = "1 " + MONTH + " " + PERIOD +
                                                  STARTING_AT + NOW + " " + BROKEN_DOWN_BY +
                                                  HOUR + " " + DIURNAL;
  public static int[]           MONTH_NUM_DAYS = { 31, 29, 31, 30, 31, 30, 31, 31, 30,
                                                   31, 30, 31 };

  private boolean         allYears           = true;
  private String          breakDownIncrement = DAY;
  private boolean         brokenDown         = true;
  private boolean         diurnal            = false;
  private int             fromYear           = -1;
  private int             periodNum          = 1;
  private String          periodIncrement    = MONTH;
  private CalendarWrapper startDate          = new ClimatologyCalendarWrapper( CalendarWrapper.now() );
  private int             toYear             = -1;

  static
  {
    INCREMENT_MAP = new HashMap();
    for( int i = 0; i < INCREMENT_LIST.length; i++ )
    {
      INCREMENT_MAP.put( INCREMENT_LIST[ i ], new Integer( INCREMENT_LENGTHS[ i ] ));
    }
  }

  public ClimatologySpecification()
  {
    setValue( DEFAULT_VALUE );
  }

  public ClimatologySpecification( String init )
  {
    this();
    setValue( init );
  }

  public boolean diurnalIsViableOption()
  {
    // OK to allow the user the option of a diurnal analysis IF
    // the breakdown interval is one hour or less AND
    // total period is some positive integral number of complete days.
    Integer periodIncrementLengthInteger = (Integer) INCREMENT_MAP.get( getPeriodIncrement() );
    int periodIncrementLength = periodIncrementLengthInteger.intValue();
    float period = periodIncrementLength * getPeriodNumber();
    float breakDown = (float) getBreakDownTotalLength();
    float dayLength = (float) ((Integer) INCREMENT_MAP.get( DAY )).intValue();
    float hourLength = (float) ((Integer) INCREMENT_MAP.get( HOUR )).intValue();
    boolean periodIsMultipleOfDay = ( period % dayLength == 0 );
    boolean breakDownIsOneHourOrLess = ( breakDown <= hourLength );
    boolean diurnalOK = ( brokenDown && periodIsMultipleOfDay && breakDownIsOneHourOrLess );
    return diurnalOK;
  }

  public CalendarWrapper getAbsoluteEndDate()
  {
    // Apply the "to year" to the end date...
    int toYear = getToYear();
    CalendarWrapper endDate = new CalendarWrapper( getEndDate() );
    endDate.set( Calendar.YEAR, toYear );
    return endDate;
  }

  public CalendarWrapper getAbsoluteStartDate()
  {
    // Apply the "from year" to the start date...
    int fromYear = getFromYear();
    CalendarWrapper startDateCopy = new CalendarWrapper( startDate );
    startDateCopy.set( Calendar.YEAR, fromYear );
    return startDateCopy;
  }

  public boolean getAllYears()
  {
    return allYears;
  }

  public String getBreakDownIncrement()
  {
    return breakDownIncrement;
  }

  public String[] getBreakDownList()
  {
    String periodInc = getPeriodIncrement();
    int indexOfIncrement = -1;
    for( int i = 0; i < INCREMENT_LIST.length; i++ )
    {
      if( INCREMENT_LIST[ i ].equals( periodInc ) )
      {
        indexOfIncrement = i;
        break;
      }
    }
    String[] retVal = new String[ indexOfIncrement + 1 ];
    for( int i = 0; i <= indexOfIncrement; i++ )
    {
      retVal[ i ] = INCREMENT_LIST[ i ];
    }
    return retVal;
  }

  public int getBreakDownTotalLength()
  {
    Integer breakDownIncrementLengthInteger = (Integer) INCREMENT_MAP.get( getBreakDownIncrement() );
    int breakDownIncrementLength = breakDownIncrementLengthInteger.intValue();
    return breakDownIncrementLength;
  }

  public boolean getBrokenDown()
  {
    return brokenDown;
  }

  private int getCalendarField( String periodInc )
  {
    if( HOUR.equals( periodInc ) )
    {
      return Calendar.HOUR;
    }
    if( DAY.equals( periodInc ) )
    {
      return Calendar.DAY_OF_YEAR;
    }
    if( WEEK.equals( periodInc ) )
    {
      return Calendar.WEEK_OF_YEAR;
    }
    if( MONTH.equals( periodInc ) )
    {
      return Calendar.MONTH;
    }
    return -1;
  }

  public boolean getDiurnal()
  {
    return diurnal;
  }

  public CalendarWrapper getEndDate()
  {
    CalendarWrapper endDate = new ClimatologyCalendarWrapper( startDate );
    int field = getCalendarField( getPeriodIncrement() );
    int amount = getPeriodNumber();
    endDate.add( field, amount );
    endDate.add( Calendar.SECOND, -1 );
    if( breakDownIncrement.equals( MONTH ))
    {
      int numDays = MONTH_NUM_DAYS[ endDate.getMonth() ];
      endDate.set( Calendar.DAY_OF_MONTH, numDays );
      endDate.set( Calendar.HOUR_OF_DAY, 23 );
      endDate.set( Calendar.MINUTE, 59 );
      endDate.set( Calendar.SECOND, 59 );
    }
    return endDate;
  }

  public int getFromYear()
  {
    if( fromYear == -1 )
    {
      fromYear = 1970;
    }
    return fromYear;
  }

  public String getPeriodIncrement()
  {
    return periodIncrement;
  }

  public int getPeriodNumber()
  {
    return periodNum;
  }

  public int getPeriodTotalLength()
  {
    long startLong = getStartDate().getTime();
    long endLong = getEndDate().getTime();
    long delta = endLong - startLong;
    return (int) delta + 1;
  }

  public CalendarWrapper getStartDate()
  {
    return startDate;
  }

  public int getToYear()
  {
    if( toYear == -1 )
    {
      toYear = CalendarWrapper.now().getYear();
    }
    return toYear;
  }

  public void setAllYears( boolean allOfEm )
  {
    allYears = allOfEm;
  }

  public void setBreakDownIncrement( String breakDownInc )
  {
    breakDownIncrement = breakDownInc;
    if( breakDownIncrement.equals( MONTH ))
    {
      ClimatologyCalendarWrapper cal = (ClimatologyCalendarWrapper)getStartDate();
      cal.set( Calendar.HOUR_OF_DAY, 0 );
      cal.set( Calendar.MONTH, cal.getMonth() );
      cal.set( Calendar.DAY_OF_MONTH, 1 );
      setStartDate( cal );
    }
    if( breakDownIncrement.equals( WEEK ))
    {
      ClimatologyCalendarWrapper cal = (ClimatologyCalendarWrapper)getStartDate();
      cal.set( Calendar.HOUR_OF_DAY, 0 );
      setStartDate( cal );
    }
    if( breakDownIncrement.equals( DAY ))
    {
      ClimatologyCalendarWrapper cal = (ClimatologyCalendarWrapper)getStartDate();
      cal.set( Calendar.HOUR_OF_DAY, 0 );
      setStartDate( cal );
    }
  }

  /**
   * Called when the increment no longer exists because the period changed.
   */
  public void setBreakDownIncrement()
  {
    String periodInc = getPeriodIncrement();
    int indexOfIncrement = -1;
    for( int i = 0; i < INCREMENT_LIST.length; i++ )
    {
      if( INCREMENT_LIST[ i ].equals( periodInc ) )
      {
        indexOfIncrement = i;
        break;
      }
    }
    breakDownIncrement = INCREMENT_LIST[ indexOfIncrement ];
    setBreakDownIncrement( breakDownIncrement );
  }

  public void setBrokenDown( boolean broke )
  {
    brokenDown = broke;
  }

  public void setDiurnal( boolean useDiurnal )
  {
    diurnal = useDiurnal;
  }

  public void setFromYear( int year )
  {
    fromYear = year;
  }

  public void setPeriodIncrement( String periodInc )
  {
    periodIncrement = periodInc;
  }

  public void setPeriodNumber( int periodNumber )
  {
    periodNum = periodNumber;
  }

  public void setStartDate( CalendarWrapper start )
  {
    startDate = start;
  }

  public void setToYear( int year )
  {
    toYear = year;
  }

  public void setValue( Object o )
  {
    if( o == null || ( !( o instanceof String ) && !( o instanceof ClimatologySpecification ) ) )
      return;

    String theString = o.toString();
    if( theString.equals( "" ) )
    {
      theString          = ClimatologySpecification.DEFAULT_VALUE;
      periodNum          = 1;
      periodIncrement    = MONTH;
      startDate          = new ClimatologyCalendarWrapper( CalendarWrapper.now() );
      breakDownIncrement = DAY;
      fromYear           = -1;
      toYear             = -1;
      allYears           = true;
      brokenDown         = true;
      diurnal            = false;
      return;
    }

    try
    {
      // DEFAULT = 1 month period starting at now broken down by hour (diurnal)
      StringTokenizer toke = new StringTokenizer( theString );
      String tokeString = toke.nextToken(); // 1
      String periodNumString = tokeString;
      periodNum = Integer.parseInt( periodNumString );
      periodIncrement = toke.nextToken(); // month
      tokeString = toke.nextToken(); // period
      tokeString = toke.nextToken(); // starting
      tokeString = toke.nextToken(); // at
      tokeString = toke.nextToken(); // "now" or month
      if( tokeString.equals( NOW ) )
      {
        startDate = new ClimatologyCalendarWrapper( CalendarWrapper.now() );
        startDate.set( Calendar.HOUR_OF_DAY, 0 );
        startDate.set( Calendar.MINUTE, 0 );
        startDate.set( Calendar.SECOND, 0 );
      }
      else // month
      {
        String startString = tokeString;
        tokeString = toke.nextToken(); // day
        startString += " " + tokeString;
        tokeString = toke.nextToken(); // hhmmss
        startString += " " + tokeString;
        startDate = ClimatologyCalendarWrapper.makeClimatologyCalendarWrapper( startString );
      }
      if( toke.hasMoreTokens() )
      {
        tokeString = toke.nextToken(); // "broken" or "for"
      }
      else
      {
        tokeString = null;
      }
      brokenDown = false;
      allYears   = true;
      diurnal    = false;
      fromYear = -1;
      toYear   = -1;
      if( tokeString != null && tokeString.equals( "broken" ) )
      {
        brokenDown = true;
        tokeString = toke.nextToken(); // down
        tokeString = toke.nextToken(); // by
        breakDownIncrement = toke.nextToken(); // hour
        if( toke.hasMoreTokens() )
        {
          tokeString = toke.nextToken(); // "(diurnal)" or "for"
        }
        else
        {
          tokeString = null;
        }
        if( tokeString != null && tokeString.equals( "(diurnal)" ) )
        {
          diurnal = true;
          if( toke.hasMoreTokens() )
          {
            tokeString = toke.nextToken(); // "for"
          }
          else
          {
            tokeString = null;
          }
        }
      }
      if( tokeString != null ) // "for"
      {
        allYears = false;
        tokeString = toke.nextToken(); // the
        tokeString = toke.nextToken(); // years
        tokeString = toke.nextToken(); // from
        String fromYearString = toke.nextToken(); // 1999
        fromYear = Integer.parseInt( fromYearString );
        tokeString = toke.nextToken(); // to
        String toYearString = toke.nextToken(); // 2003
        toYear = Integer.parseInt( toYearString );
      }
    }
    catch( Throwable t )
    {
      Log.error( "ClimatologySpecification.setValue() cant parse stuff", t );
      periodNum          = 1;
      periodIncrement    = MONTH;
      startDate          = new ClimatologyCalendarWrapper( CalendarWrapper.now() );
      breakDownIncrement = DAY;
      fromYear           = -1;
      toYear             = -1;
      allYears           = true;
      brokenDown         = true;
      diurnal            = false;
    }
    if( diurnal && ! diurnalIsViableOption() )
    {
      diurnal = false;
    }
  }

  public String toString()
  {
    // DEFAULT = 1 month period starting at now broken down by hour (diurnal)
    StringBuffer sb = new StringBuffer( "" );
    sb.append( "" + periodNum );
    sb.append( " " + periodIncrement + " " + PERIOD + STARTING_AT );
    sb.append( startDate.toString() );
    if( brokenDown )
    {
      sb.append( " " + BROKEN_DOWN_BY  + breakDownIncrement );
    }
    if( diurnal && ! diurnalIsViableOption() )
    {
      diurnal = false;
    }
    if( diurnal )
    {
      sb.append( " " + DIURNAL );
    }
    if( ! allYears )
    {
      sb.append( " " + FOR_YEARS_FROM + fromYear + " " + TO + toYear );
    }
    return sb.toString();
  }
}



