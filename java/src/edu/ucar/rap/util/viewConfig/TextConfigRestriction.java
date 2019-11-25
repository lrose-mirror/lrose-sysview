// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:49:47 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.viewConfig;

import java.util.HashMap;
import java.util.Map;

import java.util.regex.*;

/**
 * Represents a restriction to be applied to a TextConfigSetting.
 * Possible restrictions are:  text must match a given regular
 * expression; a text string must be entered.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class TextConfigRestriction extends ConfigRestriction
{
  /**
   * Some default regular expressions that can be used to define this restriction
   */
  public static final String ALL_ALLOWED = ".*";
  public static final String ONLY_NONNEG_DIGITS = "^([0-9])*$";
  public static final String ONLY_INTEGERS = "^([0-9])*$";
  public static final String ONLY_DIGITS = "^(-)*([0-9])*$";
  public static final String ONLY_DOUBLES = "^(-)?("+String.valueOf('\\')+"d)*"+String.valueOf('\\')+".?"+String.valueOf('\\')+"d+$";
  public static final String ONLY_ALPHANUMERIC = "[0-9a-zA-Z]*";
  public static final String ONLY_HEX = "[0-9a-fA-F]*";
  public static final String SCIENTIFIC_NOTATION = String.valueOf('\\')+"-?[0-9]*("+String.valueOf('\\')+".[0-9]*)?([Ee]"+String.valueOf('\\')+"-?[0-9]*)?";

  /**
   * Regular-expression matcher
   */
  public Matcher _matcher;

  /**
   * Maps a regular expression with a string message describing the associated restriction.
   */
  public static Map _restrictionDescriptions = new HashMap();
  static
  {
    _restrictionDescriptions.put( ALL_ALLOWED, ConfigRestriction.NO_RESTRICTIONS );
    _restrictionDescriptions.put( ONLY_NONNEG_DIGITS, "Must contain only non-negative digits." );
    _restrictionDescriptions.put( ONLY_DIGITS, "Must contain only digits." );
    _restrictionDescriptions.put( ONLY_DOUBLES, "Must contain only numbers (decimals are allowed)." );
    _restrictionDescriptions.put( ONLY_INTEGERS, "Must contain only integer numbers (no decimals are allowed)." );
    _restrictionDescriptions.put( ONLY_ALPHANUMERIC, "Must contain only alphanumeric characters" );
    _restrictionDescriptions.put( ONLY_HEX, "Must contain only hexadecimal characters (0-9, a-f, A-F)" );
    _restrictionDescriptions.put( SCIENTIFIC_NOTATION, "Must contain only numbers or scientific notation" );
  }

  /**
   * Default (generic) restriction description
   */
  public static final String _defaultRestrictionDescr = "Is an invalid string";

  /**
   * A regular expression defining strings that are *allowed* as text.
   */
  private String _regExpression;

  /**
   * By default, sets the restriction type to "ALL_ALLOWED",
   * and the restriction type to "text".
   */
  public TextConfigRestriction()
  {
    super( _textType );

    // By default...
    _regExpression = ALL_ALLOWED;

    setPatternMatcher();
  }

  /**
   * By default, sets the restriction type to "text".
   * The submitted regular expression and "value required"
   * boolean are used to define the text-field restriction.
   */
  public TextConfigRestriction( String regExp, boolean valueRequired )
  throws ConfigException
  {
    this(); // Sets restriction type

    _regExpression = regExp;
    setValueRequired( valueRequired );
    setPatternMatcher();
  }

  /**
   * Set the regular expression defining strings that are *allowed* as text.
   *
   * @param re : A regular expression defining strings that are *allowed* as text.
   * @param re : A string describing the restriction being set (e.g. "Must contain only digits.").
   */
  public void setRegularExpression( String re, String restrictionDescription )
  {
    _regExpression = re;
    _restrictionDescriptions.put( _regExpression, restrictionDescription );

    setPatternMatcher();
  }

  /**
   * Get the regular expression defining strings that are *allowed* as text.
   *
   * @return re : A regular expression defining strings that are *allowed* as text.
   */
  public String getRegularExpression()
  {
    return _regExpression;
  }

  /**
   * Returns true if the submitted string is allowed according to
   * this class' defined regular expression and "value required"
   * boolean; false otherwise.
   *
   * @param s String
   * @return boolean: Returns true if the submitted string is allowed according to this class'
   * defined regular expression and "value required" boolean; false otherwise.
   */
  public boolean isValid( String s )
  {
    _restrictionMessage = null;

    if( null == s || s.trim().length() == 0 )
    {
      // Return false if valueRequired, true otherwise
      if( valueRequired() )
      {
        _restrictionMessage = ConfigRestriction.VALUE_REQUIRED;
        return false;
      }
      return true;
    }

    // We have text!  Use our regular expression to validate it
    _matcher.reset( s );
    return _matcher.matches();
  }

  /**
   * Returns a message describing this class' restriction
   *
   * @return String
   */
  public String getRestrictionMessage()
  {
    if( null == _restrictionMessage )
    {
      if( !_restrictionDescriptions.containsKey(getRegularExpression()) )
        _restrictionMessage = _defaultRestrictionDescr;

      else
        _restrictionMessage = (String) _restrictionDescriptions.get(getRegularExpression());
    }

    return super.getRestrictionMessage();
  }

  private void setPatternMatcher()
  {
    _matcher = Pattern.compile( getRegularExpression() ).matcher("testString");
  }

  public boolean equals( Object o )
  {
    if( !super.equals(o) )
      return false;

    if( !(o instanceof TextConfigRestriction) )
      return false;

    TextConfigRestriction other = (TextConfigRestriction) o;

    return getRegularExpression().equals( other.getRegularExpression() );
  }

  public String toString()
  {
    return super.toString() +
           ", regular expression="+getRegularExpression();
  }
}


