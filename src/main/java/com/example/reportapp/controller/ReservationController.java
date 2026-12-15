package com.example.reportapp.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.reportapp.entity.MeetingRoom;
import com.example.reportapp.entity.Reservation;
import com.example.reportapp.exception.ReservationBusinessException;
import com.example.reportapp.form.ReservationForm;
import com.example.reportapp.repository.MeetingRoomRepository;
import com.example.reportapp.service.ReservationService;

@Controller
public class ReservationController {

	//会議室マスタ
	private final MeetingRoomRepository roomRepository;

	//サービス層
	private final ReservationService reservationService;

	/**
	 * コンストラクタインジェクション
	 *
	 * @param roomRepository 会議室マスタのRepository
	 * @param reservationService 予約処理のService
	 */
	public ReservationController(MeetingRoomRepository roomRepository, ReservationService reservationService) {
		this.roomRepository = roomRepository;
		this.reservationService = reservationService;
	}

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
	 * @param bindingResult 単項目チェックの結果
	 * @param model 画面へ渡すデータ
	 * @return 予約一覧画面、または登録成功後のリダイレクト
	 */

	@PostMapping("/reservation/save")
	public String saveReservation(@Valid @ModelAttribute ReservationForm form, BindingResult bindingResult,
			Model model) {

		// 単項目チェック TODO 単項目チェックも共通化する
		if (bindingResult.hasErrors()) {

			List<String> errorMessages = bindingResult
					// 項目ごとにエラーメッセージを取得
					.getFieldErrors()
					// 取得したエラー情報をStreamに変換し、順番に処理できるようにする
					.stream()
					// 各エラー情報からメッセージだけを取り出す。（ラムダ式を使ってみたが、for文のほうが理解できそう）
					.map(error -> error.getDefaultMessage())
					// 取り出したメッセージをリストでまとめう
					.toList();

			model.addAttribute("errorMessages", errorMessages);

			return showReservationPage(model);
		}

		// 共通メソッドFormからEntityへ変換する処理の呼び出し
		Reservation reservation = toReservationEntity(form);

		try {
			reservationService.saveReservation(reservation);

			return "redirect:/";

		} catch (ReservationBusinessException e) {

			model.addAttribute("errorMessage", e.getMessage());

			return showReservationPage(model);
		}
	}

	/**
	 * 予約更新処理
	 *
	 * @param form 画面から送信された更新後の予約情報
	 * @param bindingResult 単項目チェックの結果
	 * @param model 画面へ渡すデータ
	 * @return 更新成功時は一覧へリダイレクト、エラー時は一覧画面
	 */
	@PostMapping("/reservation/update")
	public String updateReservation(@Valid @ModelAttribute ReservationForm form, BindingResult bindingResult,
			Model model) {

		// 単項目チェック TODO 単項目チェックも共通化する 
		if (bindingResult.hasErrors()) {

			List<String> errorMessages = bindingResult
					// 項目ごとにエラーメッセージを取得
					.getFieldErrors()
					// 取得したエラー情報をStreamに変換し、順番に処理できるようにする
					.stream()
					// 各エラー情報からメッセージだけを取り出す。（ラムダ式を使ってみたが、for文のほうが理解できそう）
					.map(error -> error.getDefaultMessage())
					// 取り出したメッセージをリストでまとめう
					.toList();

			model.addAttribute("errorMessages", errorMessages);

			return showReservationPage(model);
		}

		// 共通メソッドFormからEntityへ変換する処理の呼び出し
		Reservation reservation = toReservationEntity(form);

		try {
			// 編集された予約情報を更新
			reservationService.updateReservation(reservation);
			// 更新成功後、一覧画面に戻る
			return "redirect:/";
		} catch (ReservationBusinessException e) {

			// Serviceで発生した業務エラーのメッセージを画面に渡す
			model.addAttribute("errorMessage", e.getMessage());

			// 予約一覧画面の表示に必要なデータを取得して再表示
			return showReservationPage(model);
		}
	}

	/**
	 * 予約情報を論理削除する
	 *
	 * @param reservationId 削除対象の予約ID
	 * @return 予約一覧画面
	 */
	@PostMapping("/reservation/delete")
	public String deleteReservation(@RequestParam Integer reservationId, Model model) {

		try {
			// 指定された予約情報を論理削除
			reservationService.deleteReservation(reservationId);
			// 削除成功後、一覧画面に戻る
			return "redirect:/";

		} catch (ReservationBusinessException e) {
			// 業務エラーメッセージを表示させる
			model.addAttribute("errorMessage", e.getMessage());
			// 一覧画面に表示させるデータを取得して表示させる
			return showReservationPage(model);

		}

	}

	/**
	 * 予約一覧画面の再表示に必要な情報を設定する(共通機能) 
	 *
	 * @param model 画面へ渡すデータ
	 * @return 予約一覧画面
	 */
	private String showReservationPage(Model model) {

		model.addAttribute("roomList", roomRepository.findAll());
		model.addAttribute("reservationList", reservationService.getReservationList(null));

		return "reservation";
	}

	/*
	 * 予約入力フォームをEntityに変換(共通機能) 
	 * 
	 * @param form 画面から送信された更新後の予約情報
	 * @return 変換後のEntity
	 */
	private Reservation toReservationEntity(ReservationForm form) {
		// 予約情報を格納するEntityを生成
		Reservation reservation = new Reservation();

		// Formの各項目をEntityへ設定
		reservation.setReservationId(form.getReservationId());
		reservation.setRoomId(form.getRoomId());
		reservation.setMeetingTitle(form.getMeetingTitle());
		reservation.setReservationDate(form.getReservationDate());
		reservation.setReservationStartTime(form.getReservationStartTime());
		reservation.setReservationEndTime(form.getReservationEndTime());
		reservation.setTeamName(form.getTeamName());
		reservation.setReserverName(form.getReserverName());

		//値をセットしたEntityを呼び出しへかえす
		return reservation;

	}
}
