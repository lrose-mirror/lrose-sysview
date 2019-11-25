// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:35:28 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  TaskRunnerFactory
//
//  $Id: TaskRunnerFactory.java,v 1.4 2012/09/06 18:03:27 gaydos Exp $
//
package edu.ucar.rap.fido2.server;

import edu.ucar.rap.fido2.task.*;
import java.util.*;

/**
 *  This class handles the creation of TaskRunner instances.
 */
public class TaskRunnerFactory
{
  /** The singleton instance. */
  private static TaskRunnerFactory instance = new TaskRunnerFactory();
  /** The class to task runner map. */
  private static HashMap classTaskRunnerMap = new HashMap();

  static
  {
    //  This will be configurable by XML.
    classTaskRunnerMap.put( edu.ucar.rap.msg.Msg.class, edu.ucar.rap.fido2.server.MsgTaskRunner.class );
    classTaskRunnerMap.put( Integer.class, edu.ucar.rap.fido2.test.IntegerTestTaskRunner.class );
    classTaskRunnerMap.put( edu.ucar.rap.fido2.test.TestInteger.class, edu.ucar.rap.fido2.test.TestIntegerTestTaskRunner.class );
  }

  /**
   *  Get the singleton factory instance.
   *
   * @return
   */
  public static TaskRunnerFactory getInstance()
  {
    return instance;
  }

  /**
   *  Add an entry to the task runner map.
   *
   * @param key Class
   * @param value Class
   */
  public static void addTaskRunnerMapEntry( Class key, Class value )
  {
    classTaskRunnerMap.put( key, value );
  }

  /**
   *  Create a TaskRunnerFactory instance.
   */
  private TaskRunnerFactory()
  {
  }

  /**
   *  Get a task runner to handle the given task.
   *
   * @param task
   * @return
   */
  public TaskRunner createTaskRunner( Task task )
  {
    TaskRunner runner = null;
    Object input = task.getInput();

    if( input != null )
    {
      Class inputClass = input.getClass();
      Class runnerClass = null;
      while( ( runnerClass = (Class)classTaskRunnerMap.get( inputClass ) ) == null )
      {
        if( inputClass == Object.class )
        {
          //  We've reached the top of the class hierarchy (Object).  Since there was
          //  no runner class defined for Object, need to break here to avoid
          //  infinite loop, since Object.getSuperclass() returns Object.
          break;
        }
        inputClass = inputClass.getClass().getSuperclass();
      }
      if( runnerClass != null )
      {
        try
        {
          runner = (TaskRunner)runnerClass.newInstance();
          runner.setTask( task );
        }
        catch( Exception ex )
        {
          System.err.println( "Error: Could not instantiate task runner." );
          ex.printStackTrace();
          //  Couldn't instantiate the task runner, use the error task runner.
          runner = new ErrorTaskRunner( task, "Could not instantiate task runner." );
        }
      }
      else
      {
        //  No task runner defined for input type
        String type = input.getClass().getName();
        runner = new ErrorTaskRunner( task, "No task runner defined for input type: " + type );
      }
    }
    else
    {
      // No input object in class.  Use the error task runner.
      runner = new ErrorTaskRunner( task, "Task input is null." );
    }
    return runner;
  }
}


