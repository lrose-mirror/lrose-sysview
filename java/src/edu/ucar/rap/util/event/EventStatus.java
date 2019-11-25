// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
// ** Copyright UCAR (c) 1992 - 2008
// ** University Corporation for Atmospheric Research(UCAR)
// ** National Center for Atmospheric Research(NCAR)
// ** Research Applications Laboratory(RAL)
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
package edu.ucar.rap.util.event;

import java.util.*;
import java.util.logging.Level;

import edu.ucar.rap.util.misc.EqualsUtil;

/**
 * @author margolis@ucar.edu
 * @version 1.0
 */
public class EventStatus
{
  public static final String STATUS_MSG_SEPARATOR = "; ";

  public static final int PENDING = 0; // superceded by OK, WARNING, ERROR, UNKNOWN
  public static final int OK = 1;
  public static final int WARNING = 2;
  public static final int ERROR = 3;
  public static final int UNKNOWN = 4; // supercedes PENDING, OK, WARNING, ERROR

  protected static String[] CODE_STRINGS = new String[5];
  static
  {
    CODE_STRINGS[0] = "PENDING";
    CODE_STRINGS[1] = "OK";
    CODE_STRINGS[2] = "WARNING";
    CODE_STRINGS[3] = "ERROR";
    CODE_STRINGS[4] = "UNKNOWN";
  }

  private static Map<Integer,Level> CODE_2_LEVEL = new HashMap<Integer,Level>();
  static
  {
    CODE_2_LEVEL.put( PENDING, Level.INFO );
    CODE_2_LEVEL.put( OK, Level.INFO );
    CODE_2_LEVEL.put( WARNING, Level.WARNING );
    CODE_2_LEVEL.put( ERROR, Level.SEVERE );
    CODE_2_LEVEL.put( UNKNOWN, Level.WARNING );
  }

  private int _statusCode = OK;
  private List<String> _userWarnings = new ArrayList<String>();
  private List<String> _userErrors = new ArrayList<String>();

  /**
   * For converting to/from XML
   */
  public static final String XML_ELMT_NAME = "EventStatus";
  private static final String COMMENT_ELMT_NAME = "Comment";
  private static final String ERROR_ELMT_NAME = "Error";
  private static final String WARNING_ELMT_NAME = "Warning";
  private static final String STATUS_CODE_ATTR = "statusCode";
  private static final String IS_FINAL_ATTR = "final";

  private boolean _isFinal = false;
  private String _userComment;

  public EventStatus()
  {
    super();
  }

  public EventStatus( int statusCode )
  {
    super();
    setStatusCode(statusCode);
  }

  public EventStatus( String message, int statusCode )
  {
    this( statusCode );
    addUserMessage( message, statusCode );
  }

  /**
   * Set whether the current state of this status object represents
   * the expected final state (true), or whether further updates to
   * the state are expected (false).  Default is 'false'.
   *
   * @param isFinal boolean
   */
  public void setIsFinal( boolean isFinal )
  {
    _isFinal = isFinal;
  }
  public boolean isFinal()
  {
    return _isFinal;
  }

  public Level getLogLevel()
  {
    return CODE_2_LEVEL.get( getStatusCode() );
  }

  public String getCodeString()
  {
    return CODE_STRINGS[getStatusCode()];
  }
  public static String[] getCodeStrings()
  {
    return CODE_STRINGS;
  }

  public boolean isPending()
  {
    return getStatusCode() == PENDING;
  }

  public boolean isUnknown() {
    return getStatusCode() == UNKNOWN;
  }

  public void addUserMessage(String message, int statusCode)
  {
    if (statusCode == WARNING)
      addUserWarning(message);

    else if (statusCode == ERROR)
      addUserError(message);

    else
      setUserComment(message, statusCode);
  }

  /**
   * Calls adoptUserComment, adoptWarnings, and adoptErrors
   * @param otherStatus EventStatus
   */
  public void adoptMessages( EventStatus otherStatus )
  {
    adoptUserComment( otherStatus );
    adoptWarnings( otherStatus );
    adoptErrors( otherStatus );
  }

  /**
   * Adopt the submitted status' user comment as our own.
   * @param otherStatus EventStatus
   */
  public void adoptUserComment( EventStatus otherStatus )
  {
    setUserComment( otherStatus.getUserComment(), getStatusCode() );
  }

  /**
   * Add the submitted status' user warnings to this status.
   * @param otherStatus EventStatus
   */
  public void adoptWarnings(EventStatus otherStatus)
  {
    String[] otherWarnings = otherStatus.getUserWarnings();
    for (int i = 0; i < otherWarnings.length; i++) {
      addUserWarning(otherWarnings[i]);
    }
  }

  /**
   * Add the submitted status' user errors to this status.
   * @param otherStatus EventStatus
   */
  public void adoptErrors(EventStatus otherStatus)
  {
    String[] otherErrors = otherStatus.getUserErrors();
    for (int i = 0; i < otherErrors.length; i++) {
      addUserError(otherErrors[i]);
    }
  }

  protected void verifyStatusCode(int statusCode)
  {
    if( statusCode < PENDING || statusCode > UNKNOWN )
      throw new IllegalArgumentException("Status code must be one of: "+Arrays.asList(CODE_STRINGS) );
  }

  public void setUserComment(String comment, int statusCode)
  {
    _userComment = comment;
    integrateStatus(statusCode);
  }

  public String getUserComment() {
    return _userComment;
  }

  /**
   * Return all user messages, whether comments, warnings or errors.  Errors come
   * before warnings, which come before comments, in the array
   *
   * @return a String[] of errors, then warnings that have been added to this class
   */
  public String[] getUserMessages()
  {
    List messageList = new ArrayList<String>();

    messageList.add( getUserComment() );

    if( !_userWarnings.isEmpty() )
      messageList.addAll( _userWarnings );

    if( !_userErrors.isEmpty() )
      messageList.addAll( _userErrors );

    return (String[]) messageList.toArray(new String [0]);
  }

  public void addUserError( String error )
  {
    String trimmedError = error.trim();
    if( !_userErrors.contains( trimmedError ) )
      _userErrors.add( trimmedError );

    integrateStatus( ERROR );
  }

  public void addUserWarning( String warning )
  {
    String trimmedWarning = warning.trim();
    if( !_userWarnings.contains( trimmedWarning ) )
      _userWarnings.add( trimmedWarning );

    integrateStatus( WARNING );
  }

  public String[] getUserWarnings()
  {
    return _userWarnings.toArray( new String[0] );
  }

  public String[] getUserErrors()
  {
    return _userErrors.toArray( new String[0] );
  }

  /**
   * Turn the user messages into a single String, with
   * each message separate by the submitted separator.
   *
   * @param separator String
   * @return String
   */
  public String getUserMessageString( String separator )
  {
    String[] userMsgs = getUserMessages();
    StringBuffer buf = new StringBuffer();
    boolean msgNotNull = false;
    for( int i=0; i < userMsgs.length; i++ )
    {
      if( userMsgs[i] == null )
        continue;

      if( msgNotNull )
        buf.append( separator );

      buf.append( userMsgs[i] );
      msgNotNull = true;
    }
    return buf.toString();
  }

  public int getStatusCode()
  {
    return _statusCode;
  }

  public void setStatusCode( int statusCode )
  {
    verifyStatusCode( statusCode );
    _statusCode = statusCode;
  }

  /**
   * Integrates the given statusCode into our current status, replacing the
   * current status code with the submitted code only if the submitted code's
   * integer value is greater than the current code's.
   *
   * @param statusCode
   */
  public void integrateStatus( int statusCode )
  {
    if( statusCode > _statusCode )
    {
      setStatusCode( statusCode );
    }
  }

  public boolean isOk()
  {
    return _statusCode == OK;
  }

  /**
   * Returns true if there are warnings present (NOT including errors)
   * @return true if warnings have been added
   */
  public boolean hasWarnings()
  {
    return !_userWarnings.isEmpty();
  }

  /**
   * Returns true if there are errors present (NOT including warnings)
   * @return true if errors are present
   */
  public boolean hasErrors()
  {
    return !_userErrors.isEmpty();
  }

  /**
   * Returns true if a message (error or warning) exists in this object contains
   * the given String
   *
   * For example, if the error message 'This is a test error message' existed in
   * this class, this method would return true if passed any String that was a
   * substring of that error message (such as 'This is' or 'error mess')
   *
   * @param message
   * @return true if the given String exists in any of the messages
   */
  public boolean containsMessage( String message )
  {
    String str = getUserMessageString( "; " );
    return ( str.indexOf( message ) != -1 );
  }

  public boolean equals( Object o )
  {
    if( !(o instanceof EventStatus) )
      return false;

    EventStatus other = (EventStatus) o;

    return( EqualsUtil.nullEquals( getUserComment(), other.getUserComment() )
            &&
            getStatusCode() == other.getStatusCode()
            &&
            EqualsUtil.unorderedEquals( getUserWarnings(), other.getUserWarnings() )
            &&
            EqualsUtil.unorderedEquals( getUserErrors(), other.getUserErrors() )
//            &&
//            isFinal() == other.isFinal()
          );
  }

  public String toString()
  {
    String lineSeparator = System.getProperty( "line.separator" );

    StringBuffer buf = new StringBuffer( "+ Status: " );
    buf.append( getCodeString() );
    buf.append( lineSeparator );
    buf.append( getUserMessageString( lineSeparator ) );

    return buf.toString();
  }
}
