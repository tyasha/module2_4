package repository;

import model.Event;
import model.File;


public interface FileRepository extends GenericRepository<File, Integer> {
    File addWithEvent(File file, Event event);
}
