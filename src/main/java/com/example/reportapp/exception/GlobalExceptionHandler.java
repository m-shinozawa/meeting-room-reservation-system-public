package com.example.reportapp.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {

	// ログ出力に使用するLoggerを生成
	private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	/**
	 * 想定外の例外を共通で処理する
	 *
	 * @param e 発生した例外
	 * @return システムエラー画面
	 */
	@ExceptionHandler(Exception.class)
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	public String handleUnexpectedException(Exception e) {

		// 例外の内容と発生箇所をログに出力する
		logger.error("想定外のシステムエラーが発生しました。", e);

		// システムエラー画面を表示する
		return "error/system-error";
	}

	/**
	 * 存在しない静的リソースへのアクセスを処理する
	 *
	 *【発生した事象】
	 * ブラウザからfavicon.icoの取得要求が発生したが、 該当ファイルが存在しないためNoResourceFoundExceptionが発生した。
	 * 既存の共通例外処理で、想定外のシステムエラーとしてERRORログが出力されていた。
	 * 【対応内容】
	 * NoResourceFoundException専用の例外処理を追加しHTTPステータス404（Not Found）を返すように変更した。
	 * 
	 * 【修正による影響】
	 * 静的リソースが存在しない場合は、共通の500エラー処理を通さず、
	 * 404エラーとして処理される。
	 * これにより、該当例外による不要なERRORログ出力を防止する。
	 *
	 * @param e 発生した例外
	 * @return 404
	 */
	@ExceptionHandler(NoResourceFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public void handleNoResourceFoundException(
			NoResourceFoundException e) {

	}

	/**
		* DBアクセス時に発生した例外を共通で処理する。
		*  * @param e 発生したDBアクセス例外
		* @return システムエラー画面
		*/
	@ExceptionHandler(DataAccessException.class)
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	public String handleDatabaseException(DataAccessException e) {

		// DBアクセスに関するエラーをログに出力
		logger.error("DBアクセス時にエラーが発生しました。", e);

		// システムエラー画面を表示
		return "error/system-error";
	}
}
