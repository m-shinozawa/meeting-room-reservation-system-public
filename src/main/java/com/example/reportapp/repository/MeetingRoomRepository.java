package com.example.reportapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.reportapp.entity.MeetingRoom;

public interface MeetingRoomRepository
		extends JpaRepository<MeetingRoom, Integer> {
}
