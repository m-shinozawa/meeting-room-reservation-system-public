package com.example.reportapp.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.reportapp.entity.Reservation;
import com.example.reportapp.exception.ReservationBusinessException;
import com.example.reportapp.repository.MeetingRoomRepository;
import com.example.reportapp.repository.ReservationRepository;

@Service
public class ReservationService {
	private final ReservationRepository reservationRepository;
	private final MeetingRoomRepository roomRepository;

	/**
	 * コンストラクタインジェクション
	 * @param reservationRepository
	 */

	public ReservationService(ReservationRepository reservationRepository, MeetingRoomRepository roomRepository) {
		this.reservationRepository = reservationRepository;
		this.roomRepository = roomRepository;
	}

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

		// 予約情報のチェック
		validateReservation(reservation);

		// 同一日・同一会議室での重複予約チェック
		if (reservationRepository.existsOverlappingReservation(
				reservation.getReservationDate(),
				reservation.getRoomId(),
				reservation.getReservationStartTime(),
				reservation.getReservationEndTime())) {

			// 新規登録時に予約が重複している場合は業務エラー
			throw new ReservationBusinessException("指定した日時は既に予約されています。");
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
				.orElseThrow(() -> new ReservationBusinessException("予約IDが存在しません。"));

	}

	/**
	 * 予約情報を更新する
	 * 
	 * @param reservation 画面で編集された予約情報
	 */
	public void updateReservation(Reservation reservation) {

		// 更新対象の予約情報を取得
		Reservation existingReservation = reservationRepository.findById(reservation.getReservationId())
				.orElseThrow(() -> new ReservationBusinessException("予約が存在しません。"));

		// 論理削除済み（削除フラグ１）の予約を更新させない
		if (Integer.valueOf(1).equals(existingReservation.getDeletedFlag())) {
			throw new ReservationBusinessException("この予約は既に削除されています。");
		}

		// 予約情報のチェック
		validateReservation(reservation);

		// 更新時の重複予約チェック
		if (reservationRepository.existsOverlappingReservationForUpdate(
				reservation.getReservationDate(),
				reservation.getRoomId(),
				reservation.getReservationStartTime(),
				reservation.getReservationEndTime(),
				reservation.getReservationId())) {

			// 更新時に予約が重複している場合は業務エラー
			throw new ReservationBusinessException("指定した日時は既に予約されています。");
		}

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
				.orElseThrow(() -> new ReservationBusinessException("予約が存在しません。"));

		// 削除済みの予約は再度削除できないようにする
		if (Integer.valueOf(1).equals(reservation.getDeletedFlag())) {
			throw new ReservationBusinessException("この予約は既に削除されています。");
		}

		reservation.setDeletedFlag(1);
		reservation.setUpdatedAt(LocalDateTime.now());

		// 論理削除した予約情報をDBへ保存
		reservationRepository.save(reservation);

	}

	/**
	 * 予約情報の共通業務チェック
	 * 新規登録・更新で共通して使用 
	 *
	 * @param reservation チェック対象の予約情報
	 */

	private void validateReservation(Reservation reservation) {

		// 予約者名の文字数チェック
		if (reservation.getReserverName() != null
				&& reservation.getReserverName().length() > 30) {

			throw new ReservationBusinessException(
					"予約者名は30文字以内で入力してください。");
		}

		// 過去日付チェック
		if (reservation.getReservationDate().isBefore(LocalDate.now())) {

			throw new ReservationBusinessException(
					"過去日付の予約はできません。");
		}

		// 終了時間は開始時間より後であることをチェック
		if (!reservation.getReservationEndTime()
				.isAfter(reservation.getReservationStartTime())) {

			throw new ReservationBusinessException(
					"終了時間は開始時間より後を入力してください。");
		}

		// 予約開始日時を生成
		LocalDateTime reservationLocalDateTime = LocalDateTime.of(
				reservation.getReservationDate(),
				reservation.getReservationStartTime());

		// 現在時刻より前の予約チェック
		if (reservationLocalDateTime.isBefore(LocalDateTime.now())) {

			throw new ReservationBusinessException(
					"現在時刻より前の予約はできません。");
		}

		/**
		 * 会議室マスタの存在チェック
		 * 画面から指定された会議室IDが、会議室マスタに存在するか確認する。
		 */
		if (!roomRepository.existsById(reservation.getRoomId())) {

			throw new ReservationBusinessException(
					"指定された会議室は存在しません。");
		}
	}

}
