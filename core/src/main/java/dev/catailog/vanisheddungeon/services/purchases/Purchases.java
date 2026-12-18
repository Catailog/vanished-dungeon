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

package dev.catailog.vanisheddungeon.services.purchases;

import com.watabou.utils.DeviceCompat;
import dev.catailog.vanisheddungeon.extras.ExtrasSettings;
import com.watabou.noosa.Game;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;

public class Purchases {

	public static PurchaseService service;

	//훈장 번호. 가진 훈장은 1 << 번호 비트를 모은 값으로 다룬다
	public static final int TOKEN_EFFECTS = 0;
	public static final int TOKEN_BORDERS = 1;
	public static final int TOKEN_TITLE = 2;

	public static final int TOKENS = PurchaseService.TOKENS;
	public static final int ALL_TOKENS = PurchaseService.ALL_TOKENS;

	public interface Result {
		//tokens가 null이면 스토어와 연결하지 못한 것
		void done( Integer tokens );
	}

	public static boolean supportsPurchases() {
		return service != null && service.supportsPurchases();
	}

	//팔지도 않고 게임에 들어 있지도 않은 배포처(GitHub)에서는 개발 중 실행이나 베타 판에서도 열리지 않는다
	private static boolean locked() {
		return service == null || !service.supportsPurchases() && !service.includedWithGame();
	}

	public static int tokens() {
		if (locked()) return 0;
		//개발 중 실행은 모든 후원 혜택을 열어 시험한다
		if (DeviceCompat.isDebug() || betaFree()) return ALL_TOKENS;
		return purchasedTokens();
	}

	//정식 출시 전의 베타 판(0.x) 동안은 결제 없이 모든 훈장을 열고 팔지 않는다. 판 이름으로 정하므로 정식 판이 되면 산 훈장만 남는다.
	//정식 출시 뒤에 테스트 트랙으로 내는 베타 판(1.1.0-BETA-1 등)은 정식 판처럼 판다
	public static boolean betaFree() {
		return Game.version.startsWith( "0." ) && Game.version.contains( "BETA" );
	}

	//베타로 열린 것을 빼고 실제로 가진 훈장
	private static int purchasedTokens() {
		if (locked()) return 0;
		//개발 중 실행은 지원 화면을 사지 않은 모습으로 본다
		if (service.includedWithGame()) return DeviceCompat.isDebug() ? 0 : ALL_TOKENS;
		if (REVIEW_CODE_HASH.equals(ExtrasSettings.reviewCode())) return ALL_TOKENS;
		return ExtrasSettings.supporterTokens();
	}

	public static boolean purchased( int token ) {
		return (purchasedTokens() & (1 << token)) != 0;
	}

	//스토어 심사자가 결제 없이 모든 훈장을 보게 하는 코드. 소스가 공개되므로 코드 대신 해시만 둔다.
	//해시를 바꾸면 이전 코드로 열었던 기기도 다시 잠긴다
	private static final String REVIEW_CODE_HASH = "9d79180616581a030a7d98d6ca0631eac0751c208197d7ab8d16cf33233189e7";

	public static boolean redeem( String code ) {
		String hash = reviewHash( code );
		if (!REVIEW_CODE_HASH.equals( hash )) return false;
		ExtrasSettings.reviewCode( hash );
		return true;
	}

	private static String reviewHash( String code ) {
		StringBuilder clean = new StringBuilder();
		for (char c : code.toUpperCase( Locale.ROOT ).toCharArray()) {
			if (Character.isLetterOrDigit( c )) clean.append( c );
		}
		try {
			byte[] digest = MessageDigest.getInstance( "SHA-256" )
					.digest( ("vd-review:" + clean).getBytes( StandardCharsets.UTF_8 ) );
			StringBuilder hex = new StringBuilder();
			for (byte b : digest) hex.append( String.format( Locale.ROOT, "%02x", b ) );
			return hex.toString();
		} catch (NoSuchAlgorithmException e) {
			return "";
		}
	}

	public static boolean owns( int token ) {
		return (tokens() & (1 << token)) != 0;
	}

	//타일과 지형 위의 꾸미기 연출을 그릴지
	public static boolean cosmeticEffects() {
		return ownsCosmeticEffects() && ExtrasSettings.cosmeticEffectsOn();
	}

	public static boolean ownsCosmeticEffects() {
		return owns( TOKEN_EFFECTS );
	}

	public static boolean ownsBorders() {
		return owns( TOKEN_BORDERS );
	}

	public static boolean ownsTitleDungeons() {
		return owns( TOKEN_TITLE );
	}

	public static String price( int token ) {
		return supportsPurchases() ? service.price( token ) : null;
	}

	//스토어에 연결하지 못하면 마지막으로 알던 구매 상태를 그대로 쓴다
	public static void refresh( Result result ) {
		if (!supportsPurchases()) return;
		service.refreshOwnership( callback( result, false ) );
	}

	public static void purchase( int token, Result result ) {
		if (!supportsPurchases() || betaFree()) return;
		service.purchase( token, callback( result, true ) );
	}

	//구매 결과에는 이번에 산 훈장만 오므로 알던 훈장에 더한다
	private static PurchaseService.Callback callback( Result result, boolean addToKnown ) {
		return new PurchaseService.Callback() {
			@Override
			public void onResult( int tokens ) {
				Game.runOnRenderThread( () -> {
					int owned = addToKnown ? ExtrasSettings.supporterTokens() | tokens : tokens;
					ExtrasSettings.supporterTokens( owned );
					if (result != null) result.done( owned );
				} );
			}

			@Override
			public void onFailed() {
				Game.runOnRenderThread( () -> {
					if (result != null) result.done( null );
				} );
			}
		};
	}

}
