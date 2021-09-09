package org.onebillion.onecourse.core.manager.asset;

public interface ZipStatusListener {
     /**
      * This method is called when progress is done
      */
     void onFinish();
     /**
      * This method is called when percentage is changing
      * @param percentage The percentage of progress
      */
     void onWork(int percentage);
     /**
      * This method is called when progress returns an error
      * @param error The error massage that is accrued
      */
     void onError(String error);
}
