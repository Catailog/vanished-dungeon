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

package dev.catailog.vanisheddungeon.journal;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfIdentify;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.Icons;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

import java.util.Collection;
import java.util.EnumMap;
import java.util.LinkedHashMap;

public enum Document {
	
	ADVENTURERS_GUIDE(ItemSpriteSheet.GUIDE_PAGE, false),
	ALCHEMY_GUIDE(ItemSpriteSheet.ALCH_PAGE, false),

	INTROS(Icons.STAIRS, true),
	SEWERS_GUARD(ItemSpriteSheet.SEWER_PAGE, true),
	PRISON_WARDEN(ItemSpriteSheet.PRISON_PAGE, true),
	RESIDENCE_WARDEN(ItemSpriteSheet.RESIDENCE_PAGE, true),
	CAVES_EXPLORER(ItemSpriteSheet.CAVES_PAGE, true),
	QUARTZ_GEMCUTTER(ItemSpriteSheet.QUARTZ_PAGE, true),
	CITY_WARLOCK(ItemSpriteSheet.CITY_PAGE, true),
	BREWERY_DISTILLER(ItemSpriteSheet.BREWERY_PAGE, true),
	HALLS_KING(ItemSpriteSheet.HALLS_PAGE, true),
	FORGE_STOKER(ItemSpriteSheet.FORGE_PAGE, true),

	VANISHED_RECORD(ItemSpriteSheet.HALLS_PAGE, true),
	GORGON_MERCHANT_HINTS(ItemSpriteSheet.HALLS_PAGE, true),
	AION_HINTS(ItemSpriteSheet.HALLS_PAGE, true),
	IASON_HINTS(ItemSpriteSheet.HALLS_PAGE, true),
	SMINTHEUS_HINTS(ItemSpriteSheet.HALLS_PAGE, true),
	PANGAION_HINTS(ItemSpriteSheet.HALLS_PAGE, true),
	SISYPHUS_HINTS(ItemSpriteSheet.HALLS_PAGE, true),
	MOIRAI_HINTS(ItemSpriteSheet.HALLS_PAGE, true),
	PANDORA_HINTS(ItemSpriteSheet.HALLS_PAGE, true);
	
	Document( int sprite, boolean lore ){
		pageIcon = null;
		pageSprite = sprite;
		loreDocument = lore;
	}

	Document( Icons icon, boolean lore ){
		pageIcon = icon;
		pageSprite = 0;
		loreDocument = lore;
	}

	public static final int NOT_FOUND = 0;
	public static final int FOUND = 1;
	public static final int READ = 2;
	private LinkedHashMap<String, Integer> pagesStates = new LinkedHashMap<>();
	
	//층을 미리 지어 보는 스레드는 플레이어의 기록 대신 자기 사본을 읽고 쓴다
	private LinkedHashMap<String, Integer> states() {
		EnumMap<Document, LinkedHashMap<String, Integer>> copy = Journal.rehearsal.get();
		return copy == null ? pagesStates : copy.get( this );
	}

	static EnumMap<Document, LinkedHashMap<String, Integer>> copy() {
		EnumMap<Document, LinkedHashMap<String, Integer>> copy = new EnumMap<>( Document.class );
		for (Document doc : values()) {
			copy.put( doc, new LinkedHashMap<>( doc.pagesStates ) );
		}
		return copy;
	}

	public boolean findPage( String page ) {
		if (Dungeon.spectating()) return false;
		if (states().containsKey(page) && states().get(page) == NOT_FOUND){
			states().put(page, FOUND);
			Journal.changed();
			return true;
		}
		return false;
	}

	public boolean findPage( int pageIdx ) {
		return findPage( states().keySet().toArray(new String[0])[pageIdx] );
	}

	public boolean deletePage( String page ){
		if (states().containsKey(page) && states().get(page) != NOT_FOUND){
			states().put(page, NOT_FOUND);
			Journal.changed();
			return true;
		}
		return false;
	}

	public boolean deletePage( int pageIdx ) {
		return deletePage( states().keySet().toArray(new String[0])[pageIdx] );
	}

	public boolean unreadPage( String page ){
		if (states().containsKey(page) && states().get(page) == READ){
			states().put(page, FOUND);
			Journal.changed();
			return true;
		}
		return false;
	}

	public boolean unreadPage( int pageIdx ) {
		return deletePage( states().keySet().toArray(new String[0])[pageIdx] );
	}

	public boolean isPageFound( String page ){
		return states().containsKey(page) && states().get(page) > NOT_FOUND;
	}

	public boolean isPageFound( int pageIdx ){
		return isPageFound( states().keySet().toArray(new String[0])[pageIdx] );
	}

	public boolean anyPagesUnread(){
		return states().containsValue( FOUND );
	}

	public boolean anyPagesFound(){
		for( Integer val : states().values()){
			if (val != NOT_FOUND){
				return true;
			}
		}
		return false;
	}

	public boolean allPagesFound(){
		for( Integer val : states().values()){
			if (val == NOT_FOUND){
				return false;
			}
		}
		return true;
	}

	public boolean readPage( String page ) {
		if (Dungeon.spectating()) return false;
		if (states().containsKey(page)){
			states().put(page, READ);
			Journal.changed();
			return true;
		}
		return false;
	}

	public boolean readPage( int pageIdx ) {
		return readPage( states().keySet().toArray(new String[0])[pageIdx] );
	}

	public boolean isPageRead( String page ){
		return states().containsKey(page) && states().get(page) == READ;
	}

	public boolean isPageRead( int pageIdx ){
		return isPageRead( states().keySet().toArray(new String[0])[pageIdx] );
	}

	public Collection<String> pageNames(){
		return states().keySet();
	}

	public int pageIdx(String name){
		int i = 0;
		for( String page : states().keySet()){
			if (page.equals(name)){
				return i;
			}
			i++;
		}
		return -1;
	}

	private int pageSprite;
	private Icons pageIcon;
	public Image pageSprite(){
		return pageSprite("");
	}

	public Image pageSprite(String page){
		if (page.isEmpty() || !isPageFound(page) || this != ADVENTURERS_GUIDE){
			if (pageIcon != null){
				return Icons.get(pageIcon);
			} else {
				return new ItemSprite(pageSprite);
			}
		} else {
			//special per-page visuals for guidebook
			switch (page){
				case Document.GUIDE_INTRO: default:
					return new ItemSprite(ItemSpriteSheet.MASTERY);
				case "Examining":
					return Icons.get(Icons.MAGNIFY);
				case "Surprise_Attacks":
					return Icons.get(Icons.SNAKE);
				case "Identifying":
					return new ItemSprite( new ScrollOfIdentify() );
				case "Food":
					return new ItemSprite( ItemSpriteSheet.PASTY );
				case "Alchemy":
					return new ItemSprite( ItemSpriteSheet.TRINKET_CATA );
				case "Dieing":
					return new ItemSprite( ItemSpriteSheet.TOMB );
				case Document.GUIDE_SEARCHING:
					return Icons.get(Icons.MAGNIFY);
				case "Strength":
					return new ItemSprite( ItemSpriteSheet.GREATAXE );
				case "Upgrades":
					return new ItemSprite( ItemSpriteSheet.RING_EMERALD );
				case "Looting":
					return new ItemSprite( ItemSpriteSheet.CRYSTAL_KEY );
				case "Levelling":
					return Icons.get(Icons.TALENT);
				case "Positioning":
					return new ItemSprite( ItemSpriteSheet.CROSSBOW );
				case "Magic":
					return new ItemSprite( ItemSpriteSheet.WAND_FIREBOLT );
			}
		}
	}

	private boolean loreDocument;
	public boolean isLoreDoc(){
		return loreDocument;
	}
	
	public String title(){
		return Messages.get( this, name() + ".title");
	}

	public String discoverHint(){
		return Messages.get( this, name() + ".discover_hint");
	}
	
	public String pageTitle( String page ){
		return Messages.get( this, name() + "." + page + ".title");
	}
	
	public String pageTitle( int pageIdx ){
		return pageTitle( pagesStates.keySet().toArray(new String[0])[pageIdx] );
	}
	
	public String pageBody( String page ){
		return Messages.get( this, name() + "." + page + ".body");
	}
	
	public String pageBody( int pageIdx ){
		return pageBody( pagesStates.keySet().toArray(new String[0])[pageIdx] );
	}

	public static final String GUIDE_INTRO          = "Intro";
	public static final String GUIDE_EXAMINING      = "Examining";
	public static final String GUIDE_SURPRISE_ATKS  = "Surprise_Attacks";
	public static final String GUIDE_IDING          = "Identifying";
	public static final String GUIDE_FOOD           = "Food";
	public static final String GUIDE_ALCHEMY        = "Alchemy";
	public static final String GUIDE_DIEING         = "Dieing";

	public static final String GUIDE_SEARCHING      = "Searching";

	public static final String KING_ATTRITION       = "attrition";

	public static final String VANISHED_INTRO           = "Intro";
	public static final String VANISHED_GORGON_HINT_1   = "gorgon_1";
	public static final String VANISHED_GORGON_HINT_2   = "gorgon_2";
	public static final String VANISHED_GORGON_HINT_3   = "gorgon_3";
	public static final String VANISHED_AION_HINT_1     = "aion_1";
	public static final String VANISHED_AION_HINT_2     = "aion_2";
	public static final String VANISHED_AION_HINT_3     = "aion_3";
	public static final String VANISHED_IASON_HINT_1    = "iason_1";
	public static final String VANISHED_IASON_HINT_2    = "iason_2";
	public static final String VANISHED_IASON_HINT_3    = "iason_3";
	public static final String VANISHED_SMINTHEUS_HINT_1 = "smintheus_1";
	public static final String VANISHED_SMINTHEUS_HINT_2 = "smintheus_2";
	public static final String VANISHED_SMINTHEUS_HINT_3 = "smintheus_3";
	public static final String VANISHED_PANGAION_HINT_1  = "pangaion_1";
	public static final String VANISHED_PANGAION_HINT_2  = "pangaion_2";
	public static final String VANISHED_PANGAION_HINT_3  = "pangaion_3";
	public static final String VANISHED_SISYPHUS_HINT_1  = "sisyphus_1";
	public static final String VANISHED_SISYPHUS_HINT_2  = "sisyphus_2";
	public static final String VANISHED_SISYPHUS_HINT_3  = "sisyphus_3";
	public static final String VANISHED_MOIRAI_HINT_1    = "moirai_1";
	public static final String VANISHED_MOIRAI_HINT_2    = "moirai_2";
	public static final String VANISHED_MOIRAI_HINT_3    = "moirai_3";
	public static final String VANISHED_PANDORA_HINT_1   = "pandora_1";
	public static final String VANISHED_PANDORA_HINT_2   = "pandora_2";
	public static final String VANISHED_PANDORA_HINT_3   = "pandora_3";

	static {
		ADVENTURERS_GUIDE.pagesStates.put(GUIDE_INTRO,          NOT_FOUND);
		ADVENTURERS_GUIDE.pagesStates.put(GUIDE_EXAMINING,      NOT_FOUND);
		ADVENTURERS_GUIDE.pagesStates.put(GUIDE_SURPRISE_ATKS,  NOT_FOUND);
		ADVENTURERS_GUIDE.pagesStates.put(GUIDE_IDING,          NOT_FOUND);
		ADVENTURERS_GUIDE.pagesStates.put(GUIDE_FOOD,           NOT_FOUND);
		ADVENTURERS_GUIDE.pagesStates.put(GUIDE_ALCHEMY,        NOT_FOUND);
		ADVENTURERS_GUIDE.pagesStates.put(GUIDE_DIEING,         NOT_FOUND);
		ADVENTURERS_GUIDE.pagesStates.put(GUIDE_SEARCHING,      NOT_FOUND);
		ADVENTURERS_GUIDE.pagesStates.put("Strength",           NOT_FOUND);
		ADVENTURERS_GUIDE.pagesStates.put("Upgrades",           NOT_FOUND);
		ADVENTURERS_GUIDE.pagesStates.put("Looting",            NOT_FOUND);
		ADVENTURERS_GUIDE.pagesStates.put("Levelling",          NOT_FOUND);
		ADVENTURERS_GUIDE.pagesStates.put("Positioning",        NOT_FOUND);
		ADVENTURERS_GUIDE.pagesStates.put("Magic",              NOT_FOUND);
		
		//given in sewers
		ALCHEMY_GUIDE.pagesStates.put("Potions",                NOT_FOUND);
		ALCHEMY_GUIDE.pagesStates.put("Stones",                 NOT_FOUND);
		ALCHEMY_GUIDE.pagesStates.put("Energy_Food",            NOT_FOUND);
		ALCHEMY_GUIDE.pagesStates.put("Exotic_Potions",         NOT_FOUND);
		ALCHEMY_GUIDE.pagesStates.put("Exotic_Scrolls",         NOT_FOUND);
		ALCHEMY_GUIDE.pagesStates.put("Bombs",                  NOT_FOUND);
		ALCHEMY_GUIDE.pagesStates.put("Weapons",                NOT_FOUND);
		ALCHEMY_GUIDE.pagesStates.put("Brews_Elixirs",          NOT_FOUND);
		ALCHEMY_GUIDE.pagesStates.put("Spells",                 NOT_FOUND);

		INTROS.pagesStates.put("Dungeon",                       READ);
		INTROS.pagesStates.put("Sewers",                        NOT_FOUND);
		INTROS.pagesStates.put("Prison",                        NOT_FOUND);
		INTROS.pagesStates.put("Caves",                         NOT_FOUND);
		INTROS.pagesStates.put("City",                          NOT_FOUND);
		INTROS.pagesStates.put("Halls",                         NOT_FOUND);
		INTROS.pagesStates.put("Residence",                     NOT_FOUND);
		INTROS.pagesStates.put("Quartz_Caves",                  NOT_FOUND);
		INTROS.pagesStates.put("Brewery",                       NOT_FOUND);
		INTROS.pagesStates.put("Forge",                         NOT_FOUND);

		SEWERS_GUARD.pagesStates.put("new_position",            NOT_FOUND);
		SEWERS_GUARD.pagesStates.put("dangerous",               NOT_FOUND);
		SEWERS_GUARD.pagesStates.put("crabs",                   NOT_FOUND);
		SEWERS_GUARD.pagesStates.put("guild",                   NOT_FOUND);
		SEWERS_GUARD.pagesStates.put("lost",                    NOT_FOUND);
		SEWERS_GUARD.pagesStates.put("not_worth",               NOT_FOUND);

		PRISON_WARDEN.pagesStates.put("journal",                NOT_FOUND);
		PRISON_WARDEN.pagesStates.put("recruits",               NOT_FOUND);
		PRISON_WARDEN.pagesStates.put("mines",                  NOT_FOUND);
		PRISON_WARDEN.pagesStates.put("rotberry",               NOT_FOUND);
		PRISON_WARDEN.pagesStates.put("no_support",             NOT_FOUND);
		PRISON_WARDEN.pagesStates.put("letter",                 NOT_FOUND);

		RESIDENCE_WARDEN.pagesStates.put("mansion",             NOT_FOUND);
		RESIDENCE_WARDEN.pagesStates.put("medal",               NOT_FOUND);
		RESIDENCE_WARDEN.pagesStates.put("ledger",              NOT_FOUND);
		RESIDENCE_WARDEN.pagesStates.put("wands",               NOT_FOUND);
		RESIDENCE_WARDEN.pagesStates.put("portrait",            NOT_FOUND);
		RESIDENCE_WARDEN.pagesStates.put("empty_house",         NOT_FOUND);

		CAVES_EXPLORER.pagesStates.put("expedition",            NOT_FOUND);
		CAVES_EXPLORER.pagesStates.put("gold",                  NOT_FOUND);
		CAVES_EXPLORER.pagesStates.put("troll",                 NOT_FOUND);
		CAVES_EXPLORER.pagesStates.put("city",                  NOT_FOUND);
		CAVES_EXPLORER.pagesStates.put("alive",                 NOT_FOUND);
		CAVES_EXPLORER.pagesStates.put("report",                NOT_FOUND);

		QUARTZ_GEMCUTTER.pagesStates.put("lenses",              NOT_FOUND);
		QUARTZ_GEMCUTTER.pagesStates.put("odd_order",           NOT_FOUND);
		QUARTZ_GEMCUTTER.pagesStates.put("crushed_quartz",      NOT_FOUND);
		QUARTZ_GEMCUTTER.pagesStates.put("lights_out",          NOT_FOUND);
		QUARTZ_GEMCUTTER.pagesStates.put("closed_city",         NOT_FOUND);
		QUARTZ_GEMCUTTER.pagesStates.put("beyond_wall",         NOT_FOUND);

		CITY_WARLOCK.pagesStates.put("old_king",                NOT_FOUND);
		CITY_WARLOCK.pagesStates.put("resistance",              NOT_FOUND);
		CITY_WARLOCK.pagesStates.put("failure",                 NOT_FOUND);
		CITY_WARLOCK.pagesStates.put("more_powerful",           NOT_FOUND);
		CITY_WARLOCK.pagesStates.put("new_power",               NOT_FOUND);
		CITY_WARLOCK.pagesStates.put("seen_it",                 NOT_FOUND);

		BREWERY_DISTILLER.pagesStates.put("still",              NOT_FOUND);
		BREWERY_DISTILLER.pagesStates.put("new_fire",           NOT_FOUND);
		BREWERY_DISTILLER.pagesStates.put("drinking_fire",      NOT_FOUND);
		BREWERY_DISTILLER.pagesStates.put("broken_still",       NOT_FOUND);
		BREWERY_DISTILLER.pagesStates.put("closed_gate",        NOT_FOUND);
		BREWERY_DISTILLER.pagesStates.put("last_cup",           NOT_FOUND);

		HALLS_KING.pagesStates.put("Rejection",                 NOT_FOUND);
		HALLS_KING.pagesStates.put("amulet",                    NOT_FOUND);
		HALLS_KING.pagesStates.put("ritual",                    NOT_FOUND);
		HALLS_KING.pagesStates.put("new_king",                  NOT_FOUND);
		HALLS_KING.pagesStates.put("thing",                     NOT_FOUND);
		HALLS_KING.pagesStates.put(KING_ATTRITION,              NOT_FOUND);

		FORGE_STOKER.pagesStates.put("cooling",                 NOT_FOUND);
		FORGE_STOKER.pagesStates.put("stopped_shafts",          NOT_FOUND);
		FORGE_STOKER.pagesStates.put("hand_in",                 NOT_FOUND);
		FORGE_STOKER.pagesStates.put("offering",                NOT_FOUND);
		FORGE_STOKER.pagesStates.put("soldiers",                NOT_FOUND);
		FORGE_STOKER.pagesStates.put("caller",                  NOT_FOUND);

		VANISHED_RECORD.pagesStates.put(VANISHED_INTRO,             NOT_FOUND);

		GORGON_MERCHANT_HINTS.pagesStates.put(VANISHED_GORGON_HINT_1,     NOT_FOUND);
		GORGON_MERCHANT_HINTS.pagesStates.put(VANISHED_GORGON_HINT_2,     NOT_FOUND);
		GORGON_MERCHANT_HINTS.pagesStates.put(VANISHED_GORGON_HINT_3,     NOT_FOUND);

		AION_HINTS.pagesStates.put(VANISHED_AION_HINT_1,                  NOT_FOUND);
		AION_HINTS.pagesStates.put(VANISHED_AION_HINT_2,                  NOT_FOUND);
		AION_HINTS.pagesStates.put(VANISHED_AION_HINT_3,                  NOT_FOUND);

		IASON_HINTS.pagesStates.put(VANISHED_IASON_HINT_1,                NOT_FOUND);
		IASON_HINTS.pagesStates.put(VANISHED_IASON_HINT_2,                NOT_FOUND);
		IASON_HINTS.pagesStates.put(VANISHED_IASON_HINT_3,                NOT_FOUND);

		SMINTHEUS_HINTS.pagesStates.put(VANISHED_SMINTHEUS_HINT_1,        NOT_FOUND);
		SMINTHEUS_HINTS.pagesStates.put(VANISHED_SMINTHEUS_HINT_2,        NOT_FOUND);
		SMINTHEUS_HINTS.pagesStates.put(VANISHED_SMINTHEUS_HINT_3,        NOT_FOUND);

		PANGAION_HINTS.pagesStates.put(VANISHED_PANGAION_HINT_1,          NOT_FOUND);
		PANGAION_HINTS.pagesStates.put(VANISHED_PANGAION_HINT_2,          NOT_FOUND);
		PANGAION_HINTS.pagesStates.put(VANISHED_PANGAION_HINT_3,          NOT_FOUND);

		SISYPHUS_HINTS.pagesStates.put(VANISHED_SISYPHUS_HINT_1,          NOT_FOUND);
		SISYPHUS_HINTS.pagesStates.put(VANISHED_SISYPHUS_HINT_2,          NOT_FOUND);
		SISYPHUS_HINTS.pagesStates.put(VANISHED_SISYPHUS_HINT_3,          NOT_FOUND);

		MOIRAI_HINTS.pagesStates.put(VANISHED_MOIRAI_HINT_1,              NOT_FOUND);
		MOIRAI_HINTS.pagesStates.put(VANISHED_MOIRAI_HINT_2,              NOT_FOUND);
		MOIRAI_HINTS.pagesStates.put(VANISHED_MOIRAI_HINT_3,              NOT_FOUND);

		PANDORA_HINTS.pagesStates.put(VANISHED_PANDORA_HINT_1,            NOT_FOUND);
		PANDORA_HINTS.pagesStates.put(VANISHED_PANDORA_HINT_2,            NOT_FOUND);
		PANDORA_HINTS.pagesStates.put(VANISHED_PANDORA_HINT_3,            NOT_FOUND);

	}

	//숨겨진 보스 힌트 카테고리 순서 목록. 인덱스 0이 항상 먼저 공개됨(고정)
	//나머지는 앞 것을 전부 찾으면 라이브 랜덤으로 하나씩 고름. AscensionChallenge.dropVanishedPage() 확인
	//숨겨진 보스를 새로 설계하면 이 배열에 추가
	public static final Document[] HIDDEN_BOSS_HINTS = { GORGON_MERCHANT_HINTS, AION_HINTS, IASON_HINTS, SMINTHEUS_HINTS, PANGAION_HINTS, SISYPHUS_HINTS, MOIRAI_HINTS, PANDORA_HINTS };

	private static Document activeHintBoss = null;

	public static Document activeHintBoss(){
		return activeHintBoss;
	}

	public static void setActiveHintBoss( Document doc ){
		activeHintBoss = doc;
		Journal.changed();
	}
	
	private static final String DOCUMENTS = "documents";
	private static final String ACTIVE_HINT_BOSS = "active_hint_boss";

	public static void store( Bundle bundle ){

		Bundle docsBundle = new Bundle();

		for ( Document doc : values()){
			Bundle pagesBundle = new Bundle();
			boolean empty = true;
			for (String page : doc.pageNames()){
				if (doc.pagesStates.get(page) != NOT_FOUND){
					pagesBundle.put(page, doc.pagesStates.get(page));
					empty = false;
				}
			}
			if (!empty){
				docsBundle.put(doc.name(), pagesBundle);
			}
		}

		bundle.put( DOCUMENTS, docsBundle );
		if (activeHintBoss != null){
			bundle.put( ACTIVE_HINT_BOSS, activeHintBoss.name() );
		}

	}

	public static void restore( Bundle bundle ){

		if (!bundle.contains( DOCUMENTS )){
			return;
		}

		if (bundle.contains( ACTIVE_HINT_BOSS )){
			activeHintBoss = Document.valueOf( bundle.getString( ACTIVE_HINT_BOSS ) );
		}

		Bundle docsBundle = bundle.getBundle( DOCUMENTS );

		for ( Document doc : values()){
			if (docsBundle.contains(doc.name())){
				Bundle pagesBundle = docsBundle.getBundle(doc.name());

				for (String page : doc.pageNames()) {
					if (pagesBundle.contains(page)) {
						doc.pagesStates.put(page, pagesBundle.getInt(page));
					}
				}
			}
		}
	}

	public static void reset( Document doc ){
		for (String page : doc.pageNames()){
			doc.pagesStates.put(page, NOT_FOUND);
		}
		activeHintBoss = null;
		Journal.changed();
	}

	public static void unlock( Document doc ){
		for (String page : doc.pageNames()){
			doc.pagesStates.put(page, READ);
		}
		Journal.changed();
	}

	public static void resetAll(){
		for ( Document doc : values() ) reset(doc);
	}

	public static void unlockAll(){
		for ( Document doc : values() ) unlock(doc);
	}

	public static void resetLore(){
		for ( Document doc : values() ) if (doc.isLoreDoc()) reset(doc);
	}

	public static void unlockLore(){
		for ( Document doc : values() ) if (doc.isLoreDoc()) unlock(doc);
	}
	
}
