// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:45:18 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.io;

import java.io.*;
import edu.ucar.rap.util.log.*;

public class ProcessInputWriter extends Thread
{
  PrintStream outstrm;
  String str;

  public ProcessInputWriter(OutputStream in, String s)
  {
    outstrm = new PrintStream( in ); // new BufferedReader(new InputStreamReader(in));
    str = s;
  }

  public void run()
  {
    try
    {
      outstrm.println( str );
      outstrm.flush();
      outstrm.close();
    }
    catch (Throwable e)
    {
      Log.error("ProcessInputWriter: Error writing output to process",e);
    }
  }
}


