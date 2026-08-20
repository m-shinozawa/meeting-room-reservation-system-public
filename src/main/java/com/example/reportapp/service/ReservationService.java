package com.example.reportapp.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.reportapp.entity.Reservation;
import com.example.reportapp.repository.ReservationRepository;

@Service
public class ReservationService {

	@Autowired
	private ReservationRepository reservationRepository;

	/**
	 * 予約一覧を取得する
	 * 検索対象日が指定されている場合は指定日の予約を取得し、
	 * 未指定の場合は本日以降の予約を取得する
	 *
	 * @param targetDate 検索対象日
	 * @return 予約情報一覧
	 */
	public List<Reservation> getReservationList(String targetDate) {

		if (targetDate != null && !targetDate.isEmpty()) {
			// 画面から受け取った日付をLocalDateへ変換
			LocalDate date = LocalDate.parse(targetDate);
			// 指定日の予約情報を取得
			return reservationRepository.findByReservationDateSorted(date);
		} else {
			// 検索対象日が未指定の場合、本日以降の予約情報を取得
			return reservationRepository.findAllSorted();
		}
	}

	/**
	 * 予約情報を登録する
	 *
	 * @param reservation 画面から入力された予約情報
	 */
	public void saveReservation(Reservation reservation) {

		// 予約者名の文字数チャック
		if (reservation.getReserverName() != null && reservation.getReserverName().length() > 30) {
			throw new IllegalArgumentException("予約者名は30文字以内で入力してください。");
		}

		// 過去日付チェック
		if (reservation.getReservationDate().isBefore(LocalDate.now())) {
			throw new IllegalArgumentException("過去の日付は予約できません。");
		}

		// 終了時間は開始時間より後であることをチェック
		if (!reservation.getReservationEndTime()
				.isAfter(reservation.getReservationStartTime())) {

			throw new IllegalArgumentException("終了時間は開始時間より後を入力してください。");
		}

		// 予約開始日時を生成
		LocalDateTime reservationStartLocalDateTime = LocalDateTime.of(
				reservation.getReservationDate(),
				reservation.getReservationStartTime());

		// 現在時刻より前の予約チェック
		if (reservationStartLocalDateTime.isBefore(LocalDateTime.now())) {
			throw new IllegalArgumentException("現在時刻より前の予約はできません。");
		}

		// 同一日・同一会議室での重複予約チェック
		if (reservationRepository.existsOverlappingReservation(
				reservation.getReservationDate(),
				reservation.getRoomId(),
				reservation.getReservationStartTime(),
				reservation.getReservationEndTime())) {
			throw new IllegalArgumentException("指定した日時は既に予約されています。");
		}

		// 登録日時・更新日時を現在日時で設定
		LocalDateTime now = LocalDateTime.now();

		reservation.setCreatedAt(now);
		reservation.setUpdatedAt(now);
		reservation.setDeletedFlag(0);
		// DBに登録する
		reservationRepository.save(reservation);
	}

	/**
	 * 予約IDを指定して予約情報を取得する
	 * 
	 * @param id 予約ID
	 * @return 取得した予約情報
	 * 
	 */
	public Reservation getReservationById(Integer id) {
		return reservationRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("予約IDが存在しません。"));

	}

	/**
	 * 予約情報を更新する
	 * 
	 * @param reservation 画面で編集された予約情報
	 */
	public void updateReservation(Reservation reservation) {

		// 予約者名の文字数チャック
		if (reservation.getReserverName() != null && reservation.getReserverName().length() > 30) {
			throw new IllegalArgumentException("予約者名は30文字以内で入力してください。");
		}

		// 過去日付チェック
		if (reservation.getReservationDate().isBefore(LocalDate.now())) {
			throw new IllegalArgumentException("過去日付の予約はできません。");
		}

		// 終了時間が開始時間よりあとであることのチェック
		if (!reservation.getReservationEndTime().isAfter(reservation.getReservationStartTime())) {
			throw new IllegalArgumentException("終了時間は開始時間より後を入力してください。");
		}

		// 現在時刻より前の予約チェック
		LocalDateTime reservationLocalDateTime = LocalDateTime.of(reservation.getReservationDate(),
				reservation.getReservationStartTime());

		// 更新対象自身を除外して重複予約をチェック
		if (reservationLocalDateTime.isBefore(LocalDateTime.now())) {
			throw new IllegalArgumentException("現在時刻より前の予約はできません。");
		}

		// 更新時の重複予約チェック
		if (reservationRepository.existsOverlappingReservationForUpdate(
				reservation.getReservationDate(),
				reservation.getRoomId(),
				reservation.getReservationStartTime(),
				reservation.getReservationEndTime(),
				reservation.getReservationId())) {

			throw new IllegalArgumentException(
					"指定した日時は既に予約されています。");
		}

		// 更新対象の予約情報を取得
		Reservation existingReservation = reservationRepository.findById(reservation.getReservationId())
				.orElseThrow(() -> new IllegalArgumentException("予約が存在しません。"));

		// 画面で編集された内容を既存の予約情報へ設定
		existingReservation.setReservationDate(reservation.getReservationDate());
		existingReservation.setRoomId(reservation.getRoomId());
		existingReservation.setMeetingTitle(reservation.getMeetingTitle());
		existingReservation.setReservationStartTime(reservation.getReservationStartTime());
		existingReservation.setReservationEndTime(reservation.getReservationEndTime());
		existingReservation.setTeamName(reservation.getTeamName());
		existingReservation.setReserverName(reservation.getReserverName());

		// 作成日は保持して、更新日時を現在日時へ変更する
		existingReservation.setUpdatedAt(LocalDateTime.now());
		// 変更した予約情報をDBへ保存する
		reservationRepository.save(existingReservation);

	}

	/**
	 * 予約情報を更新する
	 * 
	 * @param reservation 画面で編集された予約情報
	 */
	public void deleteReservation(Integer reservationid) {
		// 削除対象の予約情報を取得
		Reservation reservation = reservationRepository.findById(reservationid)
				.orElseThrow(() -> new IllegalArgumentException("予約が存在しません。"));

		reservation.setDeletedFlag(1);
		reservation.setUpdatedAt(LocalDateTime.now());

		// 論理削除した予約情報をDBへ保存
		reservationRepository.save(reservation);

	}

}
