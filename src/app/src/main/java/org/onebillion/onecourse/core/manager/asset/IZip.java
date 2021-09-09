package org.onebillion.onecourse.core.manager.asset;

public interface IZip {
    /**
     * This method is used for unZipping all files in zip file
     * First parameter is address of zip file
     * The second one is the directory for unzipping
     * And the last one is callBack for handling progress and errors
     */
    void extractAll(String source, String destination, ZipStatusListener listener);

    /**
     * This method is used for removing a single file from zip file via fileName
     * First parameter is address of zip file
     * The second one is the name of file
     */
    void removeFileFromZip(String source, String fileName);

    /**
     * This method is used for unZipping a single file from zip file via fileName
     * First parameter is address of zip file
     * The second one is the name of file
     * The last one is the directory for unzipping
     */
    void extractSingleFile(String source, String fileName, String destination);

}
