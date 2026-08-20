package com.example.reportapp.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.reportapp.entity.Reservation;

public interface ReservationRepository extends JpaRepository<Reservation, Integer> {

	/**
	 * 指定日の予約情報を取得する
	 * 論理削除されていない予約を、会議室・開始時間の昇順で取得する
	 *
	 * @param reservationDate 検索対象日
	 * @return 指定日の予約情報
	 */
	@Query("""
			select r
				from Reservation r
				where r.reservationDate = :reservationDate
				AND r.deletedFlag = 0
				ORDER BY r.roomId ASC, r.reservationStartTime ASC
				""")
	List<Reservation> findByReservationDateSorted(
			@Param("reservationDate") LocalDate reservationDate);

	/**
	 * 本日以降の予約情報を取得する
	 * 論理削除されていない予約を、
	 * 予約日・会議室・開始時間の昇順で取得する
	 *
	 * @return 本日以降の予約情報
	 */
	@Query("""
			SELECT r
			FROM Reservation r
			WHERE r.deletedFlag = 0
			AND r.reservationDate >= CURRENT_DATE
			ORDER BY r.reservationDate ASC,
			         r.roomId ASC,
			         r.reservationStartTime ASC
			""")
	List<Reservation> findAllSorted();

	/**
	 * 新規登録時の重複予約をチェックする
	 * 同一日・同一会議室で、指定した時間帯と重複する予約が
	 * 存在するかを判定する
	 *
	 * @param reservationDate 予約日
	 * @param roomId 会議室ID
	 * @param startTime 開始時間
	 * @param endTime 終了時間
	 * @return 重複する予約が存在する場合true
	 */
	@Query("""
			select count(r) > 0
			from Reservation r
			where r.reservationDate = :reservationDate
			and r.roomId = :roomId
			and :startTime < r.reservationEndTime
			and :endTime > r.reservationStartTime
			and r.deletedFlag = 0
			""")

	boolean existsOverlappingReservation(
			@Param("reservationDate") LocalDate reservationDate,
			@Param("roomId") Integer roomId,
			@Param("startTime") LocalTime startTime,
			@Param("endTime") LocalTime endTime);

	/**
	 * 更新時の重複予約をチェックする
	 * 更新対象自身の予約IDを除外し、
	 * 同一日・同一会議室で指定した時間帯と重複する予約が
	 * 存在するかを判定する
	 *
	 * @param reservationDate 予約日
	 * @param roomId 会議室ID
	 * @param startTime 開始時間
	 * @param endTime 終了時間
	 * @param reservationId 更新対象の予約ID
	 * @return 重複する予約が存在する場合true
	 */
	@Query("""
			SELECT COUNT(r) > 0
			FROM Reservation r
			WHERE r.reservationDate = :reservationDate
			  AND r.roomId = :roomId
			  AND :startTime < r.reservationEndTime
			  AND :endTime > r.reservationStartTime
			  AND r.reservationId <> :reservationId
			  AND r.deletedFlag = 0
			""")
	boolean existsOverlappingReservationForUpdate(
			@Param("reservationDate") LocalDate reservationDate,
			@Param("roomId") Integer roomId,
			@Param("startTime") LocalTime startTime,
			@Param("endTime") LocalTime endTime,
			@Param("reservationId") Integer reservationId);

}