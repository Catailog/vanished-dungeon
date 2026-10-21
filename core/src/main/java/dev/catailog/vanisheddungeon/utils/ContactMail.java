/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Vanished Dungeon
 * Copyright (C) 2026 Catailog
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package dev.catailog.vanisheddungeon.utils;

import dev.catailog.vanisheddungeon.ShatteredPixelDungeon;
import com.badlogic.gdx.Gdx;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

public final class ContactMail {

	private ContactMail(){}

	public static final String ADDRESS = "reports@catailog.dev";

	public static String composeUrl(String subject, String body){
		return "https://mail.google.com/mail/?view=cm&fs=1"
				+ "&to=" + enc(ADDRESS)
				+ "&su=" + enc(subject)
				+ "&body=" + enc(body);
	}

	public static void copyToClipboard(String text){
		try {
			Gdx.app.getClipboard().setContents(text);
		} catch (Exception e) {
			ShatteredPixelDungeon.reportException(e);
		}
	}

	private static String enc(String s){
		try {
			return URLEncoder.encode(s, "UTF-8").replace("+", "%20");
		} catch (UnsupportedEncodingException e) {
			return s;
		}
	}
}
