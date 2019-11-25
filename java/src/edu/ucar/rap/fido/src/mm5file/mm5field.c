/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/* ** Copyright UCAR (c) 1992 - 2012 */
/* ** University Corporation for Atmospheric Research(UCAR) */
/* ** National Center for Atmospheric Research(NCAR) */
/* ** Research Applications Laboratory(RAL) */
/* ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA */
/* ** 2012/9/5 16:38:26 */
/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/*
 *  mm5field.c
 *
 *
 *
 *  $Id: mm5field.c,v 1.3 2012/09/05 22:56:12 gaydos Exp $
 */

#include <assert.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#include <mm5file.h>


/*
 *  Read the next field in the mm5 output file.  The subheader has already
 *  been read.
 *
 *  returns 1 if successful.  Other wise, returns 0 and sets mm5error.
 */
int MM5ReadField(MM5DataFile *mm5file)
{
  assert(mm5file != NULL && mm5file->mm5_subheader != NULL);
  
  switch (mm5file->mm5_subheader->ndim) {

  case 1:
    //   Read one-dimensional field
    return MM5ReadField1D(mm5file);

  case 2:
    //  Read two-dimensional field
    return MM5ReadField2D(mm5file);

  case 3:
    //  Read three-dimensional field
    return MM5ReadField3D(mm5file);

  default:

    break;
  }

  mm5error = MM5_ERROR_DATA;
  return 1;
} 


/*
 *  Store the field information into the next available slot in the
 *  MM5DataFile structure.
 *
 *  Returns 1 if successful, otherwise returns 0.
 */
int MM5StoreField(MM5DataFile *mm5file, void *data)
{
  MM5Field *currentfield;
  MM5SubHeader *subheader;
  static char buf[1024];

  assert(mm5file != NULL && mm5file->mm5_subheader != NULL);
  assert(mm5file->mm5_currentfield < MM5_MAX_FIELDS);

  subheader = mm5file->mm5_subheader;
  
  currentfield = &(mm5file->fields[mm5file->mm5_currentfield]);

  currentfield->ndim = subheader->ndim;
  currentfield->endindex0 = subheader->endindex[0];
  currentfield->endindex1 = subheader->endindex[1];
  currentfield->endindex2 = subheader->endindex[2];
  currentfield->endindex3 = subheader->endindex[3];

  memcpy(buf, subheader->name, MM5_SH_NAME_SIZE);
  buf[MM5_SH_NAME_SIZE] = 0;
  currentfield->name = strdup(buf);
  
  memcpy(buf, subheader->unit, MM5_SH_UNIT_SIZE);
  buf[MM5_SH_UNIT_SIZE] = 0;
  currentfield->unit = strdup(buf);
  
  memcpy(buf, subheader->description, MM5_SH_DESCRIPTION_SIZE);
  buf[MM5_SH_DESCRIPTION_SIZE] = 0;
  currentfield->description = strdup(buf);

  currentfield->fdata = (float*)data;

  mm5file->mm5_currentfield++;

  return 1;
}


/*
 *  Get the field with the given field name.
 */
MM5Field *MM5GetField(MM5DataFile *mm5file, const char *fieldname)
{
  int i;
  MM5Field *field;
  
  assert(mm5file != NULL && fieldname != NULL);

  for (i = 0; i < MM5GetNumFields(mm5file); i++) {
    field = &(mm5file->fields[i]);
    if (strncmp(fieldname, field->name, MM5_SH_NAME_SIZE) == 0)
      return field;
  }

  return NULL;
}

/*
 *  Clear the given MM5Field.
 */
void MM5ClearField(MM5Field *field)
{
  assert(field != NULL);
  
  free(field->name);
  free(field->unit);
  free(field->description);
  free(field->fdata);
}
		  
/*
 *  Delete the fields in the MM5DataFile structure.
 */
void MM5ClearFields(MM5DataFile *mm5file)
{
  int i;
  assert(mm5file != NULL);
  
  for (i = 0; i < mm5file->mm5_currentfield - 1; i++) {
    MM5ClearField(&(mm5file->fields[i]));
  }
  
  mm5file->mm5_currentfield = 0;

  // Also reset the field count
  MM5ClearVarStats(mm5file);

}

/*
 *  Get a list of the field names, suitable only for NetCDF file.
 *
 */
char *MM5GetFieldNames(MM5DataFile *mm5file)
{
  static char *fieldnames = NULL;
  int numfields;
  int i, j;
  const int STRSIZE = 80;

  numfields = MM5GetNumFields(mm5file);
  
  if (fieldnames)
    free(fieldnames);

  fieldnames = (char *)malloc(numfields*STRSIZE);

  for (i = 0; i < numfields; i++) {
    MM5Field *field = &(mm5file->fields[i]);
    char *cptr = fieldnames + (i*STRSIZE);
    strncpy(cptr, field->name, MM5_SH_NAME_SIZE);
    for (j = MM5_SH_NAME_SIZE; j < STRSIZE; j++)
      cptr[j] = ' ';
  }
  return fieldnames;
}


