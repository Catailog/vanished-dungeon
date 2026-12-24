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

package dev.catailog.vanisheddungeon.extras;

import com.watabou.noosa.Image;
import dev.catailog.vanisheddungeon.windows.WndTitledMessage;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.scenes.SupporterScene;
import dev.catailog.vanisheddungeon.services.purchases.Purchases;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.TitleButton;
import dev.catailog.vanisheddungeon.ui.TokenBadge;
import dev.catailog.vanisheddungeon.ui.TokenPreview;
import dev.catailog.vanisheddungeon.ui.Window;
import dev.catailog.vanisheddungeon.windows.IconTitle;
import dev.catailog.vanisheddungeon.windows.ScrollPage;
import dev.catailog.vanisheddungeon.windows.WndTextInput;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Game;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.RectF;

//결제가 있는 판의 지원 화면. 후원 링크 대신 훈장 상품을 둔다
public class StoreScene extends SupporterScene {

	private static final int DEBUG_BTN_HEIGHT = 16;
	private static final int REVIEW_TAPS = 5;

	//훈장 번호(Purchases.TOKEN_*) 순서의 문구 키
	private static final String[] TOKEN_KEYS = { "token_effects", "token_borders", "token_title" };

	//개발 중 실행에서는 결제가 있는 판과 없는 판을 오가며 볼 수 있다. 스토어 없이 결제 판을 볼 때는 이 가격을 보여 주고 사지 않는다
	private static final String PREVIEW_PRICE = "$4.99";
	private static boolean otherVersion;

	@Override
	protected void layoutContent( RectF insets, float w, float h, float width ) {
		//심사용 코드 입력은 일반 플레이어에게 보이지 않게 버튼 없이 둔다. 여는 방법은 스토어 심사 안내에만 적는다
		if (showsStore()) {
			//제목 칸은 화면보다 넓어 닫기 버튼까지 덮으므로 글자 폭만큼만 잡는다
			add(new PointerArea(title.left(), title.top(), title.reqWidth(), title.height()) {
				private int taps;

				@Override
				protected void onClick( PointerEvent event ) {
					if (++taps < REVIEW_TAPS) return;
					taps = 0;
					askReviewCode();
				}
			});
		}

		float areaTop = insets.top + TITLE_HEIGHT;
		float areaH = h - TITLE_HEIGHT - (DeviceCompat.isDebug() ? DEBUG_BTN_HEIGHT + GAP : 0);

		if (showsStore()) {
			layoutStore(insets.left, areaTop, w, areaH, width);
		} else {
			layoutLinks(insets.left, areaTop, w, areaH, width);
		}

		if (DeviceCompat.isDebug()) {
			RedButton btnVersion = new RedButton(Messages.get(this, showsStore() ? "debug_show_links" : "debug_show_store"), 8) {
				@Override
				protected void onClick() {
					otherVersion = !otherVersion;
					VanishedDungeon.seamlessResetScene();
				}
			};
			float bw = btnVersion.reqWidth() + 6;
			btnVersion.setRect(insets.left + (w - bw) / 2f, insets.top + h - DEBUG_BTN_HEIGHT - 2, bw, DEBUG_BTN_HEIGHT);
			align(btnVersion);
			add(btnVersion);
		}
	}

	private void layoutStore( float left, float top, float w, float h, float width ) {
		TitleButton[] btns = new TitleButton[Purchases.TOKENS];
		for (int t = 0; t < btns.length; t++) {
			final int token = t;
			btns[t] = new TitleButton(tokenLabel(token), new TokenBadge(token)) {
				//가격은 스토어에서 늦게 올 수 있다
				private boolean priced = price(token) != null;

				@Override
				public void update() {
					super.update();
					if (!priced && price(token) != null) {
						priced = true;
						text(tokenLabel(token));
						centerContent(textWidth());
					}
				}

				@Override
				protected void onClick() {
					StoreScene.this.addToFront(new WndToken(token));
				}
			};
		}

		Intro intro = new Intro();
		add(intro);
		float btnsH = buttonsHeight(btns);
		if (PixelScene.landscape()) {
			float colW = Math.min(width, (w - 3 * GAP) / 2f);
			float colLeft = left + (w - 2 * colW - GAP) / 2f;
			intro.setSize(colW, 0);
			intro.setPos(colLeft, top + (h - intro.height()) / 2f);
			placeButtons(btns, colLeft + colW + GAP, top + (h - btnsH) / 2f, colW);
		} else {
			intro.setSize(width, 0);
			float y = top + (h - intro.height() - GAP - btnsH) / 2f;
			intro.setPos(left + (w - width) / 2f, y);
			placeButtons(btns, left + (w - width) / 2f, intro.bottom() + GAP, width);
		}
		align(intro);
	}

	static boolean showsStore() {
		return Purchases.supportsPurchases() != (DeviceCompat.isDebug() && otherVersion);
	}

	private static boolean storePreview() {
		return showsStore() && !Purchases.supportsPurchases();
	}

	private static String price( int token ) {
		return storePreview() ? PREVIEW_PRICE : Purchases.price(token);
	}

	private static boolean freeInBeta( int token ) {
		return Purchases.betaFree() && !Purchases.purchased(token);
	}

	private static String tokenLabel( int token ) {
		String name = Messages.get(SupporterScene.class, TOKEN_KEYS[token]);
		String price = price(token);
		if (freeInBeta(token)) return Messages.get(SupporterScene.class, "token_price", name, Messages.get(SupporterScene.class, "beta_free"));
		if (Purchases.owns(token)) return Messages.get(SupporterScene.class, "token_price", name, Messages.get(SupporterScene.class, "owned"));
		if (price == null) return name;
		return Messages.get(SupporterScene.class, "token_price", name, price);
	}

	private static void buy( int token, boolean restore ) {
		if (storePreview()) {
			message(token, Messages.get(SupporterScene.class, "debug_no_store"));
			return;
		}
		int known = ExtrasSettings.supporterTokens();
		Purchases.Result result = owned -> {
			String key = owned == null ? "failed"
					: (owned & (1 << token)) != 0 ? (restore ? "restored" : "thanks")
					: restore ? "not_found" : null;
			Runnable tell = () -> {
				if (key != null) message(token, Messages.get(SupporterScene.class, key));
			};
			boolean here = VanishedDungeon.scene() instanceof StoreScene && !VanishedDungeon.switchingScene();
			if (here && owned != null && owned != known) reopen(tell);
			else                                         tell.run();
		};
		if (restore) Purchases.refresh(result);
		else         Purchases.purchase(token, result);
	}

	private static void message( int token, String text ) {
		message(new TokenBadge(token), Messages.get(SupporterScene.class, TOKEN_KEYS[token]), text);
	}

	private static void codeMessage( String text ) {
		message(Icons.get(Icons.SUPPORT), Messages.get(SupporterScene.class, "code_title"), text);
	}

	private static void message( Image icon, String title, String text ) {
		VanishedDungeon.scene().addToFront(new WndTitledMessage(icon, title, text));
	}

	//훈장 버튼의 "보유 중"을 다시 그리려고 화면을 새로 연다
	private static void reopen( Runnable then ) {
		VanishedDungeon.switchNoFade(StoreScene.class, new Game.SceneChangeCallback() {
			@Override
			public void beforeCreate() {}

			@Override
			public void afterCreate() {
				then.run();
			}
		});
	}

	private static void askReviewCode() {
		VanishedDungeon.scene().addToFront(new WndTextInput(Messages.get(SupporterScene.class, "code_title"), null, "", 32, false,
				Messages.get(SupporterScene.class, "code_ok"), Messages.get(SupporterScene.class, "code_cancel")) {
			@Override
			public void onSelect( boolean positive, String text ) {
				if (!positive) return;
				if (Purchases.redeem(text)) {
					reopen(() -> codeMessage(Messages.get(SupporterScene.class, "code_unlocked")));
				} else {
					codeMessage(Messages.get(SupporterScene.class, "code_wrong"));
				}
			}
		});
	}

	private static class Intro extends Component {

		private IconTitle title;
		private RenderedTextBlock text;

		@Override
		protected void createChildren() {
			title = new IconTitle(Icons.get(Icons.VD), Messages.get(SupporterScene.class, "intro_title"));
			add(title);
			String intro = Messages.get(SupporterScene.class, "intro");
			if (Purchases.betaFree()) intro = Messages.get(SupporterScene.class, "intro_beta") + "\n\n" + intro;
			text = PixelScene.renderTextBlock(intro, 6);
			add(text);
		}

		@Override
		protected void layout() {
			title.setRect(x, y, width, 0);
			text.maxWidth((int) width);
			text.setPos(x, title.bottom() + GAP);
			height = text.bottom() - y;
		}
	}

	private static class WndToken extends Window {

		private static final int WIDTH_P = 120;
		private static final int WIDTH_L = 160;

		WndToken( int token ) {
			super();
			int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
			boolean free = freeInBeta(token);
			boolean owned = !free && Purchases.owns(token);

			IconTitle title = new IconTitle(new TokenBadge(token), Messages.get(SupporterScene.class, TOKEN_KEYS[token]));
			title.setRect(0, 0, width - closeInset(), 0);

			ScrollPage page = new ScrollPage();
			add(page);
			page.add(title);

			TokenPreview preview = new TokenPreview(token);
			page.add(preview);
			preview.setRect(0, title.bottom() + GAP, width, 0);

			String descText = Messages.get(SupporterScene.class, TOKEN_KEYS[token] + "_desc");
			if (free)  descText += "\n\n" + Messages.get(SupporterScene.class, "token_beta");
			if (owned) descText += "\n\n" + Messages.get(SupporterScene.class, "token_owned");
			RenderedTextBlock desc = PixelScene.renderTextBlock(descText, 6);
			desc.maxWidth(width);
			desc.setPos(0, 0);
			page.bodyTop(preview.bottom() + GAP);
			page.addToBody(desc);
			if (Purchases.betaFree()) {
				page.bodyHeight(desc.height());
			} else {
				page.bodyHeight(desc.height() + GAP + 2);
				addButtons(page, token, owned);
			}

			float pageHeight = Math.min(page.naturalHeight(width), maxHeight());
			resize(width, (int) pageHeight);
			page.setRect(0, 0, width, pageHeight);
		}

		private static void addButtons( ScrollPage page, int token, boolean owned ) {
			String price = price(token);
			String buyLabel = owned ? Messages.get(SupporterScene.class, "owned")
					: price == null ? Messages.get(SupporterScene.class, "buy_no_price")
					: Messages.get(SupporterScene.class, "buy", price);
			RedButton btnBuy = new RedButton(buyLabel) {
				@Override
				protected void onClick() {
					buy(token, false);
				}
			};
			btnBuy.icon(new TokenBadge(token));
			btnBuy.enable(!owned);
			RedButton btnRestore = new RedButton(Messages.get(SupporterScene.class, "restore"), 8) {
				@Override
				protected void onClick() {
					buy(token, true);
				}
			};

			page.footer(new Component() {
				{
					add(btnBuy);
					add(btnRestore);
				}

				@Override
				protected void layout() {
					btnBuy.setRect(x, y, width, 20);
					btnRestore.setRect(x, btnBuy.bottom() + 2, width, 16);
				}
			}, 38);
		}
	}
}
