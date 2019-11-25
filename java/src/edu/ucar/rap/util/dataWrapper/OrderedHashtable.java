// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:45:4 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.dataWrapper;

import java.util.*;

/**
 * This Map gives you things in the order you put them in.
 * WARNING: This is not thuroughly tested!
 * Author: Doug Lindholm, NCAR, 2001
 */
public class OrderedHashtable
//ADD: implements Map???
//ADD: extends AbstractMap???
//ADD: synchronize???
{

  //============================================================== Fields ===//

    private Hashtable h; //map contents
    private Vector v; //keys to map, ordered

  //======================================================== Constructors ===//

  /**
   * Constructs an empty OrderedMap.
   */
    public OrderedHashtable()
    {
        h = new Hashtable();
        v = new Vector();
    }

  /**
   * Constructs an empty OrderedMap with initial capacity.
   */
    public OrderedHashtable( int initialCapacity )
    {
        h = new Hashtable( initialCapacity );
        v = new Vector( initialCapacity );
    }

    /**
     * Copy Constructor.
     */
    public OrderedHashtable( OrderedHashtable oh )
    {
        this();

        Enumeration e = oh.keys();
        while ( e.hasMoreElements() ) {
            Object key = e.nextElement();
            Object value = oh.get( key );
            this.put( key, value );
        }

    }

  //============================================================= Methods ===//

  /**
   * Add mapping.
   * If entry exists, the value will be replaced maintaining the original order.
   * Return value is the value replaced or null.
   */
    public Object put( Object key, Object value ) {

        Object o = get( key );

        h.put( key, value ); //add or replace
        if ( ! v.contains( key ) ) v.add( key ); //add if not already there

        return o;
    }

    public Object put( int index, Object key, Object value ) {

        Object o = get( key );

        h.put( key, value ); //add or replace
        if ( ! v.contains( key ) ) v.add( index, key ); //add if not already there

        return o;
    }

    /**
     * Return the value for the given key.
     */
    public Object get( Object key ) {
        return h.get( key );
    }

    /**
     * Return the value at the given location.
     */
    public Object get( int index ) {
        return h.get( v.get( index ) );
    }

    /**
     * Return ordered keys.
     */
    public Enumeration keys() {
        return v.elements();
    }

    /**
     * Return ordered elements.
     */
    public Enumeration elements() {
        return new Enum( this );
    }
    //ADD: elements from h, unordered but faster?

    public void putAll( OrderedHashtable oh ) {

        for ( Enumeration e = oh.keys(); e.hasMoreElements(); ) {
            Object key = e.nextElement();
            Object value = oh.get( key );
            this.put( key, value );
        }

    }

    public Object remove( Object key ) {
        Object o = h.get( key );
        h.remove( key );
        v.remove( key );
        return o;
    }

    public void clear() {
        h.clear();
        v.clear();
    }

    public boolean contains( Object value ) {
        return h.contains( value );
    }

    public boolean containsKey( Object key ) {
        return v.contains( key );
    }

    public boolean containsValue( Object value ) {
        return h.contains( value );
    }

    public boolean isEmpty() {
        return v.isEmpty();
    }

    public int size() {
        return v.size();
    }

    public String toString() {
        //ADD: improve?
        return h.toString();
    }

    public Object clone() {
        return new OrderedHashtable( this );
    }

    //ADD: protected void rehash()?

    //ADD: indexOf?



//  public Object[] toArray(Object[] a) throws Exception {
//    int n = size();
//    if (n != a.length) {System.out.println("Barf!");}
//    for (int i=0; i<n; i++) {
//      a[i] = h.get(v.get(i));
//    }
//    return a;
//  }
//
//    public Object[] getKeys() throws Exception {
//    //return array of keys
//    int n = size();
//    Object[] o = new Object[n];
//    return v.toArray(o);
//    }
//

  //-------------------------------------------------------------------------//

//    public String toString() {
//    String s = "";
//    try {
//        s = toString(this,0);
//    } catch(Exception e) {e.printStackTrace();}
//    return s;
//    }
//
//    static String toString(OrderedHashtable oh, int depth) throws Exception {
//
//    StringBuffer sb = new StringBuffer("{\n");
//
//    int INDENT = 2;
//    int n = (depth+1) * INDENT;
//    char[] chars = new char[n];
//    for (int i=0; i<n; i++) chars[i] = ' ';
//    String tab = new String(chars);
//
//    for (Enumeration e = oh.keys(); e.hasMoreElements();){
//        String key = e.nextElement().toString();
//        Object val = oh.get(key); //ADD: simply use .toString here?
//        if(val instanceof OrderedHashtable) {
//        sb.append(tab + key + " " + toString((OrderedHashtable) val, depth+1));
//        } else {
//        sb.append(tab + key + " " + val.toString() +"\n");
//        }
//    }
//
//    tab = new String(chars,0,n-INDENT);
//    sb.append(tab + "}\n");
//    return sb.toString();
//
//    }

  //-------------------------------------------------------------------------//

    class Enum implements Enumeration
    {

        OrderedHashtable oh;
        private int n;
        private int c;

        public Enum( OrderedHashtable oh ) {
            this.oh = oh;
            n = oh.size();
            c = 0;
        }

        public boolean hasMoreElements() {
            return (c < n);
        }

        public Object nextElement() {
            return oh.get( c++ );
        }

    }

}


