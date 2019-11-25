// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
// ** Copyright UCAR (c) 1992 - 2012
// ** University Corporation for Atmospheric Research(UCAR)
// ** National Center for Atmospheric Research(NCAR)
// ** Research Applications Laboratory(RAL)
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
// ** 2012/9/24 14:57:18
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
package edu.ucar.rap.util.time;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

/**
 * @author braeckel
 *         Date Jun 14, 2007
 */
public class TimeUtils
{
  public static final long ONE_SECOND_IN_MS = 1000;
  public static final long ONE_MINUTE_IN_MS = ONE_SECOND_IN_MS * 60;
  public static final long FIVE_MINUTES_IN_MS = ONE_MINUTE_IN_MS * 5;
  public static final long FIFTEEN_MINUTES_IN_MS = ONE_MINUTE_IN_MS * 15;
  public static final long HALF_HOUR_IN_MS = ONE_MINUTE_IN_MS * 30;
  public static final long ONE_HOUR_IN_MS = ONE_MINUTE_IN_MS * 60;
  public static final long TWO_HOURS_IN_MS = ONE_HOUR_IN_MS * 2;
  public static final long THREE_HOURS_IN_MS = ONE_HOUR_IN_MS * 3;
  public static final long FOUR_HOURS_IN_MS = ONE_HOUR_IN_MS * 4;
  public static final long FIVE_HOURS_IN_MS = ONE_HOUR_IN_MS * 5;
  public static final long SIX_HOURS_IN_MS = ONE_HOUR_IN_MS * 6;
  public static final long TWELVE_HOURS_IN_MS = ONE_HOUR_IN_MS * 12;
  public static final long ONE_DAY_IN_MS = ONE_HOUR_IN_MS * 24;
  public static final long TWO_DAYS_IN_MS = ONE_DAY_IN_MS * 2;
  public static final long THREE_DAYS_IN_MS = ONE_DAY_IN_MS * 3;
  public static final long ONE_WEEK_IN_MS = ONE_DAY_IN_MS * 7;
  public static final long TWO_WEEKS_IN_MS = ONE_WEEK_IN_MS * 2;
  public static final long THREE_WEEKS_IN_MS = ONE_WEEK_IN_MS * 3;


  public static final List<Long> SIGNIFICANT_TIME_INTERVALS = new ArrayList<Long>();

  static
  {
    SIGNIFICANT_TIME_INTERVALS.add( ONE_MINUTE_IN_MS );
    SIGNIFICANT_TIME_INTERVALS.add( FIVE_MINUTES_IN_MS );
    SIGNIFICANT_TIME_INTERVALS.add( FIFTEEN_MINUTES_IN_MS );
    SIGNIFICANT_TIME_INTERVALS.add( HALF_HOUR_IN_MS );
    SIGNIFICANT_TIME_INTERVALS.add( ONE_HOUR_IN_MS );
    SIGNIFICANT_TIME_INTERVALS.add( TWO_HOURS_IN_MS );
    SIGNIFICANT_TIME_INTERVALS.add( THREE_HOURS_IN_MS );
    SIGNIFICANT_TIME_INTERVALS.add( FOUR_HOURS_IN_MS );
    SIGNIFICANT_TIME_INTERVALS.add( SIX_HOURS_IN_MS );
    SIGNIFICANT_TIME_INTERVALS.add( TWELVE_HOURS_IN_MS );
    SIGNIFICANT_TIME_INTERVALS.add( ONE_DAY_IN_MS );
    SIGNIFICANT_TIME_INTERVALS.add( TWO_DAYS_IN_MS );
    SIGNIFICANT_TIME_INTERVALS.add( THREE_DAYS_IN_MS );
    SIGNIFICANT_TIME_INTERVALS.add( ONE_WEEK_IN_MS );
    SIGNIFICANT_TIME_INTERVALS.add( TWO_WEEKS_IN_MS );
    SIGNIFICANT_TIME_INTERVALS.add( THREE_WEEKS_IN_MS );
  }

  /**
   * Calculate a human-meaningful time interval (1 minute, five minutes, etc) in milliseconds that
   * will have at most maxNumIntervals intervals.  For example, if the given TimeRange covers a day
   * of time and the max number of intervals is 24, an hour period (in ms) will be returned.
   *
   * Note that only human-meaningful intervals are returned.  A value like 1.2317 days is not returned,
   * only one of those defined in SIGNIFICANT_TIME_INTERVALS
   *
   * @param maxNumIntervals
   * @return
   */
  public static int calculateTimeInterval( int maxNumIntervals, TimeRange timeRange )
  {
    if ( maxNumIntervals == 0 )
    {
      long gack = SIGNIFICANT_TIME_INTERVALS.get( SIGNIFICANT_TIME_INTERVALS.size() - 1 );
      return (int) gack;
    }

    //figure out what the perfect interval would be to fit the max # of intervals
    long approxInterval = timeRange.getDuration() / maxNumIntervals;
    //find out which major timestep (1 minute, 5 minute, 15 minute, 1 hour, 3 hour, etc)
    //to use to most closely match the approximate desired interval
    long curTimeInterval = -1;
    //walk down the significant times until we find an interval that matches
    for( Long _significantTimeInterval : SIGNIFICANT_TIME_INTERVALS )
    {
      curTimeInterval = _significantTimeInterval;
      if( approxInterval <= curTimeInterval )
      {
        break;
      }
    }
    //greater than all the significant time intervals...  just use the maximum significant time interval
    if( curTimeInterval < 0 )
    {
      curTimeInterval = SIGNIFICANT_TIME_INTERVALS.get( SIGNIFICANT_TIME_INTERVALS.size() - 1 );
    }
    return (int)curTimeInterval;
  }

  /**
   * Creates a List of significant times within the given TimeRange, with at most maxNumTimes Date
   * objects returned.  This is a method typically used to choose what times to render, so that a
   * user sees rendered Dates that are of significance for the time range being rendered.
   * @param maxNumTimes
   * @param timeRange
   * @return
   */
  public static List<Date> createSignificantTimeIntervals( int maxNumTimes, TimeRange timeRange )
  {
    //calculate major times (exactly on the hour)
    GregorianCalendar calendar = new GregorianCalendar();
    Date minMaxEndTime = timeRange.getEndTime();
    calendar.setTime( minMaxEndTime );
    long duration = timeRange.getDuration();
    if( duration > TWO_HOURS_IN_MS )
    {
      calendar.set( Calendar.HOUR_OF_DAY, 0 );
    }
    if( duration > FIVE_MINUTES_IN_MS )
    {
      calendar.set( Calendar.MINUTE, 0 );
    }
    calendar.set( Calendar.SECOND, 0 );
    calendar.set( Calendar.MILLISECOND, 0 );

    int timeIntervalMs = TimeUtils.calculateTimeInterval( maxNumTimes, timeRange );

    //find the latest time of interest.  Walk forward by our interval until we find it
    Date tickGenStartTime = calendar.getTime();
    while( tickGenStartTime.getTime() + timeIntervalMs < minMaxEndTime.getTime() )
    {
      tickGenStartTime = new Date( tickGenStartTime.getTime() + timeIntervalMs );
    }

    List<Date> times = new ArrayList<Date>();
    //go from the last tick to the beginning
    for( long curTime = tickGenStartTime.getTime(); curTime >= timeRange.getStartTime().getTime(); curTime -= timeIntervalMs )
    {
      times.add( new Date( curTime ) );
    }
    return times;
  }
}
