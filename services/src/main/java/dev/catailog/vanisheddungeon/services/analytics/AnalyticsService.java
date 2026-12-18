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

package dev.catailog.vanisheddungeon.services.analytics;

import java.util.Map;

//플레이 기록과 튕김을 개발자에게 보내는 서비스. 동의하지 않은 동안에는 아무것도 보내지 않아야 한다
public abstract class AnalyticsService {

	//아직 묻지 않았으면 null
	public abstract Boolean consent();

	public abstract void consent( boolean given );

	//값은 Long이나 String이다. 바로 돌아오고, 보내지 못해도 던지지 않는다
	public abstract void send( String name, Map<String, Object> values );

	//튕기지 않은 오류. 바로 돌아오고, 보내지 못해도 던지지 않는다
	public abstract void report( Throwable error );

}
