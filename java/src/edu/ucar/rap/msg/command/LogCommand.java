// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/13 16:4:52 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.msg.command;

import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.log.*;
import java.util.Hashtable;

/**
 * Title:
 * Description:
 * Company:
 * @author
 * @version 1.0
 */

public class LogCommand implements ICommand
{
  public LogCommand() {
  }
  public boolean handleCommand(Msg request, Msg response)
  {
    Hashtable h = (Hashtable) request.get( IMsgConst.KEY_LOG_INFO );
    Log.log( h );
    return true;
  }
}


