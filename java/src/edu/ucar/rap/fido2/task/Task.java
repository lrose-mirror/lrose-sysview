// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:34:32 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  Task
//
//  $Id: Task.java,v 1.7 2012/09/06 18:03:27 gaydos Exp $
//
package edu.ucar.rap.fido2.task;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

/**
 *  This class represents some work that needs to be done by the server.
 *  The input for the task is set using setInput(), and the
 *  output is obtained by calling getOutput().
 */
public class Task
{
  /** The input for the task. */
  private Object input;
  /** The output for the task. */
  private Object output;
  /** The completion hander, to be called when the task completes. */
  private TaskCompletionHandler handler;
  /** The list of log messages for the task. */
  private List logList = new LinkedList();
  /** The task id. */
  private String idString;
  /** The task id number to be used for the next task id. */
  private static int nextTaskId = 1000;

  /** Flag indicating whether the task has been completed. */
  private boolean taskComplete = false;

  /**
   *  Create a new Task instance.
   */
  public Task()
  {
    this( (Object)null );
  }

  /**
   *  Create a new Task instance.
   *
   * @param input The input for the task.
   */
  public Task( Object input )
  {
    this.input = input;
    int taskId = getNextTaskId();
    idString = "" + taskId;
  }

  /**
   *  Set the input.
   *
   * @param input
   */
  public void setInput( Object input )
  {
    this.input = input;
  }

  /**
   *  Get the input.
   *
   * @return
   */
  public Object getInput()
  {
    return input;
  }

  /**
   *  Set the output.
   *
   * @param output
   */
  public void setOutput( Object output )
  {
    this.output = output;
  }

  /**
   *  Get the output.
   *
   * @return
   */
  public Object getOutput()
  {
    return output;
  }

  /**
   *  Set the completion handler.
   *
   * @param handler
   */
  public void setCompletionHandler( TaskCompletionHandler handler )
  {
    this.handler = handler;
  }

  /**
   *  Get the completion handler.
   *
   * @return
   */
  public TaskCompletionHandler getCompletionHandler()
  {
    return handler;
  }

  /**
   *  Log an error message to the task.
   *
   * @param section
   * @param message
   */
  public void logError( String section, String message )
  {
    logList.add( new TaskLogItem( getIdString(), TaskLogItem.LEVEL_ERROR, section, message ) );
  }

  /**
   *  Log a warning message to the task.
   *
   * @param section
   * @param message
   */
  public void logWarning( String section, String message )
  {
    logList.add( new TaskLogItem( getIdString(), TaskLogItem.LEVEL_WARNING, section, message ) );
  }

  /**
   *  Log an info message to the task.
   *
   * @param section
   * @param message
   */
  public void logInfo( String section, String message )
  {
    logList.add( new TaskLogItem( getIdString(), TaskLogItem.LEVEL_INFO, section, message ) );
  }

  /**
   *  Log a debug message to the task.
   *
   * @param section
   * @param message
   */
  public void logDebug( String section, String message )
  {
    logList.add( new TaskLogItem( getIdString(), TaskLogItem.LEVEL_DEBUG, section, message ) );
  }

  /**
   *  Log a verbose debug message to the task.
   *
   * @param section
   * @param message
   */
  public void logVerbose( String section, String message )
  {
    logList.add( new TaskLogItem( getIdString(), TaskLogItem.LEVEL_VERBOSE, section, message ) );
  }

  /**
   *  Dump the task log to System.out.
   */
  public void dumpLog()
  {
    synchronized( Task.class )
    {
      Iterator iter = logList.iterator();
      System.out.println( "Task Log:" );
      while( iter.hasNext() )
      {
        System.out.println( "   " + iter.next() );
      }
    }
  }

  /**
   *  Get the task log as a String.
   *
   * @return
   */
  public String getLog()
  {
    StringBuffer taskLog = new StringBuffer();
    Iterator iter = logList.iterator();
    while( iter.hasNext() )
    {
      taskLog.append( iter.next() + "\n" );
    }
    return taskLog.toString();
  }

  /**
   *  Get the log list.
   *
   * @return
   */
  public List getLogList()
  {
    return logList;
  }

  /**
   * Get the ID String.
   */
  public String getIdString()
  {
    return idString;
  }

  /**
   *  Get the next task id number, and increment the id number.
   */
  private synchronized static int getNextTaskId()
  {
    return nextTaskId++;
  }

  /**
   * Set the state of the task, true if complete, false otherwise.
   *
   * @param complete boolean
   */
  public void setComplete( boolean complete )
  {
    taskComplete = complete;
  }

  /**
   *  Get the state of the task.  Returns true if complete, false otherwise.
   *
   * @return boolean
   */
  public boolean isComplete()
  {
    return taskComplete;
  }
}


