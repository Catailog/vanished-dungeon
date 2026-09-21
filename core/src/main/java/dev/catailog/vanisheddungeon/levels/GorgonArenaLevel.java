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

package dev.catailog.vanisheddungeon.levels;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.GorgonMerchant;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.armor.ScaleArmor;
import dev.catailog.vanisheddungeon.items.weapon.melee.MeleeWeapon;
import com.watabou.utils.Point;

import java.util.ArrayList;
import java.util.List;

public class GorgonArenaLevel extends Level {

	private static final int RADIUS = 5;
	private static final int SIZE = RADIUS*2+3;

	private GorgonMerchant merchant;
	private List<MeleeWeapon> weapons;
	private int center;

	{
		color1 = 0x534f3e;
		color2 = 0xb9d661;
		viewDistance = 8;
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CITY;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CITY;
	}

	public void prepare(GorgonMerchant merchant, List<MeleeWeapon> weapons){
		this.merchant = merchant;
		this.weapons = weapons;
	}

	@Override
	protected boolean build() {
		setSize(SIZE, SIZE);

		for (int i = 1; i < height()-1; i++){
			for (int j = 1; j < width()-1; j++){
				map[i*width()+j] = Terrain.EMPTY;
			}
		}

		center = centerCell();

		return true;
	}

	public int entranceCell(){
		return centerCell() - width()*RADIUS;
	}

	private int centerCell(){
		return (SIZE/2)*width() + SIZE/2;
	}

	@Override
	protected void createMobs() {
		merchant.pos = center;
		mobs.add(merchant);

		List<Integer> cells = ringCells(weapons.size());
		int totalHT = 0;
		for (int i = 0; i < weapons.size(); i++){
			GorgonMerchant.LinkedStatue statue = new GorgonMerchant.LinkedStatue();
			statue.pos = cells.get(i);
			statue.levelGenStatue = false;
			statue.setWeapon(weapons.get(i));
			Armor armor = new ScaleArmor();
			armor.cursed = false;
			armor.identify(false);
			statue.setArmor(armor);
			statue.state = statue.HUNTING;
			statue.link(merchant);
			mobs.add(statue);
			totalHT += statue.HT;
		}
		merchant.finishReveal(totalHT);
	}

	private List<Integer> ringCells(int count){
		List<Integer> candidates = new ArrayList<>();
		for (int i = 0; i < length(); i++){
			if (i != center && map[i] == Terrain.EMPTY){
				candidates.add(i);
			}
		}
		Point c = cellToPoint(center);
		candidates.sort((a, b) -> {
			Point pa = cellToPoint(a);
			Point pb = cellToPoint(b);
			int da = (pa.x-c.x)*(pa.x-c.x) + (pa.y-c.y)*(pa.y-c.y);
			int db = (pb.x-c.x)*(pb.x-c.x) + (pb.y-c.y)*(pb.y-c.y);
			return da - db;
		});
		return candidates.subList(0, Math.min(count, candidates.size()));
	}

	@Override
	protected void createItems() {}

	@Override
	public Mob createMob() {
		return null;
	}

	@Override
	public int randomRespawnCell(Char ch) {
		return entranceCell();
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	public void playLevelMusic() {
		for (Mob m : mobs){
			if (m instanceof GorgonMerchant){
				((GorgonMerchant) m).onArenaEntered();
				break;
			}
		}
	}

}
