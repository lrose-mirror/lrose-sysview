// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:54:2 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.retriever;

import java.util.*;
import java.io.*;
import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.fido.data.*;

import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.time.CalendarWrapper;

/**
 * <p>Title: </p>
 * <p>Description: </p>
 * <p>Company: NCAR/RAP</p>
 * @author unascribed
 * @version $Id: CQTMM5AvailableDataRetriever.java,v 1.7 2012/09/05 22:56:12 gaydos Exp $
 */

public class CQTMM5AvailableDataRetriever extends FileRetriever implements IDataConst
{
  private static final String FIDO_DATATYPE = FIDOMsgConst.VALUE_DATA_TYPE_CQT_MM5_AVAILABLE_DATA;

  public static final String KEY_MINIMUM_DATE = "Key Minimum Date";  /* expects CalendarWrapper */
  public static final String KEY_MAXIMUM_DATE = "Key Maximum Date";  /* expects CalendarWrapper */
  public static final String AVAILABLE_LIST_FILE_NAME = "list";
  public static final String FILE_SEPARATOR = System.getProperty( "file.separator" );

  public CQTMM5AvailableDataRetriever()
  {
    super( FIDO_DATATYPE );
  }

  /**
   * Retrieve a list of dates for which there is RT-FDDA data available
   *
   * @param request The request does not need to have any parameters, but can have KEY_MINIMUM_DATE and/or KEY_MAXIMUM_DATE
   * @param response The response will have a DataSet containing a long[] (seconds after 1970-Jan-01 00:00:00) of valid times
   */
  public void retrieve( Msg request, Msg response )
  {
    try
    {
      String          baseDirectory  = null;
      File            availableFile  = null;
      long[]          availableTimes = null;
      long[]          filteredTimes  = null;
      CalendarWrapper minDate        = (CalendarWrapper) request.get( KEY_MINIMUM_DATE );
      CalendarWrapper maxDate        = (CalendarWrapper) request.get( KEY_MAXIMUM_DATE );
      DataSet         dataSet        = null;
      Constraints     constraints    = Constraints.getMsgConstraints( request );

      try
      {
        baseDirectory = getDirectory( constraints );
        availableFile = new File( baseDirectory + FILE_SEPARATOR + AVAILABLE_LIST_FILE_NAME );
      }
      catch( Throwable t )
      {
        response.error( "Could not determine base directory", t );
        return;
      }

      availableTimes = buildAvailableTimesList( availableFile, response );
      filteredTimes  = applyTimeFilter( minDate, maxDate, availableTimes );
      dataSet        = buildDataSet( filteredTimes );

      response.put( FIDOMsgConst.KEY_DATA, dataSet );
      response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );
    }
    catch( Throwable t )
    {
      response.error( "Could not find available RT-FDDA data", t );
    }
  }

  /**
   * Construct a list of available times
   *
   * @param availableFile The file containing a list of available times
   * @return A list of available times
   */
  private long[] buildAvailableTimesList( File availableFile, Msg response )
  {
    try
    {
      Vector         list = new Vector();
      BufferedReader in   = new BufferedReader( new InputStreamReader( new FileInputStream( availableFile ) ) );
      String         next = null;

      while( ( next = in.readLine() ) != null )
      {
        // Each line has the following format:
        // YYYYMMDD HH HH HH HH HH HH HH HH HH HH HH .. HH
        // Where each HH is a valid hour for the given date (not necessarily 2 digits!)
        StringTokenizer tokens = new StringTokenizer( next );

        String date  = tokens.nextToken();
        int    year  = Integer.parseInt( date.substring(0, 4) );
        int    month = Integer.parseInt( date.substring(4, 6) ) - 1;
        int    day   = Integer.parseInt( date.substring(6, 8) );

        while( tokens.hasMoreTokens() )
        {
          int             hour = Integer.parseInt( tokens.nextToken() );
          CalendarWrapper cw   = new CalendarWrapper( year, month, day, hour, 0, 0 );

          list.addElement( cw );
        }
      }

      long[] secondsArray = new long[ list.size() ];
      for( int i = 0; i < secondsArray.length; i++ )
      {
        CalendarWrapper cw = (CalendarWrapper) list.elementAt( i );
        secondsArray[i] = cw.getTime();
      }

      return secondsArray;
    }
    catch( Throwable t )
    {
      response.error( "Could not build file list", t );
      return null;
    }
  }

  /**
   * Apply a filter to the available times list
   *
   * @param minDateCW The earliest date cut off
   * @param maxDateCW The latest date cut off
   * @param availableTimes A list of ALL the available times
   * @return A list of times between the minDate and maxDate
   */
  private long[] applyTimeFilter( CalendarWrapper minDateCW, CalendarWrapper maxDateCW, long[] availableTimes )
  {
    int filteredListSize = 0;
    long minDate = ( minDateCW != null ? minDateCW.getTime() : 0 );
    long maxDate = ( maxDateCW != null ? maxDateCW.getTime() : Long.MAX_VALUE );

    for( int i = 0; i < availableTimes.length; i++ )
    {
      if( minDate <= availableTimes[i] && availableTimes[i] <= maxDate )
      {
        filteredListSize++;
      }
    }

    long[] filteredList      = new long[ filteredListSize ];
    int    filteredListIndex = 0;
    for( int i = 0; i < availableTimes.length; i++ )
    {
      if( minDate <= availableTimes[i] && availableTimes[i] <= maxDate )
      {
        filteredList[ filteredListIndex++ ] = availableTimes[i];
      }
    }

    return filteredList;
  }

  /**
   * Put these valid times in a DataSet object
   *
   * @param filteredList The list of all the dates and times that should go into the DataSet
   * @return A DataSet containing the valid times
   */
  private DataSet buildDataSet( long[] filteredList )
  {
    DataSet   dataSet = new DataSet();
    Dimension dtDim   = new Dimension( "dt_dim", filteredList.length );
    Variable  dtVar   = new Variable( "dt", dtDim );

    dtVar.setData( filteredList );
    dataSet.addVariable( dtVar );

    return dataSet;
  }

  /**
   * A test program
   *
   * @param args Unused
   */
  public static void main( String[] args )
  {
    CQTMM5AvailableDataRetriever retriever = new CQTMM5AvailableDataRetriever();
    Msg request  = new Msg( IdGenerator.getId(), "" );
    Msg response = new Msg( IdGenerator.getId(), "" );

    request.put( KEY_MINIMUM_DATE, new CalendarWrapper( 2003, 8, 01, 0, 0, 0 ) );
    request.put( KEY_MAXIMUM_DATE, new CalendarWrapper( 2003, 8, 10, 0, 0, 0 ) );
    retriever.retrieve( request, response );

    DataSet  dataSet = (DataSet) response.get( FIDOMsgConst.KEY_DATA );
    Variable dtVar   = dataSet.findVariable( "dt" );
    long[]   dt      = (long[]) dtVar.getData();

    for( int i = 0; i < dt.length; i++ )
    {
      System.out.println( new CalendarWrapper( dt[i] ) );
    }
  }
}


