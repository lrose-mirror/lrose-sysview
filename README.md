# lrose-sysview

## Overview

Sysview is a Java application that shows the processes and data flows
associated with an LROSE realtime project.

It monitors the state of the system, and provides graphical guidance
on any problems that occur.

Sysview, running in the background, can also generate images that can
be made visible via a web page, so that a user does not need to run
the application to view the state of the system.

## Building

Run:

```
  cd java/src/edu/ucar/rap/sysview/apps/sysview
  ant dist
```
or:

```
  cd java/src/edu/ucar/rap/sysview/apps/sysview
  ant tar
```

Note: Either of these targets will require you to enter the jar signing password.
The password is intentionally NOT checked in to the build files but
can be obtained verbally from any Java developer in RAL.

Note: In either case, the files produced (jars or tar) will be in the 
following directory:

```
  java/dist/signed
```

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

## Installing the Java build environment for sysview

On a RedHat host, run:

```
  yum install -y java-latest-openjdk
```

