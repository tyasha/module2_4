package model;


import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@RequiredArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "file")
public class File {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NonNull
    @Column(name = "name", nullable = false)
    private String name;

    @NonNull
    @Column(name = "file_path", nullable = false)
    String filePath;

    @OneToMany(mappedBy = "file" ,
            cascade =  {CascadeType.PERSIST, CascadeType.MERGE} , orphanRemoval = true)
    private final List<Event> events = new ArrayList<>();

    public void addEvent(Event event) {
        events.add(event);
        event.setFile(this);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof File other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
