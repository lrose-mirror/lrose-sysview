// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:57:34 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.mvc;

import java.util.*;
import java.net.*;
import java.lang.reflect.*;
import edu.ucar.rap.util.log.*;

public class Project implements java.io.Serializable
{
  protected transient Hashtable viewHash       = new Hashtable();
  protected transient Hashtable controllerHash = new Hashtable();
  protected           Hashtable modelHash      = new Hashtable();
  protected           String    userEmail      = null;
  protected           String    projectName    = null;
  protected transient IApp      app            = null;

  public Project( )
  {
  }

  public Project( IApp app )
  {
    this.app = app;
  }

  public IApp getApp()
  {
    return app;
  }

  public String getUserEmail()
  {
    return userEmail;
  }

  public void setUserEmail( String email )
  {
    userEmail = email;
  }

  public Model getModel( String classNamePrefix )
  {
    return (Model)modelHash.get( classNamePrefix );
  }

  public View getView( String classNamePrefix )
  {
    return (View)viewHash.get( classNamePrefix );
  }

  public Controller getController( String classNamePrefix )
  {
    return (Controller)controllerHash.get( classNamePrefix );
  }

  public String getProjectName()
  {
    return projectName;
  }

  public Hashtable getModelHash()
  {
    return modelHash;
  }

  public void firstPaint()
  {
    // Hook for second wave of initialization.
    // The applet should detect a first call to paint() and tell the Project...
    // Loop through all TOP-LEVEL controllers...

    Enumeration e = controllerHash.elements();
    while( e.hasMoreElements() )
    {
      Controller c = (Controller) e.nextElement();
      if( c.getParent() == null )
      {
        // No parent, must be top level
        c.firstPaint();
      }
    }
  }

  protected View configureModelViewController( String packageName,
                                               String viewName,
                                               String classNamePrefix,
                                               Controller optionalParentController )
  {
    try
    {
      String viewClassName = packageName + classNamePrefix + "View";
      String modelClassName = packageName + classNamePrefix + "Model";
      String controllerClassName = packageName + classNamePrefix + "Controller";

      Class viewClass = Class.forName( viewClassName );
      Class modelClass = Class.forName( modelClassName );
      Class controllerClass = Class.forName( controllerClassName );

      View  view  = (View) viewClass.newInstance();
      Model model = (Model) modelClass.newInstance();

      Constructor ctor = controllerClass.getConstructor( new Class[] { Project.class, Controller.class } );
      Controller controller = (Controller) ctor.newInstance( new Object[] { this, optionalParentController } );

      if( optionalParentController != null )
      {
        optionalParentController.addChild( classNamePrefix, controller );
      }

      view.setName( viewName );

      viewHash.put( classNamePrefix, view );
      controllerHash.put( classNamePrefix, controller );
      modelHash.put( classNamePrefix, model );

      controller.setView( view );
      controller.setModel( model );

      model.init();
      view.init();

      return view;
    }
    catch( Throwable t )
    {
      Log.error("Project.configureModelViewController", t);
    }
    return null;
  }

  public View makeView( String packageName,
                        String viewName,
                        String classNamePrefix,
                        Controller optionalParentController )
  {
    View view = (View)viewHash.get( classNamePrefix );
    if( view == null )
    {
      view = configureModelViewController( packageName, viewName, classNamePrefix,
                                           optionalParentController );
    }
    return view;
  }

  public View makeView( String packageName,
                        String viewName,
                        String classNamePrefix )
  {
    View view = (View)viewHash.get( classNamePrefix );
    if( view == null )
    {
      view = configureModelViewController( packageName, viewName, classNamePrefix, null );
    }
    return view;
  }

  public Hashtable getControllerHash()
  {
    return controllerHash;
  }

  public void updateYourself( Project p )
  {
    //*** Loop through the models and make them update ****//
    Enumeration modelItems = modelHash.keys();
    while( modelItems.hasMoreElements() )
    {
      String key = (String)modelItems.nextElement();
      Model m = (Model)modelHash.get( key );
      Model newM = (Model)p.getModel( key );
      m.updateYourself( newM );
    }

    //**** Loop through the views and make them update ****//
    Enumeration viewItems = viewHash.keys();
    while( viewItems.hasMoreElements() )
    {
      String key = (String)viewItems.nextElement();
      View v = (View)viewHash.get( key );
//      View newV = (View)p.getView( key );
      v.updateYourself();
    }
  }

  public URL getCodeBase()
  {
    return app.getCodeBase();
  }

  public String getParameter( String key )
  {
    return app.getParameter( key );
  }

  public void refreshLayout()
  {
    app.refreshLayout();
  }

  // SERIALIZATION //////////////////////////
//  protected  void writeObject( ObjectOutputStream oos ) throws IOException
//  {
//    oos.writeObject( modelHash);
//    oos.writeObject( userEmail );
//  }
//
//  protected void readObject( ObjectInputStream ois ) throws IOException, ClassNotFoundException
//  {
//    modelHash = (Hashtable)ois.readObject();
//    userEmail = (String)ois.readObject();
//  }
}


