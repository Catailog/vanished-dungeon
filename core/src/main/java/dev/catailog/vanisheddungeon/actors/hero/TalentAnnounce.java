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

package dev.catailog.vanisheddungeon.actors.hero;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.sprites.CharSprite;

import java.util.ArrayList;
import java.util.Iterator;

public class TalentAnnounce {

	private TalentAnnounce() {
	}

	private static class Pending {
		final Talent talent;
		final int depth;

		Pending( Talent talent, int depth ) {
			this.talent = talent;
			this.depth = depth;
		}
	}

	private static final ArrayList<Pending> later = new ArrayList<>();

	public static void show( Char where, Talent talent ) {
		if (where != null && where.sprite != null) where.sprite.showStatus( CharSprite.POSITIVE, talent.title() );
	}

	//층을 넘어가는 중에는 띄울 화면이 없어 새 층에서 영웅 차례가 올 때 띄움
	public static void later( Talent talent ) {
		later( talent, -1 );
	}

	//depth 층에 있을 때만 띄움. -1이면 다음 영웅 차례
	public static void later( Talent talent, int depth ) {
		for (Pending p : later) {
			if (p.talent == talent && p.depth == depth) return;
		}
		later.add( new Pending( talent, depth ) );
	}

	public static void onHeroTurn( Hero hero ) {
		if (later.isEmpty() || hero.sprite == null || hero.sprite.parent == null) return;
		for (Iterator<Pending> it = later.iterator(); it.hasNext(); ) {
			Pending p = it.next();
			if (p.depth < 0 || p.depth == Dungeon.depth) {
				show( hero, p.talent );
				it.remove();
			}
		}
	}
}
