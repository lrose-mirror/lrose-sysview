// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:57:9 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.time;

import java.util.StringTokenizer;
import java.util.Calendar;
import java.util.NoSuchElementException;
import edu.ucar.rap.util.log.Log;

public class Schedule implements java.io.Serializable
{
  public static final String MINUTE = "minute(s)";
  public static final String HOUR   = "hour(s)";
  public static final String DAY    = "day(s)";
  public static final String WEEK   = "week(s)";
  public static final String MONTH  = "month(s)";
  public static final String[] INTERVAL_UNIT_LIST = new String[]
                               { HOUR, MINUTE, DAY, WEEK, MONTH };
  public static final String NOW = "NOW";
  public static final String RUN_ONCE_AT = "Run query once at ";
  public static final String RUN_QUERY   = "Run query ";
  public static final String DEFAULT_VALUE = RUN_ONCE_AT + NOW;

  private CalendarWrapper startDate;
  private CalendarWrapper endDate;
  private boolean forever = false;
  private boolean queryRepeats = false;
  private int repeatInterval = 1;
  private String repeatIntervalUnits = DAY;

  public Schedule( )
  {
    startDate = CalendarWrapper.now();
    endDate = CalendarWrapper.now();
  }

  public Schedule( String theString )
  {
    this();
    setValue( theString );
  }

  public void setInterval( int newInterval )
  {
    this.repeatInterval = newInterval;
  }

  public int getInterval( )
  {
    return repeatInterval;
  }

  public void setValue( CalendarWrapper startDate, CalendarWrapper endDate, boolean forever,
                        boolean queryRepeats, int repeatInterval, String repeatIntervalUnits )
  {
    String wordUp = "";
    if( !queryRepeats )
    {
      // case 1
      wordUp = RUN_ONCE_AT + startDate.toString();
    }
    else if( forever )
    {
      // case 2
      wordUp = RUN_QUERY + "at " + startDate.toString() + " and repeat every " + repeatInterval + " " + repeatIntervalUnits;
    }
    else
    {
      // case 3
      wordUp = RUN_QUERY + "from " + startDate.toString() + " to " + endDate.toString() +
             " and repeat every " + repeatInterval + " " + repeatIntervalUnits;
    }
    setValue( wordUp );
  }

  /**
   * 3 cases...
   * 1) Run query once at dt
   * 2) Run query at dt and repeat every N units
   * 3) Run query from dt to dt and repeat every N units
   */
  public void setValue( Object o )
  {
    if( o == null || ( !( o instanceof String ) && !( o instanceof Schedule ) ) )
      return;

    String theString = o.toString();
    if( theString.equals( "" ) )
    {
      theString = Schedule.DEFAULT_VALUE; // "Run query once at NOW"
      startDate = CalendarWrapper.now();
      forever = false;
      queryRepeats = false;
      endDate = startDate;
      return;
    }

    try
    {
      // The first two tokens are always "Run query" ...
      StringTokenizer toke = new StringTokenizer( theString );
      String runString = toke.nextToken();
      String queryString = toke.nextToken();
      String caseDifferentiatingString = toke.nextToken();
      if( caseDifferentiatingString.equals( "once" ) )
      {
        // case 1
        String atString = toke.nextToken();
        String startString = toke.nextToken() + " " + toke.nextToken();
        startDate = CalendarWrapper.valueOf( startString );
        forever = true; // not really
        queryRepeats = false;
        return;
      }
      else if( caseDifferentiatingString.equals( "at" ) )
      {
        // case 2
        String startString = toke.nextToken() + " " + toke.nextToken();
        startDate = CalendarWrapper.valueOf( startString );
        String andString = toke.nextToken();
        String repeatString = toke.nextToken();
        String everyString = toke.nextToken();
        String repeatIntervalString = toke.nextToken();
        repeatInterval = Integer.parseInt( repeatIntervalString );
        repeatIntervalUnits = toke.nextToken();

        boolean found = isUnitsValid( repeatIntervalUnits );
        if( !found )
          throw new Exception( "Invalid Repeats Unit found. Units = " + repeatIntervalUnits );

        queryRepeats = true;
        forever = true;
        if( repeatInterval <= 0 )
        {
           repeatInterval = 1;
        }
        return;
      }
      else if( caseDifferentiatingString.equals( "from" ) )
      {
        // case 3
        String startString = toke.nextToken() + " " + toke.nextToken();
        startDate = CalendarWrapper.valueOf( startString );
        String toString = toke.nextToken();
        String endString = toke.nextToken() + " " + toke.nextToken();
        endDate = CalendarWrapper.valueOf( endString );
        String andString = toke.nextToken();

        String repeatString = toke.nextToken();
        String everyString = toke.nextToken();
        String repeatIntervalString = toke.nextToken();
        repeatInterval = Integer.parseInt( repeatIntervalString );
        repeatIntervalUnits = toke.nextToken();

        boolean found = isUnitsValid( repeatIntervalUnits );
        if( !found )
          throw new Exception( "Invalid Repeats Unit found. Units = " + repeatIntervalUnits );

        queryRepeats = true;
        forever = false;
        if( repeatInterval <= 0 )
        {
           repeatInterval = 1;
        }
        return;
      }
      else
      {
        Log.error( "Schedule.setValue() cant parse stuff: " + theString, null );
      }
    }
    catch( Throwable t )
    {
      // No end date
      Log.error( "Schedule.setValue() cant parse stuff", t );
      startDate = null;
      forever = true;
      queryRepeats = false;
      repeatInterval = 0;
      repeatIntervalUnits = DAY;
    }
  }

//      String startString = toke.nextToken() + " " + toke.nextToken();
//      startDate = CalendarWrapper.valueOf( startString );
//
//      // Take care of the case where we have start date only
//      if( !toke.hasMoreTokens() )
//      {
//	forever = true;
//	queryRepeats = false;
//	return;
//      }
//
//      // Now find out if we have repeats or to
//      String nextToken = toke.nextToken();
//
//      // If we have "to", then we must have "repeats"
//      // startdate to enddate repeats every interval units
//      if( nextToken.equals( "to" ) )
//      {
//	try
//	{
//	  String endString = toke.nextToken() + " " + toke.nextToken();
//	  endDate = CalendarWrapper.valueOf( endString );
//	  forever = false;
//
//	  String repeatString = toke.nextToken();
//	  String everyString = toke.nextToken();
//
//	  String repeatIntervalString = toke.nextToken();
//	  repeatInterval = Integer.parseInt( repeatIntervalString );
//	  repeatIntervalUnits = toke.nextToken();
//
//	  boolean found = isUnitsValid( repeatIntervalUnits );
//	  if( !found )
//	    throw new Exception( "Invalid Repeats Unit found. Units = " + repeatIntervalUnits );
//
//	  queryRepeats = true;
//	  if( repeatInterval <= 0 )
//	  {
//	     repeatInterval = 1;
//	  }
//	  return;
//	}
//	catch( Throwable t )
//	{
//	  // No end date
//	  Log.error( "Schedule.setValue() cant parse end date or repeat stuff : " + theString, t );
//	  forever = true;
//	  queryRepeats = false;
//	  repeatInterval = 0;
//	  repeatIntervalUnits = DAY;
//	}
//      }
//      // Otherwise the next token better have been "repeat"
//      // startdate repeats every interval units
//      else
//      {
//	try
//	{
//	  forever = true;
//	  String repeatString = nextToken;
//	  String everyString = toke.nextToken();
//
//	  String repeatIntervalString = toke.nextToken();
//	  repeatInterval = Integer.parseInt( repeatIntervalString );
//	  repeatIntervalUnits = toke.nextToken();
//
//	  boolean found = isUnitsValid( repeatIntervalUnits );
//	  if( !found )
//	    throw new Exception( "Invalid Repeats Unit found. Units = " + repeatIntervalUnits );
//
//	  queryRepeats = true;
//	  if( repeatInterval <= 0 )
//	  {
//	    repeatInterval = 1;
//	  }
//	  return;
//	}
//	catch( Throwable t )
//	{
//	  // No end date
//	  Log.error( "Schedule.setValue() cant parse end date or repeat stuff", t );
//	  forever = true;
//	  queryRepeats = false;
//	  repeatInterval = 0;
//	  repeatIntervalUnits = DAY;
//	}
//      }
//      StringTokenizer toke = new StringTokenizer( theString );
//      String startString = toke.nextToken() + " " + toke.nextToken();
//      startDate = CalendarWrapper.valueOf( startString );
//
//      // Take care of the case where we have start date only
//      if( !toke.hasMoreTokens() )
//      {
//        forever = true;
//        queryRepeats = false;
//        return;
//      }
//
//      // Now find out if we have repeats or to
//      String nextToken = toke.nextToken();
//
//      // If we have "to", then we must have "repeats"
//      // startdate to enddate repeats every interval units
//      if( nextToken.equals( "to" ) )
//      {
//        try
//        {
//          String endString = toke.nextToken() + " " + toke.nextToken();
//          endDate = CalendarWrapper.valueOf( endString );
//          forever = false;
//
//          String repeatString = toke.nextToken();
//          String everyString = toke.nextToken();
//
//          String repeatIntervalString = toke.nextToken();
//          repeatInterval = Integer.parseInt( repeatIntervalString );
//          repeatIntervalUnits = toke.nextToken();
//
//          boolean found = isUnitsValid( repeatIntervalUnits );
//          if( !found )
//            throw new Exception( "Invalid Repeats Unit found. Units = " + repeatIntervalUnits );
//
//          queryRepeats = true;
//          if( repeatInterval <= 0 )
//          {
//             repeatInterval = 1;
//          }
//          return;
//        }
//        catch( Throwable t )
//        {
//          // No end date
//          Log.error( "Schedule.setValue() cant parse end date or repeat stuff : " + theString, t );
//          forever = true;
//          queryRepeats = false;
//          repeatInterval = 0;
//          repeatIntervalUnits = DAY;
//        }
//      }
//      // Otherwise the next token better have been "repeat"
//      // startdate repeats every interval units
//      else
//      {
//        try
//        {
//          forever = true;
//          String repeatString = nextToken;
//          String everyString = toke.nextToken();
//
//          String repeatIntervalString = toke.nextToken();
//          repeatInterval = Integer.parseInt( repeatIntervalString );
//          repeatIntervalUnits = toke.nextToken();
//
//          boolean found = isUnitsValid( repeatIntervalUnits );
//          if( !found )
//            throw new Exception( "Invalid Repeats Unit found. Units = " + repeatIntervalUnits );
//
//          queryRepeats = true;
//          if( repeatInterval <= 0 )
//          {
//            repeatInterval = 1;
//          }
//          return;
//        }
//        catch( Throwable t )
//        {
//          // No end date
//          Log.error( "Schedule.setValue() cant parse end date or repeat stuff", t );
//          forever = true;
//          queryRepeats = false;
//          repeatInterval = 0;
//          repeatIntervalUnits = DAY;
//        }
//      }
//    }
//    catch( Throwable t )
//    {
//      // No end date
//      Log.error( "Schedule.setValue() cant parse stuff", t );
//      startDate = null;
//      forever = true;
//      queryRepeats = false;
//      repeatInterval = 0;
//      repeatIntervalUnits = DAY;
//    }
//  }

  /**
   * 3 cases...
   * 1) Run query once at dt
   * 2) Run query at dt and repeat every N units
   * 3) Run query from dt to dt and repeat every N units
   */
  public String toString()
  {

    if( !queryRepeats )
    {
      // case 1
      return RUN_ONCE_AT + startDate.toString();
    }
    else if( forever )
    {
      // case 2
      return RUN_QUERY + "at " + startDate.toString() + " and repeat every " + repeatInterval + " " + repeatIntervalUnits;
    }
    else
    {
      // case 3
      return RUN_QUERY + "from " + startDate.toString() + " to " + endDate.toString() +
             " and repeat every " + repeatInterval + " " + repeatIntervalUnits;
    }

//    String wordUp = startDate.toString();
//    if( endDate != null && ! queryRepeats )
//    {
//      Log.warning( "Schedule.toString() - inconsistent values: end date with no repeat.", null );
//      //endDate = null;
//      return wordUp;
//    }
//
//    if( !forever && endDate == null )
//    {
//      Log.warning( "Schedule.setValue() - inconsistent parameters: !forever and endDate == null.", null );
//      forever = true;
//    }
//
//    if( !forever )
//      wordUp += " to " + endDate.toString();
//
//    if( queryRepeats )
//    {
//      wordUp += " repeat every " + repeatInterval + " " + repeatIntervalUnits;
//    }
//
//    return wordUp;
  }

  private static boolean isUnitsValid( String units )
  {
    for( int i = 0; i < INTERVAL_UNIT_LIST.length; i++ )
    {
      if( units.equals( INTERVAL_UNIT_LIST[i] ) )
        return true;
    }
    return false;
  }

  public CalendarWrapper getStartDate()
  {
    return startDate;
  }

  public CalendarWrapper getEndDate()
  {
    return endDate;
  }

  public boolean isQueryRepeats()
  {
    return queryRepeats;
  }

  public boolean isForever()
  {
    return forever;
  }

  public int getRepeatInterval()
  {
    return repeatInterval;
  }

  public String getRepeatIntervalUnits()
  {
    return repeatIntervalUnits;
  }
}


