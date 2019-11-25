// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:45:23 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.io;

import java.io.*;
import edu.ucar.rap.util.log.*;

public class ProcessOutputReader extends Thread
{
  BufferedReader reader;
  StringBuffer buf;
  int limit;
  public ProcessOutputReader(InputStream in,StringBuffer b, int l)
  {
    reader = new BufferedReader(new InputStreamReader(in));
    buf = b;
    limit = l;
  }
  public ProcessOutputReader(InputStream in,StringBuffer b)
  {
    reader = new BufferedReader(new InputStreamReader(in));
    buf = b;
    limit = Integer.MAX_VALUE;
  }
  public void run()
  {
    String line;
    try
    {
      while ((line = reader.readLine()) != null)
      {
        if (buf.length() < limit)
        {
          buf.append(line);
          buf.append('\n');
        }
      }
    }
    catch (Throwable e)
    {
      Log.error("ProcessOutputReader: Error reading output from process",e);
    }
    buf.append('\n');
  }

  public String toString()
  {
    return buf.toString();
  }
}


