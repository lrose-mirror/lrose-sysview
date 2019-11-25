// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:1:42 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.transfer;

/**
 * Flags objects which can be deleted through the GUI.
 */
public interface Deleteable
{
  /**
   * String "isDeleteable"
   */
  public static final String IS_DELETEABLE_ATTR = "isDeleteable";

  /**
   * Returns whether this instance of Deleteable is indeed deleteable.
   * Some Deleteable implementations may be made un-deleteable under
   * certain conditions, or may be configured to be un-deleteable.
  *
   * @return boolean
   */
  public boolean isDeleteable();

  public void setDeleteable( boolean deleteable );

  /**
   * Deletes this object.  This should fire an DeleteableEvent event which
   * will inform all DeleteableListeners that this object has been deleted.
   * Returns true if object was deleted, false otherwise.
   */
  public boolean delete();

  public void addDeleteableListener( DeleteableListener lister );
  public boolean removeDeleteableListener( DeleteableListener lister );
}


