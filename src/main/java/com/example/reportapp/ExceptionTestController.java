package com.example.reportapp;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Profile("dev")
@Controller
public class ExceptionTestController {

	/**
	 * 想定外例外の動作確認用
	 *
	 * @return 例外を発生させるため戻り値なし
	 */
	@GetMapping("/test/system-error")
	public String testSystemError() {

		// 動作確認のため、意図的に例外を発生させる
		throw new RuntimeException("動作確認用の例外");
	}
}

// 以下のURLたたくと確認できる
// http://localhost:8080/test/system-error