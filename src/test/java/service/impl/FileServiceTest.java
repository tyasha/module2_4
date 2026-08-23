package service.impl;

import dto.FileDto;
import exception.FileEntityNotFoundException;
import model.File;
import model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import repository.FileRepository;
import service.UserService;
import util.AppConfig;

import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FileServiceTest {

    @Mock
    private FileRepository fileRepository;

    @Mock
    private UserService userService;

    private FileServiceImpl fileService;

    private Path writtenFile;

    @BeforeEach
    void setUp() {
        fileService = new FileServiceImpl(fileRepository, userService);
    }

    @AfterEach
    void cleanUp() throws Exception {
        if (writtenFile != null) {
            Files.deleteIfExists(writtenFile);
        }
    }

    private static File sampleFile() {
        return new File("report.pdf", "/uploads/report.pdf");
    }

    @Test
    void getById_found() {
        File file = sampleFile();
        when(fileRepository.findById(5)).thenReturn(Optional.of(file));

        assertEquals(file, fileService.getById(5));
    }

    @Test
    @DisplayName("getById: файла нет → FileEntityNotFoundException")
    void getById_notFound_throwsException() {
        when(fileRepository.findById(5)).thenReturn(Optional.empty());

        assertThrows(FileEntityNotFoundException.class, () -> fileService.getById(5));
    }

    @Test
    void getAll() {
        List<File> files = List.of(sampleFile(), sampleFile());
        when(fileRepository.findAll()).thenReturn(files);

        assertEquals(files, fileService.getAll());
    }

    @Test
    @DisplayName("delete: файл удалён → repository.delete вызван")
    void delete_found() {
        when(fileRepository.findById(5)).thenReturn(Optional.of(sampleFile()));
        when(fileRepository.delete(5)).thenReturn(true);

        fileService.delete(5);

        verify(fileRepository).delete(5);
    }

    @Test
    @DisplayName("delete: файла нет → FileEntityNotFoundException")
    void delete_notFound_throwsException() {
        when(fileRepository.findById(5)).thenReturn(Optional.empty());

        assertThrows(FileEntityNotFoundException.class, () -> fileService.delete(5));
    }

    @Test
    @DisplayName("uploadFile: пишет файл на диск и сохраняет File+Event")
    void uploadFile_writesFileAndSavesEvent() throws Exception {
        when(userService.getById(1)).thenReturn(new User("Yakov"));

        FileDto result = fileService.uploadFile(1, "report.pdf", new ByteArrayInputStream("content".getBytes()));
        writtenFile = AppConfig.getPath("uploadDir").resolve(result.filePath());

        assertEquals("report.pdf", result.name());
        assertEquals("content", Files.readString(writtenFile));
        verify(fileRepository).addWithEvent(any(), any());
    }
}
