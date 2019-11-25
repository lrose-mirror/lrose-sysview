// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:57:39 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.mvc;
import java.net.*;
import java.applet.AppletContext;

/**
 * Title:
 * Description:
 * Company:
 * @author
 * @version 1.0
 */

public interface IApp // App or Applet
{
  public URL           getCodeBase();
  public URL           getDocumentBase();
  public String        getParameter( String key );
  public void          refreshLayout();
  public boolean       isApplication();
  public AppletContext getAppletContext();
  public String        getServletHostName();
}


