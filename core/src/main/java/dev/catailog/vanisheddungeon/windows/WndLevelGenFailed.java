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

import dev.catailog.vanisheddungeon.ShatteredPixelDungeon;
import dev.catailog.vanisheddungeon.levels.LevelGenAbortedException;
import dev.catailog.vanisheddungeon.levels.LevelGenReport;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.CheckBox;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RedButton;
import com.badlogic.gdx.Gdx;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Callback;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

public class WndLevelGenFailed extends WndScaffold {

	private static final int BTN_HEIGHT = 18;

	private final Callback onReturn;
	private final CheckBox chkDevice;
	private boolean deviceConsentGiven = false;

	public WndLevelGenFailed(final LevelGenAbortedException error, final Callback onReturn) {
		super();
		this.onReturn = onReturn;

		header(new IconTitle(Icons.WARNING.get(), Messages.get(WndLevelGenFailed.class, "title")));
		textBody(Messages.get(WndLevelGenFailed.class, "message"));

		chkDevice = new CheckBox(Messages.get(WndLevelGenFailed.class, "include_device")) {
			@Override
			public void checked(boolean value) {
				if (value && !checked() && !deviceConsentGiven) {
					askDeviceConsent();
				} else {
					super.checked(value);
				}
			}
		};

		final RedButton btnEmail = new RedButton(Messages.get(WndLevelGenFailed.class, "email")) {
			@Override
			protected void onClick() {
				String log = LevelGenReport.full(error, chkDevice.checked());
				if (ShatteredPixelDungeon.platform.openURI(gmailComposeUrl(log))) {
					showResult("opened_mail");
				} else {
					copyToClipboard(log);
					showResult("copied_fallback");
				}
			}
		};
		final RedButton btnCopy = new RedButton(Messages.get(WndLevelGenFailed.class, "copy")) {
			@Override
			protected void onClick() {
				copyToClipboard(LevelGenReport.full(error, chkDevice.checked()));
				showResult("copied");
			}
		};
		final RedButton btnMenu = new RedButton(Messages.get(WndLevelGenFailed.class, "back_menu")) {
			@Override
			protected void onClick() {
				doReturn();
			}
		};

		Component foot = new Component() {
			@Override
			protected void layout() {
				float fy = this.y;
				chkDevice.setRect(this.x, fy, this.width, BTN_HEIGHT);
				fy = chkDevice.bottom() + GAP;
				btnEmail.setRect(this.x, fy, this.width, BTN_HEIGHT);
				fy = btnEmail.bottom() + GAP;
				btnCopy.setRect(this.x, fy, this.width, BTN_HEIGHT);
				fy = btnCopy.bottom() + GAP;
				btnMenu.setRect(this.x, fy, this.width, BTN_HEIGHT);
				height = btnMenu.bottom() - this.y;
			}
		};
		foot.add(chkDevice);
		foot.add(btnEmail);
		foot.add(btnCopy);
		foot.add(btnMenu);
		footer(foot);

		layoutWindow();
	}

	private void showResult(String key) {
		ShatteredPixelDungeon.scene().addToFront(
				new WndMessage(Messages.get(WndLevelGenFailed.class, key)));
	}

	private void doReturn() {
		hide();
		if (onReturn != null) onReturn.call();
	}

	@Override
	public void onBackPressed() {
		doReturn();
	}

	private void askDeviceConsent() {
		ShatteredPixelDungeon.scene().addToFront(new WndOptions(
				Icons.WARNING.get(),
				Messages.get(WndLevelGenFailed.class, "device_consent_title"),
				Messages.get(WndLevelGenFailed.class, "device_consent_body"),
				Messages.get(WndLevelGenFailed.class, "device_consent_yes"),
				Messages.get(WndLevelGenFailed.class, "device_consent_no")) {
			@Override
			protected void onSelect(int index) {
				if (index == 0) {
					deviceConsentGiven = true;
					chkDevice.checked(true);
				}
			}
		});
	}

	private static void copyToClipboard(String text) {
		try {
			Gdx.app.getClipboard().setContents(text);
		} catch (Exception e) {
			ShatteredPixelDungeon.reportException(e);
		}
	}

	private static String gmailComposeUrl(String fullLog) {
		String body = Messages.get(WndLevelGenFailed.class, "email_intro")
				+ "\n\n\n----------------------------------------\n"
				+ Messages.get(WndLevelGenFailed.class, "email_attach_note")
				+ "\n----------------------------------------\n\n"
				+ fullLog;
		return "https://mail.google.com/mail/?view=cm&fs=1"
				+ "&to=" + enc(LevelGenReport.CONTACT)
				+ "&su=" + enc(LevelGenReport.subject())
				+ "&body=" + enc(body);
	}

	private static String enc(String s) {
		try {
			return URLEncoder.encode(s, "UTF-8").replace("+", "%20");
		} catch (UnsupportedEncodingException e) {
			return s;
		}
	}
}
