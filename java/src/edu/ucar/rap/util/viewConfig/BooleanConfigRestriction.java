// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:49:26 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.viewConfig;

/**
 * Represents a boolean restriction: a single "true" or "false" value must exist.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class BooleanConfigRestriction extends ConfigRestriction
{
  public final static String TRUE = Boolean.toString(true);
  public final static String FALSE = Boolean.toString(false);

  /**
   * Message describing this restriction
   */
  public static final String BOOLEAN_RESTRICTION = "The value must be "+TRUE+" or "+FALSE;

  /**
   * By default, sets the restriction type to "unrestricted"
   */
  public BooleanConfigRestriction()
  {
    super( _booleanType );

    // By default...
    setValueRequired( true );

    _restrictionMessage = BOOLEAN_RESTRICTION;
  }

  /**
   * Always returns true, as no restrictions are to be applied.
   * @return boolean
   */
  public boolean isValid( String[] selectedValues )
  {
    if( selectedValues.length == 0 )
    {
      return( !valueRequired() );
    }

    return( selectedValues.length == 1 &&
            ( selectedValues[0].equals(TRUE) || selectedValues[0].equals(FALSE) )
          );
  }

  public boolean equals( Object o )
  {
    if( !super.equals(o) )
      return false;

    if( !(o instanceof BooleanConfigRestriction) )
      return false;

    return true;
  }
}
