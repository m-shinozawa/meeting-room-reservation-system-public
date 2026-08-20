package com.example.reportapp;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

	@GetMapping("/hello")
	public String hello() throws Exception {
		//DBに接続
		Connection con = DriverManager.getConnection(
				"jdbc:mysql://localhost:3306/Test",
				"root",
				"Masaki0217");
		Statement stmt = con.createStatement();
		//usersテーブルを取得
		ResultSet rs = stmt.executeQuery("SELECT * FROM users");
		//画面表示用文字列
		String result = "Hello World<br><br>";

		while (rs.next()) {
			result += rs.getString("name") + "<br>";
		}

		//DBの接続を終了する
		con.close();

		return result;

	}
}
