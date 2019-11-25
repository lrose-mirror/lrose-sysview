// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:2:18 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.graphics;

import java.util.*  ;
import java.net.*;
import java.awt.*;
import java.util.logging.Logger;
import java.util.prefs.*;
import java.io.*;

/**
 * Dynamically and lazily loads images given a key.  When this class is initialized it looks for a property in the Preferences by the name specified by IMAGES_PREFS_LOCATION_KEY
 * and is in the same node as this class's package that is used as the URL to load image preferences from.  When an Image is first loaded, this key is checked for in the Preferences and its value used as the path to load
 * the Image.  If a "myimage" key was used, a Preference with the name of IMAGE_PREFS_PREFIX.myimage would be looked for, and if valid its value would be used as the path
 * to load the image.  Images are cached after the first load, and an Image is not returned until it is fully loaded.
 */
public class ImageDictionary {
private static Logger log =
  Logger.getLogger("edu.ucar.rap.util.graphics.ImageDictionary");

private static ImageDictionary _instance = new ImageDictionary();

public static final String IMAGES_PREFS_LOCATION_KEY = "imagesurl";

//a mapping of keys to loaded Images
private Map _imageMap = new HashMap();

public Image getImage(String key) throws IOException {
  Object value = _imageMap.get(key);
  Image image = null;

  //if there is no value for the given key, try to load the image
  if(value == null){
    String loadPath = getPathForKey(key);
    if(loadPath == null){
      return null;
    }
    image = loadImage(loadPath,new Panel());
    if(image == null){
      log.warning("Could not load an image to match "+key);
      return null;
    }
    _imageMap.put(key,image);
  }
  //cast the value to an Image to be returned
  else{
    image = (Image)value;
  }
  return image;
}
/**
 * Given the key to an image, return the path where the preferences have specified the Image to be located
 */
public String getPathForKey(String key){
  Preferences prefs = Preferences.systemNodeForPackage(getClass());
  String path = prefs.get( key, null );
  //if the preferences don't have a key with that name, then we have a problem
  if(path == null){
    log.warning("Could not find preference "+ key);
    return null;
  }
  return path;
}
/**
 * Given a path and a Component to track the Image loading, get the image.  Blocks until the Image is completely loaded
 */
private Image loadImage(String path,Component c)throws IOException {
  log.finest("Loading image "+path);
  Image loadedImage = null;
  URL imageURL = null;

  imageURL = getClass().getResource(path);
  //log.fine("imageURL= "+imageURL);
  if(imageURL == null){
    log.warning("Could not find image "+path);
    return null;
  }

  loadedImage = Toolkit.getDefaultToolkit().getImage( imageURL );
  //the image couldn't be found at the given path.  null is returned
  if (loadedImage == null) {
    log.warning("Error getting image: " + path);
  }
  //track the Image loading to make sure we don't return a partially loaded Image
  else {
    MediaTracker tracker = new MediaTracker(c);
    tracker.addImage(loadedImage, 0);
    try {
      tracker.waitForID(0);
    }
    catch (InterruptedException e) {
      log.throwing(this.getClass().getName(), "loadImage", e);
      return null;
    }
  }
  //if the image has no width then it was not loaded
  if(loadedImage.getWidth(null) == -1){
    throw new IOException("Image at "+path+" was not found");
  }
  return loadedImage;
}
public static ImageDictionary getInstance(){return _instance;}
private ImageDictionary(){
  //find the location of the URL to the XML preferences file to be loaded that has the paths to all the individual images
  Preferences sysPrefs = Preferences.systemNodeForPackage(getClass());
  String urlToLoad = sysPrefs.get(IMAGES_PREFS_LOCATION_KEY,null);
  if(urlToLoad != null){
    URL url = null;
    try{
      url = new URL(urlToLoad);
      HttpURLConnection con = (HttpURLConnection)url.openConnection();
      con.setRequestProperty( "Connection", "close" );
      BufferedInputStream is = new BufferedInputStream(con.getInputStream());
      Preferences.importPreferences(is);
      is.close();
    }
    catch(MalformedURLException mue){
      log.throwing(getClass().getName(),"ImageDictionary",mue);
    }
    catch(InvalidPreferencesFormatException ipfe){
      log.throwing(getClass().getName(),"ImageDictionary",ipfe);
    }
    catch(IOException ioe){
      log.throwing(getClass().getName(),"ImageDictionary",ioe);
    }

  }
  else{
    log.warning("No preference "+ IMAGES_PREFS_LOCATION_KEY+" found in preferences to load image locations from");
  }
}
}


