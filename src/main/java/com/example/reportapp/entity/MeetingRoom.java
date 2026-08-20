package com.example.reportapp.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

//Getterクラスの自動生成
@Getter
//Setterクラスの自動生成
@Setter
//このクラスの自動生成
@Entity
//対応するテーブル
@Table(name = "meeting_room")
public class MeetingRoom {

	//主キー
	@Id
	//DBのカラムと紐づけ
	@Column(name = "room_id")
	private Integer roomId;

	//DBのカラムと紐づけ
	@Column(name = "room_name")
	private String roomName;

}