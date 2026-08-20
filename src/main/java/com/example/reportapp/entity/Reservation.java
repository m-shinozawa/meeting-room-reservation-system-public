package com.example.reportapp.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "reservations")
public class Reservation {
	//主キー
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	//DBのカラムと紐づけ
	@Column(name = "reservation_id")
	private Integer reservationId;

	//DBのカラムと紐づけ
	@Column(name = "room_id")
	private Integer roomId;

	//会議室マスタと紐づけ
	@ManyToOne
	@JoinColumn(name = "room_id", insertable = false, updatable = false)
	private MeetingRoom meetingRoom;

	//DBのカラムと紐づけ
	@Column(name = "team_name")
	private String teamName;

	//DBのカラムと紐づけ
	@Column(name = "reserver_name")
	private String reserverName;

	//DBのカラムと紐づけ
	@Column(name = "meeting_title")
	private String meetingTitle;

	//DBのカラムと紐づけ
	@Column(name = "reservation_date")
	private LocalDate reservationDate;

	//DBのカラムと紐づけ
	@Column(name = "reservation_start_time")
	private LocalTime reservationStartTime;
	//DBのカラムと紐づけ
	@Column(name = "reservation_end_time")
	private LocalTime reservationEndTime;
	//DBのカラムと紐づけ
	@Column(name = "created_at")
	private LocalDateTime createdAt;
	//DBのカラムと紐づけ
	@Column(name = "updated_at")
	private LocalDateTime updatedAt;
	//DBのカラムと紐づけ
	@Column(name = "deleted_Flag")
	private Integer deletedFlag;

}
