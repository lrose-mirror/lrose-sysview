// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:4:35 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util118;

/********************************************************************
 * Class for sleeping.
 *
 * @author Nancy Rehak
 */

public final class Sleep
{
  /************************************
   * Sleep the indicated number of seconds.
   *
   * @param sec  the number of seconds to sleep.
   */

  public static void seconds(double sec)
  {
    miliseconds((long)(sec * 1000.0));
  }

  public static void miliseconds(long milisec)
  {
    try
    {
      Thread.sleep((long)(milisec));
    }
    catch (InterruptedException e)
    {
    }
  }
}
