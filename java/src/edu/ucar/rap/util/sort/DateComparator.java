// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:1:57 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.sort;

import java.util.Comparator;
import java.util.Date;

/**
 * A Comparator that will sort Dates in either ascending or descending order
 * <p>Company: UCAR/NCAR</p>
 * @author braeckel@ucar.edu
 * @version %I%, %G%
 */

public class DateComparator implements Comparator
{
  private boolean _ascending = false;

  public DateComparator( boolean ascendingOrder )
  {
    _ascending = ascendingOrder;
  }

  public int compare( Object obj1, Object obj2 )
  {
    Date date1 = (Date) obj1;
    Date date2 = (Date) obj2;
    if( _ascending )
    {
      return (int)( date2.getTime() - date1.getTime() );
    }
    else
    {
      return (int)(date1.getTime() - date2.getTime());
    }
  }
}


