// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:20:4 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  AgeConstraint
//
//  $Id: AgeConstraint.java,v 1.10 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data.constraint;

import java.util.Calendar;
import edu.ucar.rap.util.time.CalendarWrapper;

/**
 *  This class is a data constraint which allows only data that is older
 *  than a given age.  The age can be measured in seconds, minutes, hours, etc.
 */
public class AgeConstraint extends DataConstraint
{
  /** This hack will hopefully clear up the serialization problems with this class. */
  static final long serialVersionUID = 1256531718785475177L;

  public static final String SECONDS = "seconds";
  public static final String MINUTES = "minutes";
  public static final String HOURS   = "hours";
  public static final String DAYS    = "days";
  /** The age. */
  private int amount = -3600;

  /** The field in which age is measured. */
  private int field = Calendar.SECOND;

  /**
   *  Create a new AgeConstraint instance.
   */
  public AgeConstraint( String name )
  {
    super( name );
  }

  /**
   *  Create a new AgeConstraint instance.
   */
  public AgeConstraint( String name, int amount )
  {
    super( name );
    this.amount = - amount;
  }

  /**
   *  Create a new AgeConstraint instance.
   */
  public AgeConstraint( String name, int field, int amount )
  {
    super( name );
    this.field = field;
    this.amount = - amount;
  }

  /**
   *  Create a new AgeConstraint instance.
   */
  public AgeConstraint( String name, String fieldString, int amount )
  {
    super( name );
    setAmount( fieldString, amount );
  }

  /**
   *  Set the age amount.
   */
  public void setAmount( int newAmount )
  {
    amount = - newAmount;
    field = Calendar.SECOND;
  }

  /**
   *  Set the age amount.
   */
  public void setAmount( int newField, int newAmount )
  {
    amount = - newAmount;
    field = newField;
  }

  /**
   *  Set the age amount.
   */
  public void setAmount( String fieldString, int newAmount )
  {
    int f = Calendar.SECOND;
    if( fieldString.equals( MINUTES ) )
    {
      f = Calendar.MINUTE;
    }
    else if( fieldString.equals( HOURS ) )
    {
      f = Calendar.HOUR_OF_DAY;
    }
    else if( fieldString.equals( DAYS ) )
    {
      f = Calendar.DAY_OF_MONTH;
    }
    setAmount( f, newAmount );
  }

  public int getAmount()
  {
    return amount;
  }

  public String getFieldString()
  {
    String fieldString = SECONDS;
    if( field == Calendar.MINUTE )
    {
      return MINUTES;
    }
    else if( field == Calendar.HOUR_OF_DAY || field == Calendar.HOUR )
    {
      return HOURS;
    }
    else if( field == Calendar.DAY_OF_MONTH )
    {
      return DAYS;
    }
    return fieldString;
  }
  public int getField()
  {
    return field;
  }


  /**
   *  Get the minimum value for this age constraint right now.
   */
  public Object getMin()
  {
    CalendarWrapper min = CalendarWrapper.now();
    min.add( field, amount );
    return min;
  }

  /**
   *  Get the maximum value for this age constraint right now.
   */
  public Object getMax()
  {
    CalendarWrapper max = CalendarWrapper.now();
    return max;
  }

  public String toString()
  {
    String str = "AgeConstraint < " + getName() + ": " + amount + " ";
    if( field == Calendar.SECOND )
    {
      str += "seconds";
    }
    else if( field == Calendar.MINUTE )
    {
      str += "minutes";
    }
    else if( field == Calendar.HOUR )
    {
      str += "hours";
    }
    else if( field == Calendar.DAY_OF_MONTH )
    {
      str += "days";
    }
    else if( field == Calendar.MONTH )
    {
      str += "months";
    }
    else if( field == Calendar.YEAR )
    {
      str += "years";
    }
    str += " > ";
    return str;
  }
}


