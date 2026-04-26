package com.indus.bunksafenavigator.service;

import java.io.IOException;

import com.indus.bunksafenavigator.model.AppData;

public interface StorageService {

    AppData load() throws IOException;

    void save(AppData data) throws IOException;
}
