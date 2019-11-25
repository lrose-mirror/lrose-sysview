// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:58:43 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.formula;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import edu.ucar.rap.util.log.RapLogLevel;

import java.util.logging.Logger;

/**
 * Represents mathematical operators such as '*' (times), '+' (plus), etc.
 * Each Operator is associated with a relative precedence.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class Operator implements Comparable
{
  /**
   * String representations of Operators
   */
  private static final String exponent = "^";
  private static final String times = "*";
  private static final String divided_by = "/";
  private static final String plus = "+";
  private static final String minus = "-";

  /**
   * Available Operators
   */
  public static final Operator EXPONENT = new Operator(exponent, 1);
  public static final Operator MULTIPLY = new Operator(times, 2);
  public static final Operator DIVIDE = new Operator(divided_by, 2);
  public static final Operator ADD = new Operator(plus, 3);
  public static final Operator SUBTRACT = new Operator(minus, 3);

  private static List _operators = new ArrayList();
  static
  {
    _operators.add( EXPONENT );
    _operators.add( MULTIPLY );
    _operators.add( DIVIDE );
    _operators.add( ADD );
    _operators.add( SUBTRACT );
  }

  private static Operator[] OPERATOR_ARRAY = (Operator[]) _operators.toArray( new Operator[0] );

  private static Map _opStrings = new HashMap();
  static
  {
    _opStrings.put( exponent, EXPONENT );
    _opStrings.put( times, MULTIPLY );
    _opStrings.put( divided_by, DIVIDE );
    _opStrings.put( plus, ADD );
    _opStrings.put( minus, SUBTRACT );
  }

  private String _type;
  private int _precedence = 0;

  private Operator( String type, int precedence )
  {
    _type = type;
    _precedence = precedence;
  }

  /**
   * Get this precedence of this Operator, where a lower number signifies a higher precedence.
   * Note that different Operators can have the same precedence ('+' and '-', '*' and '/').
   * Use the compareTo method to distinguish between such Operators.
   *
   * @return int
   */
  public int getPrecedence()
  {
    return _precedence;
  }

  /**
   * Get a string representation of the Operator type: "+", "*", etc.
   *
   * @return String
   */
  public String getType()
  {
    return _type;
  }

  /**
   * Get the Operator of the submitted type ("+", "*", etc.)
   * Returns null if the submitted type is not valid.
   *
   * @param precedence
   * @return Operator
   */
  public static Operator getOperator( String type )
  {
    if( !isOperator(type) )
    {
      Logger.getLogger( Operator.class.getName() ).log( RapLogLevel.METHOD_DETAIL, "'"+type+"' is not a valid Operator string");
      return null;
    }

    return (Operator) _opStrings.get( type );
  }

  /**
   * Get all Operators.
   *
   * @return Operator[]
   */
  public static Operator[] getOperators()
  {
    return OPERATOR_ARRAY;
  }

  /**
   * Returns true if the submitted string represents a valid OPerator type
   * ("+", "*", etc.); false otherwise.
   *
   * @param type
   * @return boolean
   */
  public static boolean isOperator( String type )
  {
    return _opStrings.containsKey( type );
  }

   /**
    * Because this class implements Comparable, we only compare precedence to determine equality
    *
    * @param o Object
    * @return boolean
    */
   public boolean equals(Object o)
   {
     if( null == o || !(o instanceof Operator) )
     {
       return false;
     }

     return getType().equals( ((Operator)o).getType() );
   }

   /**
    * Comparisons are based on the precedence of the Operators.
    * @return -1 if this object's precedence is lower (larger number) than submitted object's,
    *         0 if this object's precedence is the same as submitted object's,
    *         1 if this object's precedence is higher (smaller number) than submitted object's.
    */
   public int compareTo(Object o)
   {
     int ret = 0;

     if( null == o )
     {
       ret = 1;
     }

     else if(! (o instanceof Operator) )
     {
       Logger.getLogger( Operator.class.getName() ).log( RapLogLevel.DVLPR_WARNING,
                                                         "Operator.compareTo: submitted object ("+o.getClass().getName()+") is not an Operator" );
       ret = 1; // TODO: What should be returned in this case?
     }

     // We use the index of the Operators in the _operators list as a basis of comparison.
     // Note that we return the *inverse* of Integer.compareTo, because in our case, a smaller
     // index (earlier in the _operators list) denotes a higher precedence.
     return ( new Integer( _operators.indexOf((Operator)o) ) ).compareTo(
                                                                         new Integer( _operators.indexOf(this) )
                                                                        );
   }

   public String toString()
   {
     return "Operator: type="+getType()+", precedence="+getPrecedence();
   }
}


