// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:35:43 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido2.test;

import edu.ucar.rap.fido2.server.*;
import edu.ucar.rap.fido2.task.*;

public class TestIntegerTestTaskRunner extends TaskRunner
{
  public TestIntegerTestTaskRunner()
  {
  }

  public TestIntegerTestTaskRunner( Task task )
  {
    super( task );
  }

  public void executeTask()
  {
    TestInteger testInt = (TestInteger)getTask().getInput();
    Integer input = testInt.getInteger();
    Integer output = new Integer( input.intValue() * input.intValue() );
    getTask().setOutput( output );
  }
}
