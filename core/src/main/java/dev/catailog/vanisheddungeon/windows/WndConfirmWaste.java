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

import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;

//모르고 써서 이미 배낭에서 빠진 소모품을 그대로 버릴지 묻는 창
public class WndConfirmWaste extends WndOptions {

	private static Item item;
	private static Class<?> texts;
	private static Runnable waste;
	private static Runnable goBack;

	//PixelScene.restoreWindows에서 씀. 없으면 묻는 중에 화면을 돌렸을 때 소모품만 사라진다
	public WndConfirmWaste() {
		this( item, texts, waste, goBack );
	}

	public WndConfirmWaste( Item item, Class<?> texts, Runnable waste, Runnable goBack ) {
		super( new ItemSprite( item ),
				Messages.titleCase( item.name() ),
				Messages.get( texts, "warning" ),
				Messages.get( texts, "yes" ),
				Messages.get( texts, "no" ) );
		WndConfirmWaste.item = item;
		WndConfirmWaste.texts = texts;
		WndConfirmWaste.waste = waste;
		WndConfirmWaste.goBack = goBack;
	}

	@Override
	protected void onSelect( int index ) {
		if (index == 0) waste.run();
		else goBack.run();
	}

	@Override
	public void onBackPressed() {}

	@Override
	protected boolean hasCloseButton() {
		return false;
	}
}
