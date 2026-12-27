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

import dev.catailog.vanisheddungeon.actors.mobs.ArmoredStatue;
import dev.catailog.vanisheddungeon.actors.mobs.CrystalMimic;
import dev.catailog.vanisheddungeon.actors.mobs.EbonyMimic;
import dev.catailog.vanisheddungeon.actors.mobs.GoldenMimic;
import dev.catailog.vanisheddungeon.actors.mobs.Mimic;
import dev.catailog.vanisheddungeon.actors.mobs.Statue;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.artifacts.Artifact;
import dev.catailog.vanisheddungeon.items.keys.Key;
import dev.catailog.vanisheddungeon.items.rings.Ring;
import dev.catailog.vanisheddungeon.items.trinkets.TrinketCatalyst;
import dev.catailog.vanisheddungeon.items.wands.Wand;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.journal.Notes;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.sprites.MimicSprite;
import dev.catailog.vanisheddungeon.tiles.DungeonTileSheet;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

//층에서 얻을 수 있는 아이템 하나와 그것이 있는 곳
public final class Found {

	public enum Place {
		HEAP, CHEST, LOCKED_CHEST, CRYSTAL_CHEST, TOMB, SKELETON, REMAINS,
		MIMIC( Mimic.class ), GOLDEN_MIMIC( GoldenMimic.class ), CRYSTAL_MIMIC( CrystalMimic.class ), EBONY_MIMIC( EbonyMimic.class ),
		STATUE( Statue.class ), ARMORED_STATUE( ArmoredStatue.class ), SACRIFICE,
		SHOP, IMP_SHOP, QUEST, CATALYST( TrinketCatalyst.class );

		private final Class<?> named;

		Place() {
			this( null );
		}

		Place( Class<?> named ) {
			this.named = named;
		}

		public String title() {
			if (named != null) return Messages.capitalize( Messages.get( named, "name" ) );
			switch (this) {
				case HEAP: case SHOP: case IMP_SHOP: case SACRIFICE: case QUEST:
					return Messages.get( Found.class, "place." + name() );
				default:
					return Messages.get( Heap.class, name().toLowerCase( Locale.ROOT ) );
			}
		}

		//바닥에 놓인 것은 null
		public Image icon( int depth ) {
			switch (this) {
				case HEAP:           return null;
				case CHEST:          return new ItemSprite( ItemSpriteSheet.CHEST );
				case LOCKED_CHEST:   return new ItemSprite( ItemSpriteSheet.LOCKED_CHEST );
				case CRYSTAL_CHEST:  return new ItemSprite( ItemSpriteSheet.CRYSTAL_CHEST );
				case TOMB:           return new ItemSprite( ItemSpriteSheet.TOMB );
				case SKELETON:       return new ItemSprite( ItemSpriteSheet.BONES );
				case REMAINS:        return new ItemSprite( ItemSpriteSheet.REMAINS );
				case CATALYST:       return new ItemSprite( ItemSpriteSheet.TRINKET_CATA );
				case MIMIC:          return new Image( new MimicSprite() );
				case GOLDEN_MIMIC:   return new Image( new MimicSprite.Golden() );
				case CRYSTAL_MIMIC:  return new Image( new MimicSprite.Crystal() );
				case EBONY_MIMIC:    return new Image( new MimicSprite.Ebony() );
				case STATUE:
				case ARMORED_STATUE: return landmark( Notes.Landmark.STATUE, depth );
				case SACRIFICE:      return landmark( Notes.Landmark.SACRIFICIAL_FIRE, depth );
				case SHOP:
				case IMP_SHOP:       return landmark( Notes.Landmark.SHOP, depth );
				default:             return landmark( depth <= 5 ? Notes.Landmark.GHOST : depth <= 10 ? Notes.Landmark.WANDMAKER
						: depth <= 15 ? Notes.Landmark.TROLL : Notes.Landmark.IMP, depth );
			}
		}

		private static Image landmark( Notes.Landmark landmark, int depth ) {
			return new Notes.LandmarkRecord( landmark, depth ).icon();
		}
	}

	//그냥 지나갈 수 없는 문
	public enum Door {
		LOCKED( DungeonTileSheet.FLAT_DOOR_LOCKED, Level.class, "locked_door_name" ),
		CRYSTAL( DungeonTileSheet.FLAT_DOOR_CRYSTAL, Level.class, "crystal_door_name" ),
		BARRICADE( DungeonTileSheet.FLAT_BARRICADE, Level.class, "barricade_name" ),
		HIDDEN( DungeonTileSheet.FLAT_DOOR, Found.class, "hidden_door" );

		//숨겨진 문은 벽과 똑같이 그려지므로, 보통 문을 흐리게 보여 준다
		private static final float HIDDEN_ALPHA = 0.45f;

		private final int tile;
		private final Class<?> named;
		private final String key;

		Door( int tile, Class<?> named, String key ) {
			this.tile = tile;
			this.named = named;
			this.key = key;
		}

		public String title() {
			return Messages.get( named, key );
		}

		public Image icon( String tilesTex ) {
			Image icon = new Image( tilesTex );
			icon.frame( new TextureFilm( tilesTex, DungeonTilemap.SIZE, DungeonTilemap.SIZE ).get( tile ) );
			if (this == HIDDEN) icon.alpha( HIDDEN_ALPHA );
			return icon;
		}
	}


	public final int depth;
	public final Place place;
	public final int cell;
	public final Item item;
	public final Weapon.Enchantment enchantment;
	public final Armor.Glyph glyph;

	public boolean hidden;

	//그곳의 모습을 보여 줄 칸. 이 층에 있지 않으면 -1
	public int spot;

	//특별한 방에 있으면 그 이름, 아니면 null
	public String room;

	//들어가면서 만나는 문. 바깥쪽부터
	public final List<Door> doors = new ArrayList<>();
	public String tilesTex;

	//층 이름. 층을 다 읽은 뒤에 채운다
	public String area;

	//같은 값인 것끼리는 하나만 가질 수 있다. 제한이 없으면 null
	public String onlyOneOf;
	//같은 층에 함께 고를 것이 정말 더 있는지
	public boolean contested;
	//이 아이템을 읽어 낸 Descent의 otherBoss. 방을 다시 지을 때 같은 쪽으로 짓는다
	public boolean otherBoss;

	Found( int depth, Place place, int cell, Item item ) {
		this( depth, place, cell, item,
				item instanceof Weapon ? ((Weapon) item).enchantment : null,
				item instanceof Armor ? ((Armor) item).glyph : null );
	}

	//의뢰인은 보상에 걸 마법을 아이템과 따로 갖고 있다가 줄 때 건다
	Found( int depth, Place place, int cell, Item item, Weapon.Enchantment enchantment, Armor.Glyph glyph ) {
		this.depth = depth;
		this.place = place;
		this.cell = spot = cell;
		this.item = item;
		this.enchantment = item instanceof Weapon ? enchantment : null;
		this.glyph = item instanceof Armor ? glyph : null;
	}

	//모든 판에 고르게 나오는 소모품이나 평범한 장비와 달리, 시드를 고를 때 따져 볼 만한 것
	public boolean notable() {
		if (place == Place.QUEST || place == Place.CATALYST || item instanceof Ring || item instanceof Artifact || item instanceof Wand) return true;
		if (!(item instanceof Weapon || item instanceof Armor)) return false;
		return item.trueLevel() > 0 || enchantment != null && !enchantment.curse() || glyph != null && !glyph.curse();
	}

	public String name() {
		String name = item.trueName();
		if (enchantment != null) name = enchantment.name( name );
		if (glyph != null) name = glyph.name( name );
		return name;
	}

	public String title() {
		StringBuilder text = new StringBuilder( name() );
		if (item.trueLevel() != 0) text.append( item.trueLevel() > 0 ? " +" : " " ).append( item.trueLevel() );
		if (item.quantity() > 1) text.append( " x" ).append( item.quantity() );
		return text.toString();
	}

	public List<String> warnings() {
		List<String> all = new ArrayList<>();
		if (item.cursed) all.add( Messages.get( Found.class, "cursed" ) );
		return all;
	}

	public String describe() {
		StringBuilder text = new StringBuilder( title() );
		for (String warning : warnings()) text.append( " [" ).append( warning ).append( ']' );
		if (hidden) text.append( " [" ).append( Messages.get( Found.class, "hidden" ) ).append( ']' );
		return text.toString();
	}

	//저주는 저주 마법이 걸리지 않은 것도 저주 마법과 같은 맥동으로 알린다
	public ItemSprite sprite() {
		ItemSprite.Glowing glow = item.cursed ? new ItemSprite.Glowing( ItemSprite.Glowing.CURSE )
				: enchantment != null ? enchantment.glowing() : glyph != null ? glyph.glowing() : null;
		return new ItemSprite( item.image(), glow );
	}

	//그림으로 알 수 없는 것만
	public String note() {
		List<String> all = new ArrayList<>();
		if (room != null) all.add( room );
		addDetails( all );
		return sentence( all );
	}

	public String where() {
		List<String> all = new ArrayList<>();
		if (room != null) all.add( room );
		for (Door door : doors) all.add( door.title() );
		if (place != Place.HEAP) all.add( place.title() );
		addDetails( all );
		return sentence( all );
	}

	private void addDetails( List<String> all ) {
		if (hidden) all.add( Messages.get( Found.class, "hidden" ) );
		if (contested) all.add( Messages.get( Found.class, "choose_one" ) );
		for (String warning : warnings()) all.add( "_" + warning + "_" );
	}

	//지역마다 첫 글자만 대문자로 쓴 이름을 이어 붙인다
	private static String sentence( List<String> parts ) {
		return Messages.capitalize( String.join( ", ", parts ).toLowerCase( Messages.locale() ) );
	}

	public boolean isKey() {
		return item instanceof Key;
	}

	//그곳이 어떤 곳인지 알려 주는 그림. 들어가면서 만나는 순서대로
	public List<Image> whereIcons() {
		List<Image> icons = new ArrayList<>();
		for (Door door : doors) icons.add( door.icon( tilesTex ) );
		Image icon = place.icon( depth );
		if (icon != null) icons.add( icon );
		return icons;
	}

	//조건마다 서로 다른 아이템을 하나씩, 한 판에서 모두 가질 수 있게 짝짓는다. 조건 순서대로 돌려주고, 안 되면 null
	public static List<Found> together( List<Want> wants, List<Found> found ) {
		List<Found> taken = new ArrayList<>();
		return take( wants, found, taken ) ? taken : null;
	}

	private static boolean take( List<Want> wants, List<Found> found, List<Found> taken ) {
		if (taken.size() == wants.size()) return true;
		for (Found one : found) {
			if (!wants.get( taken.size() ).test( one ) || !one.goesWith( taken )) continue;
			taken.add( one );
			if (take( wants, found, taken )) return true;
			taken.remove( taken.size() - 1 );
		}
		return false;
	}

	private boolean goesWith( List<Found> taken ) {
		for (Found other : taken) if (other == this || onlyOneOf != null && onlyOneOf.equals( other.onlyOneOf )) return false;
		return true;
	}

	public String magic() {
		return enchantment != null ? enchantment.getClass().getSimpleName() : glyph != null ? glyph.getClass().getSimpleName() : "-";
	}
}
