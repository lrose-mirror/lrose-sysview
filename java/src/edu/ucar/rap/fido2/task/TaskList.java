// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:34:30 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  TaskList
//
//  $Id: TaskList.java,v 1.2 2012/09/06 18:03:27 gaydos Exp $
//
package edu.ucar.rap.fido2.task;

import edu.ucar.rap.fido2.task.*;
import java.util.*;

/**
 *  This class keeps a list of tasks.
 */
public class TaskList
{
  /** The list of tasks. */
  private List taskList = new LinkedList();

  /** Create a new TaskList instance. */
  public TaskList()
  {
  }

  /**
   *  Add a task to the task list.
   *
   *  @param task
   */
  public void addTask( Task task )
  {
    taskList.add( task );
  }

  /**
   *  Remove a task from the task list.
   *
   * @param task
   * @return
   */
  public boolean removeTask( Task task )
  {
    return taskList.remove( task );
  }

  /**
   *  Dumps the task logs to the standard output.
   */
  public void dumpTaskLogs()
  {
    System.out.println( "Task Logs:" );
    String taskLogs = getTaskLogs();
    System.out.println( taskLogs );
  }

  /**
   *  Get the task logs for all of the tasks in the list.
   *
   * @return
   */
  private String getTaskLogs()
  {
    StringBuffer buf = new StringBuffer();

    Iterator iter = taskList.iterator();
    while( iter.hasNext() )
    {
      Task task = (Task)iter.next();
      String taskLog = task.getLog();
      buf.append( taskLog );
    }
    return buf.toString();
  }
}


