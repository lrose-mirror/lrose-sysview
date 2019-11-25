// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:47:25 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.propertyEditor;

/**
 * Clients of this body of PropertyEditor code, in general, only care
 * about knowing when the value has changed, and so they may register
 * themselves as listeners (observers) if they implement IPropertyEditorListener.
 * For a real example, refer to edu.ucar.rap.cqt.Parameter and subclasses.
 * Refer to PropertyEditorWithDialog for an example implementing class.
 */
public interface IPropertyEditor
{
  public void   addListener( IPropertyEditorListener listener );
  public Object getValue();
}


