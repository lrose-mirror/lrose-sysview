// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:37:31 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  MM5File
//
//  $Id: MM5File.java,v 1.6 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.file;


import edu.ucar.rap.util.log.*;
import edu.ucar.rap.util.time.CalendarWrapper;

/**
 *
 */
public class MM5File
{
  /** Name of the MM5File shared library. */
  private static final String MM5_LIBRARY_NAME = "mm5file";

  /** The name of the MM5 output file. */
  private String filename;

  /** Handle for native data file reader. */
  private int mm5File;


  //
  //  Load the library
  //
  static
  {
    try
    {
      System.loadLibrary( MM5_LIBRARY_NAME );
    }
    catch( Throwable t )
    {
      Log.error( "MM5File - Couldn't load library: " + MM5_LIBRARY_NAME, t );
    }
  }

  /**
   *  Create a new MM5File instance.
   */
  public MM5File( String filename )
  {
    this.filename = filename;
  }

  /**
   *  Open the MM5 output file, and read the first time period.
   */
  public void open()
  {
    mm5File = openFile( filename );
    readNextTimePeriod( mm5File );
  }

  /**
   *  Close the MM5 output file.
   */
  public void close()
  {
    closeFile( mm5File );
  }

  /**
   *  Get the start time for the MM5 run.
   */
  public CalendarWrapper getStartTime()
  {
    int year = getStartYear( mm5File );
    int month = getStartMonth( mm5File );
    int day = getStartDay( mm5File );
    int hour = getStartHour( mm5File );
    int minute = getStartMinute( mm5File );
    int second = getStartSecond( mm5File );

    CalendarWrapper cw = new CalendarWrapper( year, month-1, day, hour, minute, second );
    return cw;
  }

  /**
   *  Get the number of timesteps.
   */
  public int getNumTimesteps()
  {
    return 0;
  }


  /**
   *  Open a MM5 output file.
   */
  private native int openFile( String path );

  /**
   *  Close the MM5 output file.
   */
  private native void closeFile( int file );

  /**
   *  Read the next timestep.
   */
  private native int readNextTimePeriod( int file );

  /**
   *  Read the big header.
   */
  private native int getBigHeader( int file );

  /**
   *  Get the start year from the open file.
   */
  private native int getStartYear( int file );

  /**
   *  Get the start month from the open file.
   */
  private native int getStartMonth( int file );

  /**
   *  Get the start day from the open file.
   */
  private native int getStartDay( int file );

  /**
   *  Get the start hour from the open file.
   */
  private native int getStartHour( int file );

  /**
   *  Get the start minute from the open file.
   */
  private native int getStartMinute( int file );

  /**
   *  Get the start second from the open file.
   */
  private native int getStartSecond( int file );

  /**
   *  Print out the big header.
   */
  private native void printBigHeader( int file );

  /**
   *  Test the MM5File.
   */
  public static void main( String [] args )
  {
    try
    {
      String filename = args[ 0 ];
      MM5File mm5File = new MM5File( filename );
      mm5File.open();
      CalendarWrapper cw = mm5File.getStartTime();
      System.out.println( "MM5File: " + filename + "  Start time: " + cw );

      //mm5File.readNextTimePeriod();
      mm5File.close();
    }
    catch( Throwable t )
    {
      System.out.println( "Error reading MM5 file." );
      t.printStackTrace();
    }
  }

}


