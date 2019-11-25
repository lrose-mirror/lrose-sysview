// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:53:48 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  FileRetriever
//
//  $Id: FileRetriever.java,v 1.19 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.retriever;


import edu.ucar.rap.util.log.*;
import edu.ucar.rap.msg.*;
import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.data.constraint.*;
import edu.ucar.rap.fido.file.*;
import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.fido.server.*;
import edu.ucar.rap.util.time.CalendarWrapper;

import java.io.*;
import java.util.*;
import java.util.regex.*;

/**
 *  This class is the base class for retrievers that get data from files.
 */
public abstract class FileRetriever extends DataRetriever implements IFileDataConst
{
  //  Indices into the timestampFormat array for the different parts of the timestamp.
  protected static final int YEAR = 0;
  protected static final int MONTH = 1;
  protected static final int DAY = 2;
  protected static final int HOUR = 3;
  protected static final int MINUTE = 4;
  protected static final int SECOND = 5;

  private FilenameFilter fileFilter;
  private int [][] timestampFormat;

  /**
   *  Create a new FileRetriever instance.
   */
  public FileRetriever( String fidoDataType )
  {
    super( fidoDataType );
  }

  /**
   *  Get the requested data from a file, and
   *  put it in the response.  This is implemented by
   *  a concrete retriever for each data type.
   */
  abstract public void retrieve( Msg request, Msg response );

  /**
   *  Get the meta data for the request and put it in the response.
   */
  public void retrieveMeta( Msg request, Msg response )
  {
    response.warning( "FileRetriever.retrieverMeta() - Meta data retrieval not implemented for: " + getFIDODataType(), null );
  }

  /**
   *  Get the range of available data for the request and put it in
   *  the response.
   */
  public void queryAvailable( Msg reqeust, Msg response )
  {
    response.warning( "FileRetriever.retrieverMeta() - Query available data not implemented for: " + getFIDODataType(), null );
  }

  /**
   *  Get the filename filter.
   */
  protected FilenameFilter getFilenameFilter()
  {
    return fileFilter;
  }

  /**
   *  Set the filename filter.
   */
  protected void setFilenameFilter( FilenameFilter newFileFilter )
  {
    fileFilter = newFileFilter;
  }

  /**
   * Return a sorted list of files using the FilenameFilter and meeting the given
   * constraints (only directory and time range supported).
   */
  protected List getFileList( Constraints constraints ) {

      ArrayList list = null;

      try {
          //get list of files that meet dir and text criteria
          String dirString = getDirectory( constraints );
          if( dirString == null ) return list;
          String [] fileList = getFileList( dirString );
          if( fileList == null )  return list;

          //get constraints
          CalendarWrapper minTimestamp = getMinTime( constraints );
          long minTime = Long.MIN_VALUE;
          if ( minTimestamp != null ) minTime = minTimestamp.getTime();
          CalendarWrapper maxTimestamp = getMaxTime( constraints );
          long maxTime = Long.MAX_VALUE;
          if ( maxTimestamp != null ) maxTime = maxTimestamp.getTime();

          //compile list of files that meet constraints
          list = new ArrayList();
          for( int i = 0; i < fileList.length; i++ ) {
              String filename = fileList[ i ];
              CalendarWrapper timestamp = parseTimestamp( filename );
              long time = timestamp.getTime();
              if( time >= minTime && time <= maxTime ) {
                  list.add( new File( dirString, filename ) );
              }
          }

          //sort files to assure time order
          //Assumes typical ordering is sufficient - doesn't compare times
          java.util.Collections.sort( list );

      }
      catch ( Throwable t ) {
          Log.warning( "FileRetriever.getFileList()", t );
      }

      return list;
  }


  /**
   *  Get a list of files from the given directory.
   */
  protected String [] getFileList( String dir )
  {
    //  Create the DIR_LIST message
    Msg m = new Msg( "DirList", FIDOMsgConst.COMMAND_DIR_LIST );
    m.put( FIDOMsgConst.KEY_DIR_NAME, dir );
    if( fileFilter != null )
    {
      m.put( FIDOMsgConst.KEY_FILENAME_FILTER, fileFilter );
    }
    String dataType = getFIDODataType();
    m.put( FIDOMsgConst.KEY_DATA_TYPE, dataType );

    //  Get the list of files.
    IMsgHandler mh = new MsgHandlerProxy( m );
    Msg response = mh.handleMsg( m );
    String [] fileList = (String [])response.get( FIDOMsgConst.KEY_DIR_LIST );

    return fileList;
  }

  /**
   *  Get the timestamp format.
   */
  protected int [][] getTimestampFormat()
  {
    return timestampFormat;
  }

  /**
   *  Set the timestamp format.
   */
  protected void setTimestampFormat( int [][] newTimestampFormat )
  {
    timestampFormat = newTimestampFormat;
  }

  /**
   *  Pull a piece of the timestamp out of a filename.
   *
   *  @param field The field index (e.g. YEAR).
   *  @param name The filename.
   */
  private String getTimestampPart( int field, String name )
  {
    int length = timestampFormat.length;
    String part = "00";
    if( length > field )
    {
      int start = timestampFormat[ field ][ 0 ];
      int stop = timestampFormat[ field ][ 1 ];
      part = name.substring( start, stop );
    }
    return part;
  }

  /**
   *  Get a timestamp from a filename.
   */
  protected CalendarWrapper getTimestamp( String name )
  {
    String timeString = getTimestampPart( YEAR, name ) + "-" +
                        getTimestampPart( MONTH, name ) + "-" +
                        getTimestampPart( DAY, name ) + " " +
                        getTimestampPart( HOUR, name ) + ":" +
                        getTimestampPart( MINUTE, name ) + ":" +
                        getTimestampPart( SECOND, name);
    return CalendarWrapper.valueOf( timeString );
  }

  /**
   *  Get a timestamp from a string using regex.
   */
  protected CalendarWrapper parseTimestamp( String s ) {
      //ADD: put in CalendarWrapper?
      CalendarWrapper cw = null;

      try {

          int year = 0;
          int month = 0;
          int day = 0;
          int hour = 0;
          int min = 0;
          int sec = 0;
          String tzString = "GMT"; //ADD: support for other time zones

          //ADD: use DateFormat?
          Pattern p = Pattern.compile("\\D?(\\d{4})\\D?(\\d{2})\\D?(\\d{2})\\D?(\\d{2})?\\D?(\\d{2})?\\D?(\\d{2})?");
          Matcher m = p.matcher( s );
          m.find();
          String ss = m.group(1);
          if ( ss != null ) year = Integer.parseInt( ss );
          ss = m.group(2);
          if ( ss != null ) month = Integer.parseInt( ss ) - 1;//0th based month
          ss = m.group(3);
          if ( ss != null ) day = Integer.parseInt( ss );
          ss = m.group(4);
          if ( ss != null ) hour = Integer.parseInt( ss );
          ss = m.group(5);
          if ( ss != null ) min = Integer.parseInt( ss );
          ss = m.group(6);
          if ( ss != null ) sec = Integer.parseInt( ss );

          cw = new CalendarWrapper(year,month,day,hour,min,sec,tzString);

    }
    catch ( Throwable t ) {
        Log.error( "Can't parse time from "+s, t );
    }

    return cw;
  }

  /**
   * Return the timestamp of the latest file within the given constraints.
   * @param constraints
   * @return
   */
  public CalendarWrapper getLatestTimestamp( Constraints constraints ) {

      CalendarWrapper cw = null;

      List files = getFileList( constraints );
      int numFiles = files.size();
      File latestFile = (File) files.get( numFiles - 1 );
      cw = parseTimestamp( latestFile.getName() );

      return cw;
  }

  /**
   *  Get the directory from the constraints.
   */
  public String getDirectory( Constraints constraints ) throws Throwable
  {
    String dataType = getFIDODataType();
    String type = null;

    if( constraints != null )
    {
      ValueConstraint typeConstraint = (ValueConstraint)constraints.getConstraint( ValueConstraint.class, ConstraintType.TYPE );
      if( typeConstraint != null )
      {
        type = (String)typeConstraint.getValue();
      }
    }

    FileLocations locations = FileLocations.getInstance();
    String directory = locations.getLocation( dataType, type );
    if( directory == null )
    {
      throw new Throwable( " FileRetriever.getDirectory() - No directory for ( " + dataType + ", " + type + ")" );
    }
    else
    {
    }
    return directory;
  }

  /**
   *  Get the minimum timestamp from the constraints.
   */
  protected CalendarWrapper getMinTime( Constraints constraints )
  {
    //
    //  First look for MinMax constraint, which contains the user specified
    //  minimum time.  If that constraint doesn't exist then look for
    //  a value constraint.  If that exists then use the value for both min
    //  time and max time.  If that constraint doesn't exist then look for
    //  an age constraint.
    //
    CalendarWrapper minTime = null;
    MinMaxConstraint timeConstraint =
      (MinMaxConstraint)constraints.getConstraint( MinMaxConstraint.class, ConstraintType.DATETIME );
    if( timeConstraint != null )
    {
      minTime = (CalendarWrapper)timeConstraint.getMin();
    }
    else
    {
      ValueConstraint timeValueConstraint = (ValueConstraint)constraints.getConstraint( ValueConstraint.class, ConstraintType.DATETIME);
      if( timeValueConstraint != null )
      {
        minTime = (CalendarWrapper)timeValueConstraint.getValue();
      }
      else
      {
        AgeConstraint ageConstraint =
            (AgeConstraint)constraints.getConstraint( AgeConstraint.class, ConstraintType.DATETIME );
        if( ageConstraint != null )
        {
          minTime = (CalendarWrapper)ageConstraint.getMin();
        }
      }
    }
    return minTime;
  }

  /**
   *  Get the maximum timestamp from the constraints.
   */
  protected CalendarWrapper getMaxTime( Constraints constraints )
  {
    CalendarWrapper maxTime = null;
    MinMaxConstraint timeConstraint =
      (MinMaxConstraint)constraints.getConstraint( MinMaxConstraint.class, ConstraintType.DATETIME );
    if( timeConstraint != null )
    {
      maxTime = (CalendarWrapper)timeConstraint.getMax();
    }
    else
    {
      ValueConstraint timeValueConstraint = (ValueConstraint)constraints.getConstraint( ValueConstraint.class, ConstraintType.DATETIME);
      if( timeValueConstraint != null )
      {
        maxTime = (CalendarWrapper)timeValueConstraint.getValue();
      }
      else
      {
        AgeConstraint ageConstraint =
            (AgeConstraint)constraints.getConstraint( AgeConstraint.class, ConstraintType.DATETIME );
        if( ageConstraint != null )
        {
          maxTime = (CalendarWrapper)ageConstraint.getMax();
        }
      }
    }
    return maxTime;
  }

  /**
   *  Get the data constraints from a message.
   *
   *  @param m The request message.
   *  @return Returns the constraints.
   */
  protected Constraints getConstraints( Msg m, Msg response )
  {
    Constraints constraints = Constraints.getMsgConstraints( m );
    return constraints;
  }


  // This filename filter looks for data files containing a given text in its name.
  protected class FidoFilenameFilter implements FilenameFilter, Serializable
  {
      //Text in file name that uniquely identifies data files of this type
      private String fileText;

      public FidoFilenameFilter( String text ) {
          fileText = text;
      }

      public boolean accept( File dir, String name ) {
          if ( fileText == null ) return true; //accept all if no fileText defined
          if( name.indexOf( fileText ) != -1 ) return true;
          return false;
      }
  }

}


