// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:48:7 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.propertyEditor;

/**
 * Any class that implements this interface may be an observer
 * for property changes, getting automatically notified when the property
 * of interest gets modified.
 * This is a simpler interface than the JavaBean equivalent,
 * PropertyChangeListener, which gets used elsewhere in this body of code
 * in support of the JavaBean standard.
 * Refer to IPropertyEditor for more detail.
 */
public interface IPropertyEditorListener
{
  public void propertyChange( Object newValue );
  public void propertyChange( Object newValue, boolean comittingChange, int rowNumber );
}


