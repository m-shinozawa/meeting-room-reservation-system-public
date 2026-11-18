
package com.example.reportapp.exception;

public class ReservationBusinessException extends RuntimeException {

	/**
	 * エラーメッセージを受け取るコンストラクタ
	 *
	 * @param message 業務エラー内容
	 */
	public ReservationBusinessException(String message) {
		super(message);
	}
}
