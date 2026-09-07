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

import dev.catailog.vanisheddungeon.Dungeon;

//한 층이 Level.MAX_BUILD_ATTEMPTS번 재시도해도 생성되지 않으면 던짐.
//InterlevelScene이 잡아서 무한 루프 대신 보고 창을 띄움.
//실패한 레벨 객체는 Dungeon.level에 들어가지 않아서 필요한 상태를 여기에 스냅샷으로 둠
public class LevelGenAbortedException extends RuntimeException {

	public final long seed;
	public final int depth;
	public final int branch;
	public final Level.Feeling feeling;
	public final String levelClass;
	public final int attempts;

	public LevelGenAbortedException(Level level, int attempts) {
		super("level generation aborted after " + attempts + " attempts."
				+ " seed:" + Dungeon.seed
				+ " depth:" + Dungeon.depth
				+ " branch:" + Dungeon.branch
				+ " feeling:" + level.feeling
				+ " class:" + level.getClass().getSimpleName());
		this.seed = Dungeon.seed;
		this.depth = Dungeon.depth;
		this.branch = Dungeon.branch;
		this.feeling = level.feeling;
		this.levelClass = level.getClass().getSimpleName();
		this.attempts = attempts;
	}
}
