// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:45:9 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.dataWrapper;

/**
 * <p>Title: </p>
 * <p>Description: </p>
 * <p>Company: </p>
 * @author Aaron Braeckel, Rob Weingruber
 * @version 1.0
 */

public class DoubleRange {

  private double _start = Double.NaN;
  private double _end = Double.NaN;

  public DoubleRange()
  {
  }

  /** Constructs a DoubleRange with start and end values.
   *
   */
  public DoubleRange( double start, double end )
  {
//    if( start > end )
//      throw new IllegalArgumentException( "Cannot create DoubleRange with start value " +
//                                          " > end value in DoubleRange()." );

    _start = start;
    _end = end;
  }

  /**
   * Construct a DoubleRange with the same values as another
   * @param other
   */
  public DoubleRange( DoubleRange other )
  {
    this( other.getStart(), other.getEnd() );
  }

  /** Check if self follows (starts after) another value range
   *
   */

  public boolean after( DoubleRange tr )
  {
    return _start > tr.getEnd();
  }

  /** Check if self completely precedes (ends before) another value range
   *
   */

  public boolean before( DoubleRange tr )
  {
    return _end < tr.getStart();
  }

  /** Compare self with another DoubleRange, based upon start value
   *
   */

  public int compareTo( Object obj )
  {
    if( obj == null )
      throw new IllegalArgumentException( "Cannot compare null to a DoubleRange" +
          " in DoubleRange.compareTo() " );

    if( !( obj instanceof DoubleRange ) )
      throw new IllegalArgumentException( "Cannot compare an object of type " +
          obj.getClass().getName() + " to DoubleRange in DoubleRange.compareTo()." );

    DoubleRange tr = (DoubleRange) obj;

    if( _start < tr.getStart() )
      return -1;
    else if( _start == tr.getStart() )
      return 0;
    else
      return 1;
  }

  /** Check if this DoubleRange is completely contained by another DoubleRange.
   *
   */

  public boolean containedBy( DoubleRange t )
  {
    return t.getStart() <= _start && t.getEnd() >= _end;
  }

  /** Check if a given double is within this DoubleRange.
   *  Returns true if the double is greater than or equal to start and
   *  less than or equal to end.
   */

  public boolean contains( double d )
  {
    return d >= _start && d <= _end;
  }

  /** Check if this DoubleRange completely contains another DoubleRange.
   *
   */

  public boolean contains( DoubleRange tr )
  {
    return _start <= tr.getStart() && _end <= tr.getEnd();
  }

  /** get the duration of the interval as a double
   *
   */

  public double getDuration()
  {
    return _end - _start;
  }

  /** get the range end value
   *
   */

  public double getEnd()
  {
    return _end;
  }

  public long getEndLong()
  {
    return Math.round( _end );
  }

  /**
   * Get whichever value is lesser of the start or end values
   */
  public double getMinValue()
  {
    return Math.min( _start, _end );
  }

  /**
   * Get whichever value is greater of the start or end values
   */
  public double getMaxValue()
  {
    return Math.max( _start, _end );
  }

  /** get the range start value
   *
   */

  public double getStart()
  {
    return _start;
  }

  public long getStartLong()
  {
    return Math.round( _start );
  }

  /** get the center of the value range
   *
   */

  public double getCentroid()
  {
    return _start + ( ( _end - _start ) / 2.0 );
  }

  /** Returns the intersection range of self with another value Range. If they
   *  don't intersect, a null object is returned
   */

  public DoubleRange intersect( DoubleRange tr )
  {
    if( this.before( tr ) || this.after( tr ) )
      return null;

    // Since we determined that we intersect, calculate the intersection's
    // start and end.  The new start value is the latest start value, and the
    // new end value is the earliest end value.

    double newStart;

    if( _start >= tr.getStart() )
      newStart = _start;
    else
      newStart = tr.getStart();

    double newEnd;
    if( _end <= tr.getEnd() )
      newEnd = _end;
    else
      newEnd = tr.getEnd();

    return new DoubleRange( newStart, newEnd );
  }

  /** Check if self value range overlaps with another DoubleRange.
   *
   */

  public boolean overlaps( DoubleRange tr )
  {
    DoubleRange intersection = intersect( tr );
    return intersection != null;
  }

  /** set the range end value
   *
   */

  public void setEnd( double value )
  {
    _end = value;
  }

  /** set the range start value
   *
   */

  public void setStart( double value )
  {
    _start = value;
  }

  /** Return a String representation of self
   *
   */

  public String toString()
  {
    return _start + " to " + _end;
  }

  /** Returns a value range that encompasses the widest span of this DoubleRange
   *  plus the given DoubleRange tr, with no holes in between.  The new DoubleRange
   *  start value will be the earliest of both start values, and the new end value
   *  will be the latest of both end values.
   *
   */

  public DoubleRange union( DoubleRange tr )
  {
    double newStart;
    if( _start <= tr.getStart() )
      newStart = _start;
    else
      newStart = tr.getStart();

    double newEnd;
    if( _end >= tr.getEnd() )
      newEnd = _end;
    else
      newEnd = tr.getEnd();

    return new DoubleRange( newStart, newEnd );
  }

  public boolean equals( Object o )
  {
    if( !(o instanceof DoubleRange) )
      return false;

    DoubleRange other = (DoubleRange) o;

    boolean startEquals;
    if( Double.isNaN(_start) || Double.isNaN(other._start) )
    {
      startEquals = ( Double.isNaN(_start) && Double.isNaN(other._start) );
    }
    else
    {
      startEquals = ( _start == other._start );
    }

    boolean endEquals;
    if( Double.isNaN(_end) || Double.isNaN(other._end) )
    {
      endEquals = ( Double.isNaN(_end) && Double.isNaN(other._end) );
    }
    else
    {
      endEquals = ( _end == other._end );
    }

    return ( startEquals && endEquals );
  }

  public static void main( String[] args )
  {
  }

}


