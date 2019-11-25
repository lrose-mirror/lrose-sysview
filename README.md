# lrose-sysview

## Overview

Sysview is a Java application that shows the processes and data flows
associated with an LROSE realtime project.

It monitors the state of the system, and provides graphical guidance
on any problems that occur.

Sysview, running in the background, can also generate images that can
be made visible via a web page, so that a user does not need to run
the application to view the state of the system.

## Installing the Java build environment

### Install openjdk

You need to install the openjdk development package for java.

For example, on a RedHat host, run:

```
  yum install -y java-latest-openjdk
```

### Install ant

```ant``` is the Java build tool.

Install ant in /usr/local/ant.

The tar file for the linux version 1.10.7 of ant is:

```
  ~/git/lrose-sysview/java/ext_lib/ant/apache-ant-1.10.7/apache-ant-1.10.7-bin.tar.gz
```

Generally you would do this as root:

```
  mkdir -p /usr/local/ant
  cd /usr/local/ant
  tar xvfz apache-ant-1.10.7-bin.tar.gz
  cd apache-ant-1.10.7
  mv * ..
  cd ..
  rmdir apache-ant-1.10.7
```

### Install ant-contrib

Then install the ant-contrib jar file.

This is:

```
  ~/git/lrose-sysview/java/ext_lib/ant/ant-contrib-1/ant-contrib-1.0b1.jar
```

Copy it into /usr/local/ant/lib:

```
  cp ~/git/lrose-sysview/java/ext_lib/ant/ant-contrib-1/ant-contrib-1.0b1.jar /usr/local/ant/lib
```

### Set the java build environment

If you use the c-shell, you would set the following in the .cshrc file:

```
  setenv JAVA_HOME /usr
  setenv ANT_HOME /usr/local/ant
```

If you use bash, you would set the following in the .bashrc file:

```
  export JAVA_HOME=/usr
  export ANT_HOME=/usr/local/ant
```

## Building

The compiled jar files are checked in with this repo. So you should not need to perform a build.

But if you want to perform a build, you can perform the following steps.

Run:

```
  cd java/src/edu/ucar/rap/sysview/apps/sysview
  ant dist
```

This will install the jar files in:

```
  ~/git/lrose-sysview/java/dist/signed/
```

Note: Building these targets will require you to enter the jar signing password.
The password is intentionally NOT checked in to the build files but
can be obtained verbally from any Java developer in RAL.


## Creating this repo from RAL CVS

1) Check out the shared ant build files:

```
  cvs co distribs/ANT_bootstrap
  distribs/ANT_bootstrap
```

2) Check out the sysview application buildfile:

```
  cvs co java/src/edu/ucar/rap/sysview/apps/sysview/build.xml
```

3) Run the checkout target

```
  cd java/src/edu/ucar/rap/sysview/apps/sysview
  ant cvs-checkout-all
```

