package com.example.reportapp.form;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

// サーバ側の単項目チェック
public class ReservationForm {

	// 更新時に使用する予約ID
	private Integer reservationId;

	// 会議室
	@NotNull(message = "会議室を選択してください。")
	private Integer roomId;

	// 会議タイトル
	@NotBlank(message = "会議タイトルを入力してください。Service用")
	private String meetingTitle;

	// 予約日
	@NotNull(message = "予約日を入力してください。")
	private LocalDate reservationDate;

	// 開始時間
	@NotNull(message = "開始時間を選択してください。")
	private LocalTime reservationStartTime;

	// 終了時間
	@NotNull(message = "終了時間を選択してください。")
	private LocalTime reservationEndTime;

	// チーム名（任意）TODO←ここもどうにかしたい
	private String teamName;

	// 予約者名
	@NotBlank(message = "予約者名を入力してください。Service用")
	@Size(max = 30, message = "予約者名は30文字以内で入力してください。Service用")
	private String reserverName;
}