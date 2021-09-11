package org.onebillion.onecourse.core.manager.asset.zip;

public interface ZipStatusListener {
     /**
      * This method is called when progress is done
      * @param fileName The name of extracted file
      */
     void onFinish(String fileName);
     /**
      * This method is called when percentage is changing
      * @param percentage The percentage of progress
      * @param fileName The name of extracted file
      */
     void onWork(int percentage,String fileName);
     /**
      * This method is called when progress returns an error
      * @param error The error massage that is accrued
      * @param fileName The name of extracted file
      */
     void onError(String error,String fileName);
}
