package com.indus.bunksafenavigator.util;

import java.nio.file.Path;
import java.nio.file.Paths;

public final class AppPaths {

    private AppPaths() {
    }

    public static Path getStorageDirectory() {
        return Paths.get(System.getProperty("user.dir"), "storage");
    }
}
