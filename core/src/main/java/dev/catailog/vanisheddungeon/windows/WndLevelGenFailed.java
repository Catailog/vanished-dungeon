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
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.CheckBox;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.ScrollPane;
import dev.catailog.vanisheddungeon.ui.Window;
import com.badlogic.gdx.Gdx;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Callback;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

public class WndLevelGenFailed extends Window {

	private static final int WIDTH = 135;
	private static final int BTN_HEIGHT = 18;
	private static final int GAP = 2;
	private static final int SCREEN_MARGIN = 20;

	private static final int EMAIL_BODY_CAP = 1400;

	private final Callback onReturn;
	private final CheckBox chkDevice;
	private final RenderedTextBlock status;
	private boolean deviceConsentGiven = false;

	public WndLevelGenFailed(final LevelGenAbortedException error, final Callback onReturn) {
		super();
		this.onReturn = onReturn;

		IconTitle title = new IconTitle(Icons.WARNING.get(), Messages.get(WndLevelGenFailed.class, "title"));
		title.setRect(0, 0, WIDTH, 0);
		add(title);
		float headerBottom = title.bottom() + 2 * GAP;

		RenderedTextBlock message = PixelScene.renderTextBlock(6);
		message.text(Messages.get(WndLevelGenFailed.class, "message"), WIDTH);
		Component content = new Component();
		content.add(message);
		content.setSize(WIDTH, message.height());
		ScrollPane body = new ScrollPane(content);
		add(body);

		status = PixelScene.renderTextBlock(6);
		status.hardlight(0xFFFF88);
		status.text("", WIDTH);
		RenderedTextBlock statusProbe = PixelScene.renderTextBlock(
				Messages.get(WndLevelGenFailed.class, "copied_fallback"), 6);
		statusProbe.maxWidth(WIDTH);
		int statusH = (int) Math.ceil(statusProbe.height());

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

		RedButton btnEmail = new RedButton(Messages.get(WndLevelGenFailed.class, "email")) {
			@Override
			protected void onClick() {
				String log = LevelGenReport.full(error, chkDevice.checked());
				copyToClipboard(log);
				boolean opened = ShatteredPixelDungeon.platform.openURI(gmailComposeUrl(log));
				setStatus(opened ? "opened_mail" : "copied_fallback");
			}
		};
		RedButton btnCopy = new RedButton(Messages.get(WndLevelGenFailed.class, "copy")) {
			@Override
			protected void onClick() {
				copyToClipboard(LevelGenReport.full(error, chkDevice.checked()));
				setStatus("copied");
			}
		};
		RedButton btnMenu = new RedButton(Messages.get(WndLevelGenFailed.class, "back_menu")) {
			@Override
			protected void onClick() {
				doReturn();
			}
		};

		float footerH = BTN_HEIGHT
				+ GAP + BTN_HEIGHT
				+ GAP + BTN_HEIGHT
				+ GAP + BTN_HEIGHT
				+ GAP + statusH;

		float naturalH = headerBottom + message.height() + 2 * GAP + footerH;
		int h = (int) Math.min(naturalH, PixelScene.uiCamera.height - SCREEN_MARGIN);
		resize(WIDTH, h);

		float footerTop = height - footerH;
		body.setRect(0, headerBottom, WIDTH, footerTop - headerBottom);

		float y = footerTop;
		chkDevice.setRect(0, y, WIDTH, BTN_HEIGHT);
		add(chkDevice);
		y = chkDevice.bottom() + GAP;
		btnEmail.setRect(0, y, WIDTH, BTN_HEIGHT);
		add(btnEmail);
		y = btnEmail.bottom() + GAP;
		btnCopy.setRect(0, y, WIDTH, BTN_HEIGHT);
		add(btnCopy);
		y = btnCopy.bottom() + GAP;
		btnMenu.setRect(0, y, WIDTH, BTN_HEIGHT);
		add(btnMenu);
		y = btnMenu.bottom() + GAP;
		status.setPos(0, y);
		add(status);
	}

	private void setStatus(String key) {
		status.text(Messages.get(WndLevelGenFailed.class, key), WIDTH);
		status.setPos(0, status.top());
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
				+ "\n" + Messages.get(WndLevelGenFailed.class, "email_logcopied")
				+ "\n----------------------------------------\n\n"
				+ fullLog;
		if (body.length() > EMAIL_BODY_CAP) {
			body = body.substring(0, EMAIL_BODY_CAP)
					+ "\n...(" + Messages.get(WndLevelGenFailed.class, "email_truncated") + ")";
		}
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
