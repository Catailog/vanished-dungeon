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

import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.CheckBox;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.Window;
import dev.catailog.vanisheddungeon.utils.ContactMail;
import com.watabou.noosa.ui.Component;

//버그 보고를 메일로 보내거나 복사하는 창. 기기 정보는 동의했을 때만 보고에 넣는다
public abstract class WndBugReport extends WndScaffold {

	private static final int BTN_HEIGHT = 18;

	//메일 작성 주소가 너무 길면 열리지 않는다
	private static final int MAIL_LIMIT = 4000;

	//칸 둘을 한 줄에 놓을 때의 글자 크기
	private static final int HALF_TEXT = 7;

	private CheckBox chkDevice;
	private boolean deviceConsentGiven = false;

	protected abstract String subject();

	protected abstract String report( boolean includeDevice );

	protected abstract void close();

	protected final boolean includesDevice() {
		return chkDevice.checked();
	}

	//단추를 더하거나 가로 화면이면 메일과 복사 단추를 한 줄에 모은다. 아니면 단추가 창을 채워 본문을 읽을 자리가 없다
	protected final void reportFooter( String closeLabel, RedButton... extras ) {

		final boolean pair = extras.length > 0 || PixelScene.landscape();
		final int textSize = pair ? HALF_TEXT : 9;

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

		final RedButton btnEmail = new RedButton(Messages.get(WndLevelGenFailed.class, "email"), textSize) {
			@Override
			protected void onClick() {
				String log = report(chkDevice.checked());
				boolean tooLong = log.length() > MAIL_LIMIT;
				if (tooLong) ContactMail.copyToClipboard(log);
				if (VanishedDungeon.platform.openURI(composeUrl(log, tooLong))) {
					showResult(Icons.BUG, "email", tooLong ? "opened_mail_long" : "opened_mail");
				} else {
					ContactMail.copyToClipboard(log);
					showResult(Icons.BUG, "email", "copied_fallback");
				}
			}
		};
		final RedButton btnCopy = new RedButton(Messages.get(WndLevelGenFailed.class, "copy"), textSize) {
			@Override
			protected void onClick() {
				ContactMail.copyToClipboard(report(chkDevice.checked()));
				showResult(Icons.COPY, "copy", "copied");
			}
		};
		final RedButton btnClose = new RedButton(closeLabel) {
			@Override
			protected void onClick() {
				close();
			}
		};

		Component foot = new Component() {
			@Override
			protected void layout() {
				float fy = this.y;
				chkDevice.setRect(this.x, fy, this.width, BTN_HEIGHT);
				fy = chkDevice.bottom() + GAP;
				if (pair) {
					fy = row(fy, btnEmail, btnCopy);
				} else {
					fy = row(fy, btnEmail);
					fy = row(fy, btnCopy);
				}
				if (extras.length > 0) fy = row(fy, extras);
				btnClose.setRect(this.x, fy, this.width, BTN_HEIGHT);
				height = btnClose.bottom() - this.y;
			}

			private float row(float top, RedButton... buttons) {
				float w = (this.width - (buttons.length - 1) * GAP) / buttons.length;
				for (int i = 0; i < buttons.length; i++) {
					//글이 단추보다 길면 두 줄로 나눈다
					if (buttons[i].reqWidth() > w) buttons[i].multiline = true;
					buttons[i].setRect(this.x + i * (w + GAP), top, w, BTN_HEIGHT);
				}
				return top + BTN_HEIGHT + GAP;
			}
		};
		foot.add(chkDevice);
		foot.add(btnEmail);
		foot.add(btnCopy);
		for (RedButton b : extras) foot.add(b);
		foot.add(btnClose);
		footer(foot);
	}

	@Override
	public void onBackPressed() {
		close();
	}

	private void showResult(Icons icon, String button, String key) {
		VanishedDungeon.scene().addToFront(resultWindow(icon, button, key));
	}

	public static Window resultWindow(Icons icon, String button, String key) {
		return new WndTitledMessage(icon.get(),
				Messages.get(WndLevelGenFailed.class, button), Messages.get(WndLevelGenFailed.class, key));
	}

	private void askDeviceConsent() {
		VanishedDungeon.scene().addToFront(new WndOptions(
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

	private String composeUrl(String log, boolean tooLong) {
		String body = Messages.get(WndLevelGenFailed.class, "email_intro")
				+ "\n\n\n----------------------------------------\n"
				+ Messages.get(WndLevelGenFailed.class, "email_attach_note")
				+ "\n----------------------------------------\n\n"
				+ (tooLong ? log.substring(0, MAIL_LIMIT) + "\n..." : log);
		return ContactMail.composeUrl(subject(), body);
	}
}
