// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:35:37 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  IntegerTestTaskRunner
//
//  $Id: IntegerTestTaskRunner.java,v 1.3 2012/09/06 18:03:27 gaydos Exp $
//
package edu.ucar.rap.fido2.test;

import edu.ucar.rap.fido2.server.*;
import edu.ucar.rap.fido2.task.*;

/**
 *
 */
public class IntegerTestTaskRunner extends TaskRunner
{
  public IntegerTestTaskRunner()
  {
  }

  public IntegerTestTaskRunner( Task task )
  {
    super( task );
  }

  public void executeTask()
  {
    Integer input = (Integer)getTask().getInput();
    Integer output = new Integer( input.intValue() * input.intValue() );
    getTask().setOutput( output );
  }
}
