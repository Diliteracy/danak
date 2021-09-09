package org.onebillion.onecourse.core.manager.asset;

public interface ZipStatusListener {

     void onFinish(int percentage);

     void onWork(int percentage);

     void onError(String error);
}
