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

package dev.catailog.vanisheddungeon.windows;

import dev.catailog.vanisheddungeon.levels.LevelGenAbortedException;
import dev.catailog.vanisheddungeon.levels.LevelGenReport;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.Icons;
import com.watabou.utils.Callback;

public class WndLevelGenFailed extends WndBugReport {

	private final LevelGenAbortedException error;
	private final Callback onReturn;

	public WndLevelGenFailed(final LevelGenAbortedException error, final Callback onReturn) {
		super();
		this.error = error;
		this.onReturn = onReturn;

		header(new IconTitle(Icons.WARNING.get(), Messages.get(WndLevelGenFailed.class, "title")));
		textBody(Messages.get(WndLevelGenFailed.class, "message"));
		reportFooter(Messages.get(WndLevelGenFailed.class, "back_menu"));

		layoutWindow();
	}

	@Override
	protected String subject() {
		return LevelGenReport.subject();
	}

	@Override
	protected String report(boolean includeDevice) {
		return LevelGenReport.full(error, includeDevice);
	}

	@Override
	protected void close() {
		hide();
		if (onReturn != null) onReturn.call();
	}
}
