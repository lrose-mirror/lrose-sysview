// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:57:26 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.mvc;

import java.util.Hashtable;
import java.net.URL;

/**
 * Title: Controller
 * Description: Controller part of the MVC pattern
 * Company:NCAR
 * @author Hank Fisher, David Leberknight
 * @version 1.0
 */

public abstract class Controller
{
  protected Model model;
  protected View view;
  protected Project project;
  protected Controller parent = null; // optional

  /**
   * Any Controller can have child controllers, for a hierarchical design,
   * ala a variation of the Composite design pattern.
   * Note: the hierarchy is for Controllers only.
   * The Models and Views are dumb.
   */
  protected Hashtable children = new Hashtable();

  /**
   * Constructor that loads a project.
   */
  public Controller( Project p1, Controller p2 )
  {
    project = p1;
    parent = p2;
  }

  public void firstPaint()
  {
    // Hook for second wave of initialization.
    // The applet should detect a first call to paint() and tell the Project...
  }

  /**
   * Sets the Model for this controller.
   * @param Model m  = model that belongs to this controller.
   */
  public void setModel( Model m )
  {
    model = m;
    model.setController( this );
  }

  /**
   * Sets the View for this controller.
   * @param View v = view that belongs to this controller.
   */
  public void setView( View v )
  {
    view = v;
    view.setController( this );
  }

  public IApp getApp()
  {
    return getProject().getApp();
  }

  /**
   * Returns the project that this controller knows about.
   */
  public Project getProject()
  {
    return project;
  }

  public Controller getController( String key )
  {
    return getProject().getController( key );
  }

  public Controller getParent()
  {
    return parent;
  }

  public Model getModel()
  {
    return model;
  }

  public View getView()
  {
    return view;
  }

  public URL getCodeBase()
  {
    return getProject().getCodeBase();
  }

  public String getServletHostName()
  {
    return getApp().getServletHostName();
  }

  public String getParameter( String key )
  {
    return getProject().getParameter( key );
  }

  public void refreshLayout()
  {
    getProject().refreshLayout();
  }

  public void addChild( String name, Controller child )
  {
    children.put( name, child );
  }

  public Controller getChild( String name )
  {
    return (Controller)children.get( name );
  }
}


