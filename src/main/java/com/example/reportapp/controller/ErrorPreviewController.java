package com.example.reportapp.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Profile("dev")
@Controller
public class ErrorPreviewController {

	@GetMapping("/error-preview")
	public String preview() {

		// テスト用に想定外の例外を発生させる
		throw new RuntimeException("システムエラーの動作確認");
	}

	/**
	 * DBアクセス例外の動作確認用
	 */
	@GetMapping("/db-error-preview")
	public String databaseErrorPreview() {

		throw new DataAccessResourceFailureException("DB障害の動作確認");
	}
}