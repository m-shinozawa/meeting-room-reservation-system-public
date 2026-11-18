package com.example.reportapp;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.Validation;
import jakarta.validation.Validator;

import org.junit.jupiter.api.Test;

import com.example.reportapp.form.ReservationForm;

class ReservationFormTest {

	// Bean Validationを実行するためのValidator
	private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

	/**
	 * 開始時間が未入力の場合のテスト
	 */
	@Test
	void testStartTimeNull() {

		// 正常な入力データを作成
		ReservationForm form = createValidForm();

		// 開始時間だけ未入力にする
		form.setReservationStartTime(null);

		// 入力チェックを実行してエラー情報を取得
		var errors = validator.validate(form);

		// エラーが1件発生していることを確認
		assertEquals(1, errors.size());

		// エラーが発生した項目名を確認
		assertEquals("reservationStartTime",
				errors.iterator().next().getPropertyPath().toString());

		// エラーメッセージを確認
		assertEquals("開始時間を選択してください。",
				errors.iterator().next().getMessage());
	}

	/**
	 * 終了時間が未入力の場合のテスト
	 */
	@Test
	void testEndTimeNull() {

		// 正常な入力データを作成
		ReservationForm form = createValidForm();

		// 終了時間だけ未入力にする
		form.setReservationEndTime(null);

		// 入力チェックを実行してエラー情報を取得
		var errors = validator.validate(form);

		// エラーが1件発生していることを確認
		assertEquals(1, errors.size());

		// エラーが発生した項目名を確認
		assertEquals("reservationEndTime",
				errors.iterator().next().getPropertyPath().toString());

		// エラーメッセージを確認
		assertEquals("終了時間を選択してください。",
				errors.iterator().next().getMessage());
	}

	// 会議室が未選択の場合のテスト
	@Test
	void testRoomIdNull() {

		ReservationForm form = createValidForm();

		// 会議室の選択値（ID）を未設定にする
		form.setRoomId(null);

		var errors = validator.validate(form);

		assertEquals(1, errors.size());
		assertEquals("roomId",
				errors.iterator().next().getPropertyPath().toString());
		assertEquals("会議室を選択してください。",
				errors.iterator().next().getMessage());
	}

	/**
	 * 正常な入力データを作成する共通メソッド
	 */
	private ReservationForm createValidForm() {

		ReservationForm form = new ReservationForm();

		form.setRoomId(1);
		form.setMeetingTitle("テスト会議");
		form.setReservationDate(LocalDate.now().plusDays(1));
		form.setReservationStartTime(LocalTime.of(10, 0));
		form.setReservationEndTime(LocalTime.of(11, 0));
		form.setTeamName("開発チーム");
		form.setReserverName("テストユーザー");

		return form;
	}
}
