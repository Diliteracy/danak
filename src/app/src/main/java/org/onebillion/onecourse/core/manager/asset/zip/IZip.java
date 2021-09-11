package org.onebillion.onecourse.core.manager.asset.zip;

public interface IZip {
    /**
     * This method is used for unZipping all files in zip file
     * @param source The address of zip file
     * @param destination The directory for unzipping
     * @param listener The callBack for handling progress and errors
     */
    void extractAll(String source, String destination, ZipStatusListener listener);

    /**
     * This method is used for removing a single file from zip file via fileName
     * @param source The address of zip file
     * @param fileName The name of file
     * @param listener The callBack for handling progress and errors
     */
    void removeFileFromZip(String source, String fileName, ZipStatusListener listener);

    /**
     * This method is used for unZipping a single file from zip file via fileName
     * @param source The address of zip file
     * @param fileName The name of file
     * @param destination The directory for unzipping
     * @param listener The callBack for handling progress and errors
     */
    void extractSingleFile(String source, String fileName,
                           String destination, ZipStatusListener listener);

}
