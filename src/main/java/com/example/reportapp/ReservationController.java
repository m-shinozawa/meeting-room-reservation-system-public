package com.example.reportapp;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.reportapp.entity.MeetingRoom;
import com.example.reportapp.entity.Reservation;
import com.example.reportapp.repository.MeetingRoomRepository;
import com.example.reportapp.service.ReservationService;

@Controller
public class ReservationController {

	//会議室マスタ
	@Autowired
	private MeetingRoomRepository roomRepository;

	//サービス層
	@Autowired
	private ReservationService reservationService;

	/**
	 * 予約一覧画面を表示
	 * @param targetDate 検索対象日
	 * @param model 画面へ渡すデータ
	 * @return 予約一覧画面
	 */

	@GetMapping("/")
	public String index(
			@RequestParam(required = false) String targetDate,
			Model model) {

		//ここはサービス層から取得してないが、後日修正
		List<MeetingRoom> roomList = roomRepository.findAll();
		model.addAttribute("roomList", roomList);

		//service層から指定日または全件取得
		List<Reservation> reservationList = reservationService.getReservationList(targetDate);

		model.addAttribute("reservationList", reservationList);
		model.addAttribute("targetDate", targetDate);

		//表示する画面に返す
		return "reservation";
	}

	/**
	 * 予約登録
	 * @param reservation 画面から入力された予約情報
	 * @param model 画面へ渡すデータ
	 * @return 予約一覧画面
	 */

	@PostMapping("/reservation/save")
	public String saveReservation(Reservation reservation, Model model) {

		try {
			// 入力内容をチェックしてDBに登録、成功した場合、一覧画面に戻る
			reservationService.saveReservation(reservation);
			// 登録成功後、一覧画面に戻る
			return "redirect:/";

		} catch (IllegalArgumentException e) {
			// エラー時、画面表示に必要な情報を再取得
			List<MeetingRoom> roomList = roomRepository.findAll();
			model.addAttribute("roomList", roomList);

			List<Reservation> reservationList = reservationService.getReservationList(null);
			model.addAttribute("reservationList", reservationList);

			// エラーメッセージを画面に表示
			model.addAttribute("errorMessage", e.getMessage());
			return "reservation";
		}
	}

	/**
	 * 予約情報の更新
	 * @param reservation 画面で編集された予約情報
	 * @param model 画面へ渡すデータ
	 * @return 予約一覧画面
	 */
	@PostMapping("/reservation/update")
	public String updateReservation(Reservation reservation, Model model) {

		try {
			// 編集された予約情報を更新
			reservationService.updateReservation(reservation);
			// 更新成功後、一覧画面に戻る
			return "redirect:/";
		} catch (IllegalArgumentException e) {

			// エラーの際は画面表示に必要な情報を再取得
			List<MeetingRoom> roomList = roomRepository.findAll();
			model.addAttribute("roomList", roomList);

			List<Reservation> reservationList = reservationService.getReservationList(null);
			model.addAttribute("reservationList", reservationList);

			// エラーメッセージを画面に表示
			model.addAttribute("errorMessage", e.getMessage());

			return "reservation";
		}
	}

	/**
	 * 予約情報を論理削除する
	 *
	 * @param reservationId 削除対象の予約ID
	 * @return 予約一覧画面
	 */
	@PostMapping("/reservation/delete")
	public String deleteReservation(@RequestParam Integer reservationId) {
		// 指定された予約情報を論理削除
		reservationService.deleteReservation(reservationId);
		// 削除成功後、一覧画面に戻る
		return "redirect:/";

	}

}
