// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:56:25 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.time;

import java.util.StringTokenizer;
import edu.ucar.rap.util.log.*;
import java.util.Calendar;


public class RelativeDate
{
  public static final String INIT_DELTA = "0";
  public static final String[] UNITS = { "year(s)", "month(s)", "day(s)", "hour(s)", "minutes(s)" };
  public static final String BEFORE = "before";
  public static final String AFTER = "after";
  public static final String QUERY_EXEC_TIME   = "query execution time";

  public static final String DEFAULT_VALUE = INIT_DELTA + " " + UNITS[1] + " " + BEFORE + " " +
                                             QUERY_EXEC_TIME;

  public static final String EXACTLY = "Exactly";
  public static final String QUERY_EXECUTION_TIME = EXACTLY + " at " + QUERY_EXEC_TIME;

  private String  delta;
  private String  units;
  private String  relative;
  private boolean useQueryTimeExactly = true;

  public RelativeDate( String theString )
  {
    setValue( theString );
  }

  public CalendarWrapper makeCalendarWrapper( CalendarWrapper relTime )
  {
    CalendarWrapper result = new CalendarWrapper( relTime );

    // Don't do date math if user chose exactly query exec time.
    if (useQueryTimeExactly)
    {
      return result;
    }

    int calWrapField = 0;
    if( units.equals( UNITS[0] ) )
      calWrapField = Calendar.YEAR;
    else if( units.equals( UNITS[1] ) )
      calWrapField = Calendar.MONTH;
    else if( units.equals( UNITS[2] ) )
      calWrapField = Calendar.DAY_OF_MONTH;
    else if( units.equals( UNITS[3] ) )
      calWrapField = Calendar.HOUR;
    else if( units.equals( UNITS[4] ) )
      calWrapField = Calendar.MINUTE;
    else
    {
      //Log some sort of error here.
    }

    int deltaInt = 0;
    try
    {
      deltaInt = Integer.parseInt( delta );
    }
    catch( Throwable t )
    {
      Log.error( "RelativeDate.makeCalendarWrapper() cant parse delta.", t );
      deltaInt = 0;
    }

    int value = ( relative.equals( BEFORE ) ) ? ( deltaInt * -1 )
                  : deltaInt;

    result.add( calWrapField, value );
    return result;
  }

  public void setValue( Object o )
  {
    try
    {
      if( o == null || ( !( o instanceof String ) && !( o instanceof RelativeDate ) ) )
        return;

      String orig = o.toString();

      if( orig.equals( "" ) )
      {
        orig = RelativeDate.DEFAULT_VALUE;
      }

      StringTokenizer toker = new StringTokenizer( orig );

      delta = toker.nextToken();

      if( delta.equals(EXACTLY) )
      {
        useQueryTimeExactly = true;
        // This value of 1 is a little strange. Could easily argue that it
        // should be zero becuase it is "exactly" at query exection time.
        // The default of one moght be set elsewhere in the future like
        // RelativeDatePanel
        delta = "1";
        units = "month(s)";
        relative = "before";
        return;
      }

      toker = new StringTokenizer( orig );

      delta = toker.nextToken();

      // Verify that delta is an int, else throws
      int tmpDelta = Integer.parseInt( delta );
      useQueryTimeExactly = ( tmpDelta == 0 );

      units = toker.nextToken();
      relative = toker.nextToken();
    }
    catch( Throwable t )
    {
      Log.error( "RelativeDate.setValue() cant set value.", t );
      setValue( DEFAULT_VALUE );
    }
  }

  public String toString()
  {
    String s;

    if( useQueryTimeExactly )
    {
      s = RelativeDate.QUERY_EXECUTION_TIME;
    }
    else
    {
      s = delta + " " + units + " " + relative + " " +
          RelativeDate.QUERY_EXEC_TIME;
    }
    return s;
  }

  public String getDelta() {
    return delta;
  }

  public String getRelative() {
    return relative;
  }

  public String getUnits() {
    return units;
  }

  public void setDelta( String delta ) {
    this.delta = delta;
    setValue( this.toString() );
  }

  public void setRelative( String relative ) {
    this.relative = relative;
    setValue( this.toString() );
  }

  public void setUnits( String units ) {
    this.units = units;
    setValue( this.toString() );
  }

  public void setUseQueryTimeExactly( boolean uqte )
  {
    useQueryTimeExactly = uqte;
  }

  public boolean getUseQueryTimeExactly( )
  {
    return useQueryTimeExactly;
  }

}



