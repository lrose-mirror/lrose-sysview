// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
// ** Copyright UCAR (c) 1992 - 2012
// ** University Corporation for Atmospheric Research(UCAR)
// ** National Center for Atmospheric Research(NCAR)
// ** Research Applications Laboratory(RAL)
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
// ** 2012/9/24 14:56:50
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
package edu.ucar.rap.util.time;

import java.util.Date;

/**
 * <p>Title: </p>
 * <p>Description: </p>
 * <p>Company: </p>
 * @author Aaron Braeckel, Rob Weingruber
 * @version 1.0
 */

public class TimeRange implements Comparable
{

  public enum Boundary { START, END }

  public static final int START = 0;
  public static final int END = 1;

  private Date _start = new Date();
  private Date _end = new Date();

  public TimeRange()
  {
  }

  public TimeRange( float hoursBeforeNow, float hoursAfterNow )
  {
    this( (double)hoursBeforeNow, (double)hoursAfterNow );
  }

  public TimeRange( double hoursBeforeNow, double hoursAfterNow )
  {
    if( hoursBeforeNow < 0 || hoursAfterNow < 0 ){
      throw new IllegalArgumentException("numHoursBeforeNow and numHoursAfterNow"+
        " must be positive integers");
    }
    Date now = new Date();
    Date beforeNow = new Date( now.getTime() - (long)(3600 * 1000 * hoursBeforeNow) );
    Date afterNow = new Date( now.getTime() + (long)(3600 * 1000 * hoursAfterNow) );
    setStartTime( beforeNow );
    setEndTime( afterNow );
  }

  /** Constructs a TimeRange with start and end times.
   *
   */
  public TimeRange( Date start, Date end )
  {
    if( start == null || end == null )
      throw new NullPointerException( "Cannot create TimeRange with a null " +
                                      " start or end in TimeRange()." );

    if( start.getTime() > end.getTime() )
      throw new IllegalArgumentException( "Cannot create TimeRange with startTime " +
                                      " > endTime in TimeRange(). start="+start.getTime()+
                                     ", end="+end.getTime() );

    this._start = start;
    this._end = end;
  }

  /** Constructs a TimeRange with start and end times.
   *
   */
  public TimeRange( TimeRange copy )
  {
    if( copy == null )
      throw new NullPointerException( "Cannot create TimeRange with a null " +
                                      " copy in TimeRange( TimeRange )." );

    this._start = (Date) copy.getStartTime().clone();
    this._end = (Date) copy.getEndTime().clone();
  }

  public Object clone()
  {
    return new TimeRange( this );
  }

  /** Check if self completely follows (starts after) another time range
   *
   */

  public boolean after( TimeRange tr )
  {
    if( _start.getTime() > tr.getEndTime().getTime() )
      return true;

    return false;
  }

  /** Check if self is completely after the given date.
   *
   */
  public boolean after( Date d )
  {
    if( d.getTime() <= _start.getTime() )
      return true;
    else
      return false;
  }

  /** Check if self completely precedes (ends before) another time range
   *
   */

  public boolean before( TimeRange tr )
  {
    if( _end.getTime() < tr.getStartTime().getTime() )
      return true;

    return false;
  }

  /** Check if self is completely before the given date.
   *
   */
  public boolean before( Date d )
  {
    if( d.getTime() >= _end.getTime() )
      return true;
    else
      return false;
  }

  /** Compare self with another TimeRange, based upon start time
   *
   */

  public int compareTo( Object obj )
  {
    if( obj == null )
      throw new IllegalArgumentException( "Cannot compare null to a TimeRange" +
          " in TimeRange.compareTo() " );

    if( !( obj instanceof TimeRange ) )
      throw new IllegalArgumentException( "Cannot compare an object of type " +
          obj.getClass().getName() + " to TimeRange in TimeRange.compareTo()." );

    TimeRange tr = (TimeRange) obj;

    if( _start.getTime() < tr.getStartTime().getTime() )
      return -1;
    else if( _start.getTime() == tr.getStartTime().getTime() )
      return 0;
    else
      return 1;
  }

  /** Check if this TimeRange is completely contained by another TimeRange.
   *
   */

  public boolean containedBy( TimeRange t )
  {
    if( t.getStartTime().getTime() <= _start.getTime() &&
        t.getEndTime().getTime() >= _end.getTime() )
      return true;
    else
      return false;
  }

  /** Check if a given Date is within this TimeRange.
   *  Returns true if the date is greater than or equal to start and
   *  less than or equal to end.
   */
  public boolean contains( Date d )
  {
    if( d.getTime() >= _start.getTime() && d.getTime() <= _end.getTime() )
      return true;
    else
      return false;
  }

  /** Check if this TimeRange completely contains another TimeRange.
   *
   */

  public boolean contains( TimeRange tr )
  {
    if( _start.getTime() <= tr.getStartTime().getTime() &&
        _end.getTime() >= tr.getEndTime().getTime() )
      return true;
    else
      return false;
  }

  /**
   *See if this time range completely contains another TimeRange, given a time window of
   * windowMs on either side
   */
  public boolean contains( TimeRange tr, long windowMs )
  {
    return new TimeRange( getStartTime().getTime() - windowMs, getEndTime().getTime() + windowMs ).contains( tr );
  }

  /** get the duration of the interval as a long in milliseconds
   *
   */

  public long getDuration()
  {
    return _end.getTime() - _start.getTime();
  }

  /** get the range end time
   *
   */

  public Date getEndTime()
  {
    return _end;
  }

  /** get the range start time
   *
   */

  public Date getStartTime()
  {
    return _start;
  }

  /** get the center of the time range
   *
   */

  public Date getTimeCentroid()
  {
    return new java.util.Date( _start.getTime() +
                               ( _end.getTime() - _start.getTime() ) / 2L );
  }

  /** Returns the intersection range of self with another Time Range If they
   *  don't intersect, a null object is returned
   */

  public TimeRange intersect( TimeRange tr )
  {
    if( this.before( tr ) || this.after( tr ) )
      return null;

    // Since we determined that we intersect, calculate the intersection's
    // start and end.  The new start time is the latest start time, and the
    // new end time is the earliest end time.
    Date newStart = new Date();
    if( _start.getTime() >= tr.getStartTime().getTime() )
      newStart.setTime( _start.getTime() ) ;
    else
      newStart.setTime( tr.getStartTime().getTime() ) ;

    Date newEnd = new Date();
    if( _end.getTime() <= tr.getEndTime().getTime() )
      newEnd.setTime( _end.getTime() ) ;
    else
      newEnd.setTime( tr.getEndTime().getTime() ) ;

    return new TimeRange( newStart, newEnd );
  }

  /** Check if self time range overlaps with another TimeRange.
   *
   */

  public boolean overlaps( TimeRange tr )
  {
    TimeRange intersection = intersect( tr );
    if( intersection == null )
      return false;
    else
      return true;
  }

  /** set the range end time
   *
   */

  public void setEndTime( Date value )
  {
    if( value == null )
      throw new NullPointerException( "Cannot call setEndTime with a null " +
                                      " in TimeRange.setEndTime()." );

    _end = value;
  }

  /** set the range start time
   *
   */

  public void setStartTime( Date value )
  {
    if( value == null )
      throw new NullPointerException( "Cannot call setStartTime with a null " +
                                      " in TimeRange.setStartTime()." );

    _start = value;
  }

  /** Move the range to be centered on the centroid */
  public void setTimeCentroid( Date centroid )
  {
    if( centroid == null )
      throw new NullPointerException( "Cannot call setTimeCentroid with a null " +
                                      " in TimeRange.setTimeCentroid()." );
    setTimeCentroid( centroid.getTime() );
  }

  /** Move the range to be centered on the centroid */
  public void setTimeCentroid( long centroid )
  {
    long oldDelta = ( _end.getTime() - _start.getTime() ) / 2L;
    _start = new Date( centroid - oldDelta );
    _end = new Date( centroid + oldDelta );
  }

  /** Return a String representation of self
   *
   */

  public String toString()
  {
    return _start + " to " + _end;
  }

  /** Returns a time range that encompasses the widest span of this TimeRange
   *  plus the given TimeRange tr, with no holes in between.  The new TimeRange
   *  start time will be the earliest of both start times, and the new end time
   *  will be the latest of both end times.
   *
   */

  public TimeRange union( TimeRange tr )
  {
    Date newStart = new Date();
    if( _start.getTime() <= tr.getStartTime().getTime() )
      newStart.setTime( _start.getTime() ) ;
    else
      newStart.setTime( tr.getStartTime().getTime() ) ;

    Date newEnd = new Date();
    if( _end.getTime() >= tr.getEndTime().getTime() )
      newEnd.setTime( _end.getTime() ) ;
    else
      newEnd.setTime( tr.getEndTime().getTime() ) ;

    return new TimeRange( newStart, newEnd );
  }

  public int hashCode ()
  {
    return (int) ( getStartTime().getTime() + getEndTime().getTime() );
  }

  public boolean equals( Object o )
  {
    if( o == null || ! ( o instanceof TimeRange ) )
      return false;

    TimeRange otherRange = (TimeRange) o;
    if( getStartTime().equals( otherRange.getStartTime() ) &&
        getEndTime().equals( otherRange.getEndTime() ) )
      return true;

    return false;
  }

  public static void main( String[] args )
  {
  }

}


