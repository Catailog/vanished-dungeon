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

package dev.catailog.vanisheddungeon.sprites;

import dev.catailog.vanisheddungeon.scenes.GameScene;

//죽은 뒤 터질 때까지 부푼 모습으로 남았다가, 터질 때 쓰러지는 동작을 한다
public abstract class BurstingSprite extends MobSprite {

	private int primedCell = -1;

	public void prime( int cell ) {
		primedCell = cell;
		sleeping = false;
		processStateRemoval( State.PARALYSED );
		hideEmo();
		if (health != null) health.killAndErase();
		GameScene.sortMobSprites();
	}

	protected final boolean primed() {
		return primedCell != -1;
	}

	public void burst() {
		primedCell = -1;
		die();
	}

	@Override
	public void die() {
		if (!primed()) super.die();
	}

	@Override
	public boolean lying() {
		return primed() || super.lying();
	}

	@Override
	public void update() {
		super.update();
		if (primed()) visible = bodyVisible( primedCell );
	}
}
