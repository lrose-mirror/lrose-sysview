// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:1:47 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.transfer;

import edu.ucar.rap.util.transfer.CopySettings;

/**
 * RAP's version of java.lang.Cloneable
 */
public interface Copyable
{
  /**
   * String "isCopyable"
   */
  public static final String IS_COPYABLE_ATTR = "isCopyable";

  /**
   * String "Copy of"
   */
  public static final String COPY_OF = "Copy of";

  public Object copy( CopySettings settings ) throws Exception;

  /**
   * Returns whether this instance of Copyable is indeed copyable.
   * Some Copyable implementations may be made un-copyable under
   * certain conditions, or may be configured to be un-copyable.
  *
   * @return boolean
   */
  public boolean isCopyable();
}


