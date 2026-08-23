package service;

import dto.FileDto;
import model.File;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public interface FileService {
    void delete(Integer id);
    File getById(Integer id);
    List<File> getAll();
    FileDto uploadFile(Integer userId, String originalName, InputStream content) throws IOException;
    InputStream getContentStream(Integer id) throws IOException;
}
