// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:54:29 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.test.client;

import edu.ucar.rap.fido.client.*;
import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.msg.*;
import java.util.Iterator;

public class TestMsgHandler implements IFIDOMsgHandler
{

  public TestMsgHandler()
  {
  }

  public boolean handleMsg( Msg response )
  {
    String dataClass = (String) response.get( FIDOMsgConst.KEY_DATA_CLASS );
    boolean removeHandler = true;

    if( response.hasa( FIDOMsgConst.KEY_FIDO_ERROR ) )
    {
       Log.warning( "TestMsgHandler - FIDO_ERROR " + response, null );
    }
    else
    {
      if( dataClass != null )
      {
        if( dataClass.equals( FIDOMsgConst.VALUE_DATA_CLASS_DATASET ) )
        {
          DataSet ds = (DataSet) response.get( FIDOMsgConst.KEY_DATA );
          Iterator li = ds.getDataIterator();

          while( li.hasNext() )
          {
            System.out.println( li.next() );
          }
        }
      }
      else
      {
        if( response.isa( FIDOMsgConst.COMMAND_NEW_DATA_NOTIFICATION ) )
        {
          String dataType = (String)response.get( FIDOMsgConst.KEY_DATA_TYPE );
          Log.info( "Hey we got new " + dataType + " data." );
          removeHandler = false;
        }
        else if( response.isa( FIDOMsgConst.COMMAND_REGISTER_DATA_OBSERVER ) )
        {
          removeHandler = false;
        }
        else if( response.isa( FIDOMsgConst.COMMAND_LOGIN ) )
        {
          System.out.println( "Received response for login: " + response );
        }
      }
    }
    return removeHandler;
  }
}


