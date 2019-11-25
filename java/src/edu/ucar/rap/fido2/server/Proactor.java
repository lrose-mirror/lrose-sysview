// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:35:8 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  Proactor
//
//  $Id: Proactor.java,v 1.2 2012/09/06 18:03:27 gaydos Exp $
//
package edu.ucar.rap.fido2.server;

import edu.ucar.rap.fido2.task.*;
import edu.ucar.rap.fido2.util.*;

/**
 *  The proactor serially processes the tasks that have completed.
 */
public class Proactor implements IQueueHandler
{
  public Proactor()
  {
  }

  public void handleQueueObject( Object o )
  {
    try
    {
      Task task = (Task)o;
      task.logDebug( "Proactor", "Completing task." );
      TaskCompletionHandler handler = task.getCompletionHandler();
      if( handler != null )
      {
        handler.taskCompleted( task );
      }
    }
    catch( Throwable t )
    {
      t.printStackTrace(); // log
    }
  }

  public void startProactor()
  {
    CompletionQueue.getInstance().startQueue( this );
  }

  public void stopProactor()
  {
    CompletionQueue.getQueue().stopConsumer();
  }
}


