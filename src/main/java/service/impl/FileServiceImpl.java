package service.impl;

import dto.FileDto;
import exception.BadRequestException;
import exception.FileEntityNotFoundException;
import exception.InvalidUserReferenceException;
import exception.ResourceInUseException;
import exception.UserNotFoundException;
import mapper.FileMapper;
import model.Event;
import model.File;
import model.User;
import org.hibernate.exception.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import repository.FileRepository;
import repository.impl.FileRepositoryImpl;
import service.FileService;
import service.UserService;
import util.AppConfig;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

public class FileServiceImpl implements FileService {

    private static final Logger logger = LoggerFactory.getLogger(FileServiceImpl.class);

    private static final Path UPLOAD_DIR = AppConfig.getPath("uploadDir");

    private final FileRepository fileRepository;
    private final UserService userService;

    public FileServiceImpl() {
        this.fileRepository = new FileRepositoryImpl();
        this.userService = new UserServiceImpl();
    }

    FileServiceImpl(FileRepository fileRepository, UserService userService) {
        this.fileRepository = fileRepository;
        this.userService = userService;
    }

    @Override
    public void delete(Integer id) {
        File file = getById(id);
        boolean deleted;
        try {
            deleted = fileRepository.delete(id);
        } catch (ConstraintViolationException e) {
            throw new ResourceInUseException("Cannot delete file: existing upload history references it");
        }
        if (!deleted) {
            throw new FileEntityNotFoundException("File not found");
        }
        logger.info("Deleted file id={}", id);
        deleteFromDiskQuietly(file);
    }

    @Override
    public File getById(Integer id) {
        return fileRepository.findById(id).orElseThrow(() -> new FileEntityNotFoundException("File not found"));
    }

    @Override
    public List<File> getAll() {
        return fileRepository.findAll();
    }

    @Override
    public FileDto uploadFile(Integer userId, String originalName, InputStream content) throws IOException {
        logger.info("Uploading file '{}' for userId={}", originalName, userId);

        User user;
        try {
            user = userService.getById(userId);
        } catch (UserNotFoundException e) {
            throw new InvalidUserReferenceException("User-Id header references a non-existent user: " + userId);
        }
        File file = writeToDisk(originalName, content);
        Event event = new Event(user, file);
        try {
            fileRepository.addWithEvent(file, event);
        } catch (RuntimeException e) {
            deleteFromDiskQuietly(file);
            throw e;
        }

        logger.info("Uploaded file '{}' (fileId={}) for userId={}", originalName, file.getId(), userId);
        return FileMapper.INSTANCE.toDto(file);
    }

    @Override
    public InputStream getContentStream(Integer id) throws IOException {
        File file = getById(id);
        return Files.newInputStream(UPLOAD_DIR.resolve(file.getFilePath()));
    }

    private void deleteFromDiskQuietly(File file) {
        try {
            Files.deleteIfExists(UPLOAD_DIR.resolve(file.getFilePath()));
        } catch (IOException e) {
            logger.error("Failed to delete file '{}' from disk", file.getFilePath(), e);
        }
    }

    private File writeToDisk(String originalName, InputStream content) throws IOException {
        if (originalName == null || originalName.isBlank()) {
            throw new BadRequestException("File name is required");
        }

        Path namePath = Path.of(originalName).getFileName();
        if (namePath == null) {
            throw new BadRequestException("File name is required");
        }
        String safeName = namePath.toString();
        if (safeName.length() > 255) {
            throw new BadRequestException("File name must not exceed 255 characters");
        }

        String generatedName = UUID.randomUUID() + "_" + safeName;
        Path targetPath = UPLOAD_DIR.resolve(generatedName).normalize();
        if (!targetPath.startsWith(UPLOAD_DIR)) {
            throw new IOException("Недопустимое имя файла: " + originalName);
        }
        Files.createDirectories(UPLOAD_DIR);
        Files.copy(content, targetPath);

        logger.info("Wrote file '{}' to disk as '{}'", safeName, targetPath);
        return new File(safeName, generatedName);
    }
}
