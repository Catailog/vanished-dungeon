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

package dev.catailog.vanisheddungeon.services.updates;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AvailableUpdateData {

	private static final Pattern LANG_HEADER = Pattern.compile("^\\[([a-zA-Z_-]+)\\][ \\t]*\\r?$", Pattern.MULTILINE);
	private static final String DEFAULT_LANG = "en";

	public String versionName;
	public int versionCode;

	public String desc;

	public String URL;

	public String desc( String langCode ){
		Matcher m = LANG_HEADER.matcher(desc);
		String first = null, english = null;
		boolean found = m.find();
		if (!found) return desc.trim();

		while (found){
			String lang = m.group(1);
			int start = m.end();
			found = m.find();
			String text = desc.substring(start, found ? m.start() : desc.length()).trim();

			if (lang.equalsIgnoreCase(langCode)) return text;
			if (lang.equalsIgnoreCase(DEFAULT_LANG)) english = text;
			if (first == null) first = text;
		}
		return english != null ? english : first;
	}

}
