
package com.example.reportapp.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.reportapp.entity.Reservation;
import com.example.reportapp.exception.ReservationBusinessException;
import com.example.reportapp.repository.ReservationRepository;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

	// DBアクセスを行うRepositoryの代わりにMockを使用
	@Mock
	private ReservationRepository reservationRepository;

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
		IllegalArgumentException exception = assertThrows(
				IllegalArgumentException.class,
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

}
