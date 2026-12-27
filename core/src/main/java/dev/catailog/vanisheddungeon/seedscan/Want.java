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

package dev.catailog.vanisheddungeon.seedscan;

import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.rings.Ring;
import dev.catailog.vanisheddungeon.items.wands.Wand;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

//시드에서 찾는 아이템 하나와 거기에 건 조건
public final class Want {

	public final Class<?> type;
	//이 수치 이상이면 된다. 0이면 따지지 않는다
	public final int level;
	//걸려 있어야 하는 마법 부여나 상형문자. null이면 따지지 않는다
	public final Class<?> magic;
	public final boolean uncursed;

	public Want( Class<?> type ) {
		this( type, 0, null, false );
	}

	public Want( Class<?> type, int level, Class<?> magic, boolean uncursed ) {
		this.type = type;
		this.level = level;
		this.magic = magic;
		this.uncursed = uncursed;
	}

	public boolean test( Found one ) {
		if (one.item.getClass() != type) return false;
		if (level > 0 && one.item.trueLevel() < level) return false;
		if (uncursed && one.item.cursed) return false;
		return magic == null || magic.isInstance( one.enchantment ) || magic.isInstance( one.glyph );
	}

	//던전에서 나오는 가장 높은 강화 수치. 강화 수치를 따질 것이 아니면 0
	public static int highestLevel( Class<?> type ) {
		if (Weapon.class.isAssignableFrom( type )) return 5;
		if (Armor.class.isAssignableFrom( type ) || Ring.class.isAssignableFrom( type ) || Wand.class.isAssignableFrom( type )) return 4;
		return 0;
	}

	//조건으로 고를 수 있는 마법 부여나 상형문자. 흔한 것부터
	public static List<Class<?>> magics( Class<?> type ) {
		List<Class<?>> all = new ArrayList<>();
		if (Weapon.class.isAssignableFrom( type )) {
			Collections.addAll( all, Weapon.Enchantment.common );
			Collections.addAll( all, Weapon.Enchantment.uncommon );
			Collections.addAll( all, Weapon.Enchantment.rare );
		} else if (Armor.class.isAssignableFrom( type )) {
			Collections.addAll( all, Armor.Glyph.common );
			Collections.addAll( all, Armor.Glyph.uncommon );
			Collections.addAll( all, Armor.Glyph.rare );
		}
		return all;
	}

	public static String magicName( Class<?> magic ) {
		Object made = Reflection.newInstance( magic );
		return Messages.titleCase( made instanceof Weapon.Enchantment ? ((Weapon.Enchantment) made).name() : ((Armor.Glyph) made).name() );
	}

	//조건으로 정한 강화 수치가 붙은 견본
	public Item sample() {
		Item item = (Item) Reflection.newInstance( type );
		if (item instanceof Ring) ((Ring) item).anonymize();
		if (level > 0) item.level( level );
		return item;
	}

	public ItemSprite sprite() {
		Object made = magic == null ? null : Reflection.newInstance( magic );
		ItemSprite.Glowing glow = made instanceof Weapon.Enchantment ? ((Weapon.Enchantment) made).glowing()
				: made instanceof Armor.Glyph ? ((Armor.Glyph) made).glowing() : null;
		return new ItemSprite( sample().image(), glow );
	}

	public String title() {
		String name = sample().trueName();
		if (magic != null) {
			Object made = Reflection.newInstance( magic );
			name = made instanceof Weapon.Enchantment ? ((Weapon.Enchantment) made).name( name ) : ((Armor.Glyph) made).name( name );
		}
		name = Messages.titleCase( name );
		return level > 0 ? name + " +" + level : name;
	}
}
