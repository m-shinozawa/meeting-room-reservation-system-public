/**
	 * 予約詳細モーダルを表示する
	 * 一覧で選択した予約情報をモーダルへ設定する
	 */
	function openDetailDialog(link) {

		const reservationId = link.getAttribute("data-id");

		document.getElementById("detailReservationId").value = reservationId;
		document.getElementById("detailReservationDate").value = link.getAttribute("data-date");
//		document.getElementById("detailMeetingRoomName").value = link.getAttribute("data-room");
		document.getElementById("detailRoomId").value = link.getAttribute("data-room-id");
		document.getElementById("detailMeetingTitle").value = link.getAttribute("data-title");
		document.getElementById("detailReservationStartTime").value = link.getAttribute("data-start");
		document.getElementById("detailReservationEndTime").value = link.getAttribute("data-end");
		document.getElementById("detailReservationTeamName").value = link.getAttribute("data-team");
		document.getElementById("detailReserverName").value = link.getAttribute("data-reserver");
		document.getElementById("deleteReservationId").value = link.getAttribute("data-id");
		
			// モーダルを開くたび編集不可の状態へ戻す
			document.getElementById("detailReservationDate").readOnly = true;
//			document.getElementById("detailMeetingRoomName").readOnly = true;
			// 会議室のプルダウンを選択不可を実装
			document.getElementById("detailRoomId").disabled = true;
			document.getElementById("detailMeetingTitle").readOnly = true;
			// selectタグのためdisabledを使用
			document.getElementById("detailReservationStartTime").disabled = true;
			document.getElementById("detailReservationEndTime").disabled = true;
			
			document.getElementById("detailReservationTeamName").readOnly = true;
			document.getElementById("detailReserverName").readOnly = true;

			document.getElementById("updateButton").disabled = true;

		const dialog = document.getElementById("detailDialog");

		dialog.showModal();
	}
	
	/**
	 * 編集モードへ切り替える
	 * 予約ID以外を編集可能にする
	 */
	function enableEdit() {
		document.getElementById("detailReservationDate").removeAttribute("readonly");
		// 編集モードでは会議室を変更可能を実装
		document.getElementById("detailRoomId").disabled = false;
		document.getElementById("detailMeetingTitle").removeAttribute("readonly");
		// 時間のプルダウンを選択可能にする
		document.getElementById("detailReservationStartTime").disabled = false;
		document.getElementById("detailReservationEndTime").disabled = false;
		
		document.getElementById("detailReservationTeamName").removeAttribute("readonly");
		document.getElementById("detailReserverName").removeAttribute("readonly");
		
		document.getElementById("updateButton").disabled = false;
		
	}
	
	/**
	 * 30分単位の時間選択肢を作成する
	 * 00:00～23:30まで生成する
	 */
	function createTimeOptions(selectId) {

		const select = document.getElementById(selectId);

		for (let hour = 0; hour < 24; hour++) {

			for (let minute = 0; minute < 60; minute += 30) {

				const time =
					String(hour).padStart(2, "0")
					+ ":"
					+ String(minute).padStart(2, "0");

				const option = document.createElement("option");

				option.value = time;
				option.textContent = time;

				select.appendChild(option);
			}
		}
	}

	// 開始時間・終了時間のプルダウンを作成
	createTimeOptions("reservationStartTime");
	createTimeOptions("reservationEndTime");
	// 編集画面
	createTimeOptions("detailReservationStartTime");
	createTimeOptions("detailReservationEndTime");