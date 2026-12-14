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

//서로 독립인 훈장 상품 셋(0: 던전 연출, 1: 창 테두리, 2: 타이틀 배경)을 다룬다.
//가진 훈장은 1 << 번호 비트를 모은 값으로 주고받는다. 콜백은 어느 스레드에서든 올 수 있다
public abstract class PurchaseService {

	public static final int TOKENS = 3;
	public static final int ALL_TOKENS = (1 << TOKENS) - 1;

	public static abstract class Callback {
		//구매 내역을 불러왔으면 가진 훈장 전부, 구매했으면 이번에 산 훈장
		public abstract void onResult( int tokens );
		public abstract void onFailed();
	}

	public abstract boolean supportsPurchases();

	//사지 않아도 처음부터 모두 열려 있는 배포처인지(유료 판매)
	public abstract boolean includedWithGame();

	public abstract void refreshOwnership( Callback callback );

	//스토어가 알려 준 그 훈장의 현지 통화 가격. 상품 정보를 아직 못 받았으면 null
	public abstract String price( int token );

	public abstract void purchase( int token, Callback callback );

}
