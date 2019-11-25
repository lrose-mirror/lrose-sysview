// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:34:41 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  TaskCompletionHandler
//
//  $Id: TaskCompletionHandler.java,v 1.2 2012/09/06 18:03:27 gaydos Exp $
//
package edu.ucar.rap.fido2.task;

/**
 *  This interface should be implemented by classes which will
 *  be called when a task has completed.
 */
public interface TaskCompletionHandler
{
  /**
   *  Handle the completed task.
   *
   *  @param task The task that has completed.
   */
  public void taskCompleted( Task task );
}


