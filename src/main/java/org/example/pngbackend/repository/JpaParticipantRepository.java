package org.example.pngbackend.repository;

import org.example.pngbackend.entity.Participant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JpaParticipantRepository extends JpaRepository<Participant, Long> {

    List<Participant> findByRoom_Id(Long roomId);

    long countByRoom_Id(Long roomId);

    void deleteByRoom_Id(Long roomId);

    Optional<Participant> findByRoom_IdAndUser_Id(Long roomId, Long userId);


    boolean existsByRoom_RoomCodeAndUser_Username(
            String roomCode,
            String username
    );

}
