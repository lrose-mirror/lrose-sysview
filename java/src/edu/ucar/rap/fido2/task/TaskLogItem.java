// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:34:38 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  TaskLogItem
//
//  $Id: TaskLogItem.java,v 1.2 2012/09/06 18:03:27 gaydos Exp $
//
package edu.ucar.rap.fido2.task;

import java.text.*;
import java.util.*;

/**
 *  This class represents a single log item for a task.
 */
public class TaskLogItem implements java.io.Serializable
{
  /** Fatal error log level. */
  public final static int LEVEL_FATAL = 0;
  /** Error log level. */
  public final static int LEVEL_ERROR = 1;
  /** Warning log level. */
  public final static int LEVEL_WARNING = 2;
  /** Info log level. */
  public final static int LEVEL_INFO = 3;
  /** Debug log level. */
  public final static int LEVEL_DEBUG = 4;
  /** Verbose log level. */
  public final static int LEVEL_VERBOSE = 5;

  /** The format for log messages. */
  private final static String MESSAGE_FORMAT =
      "{0,time} : {1,choice,0#FATAL|1#ERROR|2#WARNING|3#INFO|4#DEBUG|5#VERBOSE} : {2} : {3} : {4}";

  /** The timestamp for this log item. */
  private long time;
  /** The message for this log item. */
  private String message;
  /** The section of the application which generated the log item. */
  private String section;
  /** The log severity level. */
  private int level;
  /** The id of the task associated with this log item. */
  private String id;

  /**
   * Create a new log item.
   *
   * @param id The task id.
   * @param level The log severity level.
   * @param section The section of the application which generated the log message.
   * @param message The log message.
   */
  TaskLogItem( String id, int level, String section, String message )
  {
    this.time = Calendar.getInstance().getTimeInMillis();
    this.id = id;
    this.level = level;
    this.section = section;
    this.message = message;
  }

  /**
   *  Get the log item as a string.
   *
   * @return
   */
  public String toString()
  {
    Object [] args =  new Object[ 5 ];
    args[ 0 ] = new Date( time );
    args[ 1 ] = new Integer( level );
    args[ 2 ] = id;
    args[ 3 ] = section;
    args[ 4 ] = message;
    return MessageFormat.format( MESSAGE_FORMAT, args );
  }
}


