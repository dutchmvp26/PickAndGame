package org.example.pngbackend.mapper;

import org.example.pngbackend.domain.ParticipantDomain;
import org.example.pngbackend.entity.Participant;
import org.example.pngbackend.entity.Room;
import org.example.pngbackend.entity.User;
import org.springframework.stereotype.Component;

@Component
public class ParticipantMapper {

    public Participant toEntity(
            ParticipantDomain domain,
            Room room,
            User user
    ) {
        Participant entity = new Participant();

        entity.setName(domain.getName());
        entity.setRoom(room);
        entity.setUser(user);

        return entity;
    }

    public ParticipantDomain toDomain(Participant entity) {
        return new ParticipantDomain(
                entity.getId(),
                entity.getName(),
                entity.getRoom().getId()
        );
    }
}
