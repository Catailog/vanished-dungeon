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

import dev.catailog.vanisheddungeon.GamesInProgress;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.levels.LevelGenReport;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.utils.ContactMail;
import dev.catailog.vanisheddungeon.utils.CrashLog;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public class WndCrashReport extends WndBugReport {

	//창에는 앞부분만 보이고, 보내거나 복사하는 보고에는 전부 들어간다
	private static final int SHOWN = 2500;

	private final RenderedTextBlock message;
	private final RenderedTextBlock details;

	public WndCrashReport() {
		super();

		header(new IconTitle(Icons.WARNING.get(), Messages.get(this, "title")));

		message = PixelScene.renderTextBlock(Messages.get(this, "message"), 6);
		addToBody(message);

		String text = CrashLog.shorten(report(false));
		if (text.length() > SHOWN) text = text.substring(0, SHOWN) + "\n...";
		details = PixelScene.renderTextBlock(6);
		details.setHightlighting(false);
		details.text(text);
		details.hardlight(0x999999);
		addToBody(details);

		ArrayList<RedButton> extras = new ArrayList<>();
		final int slot = CrashLog.lastSlot();
		if (slot > 0 && GamesInProgress.gameExists(slot)) {
			extras.add(new RedButton(Messages.get(this, "send_save"), 7) {
				@Override
				protected void onClick() {
					confirmSend(slot);
				}
			});
			if (CrashLog.lastWhileContinuing() && GamesInProgress.check(slot) != null) {
				extras.add(new RedButton(Messages.get(this, "plain"), 7) {
					@Override
					protected void onClick() {
						confirmPlain(GamesInProgress.check(slot));
					}
				});
			}
		}
		reportFooter(Messages.get(this, "close"), extras.toArray(new RedButton[0]));

		layoutWindow();
	}

	@Override
	protected float layoutBody(int width) {
		message.maxWidth(width);
		message.setPos(0, 0);
		details.maxWidth(width);
		details.setPos(0, message.bottom() + 6);
		return details.bottom();
	}

	private void confirmSend(int slot) {
		StringBuilder files = new StringBuilder("- report.txt");
		for (File f : CrashLog.saveFiles(GamesInProgress.gameFolder(slot))) {
			files.append("\n- ").append(f.getName()).append(" (").append((f.length() + 1023) / 1024).append("KB)");
		}
		VanishedDungeon.scene().addToFront(new WndOptions(
				Icons.BUG.get(),
				Messages.get(this, "send_save"),
				Messages.get(this, "send_save_desc", files),
				Messages.get(this, "send_save_yes"),
				Messages.get(this, "cancel")) {
			@Override
			protected void onSelect(int index) {
				if (index == 0) send(slot);
			}
		});
	}

	private void send(int slot) {
		try {
			File zip = CrashLog.bundle(GamesInProgress.gameFolder(slot), includesDevice());
			String body = Messages.get(WndLevelGenFailed.class, "email_intro") + "\n\n";
			if (VanishedDungeon.platform.shareFile(zip, "application/zip", ContactMail.ADDRESS, subject(), body)) return;
		} catch (IOException e) {
			VanishedDungeon.reportException(e);
		}
		VanishedDungeon.scene().addToFront(new WndTitledMessage(Icons.WARNING.get(),
				Messages.get(this, "send_save"), Messages.get(this, "send_save_failed")));
	}

	private void confirmPlain(GamesInProgress.Info info) {
		VanishedDungeon.scene().addToFront(new WndOptions(
				Icons.ENTER.get(),
				Messages.get(this, "plain"),
				Messages.get(this, "plain_desc"),
				Messages.get(this, "plain_yes"),
				Messages.get(this, "cancel")) {
			@Override
			protected void onSelect(int index) {
				if (index == 0) {
					VanishedDungeon.plainVisuals = true;
					WndGameInProgress.resume(info);
				}
			}
		});
	}

	@Override
	protected String subject() {
		return LevelGenReport.SUBJECT_TAG + " Crash";
	}

	@Override
	protected String report(boolean includeDevice) {
		return CrashLog.last(includeDevice);
	}

	@Override
	protected void close() {
		hide();
	}
}
