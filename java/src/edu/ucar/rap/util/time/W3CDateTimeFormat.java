// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
// ** Copyright UCAR (c) 1992 - 2012
// ** University Corporation for Atmospheric Research(UCAR)
// ** National Center for Atmospheric Research(NCAR)
// ** Research Applications Laboratory(RAL)
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
// ** 2012/9/24 14:56:51
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
package edu.ucar.rap.util.time;

import java.text.DateFormat;
import java.text.FieldPosition;
import java.text.ParseException;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * Created by IntelliJ IDEA.
 * User: minnawin
 * Date: Nov 20, 2006
 * Time: 2:18:17 PM
 * allows one to parse an ISO8601DateTimeFormatted date/time and format it into
 * epoch time.  Also provides validation that the date/time to be created is a valid ISO8601 format
 */
public class W3CDateTimeFormat
{
  private static final Logger _log = Logger.getLogger(W3CDateTimeFormat.class.getName());

  /**
   * No one need instantiate this class, all the functionality is static
   */
  private W3CDateTimeFormat()
  {
  }

  private static DateFormat createLocalOffset()
  {
    DateFormat format = new SimpleDateFormat( "yyyy-MM-dd'T'HH:mm:ssX" );
    format.setTimeZone( TimeZone.getTimeZone( "UTC" ) );
    return format;
  }

  private static DateFormat createLocalDecimalSecondsOffset()
  {
    DateFormat format = new SimpleDateFormat( "yyyy-MM-dd'T'HH:mm:ss.SSSX" );
    format.setTimeZone( TimeZone.getTimeZone( "UTC" ) );
    return format;
  }

  private static DateFormat createUTCOffset()
  {
    DateFormat format = new SimpleDateFormat( "yyyy-MM-dd'T'HH:mm:ss'Z'" );
    format.setTimeZone( TimeZone.getTimeZone( "UTC" ) );
    return format;
  }

  private static DateFormat createUTCDecimalOffset()
  {
    DateFormat format = new SimpleDateFormat( "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'" );
    format.setTimeZone( TimeZone.getTimeZone( "UTC" ) );
    return format;
  }

  /**
   * !!!NOT IMPLEMENTED!!!
   * <p/>
   * Formats a Date into a date/time string.
   *
   * @param date          a Date to be formatted into a date/time string.
   * @param toAppendTo    the string buffer for the returning date/time string.
   * @param fieldPosition keeps track of the position of the field
   *                      within the returned string.
   *                      On input: an alignment field,
   *                      if desired. On output: the offsets of the alignment field. For
   *                      example, given a time text "1996.07.10 AD at 15:08:56 PDT",
   *                      if the given fieldPosition is DateFormat.YEAR_FIELD, the
   *                      begin index and end index of fieldPosition will be set to
   *                      0 and 4, respectively.
   *                      Notice that if the same time field appears
   *                      more than once in a pattern, the fieldPosition will be set for the first
   *                      occurrence of that time field. For instance, formatting a Date to
   *                      the time string "1 PM PDT (Pacific Daylight Time)" using the pattern
   *                      "h a z (zzzz)" and the alignment field DateFormat.TIMEZONE_FIELD,
   *                      the begin index and end index of fieldPosition will be set to
   *                      5 and 8, respectively, for the first occurrence of the timezone
   *                      pattern character 'z'.
   * @return the formatted date/time string.
   */
  public static StringBuffer format( Date date, StringBuffer toAppendTo, FieldPosition fieldPosition )
  {
    throw new RuntimeException( "Not implemented" );
  }

  /**
   * !!!NOT IMPLEMENTED!!!
   * <p/>
   * Parse a date/time string according to the given parse position.  For
   * example, a time text "07/10/96 4:5 PM, PDT" will be parsed into a Date
   * that is equivalent to Date(837039928046).
   * <p/>
   * <p> By default, parsing is lenient: If the input is not in the form used
   * by this object's format method but can still be parsed as a date, then
   * the parse succeeds.  Clients may insist on strict adherence to the
   * format by calling setLenient(false).
   *
   * @param source The date/time string to be parsed
   * @param pos    On input, the position at which to start parsing; on
   *               output, the position at which parsing terminated, or the
   *               start position if the parse failed.
   * @return A Date, or null if the input could not be parsed
   */
  public static Date parse( String source, ParsePosition pos )
  {
    throw new RuntimeException( "Not implemented" );
  }

  /**
   * @param source date/time string to be parsed.  This date/time string has a SimpleDateFormat with the RFC 822 Time zone:
   *               yyyy-MM-dd'T'HH:mm:ss.SSS'Z' or local time zone :
   *               yyyy-MM-dd'T'HH:mm:ss+/-hhmm
   * @return Date corresponding to the ISO8601 Date/time format
   */
  public static Date parse( String source )
  {

    //if this isn't a valid date/time string, don't proceed
    if ( !isValidDateTimeString( source ) )
    {
      throw new RuntimeException( "not recognized as a valid ISO 8601 date/time format" );
    }

    //utilize SimpleDateFormat's parse method
    //determine whether the offset is Local or UTC
    if ( isUTC( source ) )
    {
      try
      {
        return createUTCOffset().parse( source );
      }
      catch ( ParseException e )
      {
        throw new RuntimeException( e.getMessage() );
      }
      catch( NumberFormatException e )
      {
        throw new RuntimeException( e.getMessage() );
      }
    }
    else  if ( isUTCDecimal( source ) )
    {
      try
      {
        return createUTCDecimalOffset().parse( source );
      }
      catch ( ParseException e )
      {
        throw new RuntimeException( e.getMessage() );
      }
      catch ( NumberFormatException e )
      {
        throw new RuntimeException( e.getMessage() );
      }
    }
    else if ( isLocal( source ) )
    {
      try
      {
        return createLocalOffset().parse( source );
      }
      catch ( ParseException e )
      {
        throw new RuntimeException( e.getMessage() );
      }
      catch ( NumberFormatException e )
      {
        throw new RuntimeException( e.getMessage() );
      }
    }
    else if ( isLocalDecimal( source ) )
    {
      try
      {
        return createLocalDecimalSecondsOffset().parse( source );
      }
      catch ( ParseException e )
      {
        throw new RuntimeException( e.getMessage() );
      }
      catch ( NumberFormatException e )
      {
        throw new RuntimeException( e.getMessage() );
      }
    }

    //if we got here, we don't have an ISO8601 valid format
    throw new RuntimeException( "unrecognized date/time format" );
  }

  /**
   * @param dateStr The date/time string to be converted from ISO8601 to epoch time
   * @return epoch time in seconds
   */
  public static Long getEpochInSeconds( String dateStr )
  {
    Date date = parse( dateStr );
    if ( date != null )
    {
      return date.getTime() / 1000L;
    }
    else
    {
      throw new RuntimeException( dateStr + "is not in a recognized date/time format" );
    }
  }


  public static String getW3CFromEpochInSeconds( long epochTime )
  {
    //convert epochTime in seconds to milliseconds and get the Date
    Date date = new Date( epochTime * 1000L );
    return createUTCOffset().format( date );

  }


     public static String getW3CDecimalFromEpochInSeconds( long epochTime )
  {
    //convert epochTime in seconds to milliseconds and get the Date
    Date date = new Date( epochTime * 1000L );
    return createUTCDecimalOffset().format( date );

  }

  /**
   * Determines if a date/time string is in the correct SimpleDateFormat/ ISO8601 Date/Time format
   *
   * @param str The date/time string to be validated
   * @return boolean
   */
  public static boolean isValidDateTimeString( String str )
  {
    /*validate the dateTimeString
       an ISO8601 valid date time string will look like the following:
          Local time zone offset
            yyyy-MM-ddTHH:mm:ss+HHmm
            yyyy-MM-ddTHH:mm:ss-HHmm
          local time zone offset, decimal seconds
            yyyy-MM-ddTHH:mm:ss.SSSS+HHmm
            yyyy-MM-ddTHH:mm:ss.SSSS-HHmm
          UTC/GMT time zone offset
            yyyy-MM-ddTHH:mm:ssZ
          where:
            yyyy = year
            MM = month in year
            dd = day in month
            HH = hours in day (0-23)
            ss = seconds
            S = decimal seconds
            +/- = local time zone offset from UTC +hh:mm indicates hh hours and mm minutes ahead of UTC;
                  -hh:mm indicates hh hours and mm minutes behind UTC
    */

    //local offset
    Pattern local = Pattern.compile( "[1|2][0-9][0-9][0-9]-[0-1][0-9]-[0-3][0-9]T[0-2][0-9]:[0-5][0-9]:[0-5][0-9][+|-][0-2][0-9]:??[0-5][0-9]" );
    //local offset with decimal seconds
    Pattern localDecimal = Pattern.compile( "[1|2][0-9][0-9][0-9]-[0-1][0-9]-[0-3][0-9]T[0-2][0-9]:[0-5][0-9]:[0-5][0-9][.][0-9]{3}[+|-][0-2][0-9]:??[0-5][0-9]" );
    //UTC offset
    Pattern utc = Pattern.compile( "[1|2][0-9][0-9][0-9]-[0-1][0-9]-[0-3][0-9]T[0-2][0-9]:[0-5][0-9]:[0-5][0-9][Z]" );
    //UTC with decimal seconds
    Pattern utcDecimal = Pattern.compile( "[1|2][0-9][0-9][0-9]-[0-1][0-9]-[0-3][0-9]T[0-2][0-9]:[0-5][0-9]:[0-5][0-9][.][0-9]{3}[Z]" );

//    String tester = "2013-07-29T15:30:00.000+00:00";
//    Matcher testLocalDecimal = localDecimal.matcher( tester );
//    boolean testMatched = testLocalDecimal.matches();
//    _log.warning( "Able to match " + tester + " with localDecimal pattern ? : " + testMatched );

    Matcher mLocal = local.matcher( str );
    Matcher mLocalDecimal = localDecimal.matcher( str );
    Matcher mUtc = utc.matcher( str );
    Matcher mUtcDecimal = utcDecimal.matcher( str );

    boolean bLocal = mLocal.matches();
    boolean bLocalDecimal = mLocalDecimal.matches();
    boolean bUtc = mUtc.matches();
    boolean bUtcDecimal = mUtcDecimal.matches();

    // _log.warning("Date " + str + " yielded the following pattern match results:" +
    //              "\n    local ? " + bLocal +
    //              "\n    localDecimal ? " + bLocalDecimal +
    //              "\n    utc ? " + bUtc +
    //              "\n    utcDecimal ? " + bUtcDecimal
    //             );
    return bLocal || bLocalDecimal || bUtc || bUtcDecimal;
  }

  public static boolean isUTC( String dateString )
  {
    try
    {
      createUTCOffset().parse( dateString );
    }
    catch ( ParseException e )
    {
      return false;
    }
    catch( NumberFormatException e )
    {
      return false;
    }

    return true;
  }

   public static boolean isUTCDecimal( String dateString )
  {
    try
    {
      createUTCDecimalOffset().parse( dateString );
    }
    catch ( ParseException e )
    {
      return false;
    }
    catch( NumberFormatException e )
    {
      return false;
    }

    return true;
  }

  public static boolean isLocal( String dateString )
  {
    try
    {
      createLocalOffset().parse( dateString );
    }
    catch ( ParseException e )
    {
      return false;
    }
    catch( NumberFormatException e )
    {
      return false;
    }
    return true;
  }

  public static boolean isLocalDecimal( String dateString )
  {
    try
    {
      createLocalDecimalSecondsOffset().parse( dateString );
    }
    catch ( ParseException e )
    {
      return false;
    }
    catch( NumberFormatException e )
    {
      return false;
    }
    return true;
  }

    public static void main( String[] args )
    {
        W3CDateTimeFormat wc = new W3CDateTimeFormat();
        //String utcString = "2007-09-08T09:00:00.000Z";
       // System.out.println( wc.parse( utcString ).toString()) ;
      //  String utcString2 = "2007-09-08T12:00:00.000Z";
      //  System.out.println( wc.parse( utcString2 ).toString()) ;
        String utcString3 = "2007-09-08T15:00:00.000Z";
        System.out.println( wc.parse( utcString3 ).toString()) ;


       // String utcString4 = "2007-09-08T18:00:00.000Z";
       // System.out.println( wc.parse( utcString4 ).toString()) ;
       // String utcString5 = "2007-09-08T21:00:00.000Z";
       // System.out.println( wc.parse( utcString5 ).toString()) ;

    }
}
