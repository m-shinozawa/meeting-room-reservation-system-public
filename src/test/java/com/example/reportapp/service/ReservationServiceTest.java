
package com.example.reportapp.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.reportapp.entity.Reservation;
import com.example.reportapp.exception.ReservationBusinessException;
import com.example.reportapp.repository.MeetingRoomRepository;
import com.example.reportapp.repository.ReservationRepository;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

	// DBアクセスを行うRepositoryの代わりにMockを使用
	@Mock
	private ReservationRepository reservationRepository;

	@Mock
	private MeetingRoomRepository roomRepository;

	// テスト対象のServiceにMockを設定
	@InjectMocks
	private ReservationService reservationService;

	/**
	 * 削除済みの予約は更新できないことを確認する
	 */
	@Test
	void testUpdateDeletedReservation() {

		// ① DBに登録済みの削除済み予約を用意
		Reservation existingReservation = new Reservation();
		existingReservation.setReservationId(10);
		existingReservation.setDeletedFlag(1);

		// ② 更新しようとする予約を用意
		Reservation updateReservation = new Reservation();
		updateReservation.setReservationId(10);

		// ③ IDが10の予約を取得した場合の戻り値を設定
		when(reservationRepository.findById(10))
				.thenReturn(Optional.of(existingReservation));

		// ④ 更新すると業務エラーが発生することを確認
		ReservationBusinessException exception = assertThrows(ReservationBusinessException.class,
				() -> reservationService.updateReservation(updateReservation));

		// ⑤ エラーメッセージを確認
		assertEquals(
				"この予約は既に削除されています。",
				exception.getMessage());

		// ⑥ DBの保存処理が呼ばれていないことを確認
		verify(reservationRepository, never()).save(any(Reservation.class));
	}

	/**
	 * 削除済み予約を再度削除できないことを確認する
	 */
	@Test
	void testDeleteAlreadyDeletedReservation() {

		// ① 削除済みの予約を用意
		Reservation existingReservation = new Reservation();
		existingReservation.setReservationId(10);
		existingReservation.setDeletedFlag(1);

		// ② Repositoryが削除済み予約を返すように設定
		when(reservationRepository.findById(10))
				.thenReturn(Optional.of(existingReservation));

		// ③ 再度削除すると業務エラーになることを確認
		ReservationBusinessException exception = assertThrows(
				ReservationBusinessException.class,
				() -> reservationService.deleteReservation(10));

		// ④ エラーメッセージを確認
		assertEquals(
				"この予約は既に削除されています。",
				exception.getMessage());

		// ⑤ DBへの保存処理が呼ばれないことを確認
		verify(reservationRepository, never())
				.save(any(Reservation.class));
	}

	/**
	 * No.1存在しない会議室IDで登録確認
	 * 会議室マスタに存在しない会議室IDを指定した場合、
	 * 予約登録で業務例外が発生することを確認する。
	 */
	@Test
	void testSaveWithNonExistingRoomId() {

		// 予約情報作成
		Reservation reservation = new Reservation();
		reservation.setRoomId(999);
		reservation.setReservationDate(LocalDate.now().plusDays(1));
		reservation.setReservationStartTime(LocalTime.of(10, 0));
		reservation.setReservationEndTime(LocalTime.of(11, 0));

		// 会議室ID「999」はマスタに存在しない設定
		when(roomRepository.existsById(999))
				.thenReturn(false);

		// 予約登録時に業務例外が発生することを確認
		ReservationBusinessException exception = assertThrows(ReservationBusinessException.class,
				() -> reservationService.saveReservation(reservation));

		// エラーメッセージ確認
		assertEquals("指定された会議室は存在しません。", exception.getMessage());

		// ⑤ DBへの保存処理が呼ばれていないことを確認
		verify(reservationRepository, never())
				.save(any(Reservation.class));
	}

	/**
	 *No.2 会議室マスタに存在しない会議室IDを指定した場合、
	 * 予約更新で業務例外が発生することを確認する。
	 */
	@Test
	void testUpdateWithNonExistingRoomId() {

		// ① DBに登録済みの予約を用意
		Reservation existingReservation = new Reservation();
		existingReservation.setReservationId(10);
		existingReservation.setRoomId(1);
		existingReservation.setDeletedFlag(0);

		// ② 更新しようとする予約を用意
		Reservation updateReservation = new Reservation();
		updateReservation.setReservationId(10);
		updateReservation.setRoomId(999);

		// ③ 日付・時間に正常な値を設定
		updateReservation.setReservationDate(LocalDate.now().plusDays(1));
		updateReservation.setReservationStartTime(LocalTime.of(10, 0));
		updateReservation.setReservationEndTime(LocalTime.of(11, 0));

		// ④ 予約ID「10」の既存予約を取得できるように設定
		when(reservationRepository.findById(10)).thenReturn(Optional.of(existingReservation));

		// ⑤ 会議室ID「999」はマスタに存在しない設定
		when(roomRepository.existsById(999)).thenReturn(false);

		// ⑥ 更新時に業務例外が発生することを確認
		ReservationBusinessException exception = assertThrows(ReservationBusinessException.class,
				() -> reservationService.updateReservation(updateReservation));

		// ⑦ エラーメッセージを確認
		assertEquals("指定された会議室は存在しません。", exception.getMessage());

		// ⑧ DBへの保存処理が呼ばれていないことを確認
		verify(reservationRepository, never())
				.save(any(Reservation.class));
	}

}
