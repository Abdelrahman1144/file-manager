package com.abdelrahman.filemanager;

import android.os.ParcelFileDescriptor;

interface IFileService {
    void destroy() = 16777114;
    String list(String dir) = 1;
    boolean copy(String src, String dst) = 2;
    boolean move(String src, String dst) = 3;
    boolean delete(String path) = 4;
    boolean mkdir(String path) = 5;
    boolean exists(String path) = 6;
    String whoami() = 7;
    ParcelFileDescriptor open(String path) = 8;
}
