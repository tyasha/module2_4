package repository.impl;

import model.Event;
import model.File;
import repository.AbstractHibernateRepository;
import repository.FileRepository;

public class FileRepositoryImpl extends AbstractHibernateRepository<File, Integer> implements FileRepository {

    public FileRepositoryImpl() {
        super(File.class);
    }

    @Override
    public File addWithEvent(File file, Event event) {
        return executeInTransaction(session -> {
            file.addEvent(event);
            session.persist(file);
            return file;
        });
    }
}
