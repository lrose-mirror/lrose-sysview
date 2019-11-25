// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:44:50 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.dataWrapper;

/**
 * A class representing a range of integer values
 * @author Aaron Braeckel
 */

public class IntegerRange {

  private long _start = Long.MAX_VALUE;
  private long _end = Long.MAX_VALUE;

  /** Constructs a IntegerRange with start and end values.
   *
   */
  public IntegerRange( long start, long end )
  {
    if( start > end )
      throw new IllegalArgumentException( "Cannot create IntegerRange with start value " +
                                          " greater than end value in IntegerRange()." );

    _start = start;
    _end = end;
  }

  /**
   * Check if self follows (starts after) another value range
   */
  public boolean after( IntegerRange r )
  {
    if( _start > r.getEnd() )
      return true;

    return false;
  }

  /** Check if self completely precedes (ends before) another value range
   *
   */

  public boolean before( IntegerRange tr )
  {
    if( _end < tr.getStart() )
      return true;

    return false;
  }

  /**
   * Compare self with another IntegerRange, based upon start value
   */

  public long compareTo( Object obj )
  {
    if( obj == null )
      throw new IllegalArgumentException( "Cannot compare null to a IntegerRange" +
          " in IntegerRange.compareTo() " );

    if( !( obj instanceof IntegerRange ) )
      throw new IllegalArgumentException( "Cannot compare an object of type " +
          obj.getClass().getName() + " to IntegerRange in IntegerRange.compareTo()." );

    IntegerRange tr = (IntegerRange) obj;

    if( _start < tr.getStart() )
      return -1;
    else if( _start == tr.getStart() )
      return 0;
    else
      return 1;
  }

  /**
   * Check if this IntegerRange is completely contained by another IntegerRange.
   */
  public boolean containedBy( IntegerRange t )
  {
    if( t.getStart() <= _start && t.getEnd() >= _end )
      return true;
    else
      return false;
  }

  /**
   * Check if a given long is within this IntegerRange.
   *  Returns true if the long is greater than or equal to start and
   *  less than or equal to end.
   */

  public boolean contains( long d )
  {
    if( d >= _start && d <= _end )
      return true;
    else
      return false;
  }

  /**
   * Check if this IntegerRange completely contains another IntegerRange.
   */
  public boolean contains( IntegerRange tr )
  {
    if( _start <= tr.getStart() && _end <= tr.getEnd() )
      return true;
    else
      return false;
  }

  /**
   * get the duration of the longerval as a long
   */
  public long getDuration()
  {
    return _end - _start;
  }

  /**
   * get the range end value
   */
  public long getEnd()
  {
    return _end;
  }

  /**
   * get the range start value
   */
  public long getStart()
  {
    return _start;
  }

  /**
   * get the center of the value range
   */
  public double getCentroid()
  {
    return _start + ( ( _end - _start ) / 2.0 );
  }

  /**
   * Returns the longersection range of self with another value Range. If they
   *  don't longersect, a null object is returned
   */
  public IntegerRange longersect( IntegerRange tr )
  {
    if( this.before( tr ) || this.after( tr ) )
      return null;

    // Since we determined that we longersect, calculate the longersection's
    // start and end.  The new start value is the latest start value, and the
    // new end value is the earliest end value.

    long newStart;

    if( _start >= tr.getStart() )
      newStart = _start;
    else
      newStart = tr.getStart();

    long newEnd;
    if( _end <= tr.getEnd() )
      newEnd = _end;
    else
      newEnd = tr.getEnd();

    return new IntegerRange( newStart, newEnd );
  }

  /**
   * Check if self value range overlaps with another IntegerRange.
   */
  public boolean overlaps( IntegerRange tr )
  {
    IntegerRange longersection = longersect( tr );
    if( longersection == null )
      return false;
    else
      return true;
  }

  /**
   * set the range end value
   */
  public void setEnd( long value )
  {
    _end = value;
  }

  /**
   * set the range start value
   */
  public void setStart( long value )
  {
    _start = value;
  }

  /**
   * Return a String representation of self
   */
  public String toString()
  {
    return _start + " to " + _end;
  }

  /**
   * Returns a value range that encompasses the widest span of this IntegerRange
   *  plus the given IntegerRange tr, with no holes in between.  The new IntegerRange
   *  start value will be the earliest of both start values, and the new end value
   *  will be the latest of both end values.
   *
   */
  public IntegerRange union( IntegerRange tr )
  {
    long newStart;
    if( _start <= tr.getStart() )
      newStart = _start;
    else
      newStart = tr.getStart();

    long newEnd;
    if( _end >= tr.getEnd() )
      newEnd = _end;
    else
      newEnd = tr.getEnd();

    return new IntegerRange( newStart, newEnd );
  }
}
